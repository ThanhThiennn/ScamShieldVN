package vn.scamshield.feature.scan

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
import androidx.compose.ui.unit.dp
import vn.scamshield.core.navigation.*
import vn.scamshield.core.theme.*
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.platform.LocalClipboard
import androidx.compose.ui.platform.LocalContext
import kotlinx.coroutines.launch
import vn.scamshield.core.components.*
import vn.scamshield.domain.*
import vn.scamshield.feature.ScanViewModel
import vn.scamshield.feature.bill.BillResultCard
import vn.scamshield.feature.history.title
import vn.scamshield.feature.history.timeLabel

@Composable
fun InputScreen(vm: ScanViewModel, isUrl: Boolean, showResult: () -> Unit) {
    val value = if (isUrl) vm.url else vm.message
    var analyzing by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf(false) }
    val clipboard = LocalClipboard.current
    val scope = rememberCoroutineScope()
    var clipboardError by remember { mutableStateOf(false) }
    val update: (TextFieldValue) -> Unit = {
        clipboardError = false
        error = false
        vm.edit(it, isUrl)
    }
    fun replace(text: String) = update(TextFieldValue(text, TextRange(text.length)))
    Page {
        Text(if (isUrl) "Kiểm tra URL" else "Kiểm tra tin nhắn", style = MaterialTheme.typography.headlineSmall)
        Text(if (isUrl) "Nhập tên miền hoặc URL HTTP(S). Nếu thiếu giao thức, ứng dụng giả định HTTPS." else "Dán nội dung cần phân tích.")
        OutlinedTextField(
            value, update, Modifier.fillMaxWidth(), singleLine = isUrl, minLines = if (isUrl) 1 else 6,
            maxLines = if (isUrl) 1 else 10, shape = MaterialTheme.shapes.medium,
            label = { Text(if (isUrl) "URL" else "Nội dung") },
            isError = error,
            supportingText = {
                val host = if (isUrl) runCatching { UrlRules.parse(value.text).host }.getOrNull() else null
                Text(when {
                    error && isUrl -> "URL HTTP(S) không hợp lệ."
                    error -> "Cần nhập từ 1 đến 5.000 ký tự."
                    !isUrl -> "${value.text.length} / 5.000"
                    else -> "Tên miền: ${host ?: "—"}"
                })
            }
        )
        if (clipboardError) Text("Bộ nhớ tạm chưa có văn bản.", color = MaterialTheme.colorScheme.error)
        Row {
            TextButton({
                scope.launch {
                    val text = clipboard.getClipEntry()?.clipData?.let { if (it.itemCount > 0) it.getItemAt(0).text?.toString() else null }
                    if (text.isNullOrBlank()) clipboardError = true else replace(text)
                }
            }) { Text("Dán") }
            TextButton({ replace(if (isUrl) "http://vietbank-login.example"
                else "Bạn đã trúng thưởng 5 triệu đồng! Gửi mã OTP ngay để nhận quà.") }) { Text("Dùng mẫu") }
            TextButton({ replace("") }) { Text("Xóa") }
        }
        PrimaryButton("Phân tích") {
            if (!analyzing) {
                analyzing = true
                scope.launch {
                    try {
                        if (vm.analyze(isUrl)) showResult() else error = true
                    } finally { analyzing = false }
                }
            }
        }
        if (analyzing) LinearProgressIndicator(Modifier.fillMaxWidth())
        Hint(if (isUrl) "Ứng dụng chỉ đọc địa chỉ và không mở liên kết."
            else "Ứng dụng phân tích trên thiết bị. Không nhập mã OTP thật.")
    }
}

