package vn.scamshield.domain

import java.text.Normalizer
import java.util.Locale

/** Match actions locally. Only corroborating evidence may cross one sentence boundary. */
internal object SmsRules {
    private fun words(pattern: String) = Regex("""\b(?:$pattern)\b""")
    private val spaces = Regex("""[\p{Zs}\t]+""")
    private val marks = Regex("""\p{M}+""")
    private val interruptedWord = Regex("""(?<=[a-z]) *(?:[-–—]|\.\.\.) *(?=[a-z])""")
    private val repeatedVowel = Regex("""(?<=[a-z]{2})([aeiouy])\1+\b""")
    private val spacedOtp = Regex("""(?i)\bo[ ._-]{1,3}t[ ._-]{1,3}p\b""")
    private const val secret = """(?:otp|ma opt|mat khau|ma xac minh|ma xac thuc|ma xac nhan|ma pin|ma bao mat|ma dang nhap)"""
    private const val ask = """(?:gui|nhan lai|chuyen tiep|cho (?:minh|toi) xin|cung cap|chia se|doc|nhap|tiet lo)"""
    private val separator = Regex("""\b($ask(?: cho (?:toi|minh))?) *: *(?=(?:ma )?$secret\b)""")
    private val boundary = Regex("""[.!?;:\r\n]+""")
    private val contrast = words("nhung|tuy nhien|thay vao do")
    private val warning = """(?:canh bao(?: lua dao| thu doan)?|canh giac|phong (?:tranh|chong) lua dao|dung tin|khuyen cao)"""
    private val quotedWarning = Regex("""\b$warning\b[^.!?;"“]{0,65}["“][^"”]{1,500}["”]|["“][^"”]{1,500}["”] (?:la |chinh la )?(?:lua dao|thu doan|gia mao)\b""")
    private val advisory = Regex("""\b(?:canh bao (?:lua dao|thu doan)|phong (?:tranh|chong) lua dao|khong (?:bao gio )?yeu cau|khong co .{0,44} nao|dung tin|canh giac voi)\b[^.;]{0,90}$""")
    private val negation = Regex("""\b(?:khong|dung|cho|cam|chua)(?: (?:bao gio|nen|duoc phep|duoc|can|hay|tuyet doi|yeu cau|de nghi)){0,4} *$""")
    private val negativeInside = words("""(?:khong|dung|chua)(?: can| nen| duoc| bao gio)? (?:nap|ung|dong|tra|chuyen|dat coc|nop|gui|giao|cam ket|yeu cau|nhan|cung cap|doc|chia se)""")
    // "mời" (invitation) and "mới" (recently) fold to the same token.
    private val completed = Regex("""\b(?:da|vua|da duoc|vua duoc) $""")
    private val localApp = words("""(?:ung dung|app) (?:ban (?:vua|dang) (?:dung|mo)|chinh thuc|cua ban)""")
    private val forwarding = words("""cho toi|cho minh|gui|doc lai|chup|link|trang web|lien ket|chia se""")
    private val credential = words("""$ask\b[^,.;]{0,28}?\b$secret""")
    private val identity = words("""(?:gui|chup|cung cap|khai bao|xac nhan)\b[^,.;]{0,30}\b(?:cccd|cmnd|can cuoc|ho chieu|thong tin ca nhan)""")
    private val publicBody = words("""cong an|toa an|vien kiem sat|co quan thue|bao hiem xa hoi|vneid|dieu tra vien|canh sat""")
    private val bank = words("""ngan hang|vietcombank|vietinbank|bidv|agribank""")
    private val carrier = words("""sim|thue bao|nha mang|viettel|mobifone|vinaphone""")
    private val demand = words("""yeu cau|de nghi|vu an|dieu tra|xac minh|chung minh|tai khoan (?:an toan|tam giu)|toi la|can bo""")
    private val transfer = words("""chuyen (?:khoan|tien|giup|ho)|(?:gui|nop) tien""")
    private val isolation = words("""(?:dung|khoi|khong(?: duoc| can)?|cam) (?:goi(?: dien| lai| video)?|lien he|xac (?:minh|nhan)|hoi lai)""")
    private val familyTransfer = words("""chuyen (?:tien|cho|khoan|giup|ho)\b[^,.;]{0,55}\b(?:tai khoan moi|so la|stk moi)""")
    private val callExcuse = words("""video bi loi|mang yeu|khong goi duoc|camera hong|mat ket noi video""")
    private val urgentTransfer = words("""chuyen (?:khoan|tien) (?:gap|ngay lap tuc|ngay de)""")
    private val pressure = words("""khoa tai khoan|bi khoi to|se bi bat|khan cap|ngay lap tuc|(?:gui|chuyen tien|xac minh|xu ly|nop|thanh toan)\b[^,.;]{0,40}\b(?:ngay(?! (?:mai|kia|mot|\d))|gap)|trong vong \d+ (?:phut|gio)""")
    private val threat = words("""(?:sap |se )?(?:bi )?(?:khoa|chan hai chieu|tam ngung)|bi dieu tra|gap chuyen gap|cap cuu""")
    private val reward = words("""trung thuong|viec nhe luong cao|cam ket loi nhuan|loi nhuan dam bao""")
    private val invest = words("gop von|dau tu|gui von")
    private val guaranteed = words("""(?:chac chan|bao dam|dam bao|cam ket) (?:co )?(?:lai|loi nhuan|sinh loi)""")
    private val recovery = words("""(?:lay lai|thu hoi) (?:so |khoan )?tien|hoan lai tien (?:bi lua|da mat)""")
    private val fee = words("""(?:nop|tra|dong|ung|thanh toan|chuyen) (?:them )?(?:tien )?(?:phi|thue)|chuyen khoan truoc""")
    private val withdrawal = words("rut (?:tien|von|loi nhuan)|tat toan")
    private val job = words("ctv|cong tac vien|nhiem vu|hoa hong")
    private val fundJob = words("nap (?:them )?tien|dat coc|ung tien")
    private val loan = words("vay nong|vay nhanh|khoan vay|giai ngan")
    private val refund = words("chuyen nham|chuyen du")
    private val reroute = words("""(?:hoan tien|chuyen lai|tra lai tien)\b[^.;]{0,35}\b(?:khac|moi)""")
    private val gift = words("nhan qua|nhan buu kien|kien qua|gui qua|hai quan|thong quan|qua cua|em yeu")
    private val deposit = words("dat coc|coc gap|chuyen khoan truoc|thanh toan truoc")
    private val booking = words("giu phong|ngoai san|giu cho|nhan voucher|mo don|giu don|giu hang")
    private val relationship = words("chung ta cung|tuong lai (?:cua )?(?:hai dua|chung minh)|xay dung tuong lai|em yeu|anh yeu")
    private val directedTransfer = words("""chuyen (?:tien|khoan) (?:vao|den|qua|sang) (?:so )?(?:tai khoan|stk|vi) (?:duoc chi dinh|chi dinh|nay|cua anh|cua em)""")
    private val travel = words("ve may bay|ve tau|tour du lich|dat phong|khach san")
    private val fullPayment = words("""(?:chuyen|thanh toan|tra) (?:toan bo|het|100%) (?:so )?tien (?:ngay|gap|truoc)""")
    private val noRefund = words("""khong (?:ho tro |cho phep |duoc )?(?:hoan (?:tra|tien|ve)|doi tra)""")
    private val service = words("dich vu|lam visa|xin visa|thi thuc")
    private val promised = words("(?:bao dam|dam bao|cam ket) (?:thanh cong|dau|do|100%)")
    private val noContract = words("khong (?:co |cung cap |ky |can )?hop dong")
    private val charity = words("quy tu thien|cuu tro|quyen gop|ung ho|tu thien")
    private val donationRoute = words("""(?:doi sang|chuyen(?: khoan| tien)?|gui tien|quyen gop|ung ho|dong gop|nhan tien) (?:tu thien |ung ho |cuu tro )?(?:ngay |gap )?(?:vao |qua |den |ve |sang )?(?:vi|tai khoan|stk) (?:rieng|ca nhan)""")
    private val payment = words("""(?:nop phi|dong phi|tra phi|chuyen tien|dat coc)\b[^,.;]{0,50}\b(?:de nhan|de rut|mo khoa|giai ngan|hoan tien|kich hoat)""")
    private val advance = words("""(?:chuyen khoan|chuyen tien|nap tien|dat coc)\b[^,.;]{0,24}\b(?:truoc|ngay|gap)""")
    private val paymentChannel = words("""(?:ket ban|nhan tin rieng|lien he rieng)\b[^,.;]{0,55}\b(?:tai khoan|stk)\b[^,.;]{0,18}\b(?:thu phi|nop phi|dong phi|dat coc)""")
    private val receipt = words("bien lai|bill|anh chuyen khoan")
    private val unpaid = words("""chua (?:nhan (?:duoc )?tien|bao co|thay tien (?:ve|vao))|tien (?:van )?chua (?:ve|vao)""")
    private val video = words("goi video|video call|goi hinh")
    private val borrow = words("(?:muon|vay|xin|chuyen) (?:khoan|tien) (?:gap|ngay)")
    private val refusesCheck = words("""(?:khong (?:dong y|chiu|muon)|tu choi|ne tranh) (?:xac minh|xac nhan|goi lai)""")
    private val ship = words("""(?:giao|gui) hang\b[^.;]{0,30}\b(?:truoc khi tien ve|dung doi|khoi cho)""")
    private val install = words("""(?:cai|tai)(?: dat)? (?:file |tep |ung dung )?(?:apk|ngoai (?:kho|cua hang))""")
    private val remote = words("""chia se man hinh|cai(?: dat)? (?:ung dung )?(?:anydesk|teamviewer|rustdesk)|cai(?: dat)? ung dung dieu khien tu xa|cap quyen (?:truy cap va )?dieu khien (?:dien thoai|thiet bi|tu xa)""")

