package vn.scamshield.feature.auth

import androidx.compose.runtime.*
import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.ViewModelStore
import androidx.lifecycle.ViewModelStoreOwner
import androidx.lifecycle.viewModelScope
import com.google.firebase.FirebaseApp
import com.google.firebase.auth.FirebaseAuth
import kotlinx.coroutines.*
import kotlinx.coroutines.tasks.await
import vn.scamshield.core.navigation.Screen
import vn.scamshield.BuildConfig
import vn.scamshield.domain.Account
import vn.scamshield.domain.AuthRepository
import vn.scamshield.feature.family.LocalNotification
import kotlinx.coroutines.flow.MutableStateFlow

private suspend fun <T> authResult(action: suspend () -> T): Result<T> = try {
    Result.success(action())
} catch (e: CancellationException) {
    throw e
} catch (e: Exception) {
    Result.failure(e)
}

private class FirebaseAccounts(private val auth: FirebaseAuth) : AuthRepository {
    private fun current() = auth.currentUser?.let { Account(it.uid, it.email.orEmpty(), it.isEmailVerified) }
    override val session = MutableStateFlow(current())
    val listener = FirebaseAuth.AuthStateListener { session.value = current() }
    init { auth.addAuthStateListener(listener) }
    fun close() { auth.removeAuthStateListener(listener) }
    private fun publish() = requireNotNull(current()).also { session.value = it }

    override suspend fun register(email: String, password: String) = authResult {
        auth.createUserWithEmailAndPassword(email, password).await()
        publish()
    }
    override suspend fun login(email: String, password: String) = authResult {
        auth.signInWithEmailAndPassword(email, password).await()
        publish()
    }
    override suspend fun sendVerification() = authResult {
        requireNotNull(auth.currentUser).sendEmailVerification().await()
        Unit
    }
    override suspend fun refreshAccount() = authResult {
        val user = requireNotNull(auth.currentUser)
        user.reload().await()
        user.getIdToken(true).await()
        publish()
    }
    override suspend fun resetPassword(email: String) = authResult {
        auth.sendPasswordResetEmail(email).await()
        Unit
    }
    override suspend fun logout() = authResult {
        auth.signOut()
        session.value = null
    }
}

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
    private fun runAction(block: suspend FirebaseAccounts.() -> Unit) {
        val backend = repo ?: return
        if (busy) return
        busy = true
        notice = ""
        viewModelScope.launch {
            try { backend.block() }
            catch (e: CancellationException) { throw e }
            catch (_: com.google.firebase.FirebaseNetworkException) { notice = "Không kết nối được. Kiểm tra mạng rồi thử lại." }
            catch (_: com.google.firebase.FirebaseTooManyRequestsException) { notice = "Quá nhiều yêu cầu. Vui lòng thử lại sau." }
            catch (_: Exception) { notice = "Không thể thực hiện. Kiểm tra thông tin và kết nối rồi thử lại." }
            finally {
                // The session collector owns account changes and their cleanup.
                busy = false
            }
        }
    }

    private suspend fun FirebaseAccounts.sendLink() {
        if (cooldown > 0) return
        notice = if (sendVerification().isSuccess) "Đã gửi liên kết. Kiểm tra cả thư rác."
            else "Chưa gửi được thư xác minh. Hãy thử lại sau."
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
        LocalNotification.cancel(getApplication())
        cooldownJob?.cancel()
        cooldown = 0
        target = Screen.Home
    }
    fun submit(screen: Screen, email: String, password: String, confirm: String) {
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
                    notice = if (result.exceptionOrNull() is com.google.firebase.FirebaseNetworkException)
                        "Không thể kết nối. Hãy thử lại."
                    else "Nếu email đã đăng ký, hãy kiểm tra hộp thư để đặt lại mật khẩu."
                }
                else -> Unit
            }
        }
    }
}
