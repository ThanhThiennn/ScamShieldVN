package vn.scamshield.feature.home

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.dp
import vn.scamshield.core.navigation.*
import vn.scamshield.core.theme.*
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.tooling.preview.Preview
import vn.scamshield.core.components.*
import vn.scamshield.domain.ScanResult
import vn.scamshield.feature.HistoryState
import vn.scamshield.BuildConfig
import vn.scamshield.feature.history.HistoryRow

private val actions = listOf(Screen.Message, Screen.Url, Screen.Qr, Screen.Bill)
private val captions = listOf("SMS, chat", "Địa chỉ web", "Mã từ camera", "Ảnh chuyển tiền")
private val accents = listOf(0xFF096961, 0xFF3157B1, 0xFF6951AC, 0xFF9A5900)
private val fills = listOf(0xFFD4F5ED, 0xFFE0EBFF, 0xFFEBE5FF, 0xFFFFF0D3)

@Composable
fun HomeScreen(recent: HistoryState, go: (Screen) -> Unit, open: (ScanResult) -> Unit, signedIn: Boolean = false, unread: Int = 0) {
    BoxWithConstraints(Modifier.fillMaxSize()) {
        val stacked = maxWidth / LocalDensity.current.fontScale < 285.dp
        HomeContent(recent, go, open, signedIn, unread, stacked)
    }
}

@Composable
private fun HomeContent(
    recent: HistoryState, go: (Screen) -> Unit, open: (ScanResult) -> Unit,
    signedIn: Boolean, unread: Int, stacked: Boolean
) {
    val accountButton: @Composable () -> Unit = {
        OutlinedButton({ go(Screen.Account) }, border = BorderStroke(1.dp, Color.White.copy(.4f))) {
            Text(if (signedIn) "Cá nhân" else "Khách", color = Color.White)
        }
    }
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
        Column(Modifier.fillMaxWidth().background(
            Brush.linearGradient(listOf(Navy, Teal)), RoundedCornerShape(bottomStart = 30.dp, bottomEnd = 30.dp)
        ).padding(20.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.VerifiedUser, null, tint = Color.White)
                Text("ScamShield VN", Modifier.weight(1f).padding(start = 8.dp),
                    color = Color.White, style = MaterialTheme.typography.titleMedium)
                if (!stacked) accountButton()
            }
            if (stacked) accountButton()
            Spacer(Modifier.height(24.dp))
            Text("Bạn muốn kiểm tra gì?", color = Color.White, style = MaterialTheme.typography.headlineSmall)
            Text(when {
                BuildConfig.LOCAL_FIREBASE -> "Bản Demo · Dữ liệu trực tuyến được mô phỏng."
                BuildConfig.GUEST_ONLY -> "Bản Khách · Kiểm tra ngay cả khi ngoại tuyến."
                else -> "Chọn nội dung để tìm dấu hiệu lừa đảo."
            }, color = Color(0xFFCCF5F1),
                style = MaterialTheme.typography.bodyMedium)
            Spacer(Modifier.height(24.dp))
        }
        Column(Modifier.offset(y = (-24).dp).padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)) {
            actions.chunked(if (stacked) 1 else 2).forEach { pair ->
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    pair.forEach { screen ->
                        val index = actions.indexOf(screen)
                        Box(Modifier.weight(1f)) {
                            ShieldCard({ go(screen) }) {
                                Surface(shape = RoundedCornerShape(14.dp), color = Color(fills[index])) {
                                    Icon(screen.icon, null, Modifier.padding(10.dp), tint = Color(accents[index]))
                                }
                                Text(screen.title, style = MaterialTheme.typography.titleMedium)
                                Text(captions[index], style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                    }
                }
            }
            OutlinedButton({ go(Screen.Family) }, Modifier.fillMaxWidth().heightIn(min = 52.dp)) {
                Text(if (unread > 0) "Người thân · $unread cảnh báo chưa đọc" else "Bảo vệ người thân")
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("Gần đây", Modifier.weight(1f), style = MaterialTheme.typography.titleMedium)
                TextButton({ go(Screen.History) }) { Text("Xem tất cả") }
            }
            when {
                recent.loading -> LinearProgressIndicator(Modifier.fillMaxWidth())
                recent.failed -> Hint("Chưa đọc được dữ liệu. Mở Lịch sử để thử lại.")
                recent.rows.isEmpty() -> EmptyHistory()
                else -> HistoryRow(recent.rows.first(), open)
            }
            ShieldCard({ go(Screen.Practice) }) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    Icon(Screen.Practice.icon, null, tint = MaterialTheme.colorScheme.primary)
                    Column {
                        Text(Screen.Practice.title, style = MaterialTheme.typography.titleMedium)
                        Text("Tập xử lý các tình huống đáng ngờ, kể cả khi ngoại tuyến.", style = MaterialTheme.typography.bodyMedium)
                    }
                }
            }
            Hint("Không chia sẻ mã OTP, kể cả khi người gửi tự xưng là nhân viên ngân hàng.")
        }
    }
}

@Composable
fun EmptyHistory() {
    ShieldCard {
        Text("Chưa có lượt kiểm tra", style = MaterialTheme.typography.titleMedium)
        Text("Kết quả sẽ xuất hiện ở đây.", style = MaterialTheme.typography.bodyMedium)
    }
}

@Preview(showBackground = true, widthDp = 360, heightDp = 760, locale = "vi")
@Composable
private fun HomePreview() {
    ScamShieldTheme { HomeScreen(HistoryState(loading = false), {}, {}) }
}
