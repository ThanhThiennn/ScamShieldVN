package vn.scamshield.data.push

import android.Manifest
import androidx.core.content.edit
import android.app.*
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Source
import com.google.firebase.messaging.FirebaseMessagingService
import com.google.firebase.messaging.RemoteMessage
import kotlinx.coroutines.*
import kotlinx.coroutines.tasks.await
import vn.scamshield.*
import vn.scamshield.domain.PushPolicy

class FamilyMessagingService : FirebaseMessagingService() {
    // Firebase invokes these callbacks on a worker. If verification times out, the inbox remains authoritative.
    private fun process(block: suspend (String) -> Unit) {
        if (!BuildConfig.PUSH_ENABLED) return
        val user = FirebaseAuth.getInstance().currentUser ?: return
        if (!user.isEmailVerified || user.email.isNullOrBlank() || FamilyPush.binding(user.uid) == null) return
        try {
            runBlocking { withTimeout(7_500) { block(user.uid) } }
        } catch (_: Exception) {
            // No unverified notification and no sensitive log output.
        }
    }

    override fun onNewToken(token: String) = process { FamilyPush.refresh(it, newToken = token) }

    override fun onMessageReceived(message: RemoteMessage) = process { uid ->
        val data = message.data
        if (data["kind"] == "confirm") {
            FamilyPush.confirm(uid, data)
            return@process
        }
        val prefs = getSharedPreferences("push-receipts", MODE_PRIVATE)
        val device = FamilyPush.binding(uid) ?: return@process
        val receiptKey = "ids-$device"
        val ids = prefs.getString(receiptKey, "").orEmpty().split(',').filter(String::isNotEmpty)
        if (!PushPolicy.accept(data, FamilyPush.binding(uid), ids.toSet())) return@process
        val id = data.getValue("event")
        val db = FirebaseFirestore.getInstance()
        val alert = db.document("inbox/$uid/alerts/$id").get(Source.SERVER).await()
        val sender = alert.getString("sender") ?: return@process
        val link = alert.getString("link") ?: return@process
        if (alert.getBoolean("read") != false || link !in setOf("$sender~$uid", "$uid~$sender")) return@process
        val pair = db.collection("links").document(link).get(Source.SERVER).await()
        if (!PushPolicy.active(uid, sender, link, pair.get("members") as? List<*> ?: emptyList<Any>(),
                pair.getString("state"), pair.getTimestamp("at")?.toDate()?.time ?: 0,
                alert.getTimestamp("at")?.toDate()?.time ?: 0)) return@process
        if (Build.VERSION.SDK_INT >= 33 && checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS)
            != PackageManager.PERMISSION_GRANTED) return@process
        val manager = getSystemService(NotificationManager::class.java)
        if (!manager.areNotificationsEnabled()) return@process
        val channel = "family_alerts"
        manager.createNotificationChannel(NotificationChannel(channel, "Cảnh báo người thân", NotificationManager.IMPORTANCE_HIGH))
        val intent = Intent(this, MainActivity::class.java).setAction(MainActivity.OPEN_FAMILY)
            .addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP)
        val tap = PendingIntent.getActivity(this, 0, intent, PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT)
        val notification = Notification.Builder(this, channel)
            .setSmallIcon(R.drawable.ic_notification).setContentTitle("Cảnh báo người thân")
            .setContentText("Mở ScamShield VN để kiểm tra cảnh báo mới.")
            .setVisibility(Notification.VISIBILITY_SECRET).setAutoCancel(true)
            .setOnlyAlertOnce(true).setContentIntent(tap).build()
        if (FamilyPush.binding(uid) != data["device"] || FirebaseAuth.getInstance().currentUser?.uid != uid) return@process
        manager.notify(id, 1, notification)
        prefs.edit { putString(receiptKey, (ids + id).takeLast(64).joinToString(",")) }
    }
}