    private class Evidence(val text: String, val hasLink: Boolean) {
        private val cache = mutableMapOf<Regex, List<IntRange>>()

        private fun hits(pattern: Regex): List<IntRange> = cache.getOrPut(pattern) {
            pattern.findAll(text).filter { match ->
                val start = match.range.first
                val prefix = text.substring(maxOf(0, start - 128), start).substringAfterLast('.').substringAfterLast(';')
                // These patterns describe missing safeguards, not a negated instruction to act.
                val missing = pattern == unpaid || pattern == noContract || pattern == noRefund || pattern == refusesCheck
                if (negation.containsMatchIn(prefix) || advisory.containsMatchIn(prefix) ||
                    (!missing && negativeInside.containsMatchIn(match.value))) return@filter false
                if (pattern == credential || pattern == transfer || pattern == fee || pattern == fundJob ||
                    pattern == familyTransfer || pattern == donationRoute || pattern == directedTransfer ||
                    pattern == fullPayment || pattern == deposit) {
                    if (completed.containsMatchIn(prefix)) return@filter false
                }
                if (pattern == credential && match.value.startsWith("nhap ") && !hasLink) {
                    val context = prefix + text.substring(start, minOf(text.length, match.range.last + 80))
                        .substringBefore('.').substringBefore(';')
                    if (localApp.containsMatchIn(context) && !forwarding.containsMatchIn(context)) return@filter false
                }
                true
            }.map { it.range }.toList()
        }

