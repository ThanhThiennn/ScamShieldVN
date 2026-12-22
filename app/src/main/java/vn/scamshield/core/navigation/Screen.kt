package vn.scamshield.core.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.automirrored.filled.Login
import androidx.compose.material.icons.automirrored.filled.ReceiptLong
import androidx.compose.ui.graphics.vector.ImageVector

enum class Screen(val title: String, val icon: ImageVector) {
    Home("Trang chủ", Icons.Default.Home),
    History("Lịch sử", Icons.Default.History),
    Community("Cộng đồng", Icons.Default.Groups),
    Family("Bảo vệ người thân", Icons.Default.Groups),
    Account("Tài khoản", Icons.Default.Person),
    Message("Tin nhắn", Icons.Default.Sms),
    Url("Liên kết URL", Icons.Default.Link),
    Qr("Quét QR", Icons.Default.QrCodeScanner),
    Bill("Đối chiếu bill", Icons.AutoMirrored.Filled.ReceiptLong),
    Practice("Luyện phản xạ", Icons.Default.School),
    Result("Kết quả", Icons.Default.Shield),
    Login("Đăng nhập", Icons.AutoMirrored.Filled.Login),
    Register("Đăng ký", Icons.Default.PersonAdd),
    Verify("Xác minh email", Icons.Default.Email),
    Reset("Quên mật khẩu", Icons.Default.Lock)
}
val tabs = listOf(Screen.Home, Screen.History, Screen.Community, Screen.Account)
