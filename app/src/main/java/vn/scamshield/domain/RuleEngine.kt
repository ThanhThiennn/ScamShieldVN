package vn.scamshield.domain

import java.net.URI
import java.text.Normalizer
import java.util.UUID

internal const val COMMUNITY_STRONG_VOTE_THRESHOLD = 3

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
        require(text.isNotBlank() && text.length <= ScanInput.MAX_TEXT_LENGTH) {
            "Cần nhập từ 1 đến 5.000 ký tự"
        }
        val normalized = Normalizer.normalize(text, Normalizer.Form.NFKC).replace(invisible, "")
        require(normalized.isNotBlank() && normalized.length <= ScanInput.MAX_TEXT_LENGTH)
        evaluate(ScanType.MESSAGE, normalized, UrlRules.inMessage(normalized))
    }

    /** Only one opt-in community signal per scan, irrespective of targets or vote volume. */
    internal fun withCommunity(scan: ScanResult, maxVotes: Int): ScanResult {
        if (scan.type == ScanType.BILL || scan.score == null || maxVotes <= 0 ||
            scan.signals.any { it.id == "COMMUNITY" }) return scan
        val points = if (maxVotes >= COMMUNITY_STRONG_VOTE_THRESHOLD) 20 else 10
        val score = (scan.score + points).coerceIn(0, 100)
        val signal = Signal("COMMUNITY", "Có báo cáo cộng đồng trùng khớp, chưa xác minh", points)
        return scan.copy(score = score, level = level(score), signals = scan.signals + signal)
    }

    private fun evaluate(type: ScanType, text: String, links: List<URI>): ScanResult {
        val sms = if (type == ScanType.MESSAGE) SmsRules.signals(text, links.isNotEmpty()) else emptyList()
        val signals = sms + UrlRules.signals(links)
        val score = signals.sumOf { it.points }.coerceIn(0, 100)
        val advice = if (type == ScanType.URL) {
            "Hãy mở ứng dụng chính thức để đối chiếu. Không nhập mật khẩu qua liên kết lạ."
        } else {
            "Không chia sẻ OTP, chuyển tiền hoặc cài ứng dụng theo yêu cầu lạ. Xác minh qua kênh chính thức."
        }
        return ScanResult(UUID.randomUUID().toString(), type, score, level(score), signals, advice,
            Status.PARTIAL, System.currentTimeMillis())
    }

    private companion object {
        val invisible = Regex("""\p{Cf}""")
    }
}
