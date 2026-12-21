package vn.scamshield.domain

import java.net.URI
import java.util.UUID
import java.util.Locale

class RuleEngine : Analyzer {
    fun level(score: Int) = when {
        score >= 70 -> Level.HIGH
        score >= 35 -> Level.SUSPICIOUS
        else -> Level.LOW
    }
    override fun analyzeUrl(url: String) = runCatching {
        evaluate(ScanType.URL, "", listOf(UrlRules.parse(url)))
    }
    override fun analyzeText(text: String) = runCatching {
        require(text.isNotBlank() && text.length <= 5000) { "Cần nhập từ 1 đến 5.000 ký tự" }
        val normalized = java.text.Normalizer.normalize(text, java.text.Normalizer.Form.NFC)
        evaluate(ScanType.MESSAGE, normalized.lowercase(Locale.ROOT), UrlRules.inMessage(normalized))
    }
    private fun evaluate(type: ScanType, text: String, links: List<URI>): ScanResult {
        val rules = mutableListOf<Signal>()
        val ask = Regex("""\b(?:gửi|cung cấp|chia sẻ|đọc|nhập)\b.{0,28}?\b(?:otp|mật khẩu)\b""")
        val negative = Regex("""\b(?:không|đừng|chớ)(?: bao giờ| nên| được| được phép| nên bao giờ)?(?: hãy)?\s*$""")
        if (ask.findAll(text).any { !negative.containsMatchIn(text.take(it.range.first)) })
            rules += Signal("OTP_REQUEST","Yêu cầu OTP hoặc mật khẩu",40)
        if (Regex("""\b(khóa tài khoản|khẩn cấp|ngay lập tức|gấp|ngay)\b""").containsMatchIn(text))
            rules += Signal("PRESSURE","Gây áp lực thời gian",20)
        if ("trúng thưởng" in text || "việc nhẹ lương cao" in text)
            rules += Signal("REWARD","Hứa hẹn phần thưởng",20)
        rules += UrlRules.signals(links)
        val score = rules.sumOf { it.points }.coerceIn(0,100)
        return ScanResult(UUID.randomUUID().toString(),type,score,level(score),rules,
            if (type == ScanType.URL) "Hãy mở ứng dụng chính thức để đối chiếu. Không nhập mật khẩu qua liên kết lạ." else "Không chia sẻ OTP. Xác minh qua kênh chính thức.",Status.PARTIAL,System.currentTimeMillis())
    }
}
