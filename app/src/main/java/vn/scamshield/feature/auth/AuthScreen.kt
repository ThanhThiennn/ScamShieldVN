package vn.scamshield.feature.auth

import androidx.compose.foundation.layout.*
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
        if (user != null) {
            ShieldCard {
                Text(user.email, style = MaterialTheme.typography.titleMedium)
                Text(if (user.verified) "Đã xác minh email" else "Đang chờ xác minh email")
            }
            if (!user.verified) {
                Hint("Mở liên kết trong thư, quay lại ứng dụng rồi nhấn kiểm tra.")
                Button(auth::refresh, enabled = !auth.busy) { Text("Kiểm tra xác minh") }
                TextButton(auth::resend, enabled = !auth.busy && auth.cooldown == 0) {
                    Text(if (auth.cooldown > 0) "Gửi lại sau ${auth.cooldown}s" else "Gửi lại email")
                }
            }
            OutlinedButton(auth::signOut, enabled = !auth.busy) { Text("Đăng xuất") }
        } else if (screen == Screen.Account || screen == Screen.Verify) {
            ShieldCard { Text("Bạn đang dùng chế độ khách") }
            PrimaryButton("Đăng nhập") { navigate(Screen.Login) }
            TextButton({ navigate(Screen.Register) }) { Text("Tạo tài khoản") }
        } else {
            OutlinedTextField(email, { email = it }, Modifier.fillMaxWidth(), singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email), label = { Text("Email") })
            if (screen != Screen.Reset) {
                val mask = if (show) VisualTransformation.None else PasswordVisualTransformation()
                val options = KeyboardOptions(keyboardType = KeyboardType.Password)
                OutlinedTextField(password, { password = it }, Modifier.fillMaxWidth(), singleLine = true,
                    label = { Text("Mật khẩu") }, keyboardOptions = options, visualTransformation = mask)
                if (screen == Screen.Register) {
                    OutlinedTextField(confirm, { confirm = it }, Modifier.fillMaxWidth(), singleLine = true,
                        label = { Text("Nhập lại mật khẩu") }, keyboardOptions = options, visualTransformation = mask)
                    Text("Mật khẩu cần ít nhất 8 ký tự.")
                }
                TextButton({ show = !show }) { Text(if (show) "Ẩn mật khẩu" else "Hiện mật khẩu") }
            }
            Button({ auth.submit(screen, email, password, confirm) }, Modifier.fillMaxWidth(),
                enabled = auth.configured && !auth.busy) {
                Text(if (screen == Screen.Reset) "Gửi liên kết đặt lại" else screen.title)
            }
            if (screen == Screen.Login) {
                TextButton({ navigate(Screen.Reset) }) { Text("Quên mật khẩu") }
                TextButton({ navigate(Screen.Register) }) { Text("Tạo tài khoản") }
            }
        }
        if (auth.notice.isNotEmpty()) Text(auth.notice)
    }
}
