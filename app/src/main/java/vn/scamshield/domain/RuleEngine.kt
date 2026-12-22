package vn.scamshield.domain

import java.net.URI
import java.text.Normalizer
import java.util.Locale
import java.util.UUID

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
        val normalized = Normalizer.normalize(text, Normalizer.Form.NFC)
        evaluate(ScanType.MESSAGE, normalized, UrlRules.inMessage(normalized))
    }

    private fun evaluate(type: ScanType, text: String, links: List<URI>): ScanResult {
        val signals = messageSignals(text) + UrlRules.signals(links)
        val score = signals.sumOf { it.points }.coerceIn(0, 100)
        val advice = if (type == ScanType.URL) {
            "Hãy mở ứng dụng chính thức để đối chiếu. Không nhập mật khẩu qua liên kết lạ."
        } else {
            "Không chia sẻ OTP, chuyển tiền hoặc cài ứng dụng theo yêu cầu lạ. Xác minh qua kênh chính thức."
        }
        return ScanResult(UUID.randomUUID().toString(), type, score, level(score), signals, advice,
            Status.PARTIAL, System.currentTimeMillis())
    }

    private fun messageSignals(text: String): List<Signal> {
        val folded = Normalizer.normalize(UrlRules.withoutLinks(text), Normalizer.Form.NFD)
            .lowercase(Locale.ROOT).replace('đ', 'd').replace(marks, "")
        val clauses = folded.split(clauseBoundary).map { it.replace(spaces, " ").trim() }
        fun matched(pattern: Regex): Boolean = clauses.any { clause ->
            pattern.findAll(clause).any { match ->
                !negation.containsMatchIn(clause.substring(0, match.range.first))
            }
        }
        return buildList {
            if (matched(credential)) add(Signal("OTP_REQUEST", "Yêu cầu OTP, mật khẩu hoặc mã xác minh", 40))
            if (matched(pressure)) add(Signal("PRESSURE", "Gây áp lực thời gian hoặc đe dọa khóa tài khoản", 20))
            if (matched(reward)) add(Signal("REWARD", "Hứa thưởng, việc nhẹ lương cao hoặc cam kết lợi nhuận", 20))
            if (matched(payment)) add(Signal("ADVANCE_PAYMENT", "Yêu cầu trả phí, đặt cọc hoặc chuyển tiền để nhận quyền lợi", 35))
            if (matched(remoteAccess)) add(Signal("REMOTE_ACCESS", "Yêu cầu chia sẻ màn hình hoặc cài ứng dụng điều khiển từ xa", 35))
        }
    }

    private companion object {
        val marks = Regex("""\p{M}+""")
        val spaces = Regex("""[\p{Zs}\t]+""")
        val clauseBoundary = Regex("""[.!?;:\r\n]+|\b(?:nhung|tuy nhien)\b""")
        val negation = Regex("""\b(?:khong|dung|cho|cam)(?:\s+(?:bao gio|nen|duoc phep|duoc|nen bao gio|can|hay|tuyet doi))*\s*$""")
        val credential = Regex("""\b(?:gui|cung cap|chia se|doc|nhap|tiet lo)\b[^,]{0,28}?\b(?:otp|mat khau|ma xac minh|ma xac thuc|ma pin)\b""")
        val pressure = Regex("""\b(?:khoa tai khoan|khan cap|ngay lap tuc|(?:gui|chuyen tien|xac minh|xu ly|nop|thanh toan)\b[^,]{0,40}\b(?:ngay|gap)|trong vong \d+ (?:phut|gio))\b""")
        val reward = Regex("""\b(?:trung thuong|viec nhe luong cao|cam ket loi nhuan|loi nhuan dam bao)\b""")
        val payment = Regex("""\b(?:nop phi|dong phi|tra phi|chuyen tien|dat coc)\b[^,]{0,50}\b(?:de nhan|de rut|mo khoa|giai ngan|hoan tien|kich hoat)\b""")
        val remoteAccess = Regex("""\b(?:chia se man hinh|cai(?: dat)?\s+(?:ung dung\s+)?(?:anydesk|teamviewer|rustdesk)|cai(?: dat)?\s+ung dung dieu khien tu xa)\b""")
    }
}
