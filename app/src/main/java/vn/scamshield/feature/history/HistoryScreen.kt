package vn.scamshield.feature.history

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import vn.scamshield.core.components.*
import vn.scamshield.domain.*
import vn.scamshield.feature.HistoryState
import vn.scamshield.feature.bill.label
import vn.scamshield.feature.home.EmptyHistory

private val formatter = DateTimeFormatter.ofPattern("HH:mm:ss · dd/MM/yyyy")
fun ScanResult.timeLabel(): String = Instant.ofEpochMilli(createdAt).atZone(ZoneId.systemDefault()).format(formatter)
fun ScanResult.title(): String {
    val label = when (type) {
        ScanType.MESSAGE -> "Tin nhắn"
        ScanType.URL -> "URL"
        ScanType.BILL -> "Bill"
    }
    return if (fromQr) "QR · $label" else label
}

private enum class Kind(val label: String) {
    ALL("Mọi loại"), TEXT("Tin nhắn"), URL("URL"), QR("QR"), BILL("Bill");
    fun filter(level: Level?) = vn.scamshield.domain.HistoryQuery(
        type = when (this) {
            TEXT -> ScanType.MESSAGE
            URL -> ScanType.URL
            BILL -> ScanType.BILL
            else -> null
        },
        qr = when (this) { QR -> true; TEXT, URL -> false; else -> null },
        level = level
    )
}
private val levels = mapOf(
    null to "Mọi mức", Level.LOW to "Thấp", Level.SUSPICIOUS to "Đáng ngờ",
    Level.HIGH to "Nguy hiểm", Level.UNKNOWN to "Chưa rõ"
)

@Composable
private fun <T> Picker(current: T, choices: Map<T, String>, modifier: Modifier, onSelect: (T) -> Unit) {
    var expanded by remember { mutableStateOf(false) }
    Box(modifier) {
        OutlinedButton({ expanded = true }, Modifier.fillMaxWidth().heightIn(min = 48.dp),
            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 6.dp)) {
            Text(choices.getValue(current), Modifier.weight(1f, fill = false))
            Icon(Icons.Default.ArrowDropDown, null)
        }
        DropdownMenu(expanded, { expanded = false }) {
            choices.forEach { (key, label) ->
                DropdownMenuItem(text = { Text(label) }, onClick = { expanded = false; onSelect(key) })
            }
        }
    }
}

@Composable
fun HistoryRow(scan: ScanResult, open: (ScanResult) -> Unit, remove: (() -> Unit)? = null) {
    val (bg, fg) = when (scan.level) {
        Level.HIGH -> Color(0xFFFEE4E4) to Color(0xFFA9232D)
        Level.SUSPICIOUS -> Color(0xFFFFEFCC) to Color(0xFF834500)
        Level.LOW -> Color(0xFFD9F3EF) to Color(0xFF075F59)
        Level.UNKNOWN -> Color.LightGray to Color.Black
    }
    ShieldCard({ open(scan) }) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text(scan.title(), style = MaterialTheme.typography.titleMedium)
                Text(scan.timeLabel(), style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            if (remove != null) IconButton(remove) {
                Icon(Icons.Default.DeleteOutline, "Xóa lượt quét", tint = MaterialTheme.colorScheme.error)
            }
        }
        Surface(shape = MaterialTheme.shapes.medium, color = bg, contentColor = fg) {
            Row(Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                Icon(if (scan.level == Level.LOW) Icons.Default.Shield else Icons.Default.Warning,
                    null, Modifier.size(18.dp))
                val label = if (scan.type == ScanType.BILL) {
                    scan.bill?.status?.label() ?: "Không đủ dữ liệu"
                } else {
                    levels.getValue(scan.level) + (scan.score?.let { " · $it/100" } ?: "")
                }
                Text(label,
                    style = MaterialTheme.typography.labelLarge)
            }
        }
    }
}

@Composable
fun HistoryScreen(state: HistoryState, guest: Boolean, open: (ScanResult) -> Unit,
                  remove: (String?) -> Unit, retry: () -> Unit,
                  select: (vn.scamshield.domain.HistoryQuery) -> Unit) {
    val q = state.query
    val level = q.level
    val kind = Kind.entries.first { it.filter(level) == q.copy(page = 0) }
    var pending by remember { mutableStateOf<ScanResult?>(null) }
    var clear by remember { mutableStateOf(false) }
    val visible = state.rows
    val profile = if (guest) "khách" else "tài khoản này"
    LazyColumn(Modifier.fillMaxSize(), contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)) {
        item {
            Text(if (guest) "Lịch sử khách" else "Lịch sử của bạn", style = MaterialTheme.typography.titleLarge)
            Text(if (guest) "Lịch sử dùng chung trên bản cài này. Có lưu số tiền đối chiếu, không lưu ảnh hoặc nội dung gốc."
                else "Chỉ lưu trên thiết bị này, gồm cả số tiền đối chiếu. Không lưu ảnh hoặc nội dung gốc.",
                style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        when {
            state.loading -> item { LinearProgressIndicator(Modifier.fillMaxWidth()) }
            state.failed -> item {
                Hint("Chưa đọc được lịch sử trên thiết bị.")
                TextButton(retry) { Text("Thử lại") }
            }
            state.rows.isEmpty() && kind == Kind.ALL && level == null -> item { EmptyHistory() }
            else -> {
                item {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Picker(kind, Kind.entries.associateWith { it.label }, Modifier.weight(1f)) { select(it.filter(level)) }
                        Picker(level, levels, Modifier.weight(1f)) { select(kind.filter(it)) }
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("Trang ${q.page + 1} · ${visible.size} lượt", Modifier.weight(1f))
                        TextButton({ clear = true }) { Text("Xóa tất cả", color = MaterialTheme.colorScheme.error) }
                    }
                }
                if (q.page > 0 || state.more) item {
                    Row {
                        TextButton({ select(q.copy(page = q.page - 1)) }, enabled = q.page > 0) { Text("Trang trước") }
                        TextButton({ select(q.copy(page = q.page + 1)) }, enabled = state.more) { Text("Trang sau") }
                    }
                }
                if (visible.isEmpty()) item { Hint("Không có lượt quét phù hợp.") }
                if (kind != Kind.ALL || level != null) item {
                    TextButton({ select(Kind.ALL.filter(null)) }) { Text("Đặt lại bộ lọc") }
                }
                items(visible, key = { it.id }) { scan ->
                    HistoryRow(scan, open) { pending = scan }
                }
            }
        }
    }
    val target = pending
    if (clear || target != null) {
        fun cancel() { clear = false; pending = null }
        AlertDialog(onDismissRequest = ::cancel,
            title = { Text(if (clear) "Xóa toàn bộ lịch sử?" else "Xóa lượt quét?") },
            text = {
                Text(if (target == null)
                    "Xóa mọi trang lịch sử của $profile trên máy, kể cả những lượt ngoài bộ lọc. Không thể hoàn tác."
                else "${target.title()} · ${target.timeLabel()}. Không thể hoàn tác.")
            },
            dismissButton = { TextButton(::cancel) { Text("Hủy") } },
            confirmButton = {
                TextButton({ remove(target?.id); cancel() }) { Text("Xóa", color = MaterialTheme.colorScheme.error) }
            })
    }
}