@Composable
fun RiskBadge(result: ScanResult) {
    val (label, bg, fg) = when (result.level) {
        Level.HIGH -> Triple("Nguy hiểm", Color(0xFFFEE4E4), Color(0xFFA9232D))
        Level.SUSPICIOUS -> Triple("Đáng ngờ", Color(0xFFFFEFCC), Color(0xFF834500))
        Level.LOW -> Triple("Chưa phát hiện bất thường", Color(0xFFD9F3EF), Color(0xFF075F59))
        Level.UNKNOWN -> Triple("Chưa đủ dữ liệu", Color.LightGray, Color.Black)
    }
    Surface(shape = MaterialTheme.shapes.large, color = bg, contentColor = fg) {
        Column(Modifier.fillMaxWidth().padding(20.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Icon(if (result.level == Level.LOW) Icons.Default.Shield else Icons.Default.Warning, null)
            Text(label, style = MaterialTheme.typography.titleLarge)
            Text("${result.score ?: "—"} / 100", style = MaterialTheme.typography.headlineLarge)
            Text("Điểm rủi ro")
        }
    }
}

@Composable
fun ResultScreen(result: ScanResult?, go: (Screen) -> Unit, urlReports: @Composable () -> Unit = {}) {
    Page {
        if (result == null) {
            Hint("Kết quả của phiên trước không còn trong bộ nhớ. Hãy kiểm tra lại.")
        } else {
            Text("${result.title()} · ${result.timeLabel()}", style = MaterialTheme.typography.titleMedium)
            val bill = result.bill
            if (result.type == ScanType.BILL) {
                if (bill != null) BillResultCard(bill) else Hint("Không đủ dữ liệu đối chiếu.")
                Hint("Kết quả chỉ đối chiếu số tiền trên ảnh. " + result.advice)
            } else {
                RiskBadge(result)
                Text("Điểm rủi ro được tính bằng bộ luật trên máy.")
                ShieldCard {
                    Text("Dấu hiệu (${result.signals.size})", style = MaterialTheme.typography.titleMedium)
                    result.signals.forEach {
                        HorizontalDivider()
                        Row {
                            Text(it.description, Modifier.weight(1f))
                            Text("+${it.points}", color = MaterialTheme.colorScheme.primary)
                        }
                    }
                }
                Hint(result.advice + " Điểm thấp không đảm bảo an toàn.")
                urlReports()
                key(result.id, result.score) { GeminiExplanationCard(result) }
                TextButton({ go(Screen.Community) }) { Text("Báo cáo cộng đồng") }
            }
        }
        PrimaryButton("Về trang chủ") { go(Screen.Home) }
    }
}

@Composable
internal fun QrWebAction(uri: java.net.URI, onConfirm: ((java.net.URI) -> Unit) -> Unit) {
    val context = LocalContext.current
    var confirm by remember(uri) { mutableStateOf(false) }
    var failed by remember(uri) { mutableStateOf(false) }
    OutlinedButton(onClick = { confirm = true }) { Text("Xem địa chỉ trước khi mở") }
    if (failed) Hint("Thiết bị không mở được liên kết.")
    if (confirm) AlertDialog(
        onDismissRequest = { confirm = false },
        title = { Text("Mở bên ngoài ScamShield?") },
        text = {
            Column(Modifier.verticalScroll(rememberScrollState())) {
                Text("Máy chủ: ${uri.host}")
                Text("Trang này có thể chưa được xác minh. Chỉ tiếp tục nếu bạn tin nguồn QR.")
                Text(uri.toASCIIString())
            }
        },
        dismissButton = { TextButton({ confirm = false }) { Text("Hủy") } },
        confirmButton = {
            TextButton({
                confirm = false
                onConfirm { destination ->
                    val intent = android.content.Intent(android.content.Intent.ACTION_VIEW,
                        android.net.Uri.parse(destination.toASCIIString())).addCategory(android.content.Intent.CATEGORY_BROWSABLE)
                    failed = try {
                        context.startActivity(intent)
                        false
                    } catch (_: android.content.ActivityNotFoundException) {
                        true
                    } catch (_: SecurityException) {
                        true
                    }
                }
            }) { Text("Mở liên kết") }
        }
    )
}

@Composable
internal fun FamilyAlertConfirmation(onConfirm: () -> Unit) {
    var confirm by remember { mutableStateOf(false) }
    Hint("Báo cáo cộng đồng đưa kết quả lên mức nguy hiểm. Bạn có thể xác nhận để gửi cảnh báo cho người thân.")
    OutlinedButton(onClick = { confirm = true }) { Text("Cảnh báo người thân") }
    if (confirm) AlertDialog(
        onDismissRequest = { confirm = false },
        title = { Text("Gửi cảnh báo cho người thân?") },
        text = { Text("Cảnh báo dựa trên kết quả phân tích và báo cáo cộng đồng chưa được xác minh.") },
        dismissButton = { TextButton({ confirm = false }) { Text("Hủy") } },
        confirmButton = {
            TextButton({
                confirm = false
                onConfirm()
            }) { Text("Gửi cảnh báo") }
        }
    )
}
