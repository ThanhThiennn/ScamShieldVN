package vn.scamshield.feature.auth

import androidx.compose.runtime.*
import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.ViewModelStore
import androidx.lifecycle.ViewModelStoreOwner
import androidx.lifecycle.viewModelScope
import com.google.firebase.FirebaseApp
import com.google.firebase.auth.*
import vn.scamshield.platform.SocialLogin
import vn.scamshield.data.remote.FirebaseAccounts
import vn.scamshield.domain.*
import kotlinx.coroutines.*
import vn.scamshield.core.navigation.Screen
import vn.scamshield.BuildConfig
import vn.scamshield.feature.family.LocalNotification

/** Keep only the current profile across configuration changes. */
internal class ProfileModels : ViewModelStoreOwner {
    override val viewModelStore = ViewModelStore()
    fun clear() = viewModelStore.clear()
}

class AuthViewModel(application: Application) : AndroidViewModel(application) {
    internal val profile = ProfileModels()
    private val repo = if (BuildConfig.GUEST_ONLY) null else
        runCatching { FirebaseAccounts(FirebaseAuth.getInstance(FirebaseApp.getInstance())) }.getOrNull()
    val configured = repo != null
    var account by mutableStateOf(repo?.session?.value)
        private set
    var busy by mutableStateOf(false)
        private set
    var notice by mutableStateOf("")
    var target by mutableStateOf<Screen?>(null)
    var cooldown by mutableIntStateOf(0)
        private set

    init {
        viewModelScope.launch {
            repo?.session?.collect { updated ->
                if (account?.uid != updated?.uid) {
                    cooldownJob?.cancel()
                    cooldown = 0
                    profile.clear()
                    notice = ""
                    LocalNotification.cancel(getApplication())
                }
                account = updated
            }
        }
    }
    override fun onCleared() {
        repo?.close()
        profile.clear()
    }

    private var cooldownJob: Job? = null
    private fun runAction(scope: CoroutineScope = viewModelScope, timeout: Long = 25_000L, block: suspend FirebaseAccounts.() -> Unit) {
        val backend = repo ?: return
        if (busy) return
        val startedUid = account?.uid
        busy = true
        notice = ""
        scope.launch(start = CoroutineStart.UNDISPATCHED) {
            try { authDeadline(timeout) { backend.block() } }
            catch (e: CancellationException) { throw e }
            catch (_: com.google.firebase.FirebaseNetworkException) { notice = "Không kết nối được. Kiểm tra mạng rồi thử lại." }
            catch (_: com.google.firebase.FirebaseTooManyRequestsException) { notice = "Quá nhiều yêu cầu. Vui lòng thử lại sau." }
            catch (e: IdentityException) { notice = e.issue.messageVi }
            catch (e: FirebaseAuthException) {
                if (startedUid != null && backend.session.value?.uid == startedUid && e.errorCode in setOf("ERROR_USER_DISABLED", "ERROR_USER_TOKEN_EXPIRED", "ERROR_INVALID_USER_TOKEN")) {
                    backend.logout()
                    clearProviders()
                }
                notice = identityIssue(e.errorCode).messageVi
            }
            catch (_: Exception) { notice = "Không thể thực hiện. Kiểm tra thông tin và kết nối rồi thử lại." }
            finally {
                // The session collector owns account changes and their cleanup.
                busy = false
            }
        }
    }

    fun social(scope: CoroutineScope, method: SocialProvider, remove: Boolean,
               password: String, choose: suspend (SocialProvider) -> AuthCredential) {
        if (!method.available() || busy) return
        val before = account
        runAction(scope, timeout = 120_000L) {
            val network = getApplication<Application>().getSystemService(android.net.ConnectivityManager::class.java)
            if (network?.activeNetwork == null) throw IdentityException(AuthIssue.OFFLINE)
            val loggedIn = socialAction(before, method, remove, choose, {
                val email = before?.email.orEmpty()
                if (password.isEmpty() || email.isBlank()) throw IdentityException(AuthIssue.RECENT)
                EmailAuthProvider.getCredential(email, password)
            }, this::social, this::reauthenticate, this::change)
            if (before == null) {
                target = if (loggedIn.verified) Screen.Home else Screen.Verify
            } else {
                notice = if (remove) "Đã gỡ phương thức đăng nhập." else "Đã liên kết ${method.label}."
            }
        }
    }

    private suspend fun clearProviders() {
        try {
            if (withTimeoutOrNull(5000) { SocialLogin.clear(getApplication()) } == null)
                notice = "Đã thoát Firebase. Hãy chọn lại tài khoản khi đăng nhập."
        } catch (e: CancellationException) { throw e }
        catch (_: Exception) { notice = "Đã thoát Firebase. Hãy chọn lại tài khoản khi đăng nhập." }
    }

    private suspend fun FirebaseAccounts.sendLink() {
        if (cooldown > 0) return
        val result = sendVerification()
        notice = when (val error = result.exceptionOrNull()) {
            null -> "Đã gửi liên kết. Kiểm tra cả thư rác."
            is IdentityException -> error.issue.messageVi
            else -> "Chưa gửi được thư xác minh. Hãy thử lại sau."
        }
        cooldownJob = viewModelScope.launch {
            cooldown = 60
            while (cooldown > 0) { delay(1000); cooldown-- }
        }
    }
    fun resend() = runAction { sendLink() }
    fun refresh() = runAction {
        if (refreshAccount().getOrThrow().verified) target = Screen.Home
        else notice = "Email chưa được xác minh. Mở liên kết trong thư rồi kiểm tra lại."
    }
    fun signOut() = runAction {
        account?.let { vn.scamshield.data.push.FamilyPush.remove(getApplication(), it.uid) }
        logout().getOrThrow()
        clearProviders()
        LocalNotification.cancel(getApplication())
        cooldownJob?.cancel()
        cooldown = 0
        target = Screen.Home
    }
    fun submit(screen: Screen, email: String, password: String, confirm: String) {
        if (busy) return
        notice = when {
            !android.util.Patterns.EMAIL_ADDRESS.matcher(email.trim()).matches() -> "Email không hợp lệ."
            screen == Screen.Register && password.length < 8 -> "Cần ít nhất 8 ký tự."
            screen == Screen.Register && password != confirm -> "Mật khẩu xác nhận không khớp."
            screen == Screen.Login && password.isEmpty() -> "Hãy nhập mật khẩu."
            else -> ""
        }
        if (notice.isNotEmpty()) return
        runAction {
            when (screen) {
                Screen.Register -> {
                    register(email.trim(), password).getOrThrow()
                    sendLink()
                    target = Screen.Verify
                }
                Screen.Login -> {
                    val user = login(email.trim(), password).getOrThrow()
                    target = if (user.verified) Screen.Home else Screen.Verify
                }
                Screen.Reset -> {
                    val result = resetPassword(email.trim())
                    when (val error = result.exceptionOrNull()) {
                        is com.google.firebase.FirebaseNetworkException,
                        is com.google.firebase.FirebaseTooManyRequestsException,
                        is IdentityException -> throw error
                        else -> notice = "Nếu email đã đăng ký, hãy kiểm tra hộp thư để đặt lại mật khẩu."
                    }
                }
                else -> Unit
            }
        }
    }
}

internal fun SocialProvider.available(): Boolean =
    !BuildConfig.GUEST_ONLY && !BuildConfig.LOCAL_FIREBASE && when (this) {
        SocialProvider.GOOGLE -> BuildConfig.GOOGLE_READY
        SocialProvider.FACEBOOK -> BuildConfig.FACEBOOK_READY
    }
