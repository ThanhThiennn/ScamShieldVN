package vn.scamshield.feature.auth

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.Image
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Visibility
import androidx.compose.material.icons.outlined.VisibilityOff
import androidx.compose.ui.Alignment
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.*
import androidx.activity.compose.LocalActivity
import androidx.activity.ComponentActivity
import vn.scamshield.platform.SocialLogin
import vn.scamshield.domain.SocialProvider
import vn.scamshield.domain.canRemove
import vn.scamshield.R
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.*
import vn.scamshield.core.components.*
import vn.scamshield.core.navigation.Screen
import vn.scamshield.BuildConfig

@Composable
fun AuthScreen(screen: Screen, auth: AuthViewModel, go: (Screen) -> Unit) {
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var confirm by remember { mutableStateOf("") }
    var show by remember { mutableStateOf(false) }
    val user = auth.account
    LaunchedEffect(user?.uid) {
        password = ""
        confirm = ""
        show = false
    }
    val activity = LocalActivity.current as? ComponentActivity
    val scope = rememberCoroutineScope()
    var confirmation by remember(user?.uid) { mutableStateOf<SocialProvider?>(null) }
    fun social(method: SocialProvider, remove: Boolean = false) {
        val host = activity ?: return
        auth.social(scope, method, remove, password) { SocialLogin.choose(host, it) }
        password = ""
    }
    fun navigate(target: Screen) { auth.notice = ""; go(target) }
    Page {
        if (!auth.configured) {
            Text("Chế độ khách", style = MaterialTheme.typography.headlineSmall)
            Hint(if (BuildConfig.GUEST_ONLY)
                "Bản Khách hoạt động ngoại tuyến. Để đăng nhập, tra cứu cộng đồng hoặc liên kết người thân, hãy dùng bản có kết nối."
            else "Không thể khởi tạo dịch vụ tài khoản. Bạn vẫn có thể kiểm tra nội dung trên thiết bị.")
            ShieldCard {
                Text("Quyền riêng tư", style = MaterialTheme.typography.titleMedium)
                Text("Những người dùng chung bản cài này có thể xem lịch sử khách, kể cả số tiền đã đối chiếu.")
                TextButton({ go(Screen.History) }) { Text("Quản lý lịch sử") }
            }
            PrimaryButton("Về trang chủ") { go(Screen.Home) }
            return@Page
        }
        if (auth.busy) LinearProgressIndicator(Modifier.fillMaxWidth())
        if (auth.notice.isNotEmpty()) Text(auth.notice, Modifier.semantics { liveRegion = LiveRegionMode.Polite })
        if (BuildConfig.LOCAL_FIREBASE) Text("Bản Demo · Xác thực bằng Firebase Emulator")

        if (user != null) {
            ShieldCard {
                user.displayName?.let { Text(it, style = MaterialTheme.typography.titleMedium) }
                Text(user.email.ifBlank { "Chưa có email từ nhà cung cấp" })
                Text(if (user.verified) "Đã xác minh email" else "Đang chờ xác minh email")
            }
            if (user.email.isBlank()) {
                Hint("Tài khoản chưa có email. Tính năng cần xác minh đang khóa. Hãy kiểm tra cài đặt chia sẻ email tại nhà cung cấp.")
                TextButton(auth::refresh, enabled = !auth.busy) { Text("Kiểm tra lại") }
            } else if (!user.verified) {
                Hint("Mở liên kết trong thư, quay lại ứng dụng rồi nhấn kiểm tra.")
                Button(auth::refresh, enabled = !auth.busy) { Text("Kiểm tra xác minh") }
                TextButton(auth::resend, enabled = !auth.busy && auth.cooldown == 0) {
                    Text(if (auth.cooldown > 0) "Gửi lại sau ${auth.cooldown}s" else "Gửi lại email")
                }
            }
            ShieldCard {
                Text("Phương thức đăng nhập", style = MaterialTheme.typography.titleMedium)
                if ("password" in user.methods) Text("Email và mật khẩu · Đã liên kết")
                if (SocialProvider.entries.any { it.available() }) {
                    if ("password" in user.methods) {
                        Text("Nhập mật khẩu ScamShield hiện tại trước khi liên kết hoặc gỡ.")
                        PasswordField(password, !auth.busy, show, { password = it }, { show = !show })
                    } else {
                        Text("Xác thực lại bằng phương thức hiện tại trước khi liên kết.")
                    }
                }
                SocialProvider.entries.forEach { method ->
                    val linked = method.id in user.methods
                    if (linked) Text("${method.label} · Đã liên kết")
                    if (!method.available()) {
                        if (!linked) Text("${method.label} · Chưa khả dụng trên bản này")
                    } else if (!linked || user.canRemove(method)) {
                        OutlinedButton({
                            if (linked) confirmation = method else social(method)
                        }, enabled = !auth.busy && activity != null) {
                            Text((if (linked) "Gỡ " else "Liên kết ") + method.label)
                        }
                    }
                }
            }
            confirmation?.let { method ->
                AlertDialog(onDismissRequest = { confirmation = null },
                    title = { Text("Gỡ đăng nhập ${method.label}?") },
                    text = { Text("Bạn vẫn có thể đăng nhập bằng email và mật khẩu ScamShield. Dữ liệu tài khoản được giữ lại.") },
                    confirmButton = { TextButton({ confirmation = null; social(method, true) }) { Text("Gỡ liên kết") } },
                    dismissButton = { TextButton({ confirmation = null }) { Text("Hủy") } })
            }
            OutlinedButton(auth::signOut, enabled = !auth.busy) { Text("Đăng xuất") }
        } else if (screen == Screen.Account || screen == Screen.Verify) {
            ShieldCard { Text("Bạn đang dùng chế độ khách") }
            PrimaryButton("Đăng nhập") { navigate(Screen.Login) }
            TextButton({ navigate(Screen.Register) }) { Text("Tạo tài khoản") }
        } else {
            if (screen == Screen.Login) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    Image(painterResource(R.drawable.ic_shield), null, Modifier.size(48.dp))
                    Text("ScamShield VN", style = MaterialTheme.typography.headlineSmall)
                }
            }
            OutlinedTextField(email, { email = it }, Modifier.fillMaxWidth(), singleLine = true, enabled = !auth.busy,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email), label = { Text("Email") })
            if (screen != Screen.Reset) {
                val mask = if (show) VisualTransformation.None else PasswordVisualTransformation()
                val options = KeyboardOptions(keyboardType = KeyboardType.Password)
                PasswordField(password, !auth.busy, show, { password = it }, { show = !show })
                if (screen == Screen.Register) {
                    OutlinedTextField(confirm, { confirm = it }, Modifier.fillMaxWidth(), singleLine = true, enabled = !auth.busy,
                        label = { Text("Nhập lại mật khẩu") }, keyboardOptions = options, visualTransformation = mask)
                    Text("Mật khẩu cần ít nhất 8 ký tự.")
                }
                if (screen == Screen.Login) TextButton({ navigate(Screen.Reset) },
                    Modifier.align(Alignment.End), enabled = !auth.busy) { Text("Quên mật khẩu?") }
            }
            PrimaryButton(if (screen == Screen.Reset) "Gửi liên kết đặt lại" else screen.title, !auth.busy) {
                auth.submit(screen, email, password, confirm)
            }
            if (screen == Screen.Login) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    HorizontalDivider(Modifier.weight(1f))
                    Text("Hoặc tiếp tục với", style = MaterialTheme.typography.bodyMedium)
                    HorizontalDivider(Modifier.weight(1f))
                }
                SocialProvider.entries.forEach { method ->
                    SocialButton(method, method.available() && !auth.busy && activity != null) { social(method) }
                }
                if (SocialProvider.entries.none { it.available() }) {
                    Text("Đăng nhập mạng xã hội chưa khả dụng trên bản này.", style = MaterialTheme.typography.bodySmall)
                }
                TextButton({ navigate(Screen.Register) }, Modifier.fillMaxWidth(), enabled = !auth.busy) { Text("Tạo tài khoản") }
                TextButton({ navigate(Screen.Home) }, Modifier.fillMaxWidth(), enabled = !auth.busy) { Text("Tiếp tục không cần tài khoản") }
            }
        }
    }
}

