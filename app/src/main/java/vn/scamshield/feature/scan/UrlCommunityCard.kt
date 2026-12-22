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
    targets: List<UrlReportTarget>,
    account: Account?,
    enabled: Boolean,
    count: Int?,
    onChecked: (String, Int) -> Unit
) {
    if (targets.isEmpty()) return
    key(resultId, account?.uid, targets) {
        val scope = rememberCoroutineScope()
        var checking by remember { mutableStateOf(false) }
        var error by remember { mutableStateOf("") }
        ShieldCard {
            Text("Báo cáo cộng đồng", style = MaterialTheme.typography.titleMedium)
            when {
                !enabled -> Text("Tra cứu cộng đồng chưa bật trên bản cài này.")
                account?.verified != true -> Text("Đăng nhập và xác minh email để tra cứu báo cáo.")
                else -> {
                    Text("Chỉ khi bạn chọn tra cứu, ứng dụng gửi mã băm của mục đầu tiên mỗi loại tìm thấy. Có báo cáo sẽ cộng 10 điểm, từ 3 lượt cộng 20 điểm, chỉ tính một lần.")
                    Text(targets.joinToString(" · ") {
                        when (it.key.substringBefore('_')) {
                            "URL" -> "Đường dẫn"
                            "PHONE" -> "Số điện thoại"
                            else -> "Số tài khoản"
                        }
                    })
                    count?.let {
                        Text(if (it == 0) "Chưa có báo cáo trùng khớp." else "Mục có nhiều báo cáo nhất có $it lượt.",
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
                                        FirestoreCommunity(account.uid).lookupTargets(targets).fold(
                                            onSuccess = { onChecked(resultId, it) },
                                            onFailure = { error = "Chưa tra cứu được. " + cloudError(it) }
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