        fun has(pattern: Regex) = hits(pattern).isNotEmpty()

        // All partners must be close to the same anchor, even for repeated actions.
        fun near(anchor: Regex, vararg partners: Regex) = hits(anchor).any { action ->
            partners.all { pattern ->
                hits(pattern).any { other ->
                    val start = minOf(action.first, other.first)
                    val end = maxOf(action.last, other.last)
                    if (end - start > 120) false else {
                        val span = text.substring(start, end + 1)
                        // Only the missing safeguard can follow "nhưng". Keep actions in their own clause.
                        val contrastAllowed = pattern == unpaid || pattern == refusesCheck || pattern == noContract
                        span.count { it == '.' || it == ';' } <= 1 && (contrastAllowed || ';' !in span)
                    }
                }
            }
        }
    }

    fun signals(raw: String, hasLink: Boolean): List<Signal> {
        val text = Normalizer.normalize(UrlRules.withoutLinks(raw).replace(spacedOtp, "otp"), Normalizer.Form.NFD)
            .lowercase(Locale.ROOT).replace('đ', 'd').replace(marks, "").replace(spaces, " ")
            .replace(interruptedWord, " ").replace(repeatedVowel, "$1")
            .replace(separator, "$1 ").replace(quotedWarning, ";")
            .replace(boundary, ".").replace(contrast, ";")
        return Evidence(text, hasLink).collect()
    }

