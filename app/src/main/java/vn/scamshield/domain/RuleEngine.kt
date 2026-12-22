package vn.scamshield.domain

import java.net.URI
import java.text.Normalizer
import java.util.Locale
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
            if (matched(identity)) add(Signal("IDENTITY", "Xin thông tin định danh cá nhân", 35))
            if (matched(authority) && (isNotEmpty() || matched(payment) || matched(remoteAccess) || matched(pressure)))
                add(Signal("AUTHORITY", "Tự xưng đại diện tổ chức kèm yêu cầu nhạy cảm hoặc thúc giục", 15))
            if (matched(familyTransfer)) add(Signal("NEW_ACCOUNT", "Nhờ chuyển tiền sang tài khoản mới hoặc số lạ", 35))
            if (matched(pressure)) add(Signal("PRESSURE", "Gây áp lực thời gian hoặc đe dọa khóa tài khoản", 20))
            if (matched(reward)) add(Signal("REWARD", "Hứa thưởng, việc nhẹ lương cao hoặc cam kết lợi nhuận", 20))
            if (matched(payment)) add(Signal("ADVANCE_PAYMENT", "Yêu cầu trả phí, đặt cọc hoặc chuyển tiền để nhận quyền lợi", 35))
            if (matched(remoteAccess)) add(Signal("REMOTE_ACCESS", "Yêu cầu chia sẻ màn hình hoặc cài ứng dụng điều khiển từ xa", 35))
        }
    }

    private companion object {
        val invisible = Regex("""\p{Cf}""")
        val identity = Regex("""\b(?:gui|chup|cung cap|khai bao|xac nhan)\b[^,]{0,30}\b(?:cccd|cmnd|can cuoc|ho chieu|thong tin ca nhan)\b""")
        val authority = Regex("""\b(?:toi la|chung toi la|day la|tu xung la|dai dien|nhan vien|can bo)\s+(?:nhan vien |can bo )?(?:ngan hang|cong an|toa an|vien kiem sat|co quan thue|bao hiem xa hoi)\b""")
        val familyTransfer = Regex("""\bchuyen (?:tien|cho|khoan)\b[^,]{0,55}\b(?:tai khoan moi|so la|stk moi)\b""")
        val marks = Regex("""\p{M}+""")
        val spaces = Regex("""[\p{Zs}\t]+""")
        val clauseBoundary = Regex("""[.!?;:\r\n]+|\b(?:nhung|tuy nhien)\b""")
        val negation = Regex("""\b(?:khong|dung|cho|cam)(?:\s+(?:bao gio|nen|duoc phep|duoc|nen bao gio|can|hay|tuyet doi))*\s*$""")
        val credential = Regex("""\b(?:gui|cho minh xin|cung cap|chia se|doc|nhap|tiet lo)\b[^,]{0,28}?\b(?:otp|mat khau|ma xac minh|ma xac thuc|ma pin)\b""")
        val pressure = Regex("""\b(?:khoa tai khoan|bi khoi to|se bi bat|khan cap|ngay lap tuc|(?:gui|chuyen tien|xac minh|xu ly|nop|thanh toan)\b[^,]{0,40}\b(?:ngay|gap)|trong vong \d+ (?:phut|gio))\b""")
        val reward = Regex("""\b(?:trung thuong|viec nhe luong cao|cam ket loi nhuan|loi nhuan dam bao)\b""")
        val payment = Regex("""\b(?:nop phi|dong phi|tra phi|chuyen tien|dat coc)\b[^,]{0,50}\b(?:de nhan|de rut|mo khoa|giai ngan|hoan tien|kich hoat)\b""")
        val remoteAccess = Regex("""\b(?:chia se man hinh|cai(?: dat)?\s+(?:ung dung\s+)?(?:anydesk|teamviewer|rustdesk)|cai(?: dat)?\s+ung dung dieu khien tu xa)\b""")
    }
}
