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
import androidx.compose.ui.semantics.*
import androidx.compose.ui.text.style.TextAlign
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
    var tooLong by remember(value.text) { mutableStateOf(false) }
    val clipboard = LocalClipboard.current
    val scope = rememberCoroutineScope()
    var clipboardError by remember { mutableStateOf(false) }
    val update: (TextFieldValue) -> Unit = {
        clipboardError = false
        tooLong = it.text.length > (if (isUrl) 4096 else ScanInput.MAX_TEXT_LENGTH)
        error = false
        if (!tooLong) vm.edit(it, isUrl)
    }
    fun replace(text: String) = update(TextFieldValue(text, TextRange(text.length)))
    Page {
        Text(if (isUrl) "Kiểm tra URL" else "Kiểm tra tin nhắn", style = MaterialTheme.typography.headlineSmall)
        Text(if (isUrl) "Nhập tên miền hoặc URL HTTP(S). Nếu thiếu giao thức, ứng dụng giả định HTTPS." else "Dán nội dung cần phân tích.")
        OutlinedTextField(
            value, update, Modifier.fillMaxWidth(), singleLine = isUrl, minLines = if (isUrl) 1 else 6,
            maxLines = if (isUrl) 1 else 10, shape = MaterialTheme.shapes.medium,
            label = { Text(if (isUrl) "URL" else "Nội dung") },
            isError = error || tooLong,
            supportingText = {
                val address = value.text
                val analysis by key(isUrl, address) {
                    produceState<UrlAnalysis?>(null) {
                        if (isUrl && address.length in 1..4096) {
                            kotlinx.coroutines.delay(160)
                            this.value = kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.Default) {
                                UrlRules.inspect(address)
                            }
                        }
                    }
                }
                val host = analysis as? UrlAnalysis.Parsed
                if (!tooLong && !error && host != null) Column { HostPreview(host) }
                else Text(when {
                    tooLong -> "Nội dung quá dài nên chưa được áp dụng. Hãy sửa hoặc xóa nội dung hiện tại."
                    error && analysis is UrlAnalysis.Blocked -> (analysis as UrlAnalysis.Blocked).reasonForUser()
                    error && isUrl -> "Cần URL HTTP(S) hợp lệ, tối đa 4.096 ký tự."
                    error -> "Cần nhập từ 1 đến 5.000 ký tự."
                    !isUrl -> "${value.text.length} / 5.000"
                    else -> "Tên miền chưa xác định"
                })
            }
        )
        if (clipboardError) Text("Không đọc được văn bản từ bộ nhớ tạm.", color = MaterialTheme.colorScheme.error)
        FlowRow {
            TextButton({
                scope.launch {
                    val text = try {
                        clipboard.getClipEntry()?.clipData?.let { if (it.itemCount > 0) it.getItemAt(0).text?.toString() else null }
                    } catch (_: SecurityException) { null }
                    if (text.isNullOrBlank()) clipboardError = true else replace(text)
                }
            }) { Text("Dán") }
            TextButton({ replace(if (isUrl) "http://vietbank-login.example"
                else "Bạn đã trúng thưởng 5 triệu đồng! Gửi mã OTP ngay để nhận quà.") }) { Text("Dùng mẫu") }
            TextButton({ replace("") }) { Text("Xóa") }
        }
        PrimaryButton(if (analyzing) "Đang phân tích…" else "Phân tích", enabled = !analyzing && !tooLong) {
            if (value.text.isBlank()) error = true
            else if (!analyzing) {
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
    val (bg, fg) = when (result.level) {
        Level.HIGH -> Color(0xFFFEE4E4) to Color(0xFFA9232D)
        Level.SUSPICIOUS -> Color(0xFFFFEFCC) to Color(0xFF834500)
        Level.LOW -> MaterialTheme.colorScheme.secondaryContainer to MaterialTheme.colorScheme.onSecondaryContainer
        Level.UNKNOWN -> Color.LightGray to Color.Black
    }
    Surface(shape = MaterialTheme.shapes.large, color = bg, contentColor = fg) {
        Column(Modifier.fillMaxWidth().padding(20.dp).semantics(mergeDescendants = true) {
            liveRegion = LiveRegionMode.Polite
        }, horizontalAlignment = Alignment.CenterHorizontally) {
            Icon(if (result.signals.isEmpty()) Icons.Default.Shield else Icons.Default.Warning, null)
            Text(riskLabel(result), style = MaterialTheme.typography.titleLarge, textAlign = TextAlign.Center)
            Text("${result.score ?: "—"} / 100", style = MaterialTheme.typography.headlineLarge)
            Text("Điểm rủi ro")
        }
    }
}

@Composable
fun ResultScreen(result: ScanResult?, go: (Screen) -> Unit, verifiedUid: String? = null, urlReports: @Composable () -> Unit = {}) {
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
                Text("Điểm dựa trên các dấu hiệu, tối đa 100. Điểm thấp vẫn có thể bỏ sót rủi ro.")
                if (result.type == ScanType.URL) {
                    Text("Ứng dụng chỉ phân tích địa chỉ, chưa kiểm chứng nội dung trang đích.")
                }
                ShieldCard {
                    Text("Dấu hiệu (${result.signals.size})", Modifier.semantics { heading() }, style = MaterialTheme.typography.titleMedium)
                    if (result.signals.isEmpty()) Text("Không có dấu hiệu nào khớp với bộ luật hiện tại.")
                    result.signals.forEach {
                        HorizontalDivider()
                        Row {
                            Text("${it.id} · ${it.description}", Modifier.weight(1f))
                            Text("+${it.points}", color = MaterialTheme.colorScheme.primary)
                        }
                    }
                }
                Hint(result.advice)
                urlReports()
                key(result.id, result.score, verifiedUid) { GeminiExplanationCard(result, verifiedUid) }
                if (vn.scamshield.BuildConfig.FIRESTORE_ENABLED) {
                    TextButton({ go(Screen.Community) }) { Text("Báo cáo cộng đồng") }
                }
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
                val info = remember(uri) { UrlRules.inspect(uri.toString()) as? UrlAnalysis.Parsed }
                info?.let { HostPreview(it) }
                Text("Không phát hiện dấu hiệu trong chuỗi địa chỉ — chưa kiểm chứng nội dung trang đích.")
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
                        val pm = context.packageManager
                        val flags = android.content.pm.PackageManager.MATCH_DEFAULT_ONLY or
                            android.content.pm.PackageManager.GET_RESOLVED_FILTER
                        val browsers = pm.queryIntentActivities(intent, flags)
                            .filter { it.filter?.countDataAuthorities() == 0 }
                        val preferred = pm.resolveActivity(intent, android.content.pm.PackageManager.MATCH_DEFAULT_ONLY)
                        val browser = browsers.firstOrNull { it.activityInfo.packageName == preferred?.activityInfo?.packageName }
                            ?: browsers.singleOrNull() ?: throw android.content.ActivityNotFoundException()
                        context.startActivity(intent.setClassName(browser.activityInfo.packageName, browser.activityInfo.name))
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
internal fun FamilyAlertConfirmation(retry: Boolean, onConfirm: () -> Unit) {
    var confirm by remember { mutableStateOf(false) }
    Hint(if (retry) "Cảnh báo cho lượt này chưa được gửi. Bạn có thể thử lại khi ứng dụng sẵn sàng."
        else "Báo cáo cộng đồng đưa kết quả lên mức nguy hiểm. Bạn có thể xác nhận để gửi cảnh báo cho người thân.")
    OutlinedButton(onClick = { confirm = true }) {
        Text(if (retry) "Thử gửi lại cảnh báo" else "Cảnh báo người thân")
    }
    if (confirm) AlertDialog(
        onDismissRequest = { confirm = false },
        title = { Text("Gửi cảnh báo cho người thân?") },
        text = { Text("Chỉ gửi cảnh báo chung đến người thân đã đồng ý. Nội dung kiểm tra không được gửi kèm.") },
        dismissButton = { TextButton({ confirm = false }) { Text("Hủy") } },
        confirmButton = {
            TextButton({
                confirm = false
                onConfirm()
            }) { Text("Gửi cảnh báo") }
        }
    )
}
