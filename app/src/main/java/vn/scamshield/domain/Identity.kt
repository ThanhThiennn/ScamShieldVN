package vn.scamshield.domain

enum class SocialProvider(val id: String, val label: String) {
    GOOGLE("google.com", "Google"), FACEBOOK("facebook.com", "Facebook")
}

enum class AuthIssue(val messageVi: String) {
    CANCELLED("Đã hủy đăng nhập. Bạn có thể chọn phương thức khác."),
    EMPTY("Không có tài khoản phù hợp. Hãy thêm tài khoản trên thiết bị rồi thử lại."),
    INVALID("Thông tin xác thực không hợp lệ hoặc đã hết hạn. Hãy đăng nhập lại."),
    OFFLINE("Không kết nối được. Kiểm tra mạng rồi thử lại."),
    FORBIDDEN("Nhà cung cấp chưa khả dụng cho bản cài này."),
    COLLISION("Không thể liên kết tự động. Hãy đăng nhập theo cách cũ và mở Tài khoản để liên kết."),
    RECENT("Cần xác thực lại bằng phương thức hiện có trước khi tiếp tục."),
    CHANGED("Phiên đã thay đổi. Hãy kiểm tra tài khoản hiện tại."),
    TIMEOUT("Hết thời gian chờ. Kiểm tra lại phiên và phương thức đăng nhập trước khi thử lại."),
    PENDING("Firebase vẫn đang xử lý yêu cầu trước. Hãy đợi rồi kiểm tra lại tài khoản."),
    FAILED("Không hoàn tất đăng nhập. Kiểm tra kết nối và cấu hình nhà cung cấp.")
}

class IdentityException(val issue: AuthIssue) : Exception()

internal fun identityIssue(code: String?) = when (code) {
    "ERROR_CREDENTIAL_ALREADY_IN_USE", "ERROR_ACCOUNT_EXISTS_WITH_DIFFERENT_CREDENTIAL",
    "ERROR_EMAIL_ALREADY_IN_USE", "ERROR_PROVIDER_ALREADY_LINKED" -> AuthIssue.COLLISION
    "ERROR_REQUIRES_RECENT_LOGIN" -> AuthIssue.RECENT
    "ERROR_OPERATION_NOT_ALLOWED" -> AuthIssue.FORBIDDEN
    "ERROR_INVALID_CREDENTIAL", "ERROR_INVALID_USER_TOKEN", "ERROR_USER_TOKEN_EXPIRED",
    "ERROR_USER_DISABLED", "ERROR_WRONG_PASSWORD", "ERROR_USER_NOT_FOUND" -> AuthIssue.INVALID
    else -> AuthIssue.FAILED
}

internal fun identityProfile(uid: String, email: String?, verified: Boolean, name: String?,
                             methods: List<String>, created: Long?, last: Long?) =
    Account(uid, email.orEmpty(), verified && !email.isNullOrBlank(),
        name?.trim()?.take(100)?.ifBlank { null },
        methods.filter { it == "password" || SocialProvider.entries.any { p -> p.id == it } }.toSet(),
        created, last)

internal fun Account.canRemove(method: SocialProvider) =
    verified && "password" in methods && method.id in methods

internal fun requireSession(expected: String?, current: String?) {
    if (expected != current) throw IdentityException(AuthIssue.CHANGED)
}


/** The picker belongs to the screen. The credential is never part of Account or saved state. */
internal suspend fun <T : Any> socialAction(
    before: Account?, method: SocialProvider, remove: Boolean,
    pick: suspend (SocialProvider) -> T, passwordProof: () -> T,
    signIn: suspend (T) -> Account, confirm: suspend (String, T) -> Unit,
    change: suspend (String, SocialProvider, T?) -> Account
): Account {
    if (before == null) {
        if (remove) throw IdentityException(AuthIssue.FORBIDDEN)
        return signIn(pick(method))
    }
    if (remove && !before.canRemove(method)) throw IdentityException(AuthIssue.FORBIDDEN)
    if (!remove && method.id in before.methods) throw IdentityException(AuthIssue.COLLISION)
    val proof = if ("password" in before.methods) passwordProof() else {
        val previous = SocialProvider.entries.firstOrNull { it.id in before.methods }
            ?: throw IdentityException(AuthIssue.RECENT)
        pick(previous)
    }
    confirm(before.uid, proof)
    val account = change(before.uid, method, if (remove) null else pick(method))
    requireSession(before.uid, account.uid)
    return account
}

/** Only our own deadline becomes a UI error. A parent cancellation must still cancel the screen. */
internal suspend fun <T : Any> authDeadline(
    millis: Long = 25_000L, action: suspend () -> T
): T = kotlinx.coroutines.withTimeoutOrNull(millis) { action() }
    ?: throw IdentityException(AuthIssue.TIMEOUT)
