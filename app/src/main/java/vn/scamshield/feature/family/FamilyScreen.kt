package vn.scamshield.feature.family

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.*
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.*
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import java.time.*
import java.time.format.DateTimeFormatter
import vn.scamshield.core.components.*
import vn.scamshield.domain.*

private const val consent = "Sau khi cả hai đồng ý, mỗi lần quét mới ở mức Nguy hiểm sẽ tự gửi thông báo hai chiều gồm mã tài khoản và thời điểm. Không kèm tin nhắn, liên kết, số tài khoản hay bill. Giới hạn một lần mỗi phút cho mỗi người nhận."
private val date = DateTimeFormatter.ofPattern("HH:mm · dd/MM/yyyy")

@Composable
fun FamilyScreen(vm: FamilyViewModel) {
    val alerts by vm.alerts.collectAsStateWithLifecycle()
    var code by remember { mutableStateOf("") }
    var question by remember { mutableStateOf("") }
    var action by remember { mutableStateOf<(() -> Unit)?>(null) }
    var manage by remember { mutableStateOf(false) }
    var unreadOnly by remember { mutableStateOf(false) }
    val cursor by vm.cursor.collectAsStateWithLifecycle()
    val links = if (manage) {
        vm.links.collectAsStateWithLifecycle().value.takeIf { it.cursor == cursor } ?: FeedState()
    } else FeedState<FamilyLink>(loading = false)
    val online = !links.loading && !links.offline && links.error == null && !vm.busy

    LazyColumn(Modifier.fillMaxSize(), contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)) {
        item {
            if (vm.busy || links.loading || alerts.loading) LinearProgressIndicator(Modifier.fillMaxWidth())
            if (links.offline || alerts.offline) Hint("Đang chờ kết nối. Dữ liệu trên máy có thể chưa cập nhật.")
            (links.error ?: alerts.error)?.let {
                Hint(it)
                TextButton(vm::reload) { Text("Thử lại") }
            }
            if (vm.notice.isNotEmpty()) Text(vm.notice, Modifier.semantics { liveRegion = LiveRegionMode.Polite })
            OutlinedButton({ manage = !manage }, Modifier.fillMaxWidth().heightIn(min = 48.dp)) {
                Text(if (manage) "Xem cảnh báo" else "Quản lý người thân")
            }
            if (!manage) Text("Cảnh báo gần đây", Modifier.semantics { heading() }, style = MaterialTheme.typography.titleLarge)
            if (!manage) Text("Tối đa 20 lượt gần nhất. Hãy gọi trực tiếp cho người thân để kiểm tra.")
            if (!manage) FilterChip(unreadOnly, { unreadOnly = !unreadOnly },
                label = { Text("Chỉ chưa đọc · " + alerts.rows.count { !it.read }) })
        }
        if (!manage) {
            val visible = alerts.rows.filter { !unreadOnly || !it.read }
            if (visible.isEmpty() && !alerts.loading && alerts.error == null && !alerts.offline) {
                item { Text(if (unreadOnly) "Không còn cảnh báo chưa đọc trong danh sách." else "Chưa có cảnh báo.") }
            }
            items(visible, key = { "alert-" + it.id }) { item ->
                ShieldCard {
                    Text(if (item.read) "Đã đọc" else "Chưa đọc", style = MaterialTheme.typography.titleMedium)
                    Text(Instant.ofEpochMilli(item.at).atZone(ZoneId.systemDefault()).format(date))
                    Text("Người thân vừa báo có nội dung rủi ro cao.")
                    Text("Mã người gửi · " + item.sender)
                    if (!item.read) OutlinedButton({ vm.read(item.id) }, Modifier.heightIn(min = 48.dp), enabled = !vm.busy && !alerts.offline) {
                        Text("Đánh dấu đã đọc")
                    }
                }
            }
        } else {
            item {
                if (vn.scamshield.BuildConfig.PUSH_ENABLED) FamilyPushSettings(vm.uid)
                else LocalAlertSettings(vm)
                Text("Liên kết người thân", style = MaterialTheme.typography.titleLarge)
                Hint(consent)
                Text("Chỉ trao đổi mã riêng với người thân và đối chiếu qua kênh khác trước khi đồng ý. Nhấn giữ để sao chép mã của bạn.")
                SelectionContainer { Text(vm.uid, style = MaterialTheme.typography.titleMedium) }
                OutlinedTextField(code, { code = it.take(129) }, Modifier.fillMaxWidth(),
                    label = { Text("Mã tài khoản người thân") }, singleLine = true)
                Button({
                    val peer = code.trim()
                    question = "Gửi lời mời tới $peer? " + consent
                    action = { vm.invite(peer) }
                }, Modifier.fillMaxWidth().heightIn(min = 48.dp), enabled = online && code.isNotBlank()) {
                    Text("Mời liên kết")
                }
                if (cursor != null) TextButton({ vm.page(null) }) { Text("Về trang đầu") }
                if (links.rows.isEmpty() && online) Text(if (cursor == null) "Chưa có liên kết hay lời mời." else "Đã hết danh sách.")
            }
            items(links.rows.sortedBy { it.active }, key = { it.id }) { link ->
                ShieldCard {
                    Text(when {
                        link.active -> "Đang bảo vệ lẫn nhau"
                        link.incoming -> "Lời mời đến"
                        else -> "Đang chờ đồng ý"
                    }, style = MaterialTheme.typography.titleMedium)
                    SelectionContainer { Text(link.peer) }
                    if (FamilyPolicy.mayAccept(link)) {
                        Button({
                            question = "Đồng ý liên kết với ${link.peer}? " + consent
                            action = { vm.respond(link, true) }
                        }, enabled = online) { Text("Đồng ý liên kết") }
                    }
                    val label = when {
                        link.active -> "Hủy liên kết"
                        link.incoming -> "Từ chối"
                        else -> "Thu hồi lời mời"
                    }
                    OutlinedButton({
                        question = "$label với ${link.peer}? Sau khi xác nhận thành công, hai bên ngừng nhận cảnh báo mới từ nhau. Cảnh báo cũ vẫn còn."
                        action = { vm.respond(link, false) }
                    }, enabled = online) { Text(label) }
                }
            }
            if (links.rows.size == 25 && online) item {
                TextButton({ vm.page(links.rows.last().id) }) { Text("Xem trang tiếp theo") }
            }
        }
    }
    if (action != null) AlertDialog(onDismissRequest = { action = null },
        title = { Text("Xác nhận lựa chọn") }, text = { Text(question) },
        confirmButton = { Button({ action?.invoke(); action = null }, enabled = online) { Text("Xác nhận") } },
        dismissButton = { TextButton({ action = null }) { Text("Quay lại") } })
}