@Composable
private fun PasswordField(value: String, enabled: Boolean, show: Boolean, update: (String) -> Unit, toggle: () -> Unit) {
    OutlinedTextField(value, update, Modifier.fillMaxWidth(), singleLine = true, enabled = enabled,
        label = { Text("Mật khẩu") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
        visualTransformation = if (show) VisualTransformation.None else PasswordVisualTransformation(),
        trailingIcon = {
            IconButton(toggle, enabled = enabled) {
                Icon(if (show) Icons.Outlined.VisibilityOff else Icons.Outlined.Visibility,
                    if (show) "Ẩn mật khẩu" else "Hiện mật khẩu")
            }
        })
}

@Composable
private fun SocialButton(method: SocialProvider, enabled: Boolean, onClick: () -> Unit) {
    val google = method == SocialProvider.GOOGLE
    val light = google && !isSystemInDarkTheme()
    val bg = if (!google) Color(0xFF0866FF) else if (light) Color.White else Color(0xFF131314)
    val fg = if (light) Color(0xFF1F1F1F) else Color.White
    OutlinedButton(onClick, Modifier.fillMaxWidth().heightIn(min = 48.dp), enabled = enabled,
        colors = ButtonDefaults.outlinedButtonColors(containerColor = bg, contentColor = fg)) {
        if (method.available()) SocialLogin.icon(method)?.let {
            Image(painterResource(it), null, Modifier.size(20.dp))
            Spacer(Modifier.width(12.dp))
        }
        Text("Tiếp tục với ${method.label}" + if (!method.available()) " · Chưa khả dụng" else "")
    }
}
