package vn.scamshield.baseline

import vn.scamshield.domain.*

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
        val signals = messageSignals(text, links.isNotEmpty()) + UrlRules.signals(links)
        val score = signals.sumOf { it.points }.coerceIn(0, 100)
        val advice = if (type == ScanType.URL) {
            "Hãy mở ứng dụng chính thức để đối chiếu. Không nhập mật khẩu qua liên kết lạ."
        } else {
            "Không chia sẻ OTP, chuyển tiền hoặc cài ứng dụng theo yêu cầu lạ. Xác minh qua kênh chính thức."
        }
        return ScanResult(UUID.randomUUID().toString(), type, score, level(score), signals, advice,
            Status.PARTIAL, System.currentTimeMillis())
    }

    private fun messageSignals(text: String, hasLink: Boolean): List<Signal> {
        val folded = Normalizer.normalize(UrlRules.withoutLinks(text).replace(spacedOtp, "otp"), Normalizer.Form.NFD)
            .lowercase(Locale.ROOT).replace('đ', 'd').replace(marks, "")
            .replace(credentialSeparator, "$1 ")
        val clauses = folded.split(clauseBoundary).map { it.replace(spaces, " ").trim() }
        fun matched(pattern: Regex): Boolean = clauses.any { clause ->
            pattern.findAll(clause).any { match ->
                val prefix = clause.take(match.range.first)
                // Advice to enter a code in an already open app is different from sending it to someone.
                val localEntry = pattern === credential && match.value.startsWith("nhap ") &&
                    !hasLink && localApp.containsMatchIn(prefix) && !forwarding.containsMatchIn(clause)
                !localEntry && !negation.containsMatchIn(prefix)
            }
        }
        return buildList {
            if (matched(credential)) add(Signal("OTP_REQUEST", "Yêu cầu OTP, mật khẩu hoặc mã xác minh", 40))
            if (matched(identity)) add(Signal("IDENTITY", "Xin thông tin định danh cá nhân", 35))
            if (matched(authority) && (isNotEmpty() || matched(payment) || matched(remoteAccess) || matched(pressure)))
                add(Signal("AUTHORITY", "Tự xưng đại diện tổ chức kèm yêu cầu nhạy cảm hoặc thúc giục", 15))
            if (matched(familyTransfer)) add(Signal("NEW_ACCOUNT", "Nhờ chuyển tiền sang tài khoản mới hoặc số lạ", 35))
            if (matched(pressure)) add(Signal("PRESSURE", "Gây áp lực thời gian hoặc đe dọa khóa tài khoản", 20))
            val promisedProfit = matched(investment) && matched(guarantee)
            if (matched(reward) || promisedProfit) add(Signal("REWARD", "Hứa thưởng, việc nhẹ lương cao hoặc cam kết lợi nhuận", 20))
            if (matched(payment) || matched(paymentChannel) || (promisedProfit && matched(advance)))
                add(Signal("ADVANCE_PAYMENT", "Đề nghị thu phí qua kênh riêng, đặt cọc hoặc chuyển tiền trước để nhận quyền lợi", 35))
            if (matched(remoteAccess)) add(Signal("REMOTE_ACCESS", "Yêu cầu chia sẻ màn hình hoặc cài ứng dụng điều khiển từ xa", 35))
        }
    }

    private companion object {
        val spacedOtp = Regex("""(?i)\bo[ ._-]{1,3}t[ ._-]{1,3}p\b""")
        val localApp = Regex("""\b(?:ung dung|app) (?:ban (?:vua|dang) (?:dung|mo)|chinh thuc|cua ban)\b[^,]{0,20}$""")
        val forwarding = Regex("""\b(?:cho toi|cho minh|gui|doc lai|chup|link|trang web|lien ket|chia se)\b""")
        val investment = Regex("""\b(?:gop von|dau tu|gui von)\b""")
        val guarantee = Regex("""\b(?:chac chan|bao dam|dam bao|cam ket) (?:co )?(?:lai|loi nhuan|sinh loi)\b""")
        val advance = Regex("""\b(?:chuyen khoan|chuyen tien|nap tien|dat coc)\b[^,]{0,24}\b(?:truoc|ngay|gap)\b""")
        val paymentChannel = Regex("""\b(?:ket ban|nhan tin rieng|lien he rieng)\b[^,]{0,55}\b(?:tai khoan|stk)\b[^,]{0,18}\b(?:thu phi|nop phi|dong phi|dat coc)\b""")
        val invisible = Regex("""\p{Cf}""")
        val identity = Regex("""\b(?:gui|chup|cung cap|khai bao|xac nhan)\b[^,]{0,30}\b(?:cccd|cmnd|can cuoc|ho chieu|thong tin ca nhan)\b""")
        val authority = Regex("""\b(?:toi la|chung toi la|day la|tu xung la|dai dien|nhan vien|can bo)\s+(?:nhan vien |can bo )?(?:ngan hang|cong an|toa an|vien kiem sat|co quan thue|bao hiem xa hoi)\b""")
        val familyTransfer = Regex("""\bchuyen (?:tien|cho|khoan)\b[^,]{0,55}\b(?:tai khoan moi|so la|stk moi)\b""")
        val marks = Regex("""\p{M}+""")
        val spaces = Regex("""[\p{Zs}\t]+""")
        val clauseBoundary = Regex("""[.!?;:\r\n]+|\b(?:nhung|tuy nhien)\b""")
        val negation = Regex("""\b(?:khong|dung|cho|cam)(?:\s+(?:bao gio|nen|duoc phep|duoc|nen bao gio|can|hay|tuyet doi))*\s*$""")
        const val credentialName = """(?:otp|mat khau|ma xac minh|ma xac thuc|ma xac nhan|ma pin|ma bao mat|ma dang nhap)"""
        const val requestVerb = """(?:gui|chuyen tiep|cho (?:minh|toi) xin|cung cap|chia se|doc|nhap|tiet lo)"""
        // Keep a colon inside a direct request ("gửi cho tôi: mã OTP"), not across unrelated clauses.
        val credentialSeparator = Regex("""\b($requestVerb(?: cho (?:toi|minh))?)[ \t]*:[ \t]*(?=(?:ma )?$credentialName\b)""")
        val credential = Regex("""\b$requestVerb\b[^,]{0,28}?\b$credentialName\b""")
        val pressure = Regex("""\b(?:khoa tai khoan|bi khoi to|se bi bat|khan cap|ngay lap tuc|(?:gui|chuyen tien|xac minh|xu ly|nop|thanh toan)\b[^,]{0,40}\b(?:ngay(?! (?:mai|kia|mot|\d))|gap)|trong vong \d+ (?:phut|gio))\b""")
        val reward = Regex("""\b(?:trung thuong|viec nhe luong cao|cam ket loi nhuan|loi nhuan dam bao)\b""")
        val payment = Regex("""\b(?:nop phi|dong phi|tra phi|chuyen tien|dat coc)\b[^,]{0,50}\b(?:de nhan|de rut|mo khoa|giai ngan|hoan tien|kich hoat)\b""")
        val remoteAccess = Regex("""\b(?:chia se man hinh|cai(?: dat)?\s+(?:ung dung\s+)?(?:anydesk|teamviewer|rustdesk)|cai(?: dat)?\s+ung dung dieu khien tu xa)\b""")
    }
}
