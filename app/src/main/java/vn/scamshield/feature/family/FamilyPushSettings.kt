package vn.scamshield.feature.family

import android.Manifest
import android.app.NotificationManager
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import kotlinx.coroutines.launch
import vn.scamshield.data.push.FamilyPush
import vn.scamshield.data.push.Registration

@Composable
internal fun FamilyPushSettings(uid: String) {
    val context = LocalContext.current.applicationContext
    val scope = rememberCoroutineScope()
    val state by FamilyPush.registration.collectAsStateWithLifecycle()
    var denied by remember { mutableStateOf(false) }
    var submitting by remember { mutableStateOf(false) }
    fun register(allowed: Boolean) {
        denied = !allowed || !context.getSystemService(NotificationManager::class.java).areNotificationsEnabled()
        if (denied || submitting) return
        submitting = true
        scope.launch {
            try { FamilyPush.refresh(uid, explicit = true) } finally { submitting = false }
        }
    }
    val permission = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission(), ::register)
    Text("Thông báo trên thiết bị này", style = MaterialTheme.typography.titleMedium)
    Text(when {
        denied -> "Thông báo bị tắt. Bạn vẫn xem được cảnh báo trong ứng dụng. Có thể mở lại trong Cài đặt Android."
        state == Registration.ACTIVE -> "Thiết bị đã xác nhận nhận thông báo."
        state == Registration.PENDING -> "Đang chờ xác nhận thiết bị. Nếu chưa nhận được, thử lại sau một phút."
        state == Registration.FAILED -> "Đăng ký chưa thành công. Kiểm tra mạng và thử lại sau một phút."
        else -> "Khi bật, dịch vụ nhận mã thiết bị để gửi thông báo chung. Không gửi nội dung quét."
    })
    if (state != Registration.ACTIVE) {
        Button({
            if (Build.VERSION.SDK_INT >= 33) permission.launch(Manifest.permission.POST_NOTIFICATIONS)
            else register(true)
        }, Modifier.fillMaxWidth().heightIn(min = 48.dp), enabled = !submitting) {
            Text(if (state == Registration.OFF) "Bật thông báo" else "Thử đăng ký lại")
        }
    }
    if (state != Registration.OFF) {
        TextButton({ scope.launch { FamilyPush.remove(context, uid) } }, enabled = !submitting) {
            Text("Tắt thông báo trên máy này")
        }
    }
}
