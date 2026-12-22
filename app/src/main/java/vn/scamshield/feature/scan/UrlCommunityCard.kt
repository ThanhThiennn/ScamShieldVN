package vn.scamshield.feature.scan

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import kotlinx.coroutines.launch
import vn.scamshield.core.components.ShieldCard
import vn.scamshield.data.remote.FirestoreCommunity
import vn.scamshield.data.remote.cloudError
import vn.scamshield.domain.Account
import vn.scamshield.domain.UrlReportTarget

@Composable
internal fun UrlCommunityCard(
    resultId: String,
    target: UrlReportTarget?,
    account: Account?,
    enabled: Boolean
) {
    key(resultId, account?.uid, target?.key) {
        val scope = rememberCoroutineScope()
        var count by remember { mutableStateOf<Int?>(null) }
        var checking by remember { mutableStateOf(false) }
        var error by remember { mutableStateOf("") }
        ShieldCard {
            Text("Báo cáo cộng đồng", style = MaterialTheme.typography.titleMedium)
            when {
                !enabled -> Text("Tra cứu cộng đồng chưa bật trên bản cài này.")
                account?.verified != true -> Text("Đăng nhập và xác minh email để tra cứu báo cáo.")
                target == null -> Text("URL này không có khóa tra cứu hợp lệ trong phiên hiện tại. Bạn có thể nhập lại URL để tra cứu.")
                else -> {
                    Text("Tra cứu theo tên miền, cổng và đường dẫn chuẩn hóa. Số báo cáo không thay đổi điểm rủi ro.")
                    count?.let {
                        Text(if (it == 0) "Chưa có báo cáo trùng khớp." else "$it lượt báo cáo trùng khớp.",
                            style = MaterialTheme.typography.titleMedium)
                        Text("Báo cáo do cộng đồng gửi và chưa được xác minh.")
                    }
                    if (checking) LinearProgressIndicator(Modifier.fillMaxWidth())
                    if (error.isNotEmpty()) Text(error, color = MaterialTheme.colorScheme.error)
                    if (count == null) {
                        OutlinedButton(
                            enabled = !checking,
                            onClick = {
                                checking = true
                                error = ""
                                scope.launch {
                                    try {
                                        FirestoreCommunity(account.uid).lookupUrl(target).fold(
                                            onSuccess = { count = it },
                                            onFailure = { error = cloudError(it) }
                                        )
                                    } finally {
                                        checking = false
                                    }
                                }
                            }
                        ) { Text(if (error.isEmpty()) "Tra cứu báo cáo" else "Thử lại") }
                    }
                }
            }
        }
    }
}
