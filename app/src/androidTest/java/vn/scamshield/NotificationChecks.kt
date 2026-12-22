package vn.scamshield

import android.app.Application
import android.app.NotificationManager
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.ViewModelStore
import com.google.firebase.auth.FirebaseAuth
import kotlinx.coroutines.*
import vn.scamshield.feature.auth.AuthViewModel
import vn.scamshield.feature.family.LocalNotification

internal suspend fun verifyNotificationLogout(app: Application, uid: String, step: (String) -> Unit = {}) {
    val store = ViewModelStore()
    val accounts = withContext(Dispatchers.Main) {
        ViewModelProvider(store, ViewModelProvider.AndroidViewModelFactory(app))[AuthViewModel::class.java]
    }
    val manager = app.getSystemService(NotificationManager::class.java)
    fun posted() = manager.activeNotifications.any { it.id == LocalNotification.ID }
    suspend fun expect(label: String, predicate: () -> Boolean) {
        step(label)
        check(withTimeoutOrNull(8000) {
            while (!predicate()) delay(150)
            true
        } == true) { label }
    }
    try {
        check(accounts.account?.uid == uid && LocalNotification.allowed(app))
        LocalNotification.show(app, uid)
        expect("NOTIFICATION_POSTED", ::posted)
        withContext(Dispatchers.Main) { accounts.signOut() }
        expect("SIGNED_OUT") { FirebaseAuth.getInstance().currentUser == null && accounts.account == null }
        expect("NOTIFICATION_REMOVED") { !posted() }
        LocalNotification.show(app, uid)
        delay(400)
        check(!posted())
        step("LOGOUT_CLEARED")
    } finally {
        withContext(NonCancellable + Dispatchers.Main) { store.clear() }
        LocalNotification.cancel(app)
    }
}