    private fun Evidence.collect(): List<Signal> = buildList {
        val officialPayment = near(transfer, publicBody, demand)
        val evasion = near(transfer, isolation)
        fun sensitive(entity: Regex) = near(credential, entity) || near(identity, entity) ||
            near(remote, entity) || near(payment, entity)

        if (has(credential)) {
            val context = buildString {
                if (near(credential, refund)) append("G2.4 · Viện lý do chuyển nhầm để xin thông tin bí mật. ")
                if (hasLink) append("G3.3 · Có liên kết kèm theo. ")
            }
            add(Signal("OTP_REQUEST", context + "Yêu cầu OTP, mật khẩu hoặc mã xác minh", 40))
        }
        if (has(identity)) add(Signal("IDENTITY", "Xin thông tin định danh cá nhân", 35))
        val actor = when {
            officialPayment || sensitive(publicBody) -> "G1.1 · Có thể giả danh cơ quan nhà nước"
            sensitive(bank) -> "G1.2 · Có thể giả danh ngân hàng"
            sensitive(carrier) -> "G1.2 · Có thể giả danh nhà mạng"
            else -> null
        }
        if (actor != null) add(Signal("AUTHORITY", "$actor để yêu cầu thao tác nhạy cảm", 15))
        if (has(familyTransfer)) add(Signal("NEW_ACCOUNT", "G1.3 · Nhờ chuyển tiền sang tài khoản mới hoặc số lạ", 35))
        if (!has(urgentTransfer) && (has(pressure) || near(credential, threat) || near(transfer, threat)))
            add(Signal("PRESSURE", "Gây áp lực thời gian, báo tình huống khẩn hoặc đe dọa", 20))
        val profit = near(guaranteed, invest)
        if (profit) add(Signal("REWARD", "G2.2 · Mời đầu tư kèm cam kết sinh lời", 35))
        else if (has(reward)) add(Signal("REWARD", "Hứa thưởng, việc nhẹ lương cao hoặc cam kết lợi nhuận", 20))

        val reason = when {
            near(fee, recovery) -> "G1.4 · Yêu cầu ứng phí cho dịch vụ lấy lại tiền"
            near(fundJob, job) -> "G2.1 · Nạp tiền hoặc đặt cọc cho nhiệm vụ hưởng hoa hồng"
            near(fee, withdrawal, invest) -> "G2.2 · Đòi nộp phí để rút tiền đầu tư"
            near(fee, loan) -> "G2.3 · Yêu cầu phí trước cho khoản vay"
            near(fee, gift) -> "G4.1 · Yêu cầu trả phí liên quan đến quà hoặc bưu kiện"
            near(fullPayment, travel, noRefund) -> "G4.2 · Thúc trả toàn bộ tiền dịch vụ và từ chối hoàn tiền"
            near(fee, service, promised, noContract) ->
                "G4.2 · Dịch vụ hứa chắc thành công, yêu cầu phí nhưng thiếu hợp đồng"
            near(deposit, booking) -> "G4.2 · Thúc đặt cọc hoặc trả trước để giữ ưu đãi"
            has(payment) || has(paymentChannel) || (profit && near(advance, guaranteed)) ->
                "Đề nghị thu phí qua kênh riêng, đặt cọc hoặc chuyển tiền trước để nhận quyền lợi"
            else -> null
        }
        if (reason != null) add(Signal("ADVANCE_PAYMENT", reason, 35))
        else if (none { it.id == "NEW_ACCOUNT" }) {
            val diversion = when {
                officialPayment -> "G1.1 · Viện lý do công vụ để yêu cầu chuyển tiền"
                near(donationRoute, charity) -> "G4.3 · Kêu gọi đóng góp qua ví riêng hoặc tài khoản cá nhân"
                near(directedTransfer, invest, relationship) ->
                    "G4.1 · Gắn chuyện tình cảm với đầu tư và yêu cầu chuyển tiền đến tài khoản chỉ định"
                near(borrow, video, refusesCheck) ->
                    "G3.1 · Có thể mạo danh qua cuộc gọi video, hỏi tiền gấp và từ chối xác minh"
                evasion -> "G1.3 · Có thể mạo danh người quen, xin tiền và ngăn gọi lại xác minh"
                near(reroute, refund) -> "G2.4 · Đòi hoàn khoản chuyển nhầm sang nơi nhận khác"
                near(transfer, callExcuse) -> "G3.1 · Viện lý do gián đoạn cuộc gọi rồi yêu cầu chuyển tiền"
                has(urgentTransfer) -> "Thúc chuyển tiền gấp"
                else -> null
            }
            if (diversion != null) add(Signal("TRANSFER_REQUEST", diversion, 35))
        }
        if (near(receipt, unpaid))
            add(Signal("RECEIPT_PRESSURE", "G3.4 · Có ảnh biên lai nhưng chưa báo có. Hãy kiểm tra giao dịch trong ứng dụng ngân hàng.", 35))
        else if (near(ship, receipt)) add(Signal("RECEIPT_PRESSURE", "G3.4 · Thúc giao hàng trước khi kiểm tra báo có", 35))
        if (has(install)) add(Signal("SIDELOAD", "G3.2 · Dụ cài ứng dụng từ tệp hoặc ngoài kho", 35))
        if (has(remote)) add(Signal("REMOTE_ACCESS", "Yêu cầu chia sẻ màn hình hoặc cài ứng dụng điều khiển từ xa", 35))
    }
}
