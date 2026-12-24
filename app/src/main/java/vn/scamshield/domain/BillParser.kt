package vn.scamshield.domain

import java.text.Normalizer
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import java.time.format.ResolverStyle
import java.util.Locale

data class BillFields(
    val time: String = "",
    val reference: String = "",
    val recipient: String = "",
    val bank: String = ""
)
data class ExtractedBill(val amounts: List<Long>, val fields: BillFields)
data class BillReview(val discrepancies: List<String>, val uncertainties: List<String>)

object BillParser {
    private val spaces = Regex("[ \\t]+")
    private val marks = Regex("\\p{M}+")
    private fun fold(s: String) = Normalizer.normalize(s, Normalizer.Form.NFD)
        .replace(marks, "").lowercase(Locale.ROOT).replace('đ', 'd')

    private val labels = linkedMapOf(
        "skip" to """(?:phi(?: giao dich| chuyen tien| dich vu)?|fee|balance|so du(?: kha dung| sau giao dich)?|so tien phi|tong phi|so tien con lai|du no|(?:so tai khoan|tai khoan|stk)(?: nguoi nhan| thu huong)?|account|han muc|noi dung(?: chuyen khoan)?|vat)""",
        "money" to """(?:so tien(?: chuyen(?: khoan)?| giao dich| thanh toan| nhan| ghi co| da chuyen)?|tong tien|(?:transfer |transaction )?amount)""",
        "id" to """(?:ma (?:giao dich|gd|tham chieu|chuyen tien|lenh)|so (?:tham chieu|giao dich)|transaction (?:id|code)|reference(?: number)?|ref)""",
        "bank" to """(?:ngan hang(?: thu huong| nhan)?|beneficiary bank|bank)""",
        "name" to """(?:(?:ten )?nguoi (?:nhan|thu huong)|ten tai khoan|beneficiary|recipient)""",
        "time" to """(?:thoi gian(?: giao dich| chuyen tien)?|ngay giao dich|transaction time|date)"""
    )
    private val label = Regex(labels.values.joinToString("|") { """\b($it)\b""" })
    private val currency = Regex("""(?<![\p{L}\d.,+\-])[0-9][0-9., \u00A0\u202F]{0,42}\s*(?:vnd|d|dong|₫)(?![\p{L}\d])""")
    private val dateTime = Regex("""\b(?:\d{1,2}[./-]\d{1,2}[./-]\d{4}|\d{4}-\d\d-\d\d)\b""")
    private val clock = Regex("""\b\d{1,2}:\d\d(?::\d\d)?\b""")
    private val formats = listOf("d/M/uuuu", "uuuu/M/d").map {
        DateTimeFormatter.ofPattern("$it H:mm[:ss]", Locale.ROOT).withResolverStyle(ResolverStyle.STRICT)
    }
    private val referenceFormat = Regex("""[a-zA-Z0-9][a-zA-Z0-9._/-]{3,39}""")
    private val bankName = Regex("""\b(?:vietcombank|vietinbank|bidv|techcombank|mb ?bank|agribank|acb|vpbank|sacombank|tpbank|vib)\b""", RegexOption.IGNORE_CASE)

    fun extract(text: String): ExtractedBill {
        val lines = Normalizer.normalize(text.take(24_000), Normalizer.Form.NFC)
            .lineSequence().map { it.trim().take(400) }.filter { it.isNotEmpty() }.take(200).toList()
        val labeled = linkedSetOf<Long>()
        val other = linkedSetOf<Long>()
        val values = mutableMapOf<String, String>()
        var pending: String? = null
        var hasMoneyLabel = false
        fun accept(key: String?, raw: String) {
            val value = raw.trim(' ', ':', '=', '|', '#', '\t')
            if (value.isBlank()) { pending = key; return }
            pending = null
            if (key == "skip" || (key == "name" && value.none { it.isLetter() })) return
            if (key == null || key == "money") {
                val folded = fold(value).replace(spaces, " ")
                val amounts = currency.findAll(folded).mapNotNull { match ->
                    // A rejected sign must not leave a smaller amount starting at the next group.
                    val before = folded.take(match.range.first).trimEnd().lastOrNull()
                    if (before != null && (before.isDigit() || before in "+-−–—")) null
                    else BillAmounts.parse(match.value)
                }.toList()
                if (key == "money") {
                    labeled += amounts
                    if (amounts.isEmpty()) BillAmounts.parse(value)?.let(labeled::add)
                } else other += amounts
            } else values.putIfAbsent(key, value.take(100))
        }
        for (line in lines) {
            val plain = fold(line)
            // Keep source offsets stable for unusual combining marks or non-Latin text.
            if (plain.length != line.length) { pending = null; continue }
            val matches = label.findAll(plain).toList()
            if (matches.isEmpty()) {
                accept(pending, line)
                continue
            }
            if (matches.first().range.first > 0) accept(pending, line.take(matches.first().range.first))
            for ((i, m) in matches.withIndex()) {
                val key = labels.keys.elementAt(m.groupValues.drop(1).indexOfFirst { it.isNotEmpty() })
                if (key == "money") hasMoneyLabel = true
                val end = matches.getOrNull(i + 1)?.range?.first ?: line.length
                accept(key, line.substring(m.range.last + 1, end))
            }
        }
        val joined = lines.joinToString(" ")
        val time = values["time"].orEmpty()
        val date = dateTime.find(time)?.value ?: dateTime.findAll(joined).singleOrNull()?.value
        val hour = clock.find(time)?.value ?: if (date != null) clock.findAll(joined).singleOrNull()?.value else null
        return ExtractedBill(
            (if (hasMoneyLabel) labeled else other).take(6),
            BillFields(listOfNotNull(date, hour).joinToString(" "), values["id"].orEmpty(),
                values["name"].orEmpty(), values["bank"] ?: bankName.find(joined)?.value.orEmpty())
        )
    }

    fun review(fields: BillFields, now: LocalDateTime, editedMetadata: Boolean = false): BillReview {
        val issues = mutableListOf<String>()
        val gaps = mutableListOf<String>()
        val stamp = fields.time.trim().replace('-', '/').replace('.', '/')
        val time = formats.firstNotNullOfOrNull { runCatching { LocalDateTime.parse(stamp, it) }.getOrNull() }
        if (time == null) gaps += "Thiếu hoặc chưa đọc đúng thời gian (ngày/tháng/năm giờ:phút)."
        else if (time.isAfter(now.plusMinutes(5))) issues += "Thời gian trên ảnh muộn hơn đồng hồ Việt Nam của thiết bị trên 5 phút. Kiểm tra lại đồng hồ và ảnh."
        if (fields.reference.isBlank()) gaps += "Chưa có mã giao dịch."
        else if (!referenceFormat.matches(fields.reference.trim())) gaps += "Mã có định dạng ít gặp. Hãy so lại với ảnh, mỗi ngân hàng có thể dùng quy ước riêng."
        if (fields.recipient.isBlank()) gaps += "Chưa có tên người nhận."
        if (fields.bank.isBlank()) gaps += "Chưa xác định ngân hàng."
        if (editedMetadata) gaps += "EXIF có tên phần mềm chỉnh ảnh. Cắt hoặc xuất ảnh cũng có thể tạo thông tin này."
        return BillReview(issues, gaps)
    }
}
