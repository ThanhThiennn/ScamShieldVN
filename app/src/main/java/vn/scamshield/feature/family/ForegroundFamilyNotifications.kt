package vn.scamshield.feature.family

import android.Manifest
import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.repeatOnLifecycle
import com.google.firebase.auth.FirebaseAuth
import vn.scamshield.MainActivity
import vn.scamshield.R
import vn.scamshield.domain.ForegroundAlerts

internal object LocalNotification {
    const val ID = 301
    private const val CHANNEL = "family_foreground"

    fun allowed(context: Context): Boolean {
        val manager = context.getSystemService(NotificationManager::class.java)
        return manager.areNotificationsEnabled() &&
            manager.getNotificationChannel(CHANNEL)?.importance != NotificationManager.IMPORTANCE_NONE
    }

    fun cancel(context: Context) {
        context.getSystemService(NotificationManager::class.java).cancel(ID)
    }

    fun show(context: Context, uid: String) {
        if (Build.VERSION.SDK_INT >= 33 && context.checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS)
            != PackageManager.PERMISSION_GRANTED) return
        val user = FirebaseAuth.getInstance().currentUser ?: return
        if (!user.isEmailVerified || user.uid != uid || !allowed(context)) return
        val manager = context.getSystemService(NotificationManager::class.java)
        manager.createNotificationChannel(NotificationChannel(CHANNEL, "Cảnh báo khi đang mở ứng dụng",
            NotificationManager.IMPORTANCE_DEFAULT))
        val tap = PendingIntent.getActivity(context, ID,
            Intent(context, MainActivity::class.java).setAction(MainActivity.OPEN_FAMILY)
                .addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP),
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT)
        val message = Notification.Builder(context, CHANNEL)
            .setSmallIcon(R.drawable.ic_notification).setContentTitle("Cảnh báo người thân")
            .setContentText("Mở ScamShield VN để kiểm tra cảnh báo mới.")
            .setVisibility(Notification.VISIBILITY_PRIVATE).setAutoCancel(true)
            .setContentIntent(tap).build()
        try {
            manager.notify(ID, message)
        } catch (_: SecurityException) {
            // Permission can be revoked while the channel is being created.
        }
    }
}

@Composable
internal fun ForegroundFamilyNotifications(vm: FamilyViewModel) {
    val context = LocalContext.current.applicationContext
    val owner = LocalLifecycleOwner.current
    val manager = remember(context) { context.getSystemService(NotificationManager::class.java) }
    DisposableEffect(vm) {
        onDispose {
            // The profile store owns this session preference across rotations.
            manager.cancel(LocalNotification.ID)
        }
    }
    LaunchedEffect(vm, owner, vm.localAlerts) {
        if (!vm.localAlerts) {
            manager.cancel(LocalNotification.ID)
            return@LaunchedEffect
        }
        owner.lifecycle.repeatOnLifecycle(Lifecycle.State.RESUMED) {
            val changes = ForegroundAlerts()
            vm.alerts.collect { feed ->
                val online = !feed.loading && !feed.offline && feed.error == null
                val new = changes.update(feed.rows, online)
                if (online && feed.rows.none { !it.read }) manager.cancel(LocalNotification.ID)
                if (new != null && LocalNotification.allowed(context) && vm.stillLinked(new) && vm.localAlerts &&
                    !vm.alerts.value.offline && vm.alerts.value.error == null &&
                    vm.alerts.value.rows.any { it.id == new.id && !it.read }) {
                    LocalNotification.show(context, vm.uid)
                }
            }
        }
    }
}

@Composable
internal fun LocalAlertSettings(vm: FamilyViewModel) {
    val context = LocalContext.current
    var blocked by remember { mutableStateOf(false) }
    fun enable(granted: Boolean) {
        blocked = !granted || !LocalNotification.allowed(context)
        vm.localAlerts = !blocked
    }
    val permission = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission(), ::enable)
    Text("Thông báo cục bộ chỉ hiện khi đang mở ứng dụng trong phiên này. Khi mở lại, hãy xem hộp cảnh báo.")
    if (blocked) Text("Thông báo đang bị chặn. Bạn có thể cấp quyền trong Cài đặt Android.")
    OutlinedButton({
        if (vm.localAlerts) vm.localAlerts = false
        else if (Build.VERSION.SDK_INT >= 33) permission.launch(Manifest.permission.POST_NOTIFICATIONS)
        else enable(true)
    }, Modifier.fillMaxWidth().heightIn(min = 48.dp)) {
        Text(if (vm.localAlerts) "Tắt thông báo cục bộ" else "Bật thông báo cục bộ")
    }
}
