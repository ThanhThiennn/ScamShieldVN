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
                val prefix = clause.take(match.range.first).takeLast(120)
                // Advice to enter a code in an already open app is different from sending it to someone.
                val localEntry = pattern === credential && match.value.startsWith("nhap ") &&
                    !hasLink && localApp.containsMatchIn(prefix) && !forwarding.containsMatchIn(clause)
                !localEntry && !negatedAction.containsMatchIn(match.value) && !negation.containsMatchIn(prefix) && !warning.containsMatchIn(prefix)
            }
        }
        return buildList {
            if (matched(credential)) add(Signal("OTP_REQUEST", "Yêu cầu OTP, mật khẩu hoặc mã xác minh", 40))
            if (matched(identity)) add(Signal("IDENTITY", "Xin thông tin định danh cá nhân", 35))
            if (matched(authority) && (isNotEmpty() || matched(payment) || matched(remoteAccess) || matched(pressure)))
                add(Signal("AUTHORITY", "Tự xưng đại diện tổ chức kèm yêu cầu nhạy cảm hoặc thúc giục", 15))
            if (matched(familyTransfer)) add(Signal("NEW_ACCOUNT", "Nhờ chuyển tiền sang tài khoản mới hoặc số lạ", 35))
            if (matched(pressure) && !matched(urgentTransfer)) add(Signal("PRESSURE", "Gây áp lực thời gian hoặc đe dọa khóa tài khoản", 20))
            val promisedProfit = matched(profitOffer)
            if (matched(reward) || promisedProfit) add(Signal("REWARD", "Hứa thưởng, việc nhẹ lương cao hoặc cam kết lợi nhuận", if (promisedProfit) 35 else 20))
            val reason = when {
                matched(recovery) -> "Ứng phí cho dịch vụ lấy lại tiền"
                matched(commission) -> "Nạp tiền hoặc đặt cọc cho nhiệm vụ hưởng hoa hồng"
                matched(loan) -> "Yêu cầu phí trước cho khoản vay"
                matched(gift) -> "Trả phí để nhận quà hoặc bưu phẩm"
                matched(deposit) -> "Thúc đặt cọc hoặc trả trước để giữ ưu đãi"
                matched(payment) || matched(paymentChannel) || (promisedProfit && matched(advance)) ->
                    "Đề nghị thu phí qua kênh riêng, đặt cọc hoặc chuyển tiền trước để nhận quyền lợi"
                else -> null
            }
            if (reason != null) add(Signal("ADVANCE_PAYMENT", reason, 35))
            else if (none { it.id == "NEW_ACCOUNT" }) {
                val diversion = when {
                    matched(refund) -> "Đòi hoàn khoản chuyển nhầm sang nơi nhận khác"
                    matched(charity) -> "Kêu gọi đóng góp qua ví riêng hoặc tài khoản cá nhân"
                    matched(callExcuse) -> "Viện lý do gián đoạn cuộc gọi rồi yêu cầu chuyển tiền"
                    matched(urgentTransfer) -> "Thúc chuyển tiền gấp"
                    else -> null
                }
                if (diversion != null) add(Signal("TRANSFER_REQUEST", diversion, 35))
            }
            if (matched(receipt)) add(Signal("RECEIPT_PRESSURE", "Thúc giao hàng dựa trên ảnh trước khi kiểm tra báo có", 35))
            if (matched(install)) add(Signal("SIDELOAD", "Dụ cài ứng dụng từ tệp hoặc ngoài kho", 35))
            if (matched(remoteAccess)) add(Signal("REMOTE_ACCESS", "Yêu cầu chia sẻ màn hình hoặc cài ứng dụng điều khiển từ xa", 35))
        }
    }

    private companion object {
        val spacedOtp = Regex("""(?i)\bo[ ._-]{1,3}t[ ._-]{1,3}p\b""")
        val localApp = Regex("""\b(?:ung dung|app) (?:ban (?:vua|dang) (?:dung|mo)|chinh thuc|cua ban)\b[^,]{0,20}$""")
        val forwarding = Regex("""\b(?:cho toi|cho minh|gui|doc lai|chup|link|trang web|lien ket|chia se)\b""")
        val negatedAction = Regex("""\b(?:khong|dung)(?: can| nen| duoc)? (?:nap|ung|dong|tra|chuyen|dat coc|nop|gui|giao|cam ket|yeu cau)\b""")
        val warning = Regex("""\b(?:canh bao (?:lua dao|thu doan)|khong (?:bao gio )?yeu cau|phong tranh lua dao)\b[^,]{0,70}$""")
        val profitOffer = Regex("""\b(?:gop von|dau tu|gui von)\b.{0,55}\b(?:chac chan|bao dam|dam bao|cam ket) (?:co )?(?:lai|loi nhuan|sinh loi)\b""")
        val recovery = Regex("""\b(?:lay lai|thu hoi) tien\b.{0,48}\b(?:nop phi|tra phi|dong phi|chuyen khoan truoc)\b""")
        val commission = Regex("""\b(?:ctv|cong tac vien|nhiem vu)\b.{0,36}\b(?:nap tien|dat coc|ung tien)\b|\bnap tien\b.{0,30}\bhoa hong\b""")
        val loan = Regex("""\bvay (?:nong|nhanh)\b.{0,42}\b(?:dong|nop|tra) phi\b""")
        val gift = Regex("""\b(?:dong|tra|nop) phi\b.{0,40}\b(?:nhan qua|nhan buu kien|hai quan)\b""")
        val deposit = Regex("""\b(?:dat coc|chuyen khoan truoc)\b.{0,36}\b(?:giu phong|ngoai san|giu cho|nhan voucher|mo don)\b""")
        val refund = Regex("""\bchuyen (?:nham|du)\b.{0,48}\b(?:hoan tien|chuyen lai)\b.{0,32}\b(?:khac|moi)\b""")
        val charity = Regex("""\b(?:quy tu thien|cuu tro|quyen gop)\b.{0,55}\b(?:vi rieng|tai khoan ca nhan)\b""")
        val callExcuse = Regex("""\b(?:video bi loi|mang yeu|khong goi duoc)\b.{0,45}\bchuyen (?:tien|khoan)\b""")
        val urgentTransfer = Regex("""\bchuyen (?:khoan|tien) (?:gap|ngay lap tuc|ngay de)\b""")
        val receipt = Regex("""\b(?:bien lai|bill|anh chuyen khoan)\b.{0,45}\b(?:giao|gui) hang\b.{0,30}\b(?:truoc khi tien ve|dung doi|khoi cho)\b""")
        val install = Regex("""\b(?:cai|tai)(?: dat)? (?:file |tep |ung dung )?(?:apk|ngoai (?:kho|cua hang))\b""")
        val advance = Regex("""\b(?:chuyen khoan|chuyen tien|nap tien|dat coc)\b[^,]{0,24}\b(?:truoc|ngay|gap)\b""")
        val paymentChannel = Regex("""\b(?:ket ban|nhan tin rieng|lien he rieng)\b[^,]{0,55}\b(?:tai khoan|stk)\b[^,]{0,18}\b(?:thu phi|nop phi|dong phi|dat coc)\b""")
        val invisible = Regex("""\p{Cf}""")
        val identity = Regex("""\b(?:gui|chup|cung cap|khai bao|xac nhan)\b[^,]{0,30}\b(?:cccd|cmnd|can cuoc|ho chieu|thong tin ca nhan)\b""")
        val authority = Regex("""\b(?:toi la|chung toi la|day la|tu xung la|dai dien|nhan vien|can bo)\s+(?:nhan vien |can bo )?(?:ngan hang|cong an|toa an|vien kiem sat|co quan thue|bao hiem xa hoi)\b""")
        val familyTransfer = Regex("""\bchuyen (?:tien|cho|khoan)\b[^,]{0,55}\b(?:tai khoan moi|so la|stk moi)\b""")
        val marks = Regex("""\p{M}+""")
        val spaces = Regex("""[\p{Zs}\t]+""")
        val clauseBoundary = Regex("""[.!?;:\r\n]+|\b(?:nhung|tuy nhien)\b""")
        val negation = Regex("""\b(?:khong|dung|cho|cam)(?:\s+(?:bao gio|nen|duoc phep|duoc|nen bao gio|can|hay|tuyet doi)){0,4}\s*$""")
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
