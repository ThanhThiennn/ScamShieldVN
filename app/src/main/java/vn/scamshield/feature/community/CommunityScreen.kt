package vn.scamshield.feature.community

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.*
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import vn.scamshield.core.components.*
import vn.scamshield.data.remote.FirestoreCommunity
import vn.scamshield.domain.ReportReason
import vn.scamshield.domain.Target

private val reportDate = java.time.format.DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm")

@Composable
fun CommunityScreen(uid: String) {
    val vm: CommunityViewModel = viewModel(key = uid) { CommunityViewModel(FirestoreCommunity(uid)) }
    var confirm by remember { mutableStateOf(false) }
    Page {
        Hint("Báo cáo là tín hiệu để kiểm tra thêm. Số lượt báo cáo không chứng minh một người có hành vi lừa đảo.")
        Chooser("Loại tra cứu", Target.entries.associateWith {
            when (it) {
                Target.URL -> "Liên kết"
                Target.PHONE -> "Số di động Việt Nam"
                Target.BANK_ACCOUNT -> "Số tài khoản"
            }
        }, vm.type, !vm.busy) { vm.edit("", it) }
        val tip = when (vm.type) {
            Target.URL -> "So theo tên miền và đường dẫn, bỏ giao thức, truy vấn và phần sau #."
            Target.PHONE -> "Nhập 10 chữ số hoặc dùng đầu +84."
            Target.BANK_ACCOUNT -> "6–20 chữ số. Số trùng ở ngân hàng khác có thể bị tính chung."
        }
        OutlinedTextField(vm.input, { vm.edit(it) }, Modifier.fillMaxWidth(), enabled = !vm.busy,
            singleLine = true, label = { Text("Thông tin cần kiểm tra") }, supportingText = { Text(tip) })
        Text("Ứng dụng gửi mã băm để đối chiếu. Số điện thoại và tài khoản vẫn có thể bị suy đoán từ mã này. Không nhập OTP hoặc mật khẩu.")
        Button({ vm.check(false) }, Modifier.fillMaxWidth().heightIn(min = 48.dp), enabled = !vm.busy && vm.input.isNotBlank()) {
            Text("Tra cứu")
        }
        Chooser("Hình thức nghi ngờ", ReportReason.entries.associateWith { it.label }, vm.reason, !vm.busy) { vm.reason = it }
        OutlinedButton({ confirm = true }, Modifier.fillMaxWidth(), enabled = !vm.busy && vm.input.isNotBlank()) {
            Text("Báo cáo cho cộng đồng")
        }
        if (vm.busy) LinearProgressIndicator(Modifier.fillMaxWidth())
        if (vm.notice.isNotBlank()) Text(vm.notice, Modifier.semantics { liveRegion = LiveRegionMode.Polite })
        ShieldCard {
            Text("Báo cáo theo hình thức", Modifier.semantics { heading() }, style = MaterialTheme.typography.titleLarge)
            Text("Tổng số lượt đã ghi nhận từ trước đến nay")
            if (vm.stats?.values?.all { it == 0L } == true) Text("Chưa có báo cáo nào.")
            vm.stats?.entries?.sortedByDescending { it.value }?.forEach {
                Text(it.key.label + " · " + it.value)
            }
            if (vm.statsError.isNotBlank()) Text(vm.statsError)
            TextButton(vm::refresh, Modifier.heightIn(min = 48.dp), enabled = !vm.busy) { Text(if (vm.stats == null) "Xem thống kê" else "Tải lại thống kê") }
        }
        ShieldCard {
            Text("Báo cáo của tôi", Modifier.semantics { heading() }, style = MaterialTheme.typography.titleLarge)
            Text("Tối đa 10 báo cáo mỗi trang. Chỉ bạn xem được danh sách này.")
            val page = vm.page
            if (page != null && page.rows.isEmpty()) Text("Không có báo cáo trên trang này.")
            page?.rows?.forEach {
                val label = when (it.type) {
                    Target.URL -> "Liên kết"
                    Target.PHONE -> "Điện thoại"
                    Target.BANK_ACCOUNT -> "Số tài khoản"
                }
                val time = java.time.Instant.ofEpochMilli(it.at).atZone(java.time.ZoneId.systemDefault())
                Text(time.format(reportDate) + " · " + label + " · " + it.reason.label)
            }
            if (vm.pageError.isNotEmpty()) Text(vm.pageError, Modifier.semantics { liveRegion = LiveRegionMode.Polite })
            TextButton({ vm.history(false) }, enabled = !vm.busy) {
                Text(if (page == null) "Xem báo cáo của tôi" else "Tải lại trang đầu")
            }
            if (page?.next != null) TextButton({ vm.history(true) }, enabled = !vm.busy) {
                Text("Trang tiếp theo")
            }
        }
    }
    if (confirm) AlertDialog(onDismissRequest = { confirm = false }, title = { Text("Gửi báo cáo?") },
        text = { Text("Chỉ gửi khi có căn cứ. Hệ thống lưu mã băm, loại, lý do, thời gian và mã tài khoản người báo cáo. Mỗi mục chỉ báo một lần, cách nhau ít nhất 60 giây giữa các lượt.") },
        confirmButton = { Button({ confirm = false; vm.check(true) }) { Text("Xác nhận gửi") } },
        dismissButton = { TextButton({ confirm = false }) { Text("Hủy") } })
}

@Composable
private fun <T> Chooser(label: String, entries: Map<T, String>, current: T, enabled: Boolean, choose: (T) -> Unit) {
    var expanded by remember { mutableStateOf(false) }
    Box {
        OutlinedButton({ expanded = true }, Modifier.fillMaxWidth(), enabled = enabled) {
            Text(label + " · " + entries.getValue(current) + " ▾")
        }
        DropdownMenu(expanded, { expanded = false }) {
            entries.forEach { (key, value) -> DropdownMenuItem({ Text(value) }, { expanded = false; choose(key) }) }
        }
    }
}
