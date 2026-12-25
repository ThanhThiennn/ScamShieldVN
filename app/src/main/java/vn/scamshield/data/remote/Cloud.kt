package vn.scamshield.data.remote

import android.content.Context
import com.google.firebase.FirebaseApp
import com.google.firebase.FirebaseOptions
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.*
import kotlinx.coroutines.*
import vn.scamshield.BuildConfig
import java.util.UUID

object Cloud {
    private var initialized = false
    @Synchronized
    fun initialize(context: Context) {
        if (initialized) return
        if (BuildConfig.DEBUG && BuildConfig.LOCAL_FIREBASE) {
            val options = FirebaseOptions.Builder()
                .setProjectId("demo-scamshield-vn")
                .setApplicationId("1:1234567890:android:abcdef0123456789")
                // Local Auth only checks that this option is nonempty.
                .setApiKey(UUID.randomUUID().toString())
                .build()
            val app = FirebaseApp.initializeApp(context.applicationContext, options, FirebaseApp.DEFAULT_APP_NAME)
            FirebaseAuth.getInstance(app).useEmulator(BuildConfig.DEMO_HOST, BuildConfig.DEMO_AUTH_PORT)
            FirebaseFirestore.getInstance(app).useEmulator(BuildConfig.DEMO_HOST, BuildConfig.DEMO_FIRESTORE_PORT)
        }
        if (FirebaseApp.getApps(context).any { it.name == FirebaseApp.DEFAULT_APP_NAME }) {
            val db = FirebaseFirestore.getInstance()
            db.firestoreSettings = FirebaseFirestoreSettings.Builder(db.firestoreSettings)
                .setLocalCacheSettings(MemoryCacheSettings.newBuilder().build()).build()
            initialized = true
        }
    }

    fun requireUser(uid: String) {
        val user = FirebaseAuth.getInstance().currentUser
        check(user?.uid == uid && user.isEmailVerified && !user.email.isNullOrBlank())
    }
}

internal suspend fun <T> cloudResult(block: suspend () -> T): Result<T> = try {
    Result.success(withTimeout(15_000) { block() })
} catch (e: TimeoutCancellationException) {
    // Re-throw a parent deadline instead of converting caller cancellation to a UI error.
    kotlinx.coroutines.currentCoroutineContext().ensureActive()
    Result.failure(e)
} catch (e: CancellationException) {
    throw e
} catch (e: Exception) {
    Result.failure(e)
}

fun cloudError(error: Throwable?): String = when {
    error is TimeoutCancellationException -> "Hết thời gian chờ. Hãy tải lại để kiểm tra kết quả trước khi thử lại."
    error is FirebaseFirestoreException -> when (error.code) {
        FirebaseFirestoreException.Code.RESOURCE_EXHAUSTED ->
            "Đã chạm giới hạn dịch vụ. Vui lòng thử lại sau, tránh gửi liên tục."
        FirebaseFirestoreException.Code.DEADLINE_EXCEEDED ->
            "Yêu cầu quá hạn. Hãy kiểm tra lại kết quả trước khi gửi lại."
        FirebaseFirestoreException.Code.UNAVAILABLE -> "Đang ngoại tuyến hoặc máy chủ không phản hồi. Kết nối lại và thử lại."
        FirebaseFirestoreException.Code.PERMISSION_DENIED -> "Yêu cầu bị từ chối. Kiểm tra xác minh email, quyền truy cập và giới hạn tần suất."
        else -> "Chưa hoàn tất yêu cầu. Hãy kiểm tra kết nối và thử lại."
    }
    else -> "Chưa thể kết nối. Hãy kiểm tra tài khoản và thử lại."
}
