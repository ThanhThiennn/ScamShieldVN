package vn.scamshield.feature.scan

import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive

import vn.scamshield.domain.Level
import vn.scamshield.domain.ScanResult
import vn.scamshield.domain.ScanType

/** No raw text, user identifiers, descriptions, scores, amounts or hash keys cross this boundary. */
internal class ExplanationPayload private constructor(
    val type: ScanType, val level: Level, val codes: List<String>
) {
    companion object {
        fun from(result: ScanResult): ExplanationPayload? {
            if (result.type == ScanType.BILL || result.bill != null || result.level == Level.UNKNOWN ||
                result.score == null || result.score !in 0..100) return null
            // Select constants from our own dictionary. Never interpolate a caller-provided ID.
            val codes = guidanceBySignal.keys.filter { id -> result.signals.any { it.id == id } }.sorted()
            if (codes.isEmpty() && (result.signals.isNotEmpty() || result.level != Level.LOW)) return null
            return ExplanationPayload(result.type, result.level, codes)
        }
    }

    fun prompt() = """
        Bạn hỗ trợ phòng chống lừa đảo tại Việt Nam. Hãy chọn tối đa hai dấu hiệu cần xử lý trước.
        Trả JSON gồm primary, secondary và action. Dùng chính xác mã trong danh sách bên dưới.
        Chọn hai mã khác nhau nếu có thể. Dùng NONE cho vị trí không có dấu hiệu.
        action là một trong các mã đã chọn có lời khuyên cấp thiết nhất, hoặc NONE nếu danh sách trống.
        Không trả văn bản khác. Không chấm điểm hay suy đoán thêm.
        Loại: ${type.name}. Mức: ${level.name}.
        Dấu hiệu: ${codes.joinToString(", ").ifEmpty { "NONE" }}
        ${codes.joinToString("\n") { id -> "$id — ${guidanceBySignal.getValue(id).reason}" }}
    """.trimIndent()

    fun demoJson(): String {
        val first = codes.firstOrNull() ?: "NONE"
        val second = codes.getOrNull(1) ?: "NONE"
        return """{"primary":"$first","secondary":"$second","action":"$first"}"""
    }

    // Only allow evidence actually present. The provider cannot add facts, links or instructions.
    fun render(text: String): String? {
        if (text.length !in 1..360 || text.count { it == ':' } != 3) return null
        val obj = runCatching { Json.parseToJsonElement(text) }.getOrNull() as? JsonObject ?: return null
        if (obj.keys != explanationFields) return null
        fun field(key: String) = (obj[key] as? JsonPrimitive)?.takeIf { it.isString }?.content
        val first = field("primary") ?: return null
        val second = field("secondary") ?: return null
        val action = field("action") ?: return null
        if (codes.isEmpty()) {
            if (listOf(first, second, action).any { it != "NONE" }) return null
            return "Tóm tắt\nChưa thấy dấu hiệu khớp luật.\n\nDấu hiệu\nChưa có tín hiệu để ưu tiên." +
                "\n\nLý do\nBộ luật có thể bỏ sót cách lừa đảo mới.\n\nKhuyến nghị\nHãy xác minh qua kênh chính thức."
        }
        if (first !in codes || first == second || (codes.size == 1 && second != "NONE") ||
            (codes.size > 1 && second !in codes) || action !in codes || action !in listOf(first, second)) return null
        val selected = listOf(first, second).filter { it in codes }
        val summary = when (level) {
            Level.HIGH -> "Hãy dừng thao tác và xác minh ngay."
            Level.SUSPICIOUS -> "Hãy kiểm tra lại trước khi tiếp tục."
            Level.LOW -> "Vẫn có dấu hiệu cần lưu ý dù mức cảnh báo thấp."
            Level.UNKNOWN -> return null
        }
        val signs = selected.joinToString(" · ") { signalNames.getValue(it) }
        val reasons = selected.joinToString(" ") { guidanceBySignal.getValue(it).reason }
        return "Tóm tắt\n$summary\n\nDấu hiệu\n$signs\n\nLý do\n$reasons\n\nKhuyến nghị\n${guidanceBySignal.getValue(action).action}"
    }
}

internal val explanationFields = setOf("primary", "secondary", "action")
internal val signalNames = mapOf(
    "TRANSFER_REQUEST" to "Yêu cầu chuyển tiền", "RECEIPT_PRESSURE" to "Cần đối chiếu báo có", "SIDELOAD" to "Cài ngoài kho",
    "IDENTITY" to "Xin giấy tờ", "AUTHORITY" to "Tự xưng đại diện", "NEW_ACCOUNT" to "Đổi tài khoản nhận",
    "COMMUNITY" to "Phiếu cộng đồng", "OTP_REQUEST" to "Xin mã bí mật", "PRESSURE" to "Thúc giục",
    "REWARD" to "Hứa thưởng", "ADVANCE_PAYMENT" to "Đòi trả trước", "REMOTE_ACCESS" to "Điều khiển từ xa",
    "BRAND_LINK" to "Tên miền mẫu", "LOOKALIKE" to "Tên miền dễ nhầm", "URL_SIGNAL" to "Cấu trúc địa chỉ",
    "IP_LOGIN" to "Đăng nhập qua IP", "SHORT_LINK" to "Liên kết rút gọn", "APK" to "Tệp cài đặt",
    "MISLEADING_USER" to "Tên thương hiệu trước dấu @"
)

/** Device-local UX limits. Server quota and App Check remain necessary. */
internal class ExplanationLimit {
    private val requests = mutableListOf<Pair<String, Long>>()

    private val attempts = mutableListOf<Pair<String, Long>>()

    // Includes automatic retries, shared across screens in this process.
    @Synchronized
    fun reserveAttempt(id: String, now: Long): Boolean {
        attempts.removeAll { now - it.second >= 60_000L }
        if (attempts.size >= 4 || attempts.count { it.first == id } >= 3) return false
        attempts.add(id to now)
        return true
    }

    @Synchronized
    fun acquire(id: String, now: Long): Boolean {
        requests.removeAll { now - it.second >= 60_000L }
        if (requests.any { now - it.second < 15_000L } || requests.count { it.first == id } >= 2)
            return false
        requests.add(id to now)
        return true
    }
}
