package vn.scamshield.data.push

import android.app.NotificationManager
import androidx.core.content.edit
import android.content.Context
import android.content.SharedPreferences
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.functions.FirebaseFunctions
import com.google.firebase.messaging.FirebaseMessaging
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.tasks.await
import vn.scamshield.BuildConfig
import java.util.UUID

enum class Registration { OFF, PENDING, ACTIVE, FAILED }

// The SDK owns the FCM token. Only an opaque installation binding and its owner are stored here.
object FamilyPush {
    private lateinit var prefs: SharedPreferences
    private val mutex = Mutex()
    private val state = MutableStateFlow(Registration.OFF)
    val registration: kotlinx.coroutines.flow.StateFlow<Registration> = state

    fun install(context: Context) {
        if (!BuildConfig.PUSH_ENABLED) return
        prefs = context.getSharedPreferences("family-push", Context.MODE_PRIVATE)
    }

    fun binding(uid: String): String? = if (BuildConfig.PUSH_ENABLED && prefs.getString("owner", null) == uid)
        prefs.getString("device", null) else null

    private fun verified(uid: String): Boolean {
        val user = FirebaseAuth.getInstance().currentUser
        return user != null && user.uid == uid && user.isEmailVerified && !user.email.isNullOrBlank()
    }

    private suspend fun request(action: String, device: String, extra: Map<String, String> = emptyMap()) {
        withTimeout(6_000) {
            FirebaseFunctions.getInstance("asia-southeast1").getHttpsCallable("familyDevice")
                .call(mapOf("action" to action, "device" to device) + extra).await()
        }
    }

    suspend fun refresh(uid: String, explicit: Boolean = false, newToken: String? = null) {
        if (!BuildConfig.PUSH_ENABLED) return
        withContext(Dispatchers.IO) {
            mutex.withLock {
                val previous = binding(uid)
                if (!verified(uid) || (!explicit && previous == null)) return@withLock
                val now = System.currentTimeMillis()
                if (newToken != null && state.value == Registration.PENDING &&
                    now - prefs.getLong("requested", 0) in 0L..29_999L) return@withLock
                val last = prefs.getLong("confirmed", 0)
                if (!explicit && newToken == null && now - last in 0L..604800000L) {
                    state.value = Registration.ACTIVE
                    return@withLock
                }
                val device = previous ?: UUID.randomUUID().toString()
                prefs.edit {
                    putString("owner", uid)
                    putString("device", device)
                    putLong("requested", now)
                    remove("confirmed")
                }
                state.value = Registration.PENDING
                try {
                    val token = newToken ?: withTimeout(6_000) { FirebaseMessaging.getInstance().token.await() }
                    if (verified(uid)) request("begin", device, mapOf("token" to token))
                } catch (e: Exception) {
                    currentCoroutineContext().ensureActive()
                    if (binding(uid) == device) state.value = Registration.FAILED
                }
            }
        }
    }

    suspend fun confirm(uid: String, data: Map<String, String>) {
        val device = binding(uid) ?: return
        if (!verified(uid) || data["device"] != device || data.keys != setOf("kind","device","nonce")) return
        request("confirm", device, mapOf("nonce" to data.getValue("nonce")))
        if (binding(uid) == device && verified(uid)) {
            prefs.edit { putLong("confirmed", System.currentTimeMillis()) }
            state.value = Registration.ACTIVE
        }
    }

    suspend fun remove(context: Context, uid: String) {
        if (!BuildConfig.PUSH_ENABLED) return
        val device = binding(uid) ?: return
        prefs.edit { clear() }
        context.getSharedPreferences("push-receipts", Context.MODE_PRIVATE).edit {
            remove("ids-$device")
            remove("ids")
        }
        state.value = Registration.OFF
        val manager = context.getSystemService(NotificationManager::class.java)
        manager.activeNotifications.filter { it.notification.channelId == "family_alerts" }
            .forEach { manager.cancel(it.tag, it.id) }
        withContext(Dispatchers.IO) {
            mutex.withLock {
                try {
                    if (verified(uid)) request("remove", device)
                } catch (_: Exception) {
                    currentCoroutineContext().ensureActive()
                    // The local binding is already invalid. Backend registrations also expire.
                }
            }
        }
    }
}
