package vn.scamshield.feature.bill

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts.PickVisualMedia
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.semantics.*
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.compose.LifecycleResumeEffect
import java.time.LocalDateTime
import java.time.ZoneId
import vn.scamshield.core.components.*
import vn.scamshield.domain.*

@Composable
fun BillScreen(onCompare: (Long, Long?) -> Unit, ocr: BillOcrViewModel = viewModel()) {
    var transitioning by remember { mutableStateOf(false) }
    LifecycleResumeEffect(Unit) {
        transitioning = false
        onPauseOrDispose { }
    }
    val picker = rememberLauncherForActivityResult(PickVisualMedia()) { it?.let(ocr::read) }
    val state = ocr.state
    val data = (state as? OcrState.Ready)?.data
    val fields = ocr.fields
    fun compare(withoutAmount: Boolean) {
        if (transitioning) return
        val expected = BillAmounts.parse(ocr.expected)
        val actual = BillAmounts.parse(ocr.confirmed)
        when {
            expected == null -> ocr.error = "Số tiền dự kiến phải là số nguyên VND lớn hơn 0."
            !withoutAmount && actual == null -> ocr.error = "Kiểm tra lại số tiền trên ảnh."
            else -> {
                transitioning = true
                onCompare(expected, if (withoutAmount) null else actual)
            }
        }
    }
    Page {
        Hint("Ảnh được đọc trên máy. Lịch sử chỉ giữ số tiền và kết quả đối chiếu. Hãy kiểm tra số dư trong ứng dụng ngân hàng.")
        BillField("Số tiền dự kiến (VND)", ocr.expected, true) { ocr.expected = it; ocr.error = "" }
        OutlinedButton(
            { picker.launch(PickVisualMediaRequest(PickVisualMedia.ImageOnly)) },
            Modifier.fillMaxWidth().heightIn(min = 52.dp), enabled = state !is OcrState.Loading
        ) { Text(if (state is OcrState.Idle) "Chọn ảnh bill" else "Chọn ảnh khác") }
        if (state is OcrState.Loading) {
            LinearProgressIndicator(Modifier.fillMaxWidth())
            Text("Đang đọc ảnh…", Modifier.semantics { liveRegion = LiveRegionMode.Polite })
            TextButton(ocr::cancelRead) { Text("Hủy đọc ảnh") }
        }
        if (state is OcrState.TimedOut) Hint("Đọc ảnh quá lâu. Hãy chọn ảnh khác hoặc nhập thủ công số tiền trên ảnh.")
        if (state is OcrState.Error) Hint("Không đọc được ảnh. Hãy chọn ảnh tối đa 12 MiB có quyền đọc hoặc tự nhập. Lỗi đọc ảnh không cho biết giao dịch có thật hay không.")
        if (data != null) {
            Image(data.image.asImageBitmap(), "Biên lai đã chọn để đối chiếu", Modifier.fillMaxWidth().heightIn(max = 340.dp))
            val amounts = data.bill.amounts
            if (amounts.isEmpty()) Hint("Không nhận ra số tiền rõ ràng. Hãy đọc lại ảnh hoặc chọn ảnh khác.")
            else {
                if (amounts.size > 1) Hint("Ảnh có nhiều số tiền. Hãy loại trừ phí và số dư trước khi chọn.")
                Text("Chọn đúng số tiền chuyển khoản", Modifier.semantics { heading() }, style = MaterialTheme.typography.titleMedium)
                amounts.forEach { amount ->
                    OutlinedButton({ ocr.confirmed = amount.toString(); ocr.error = "" }, Modifier.fillMaxWidth()) {
                        Text(amount.asVnd())
                    }
                }
            }
        }
        if (data != null || state is OcrState.Error || state is OcrState.TimedOut) {
            val review = remember(fields, data) {
                BillParser.review(fields, LocalDateTime.now(ZoneId.of("Asia/Ho_Chi_Minh")), data?.editor == true)
            }
            BillField("Số tiền trên ảnh (VND)", ocr.confirmed, true) { ocr.confirmed = it; ocr.error = "" }
            val expected = BillAmounts.parse(ocr.expected)
            val actual = BillAmounts.parse(ocr.confirmed)
            if (expected != null && actual != null && expected != actual) {
                Hint("Số tiền lệch " + kotlin.math.abs(actual - expected).asVnd() + ". Kiểm tra lại hai ô trước khi xác nhận.")
            }
            Text("Kiểm tra và sửa thông tin", Modifier.semantics { heading() }, style = MaterialTheme.typography.titleLarge)
            BillField("Thời gian (giờ Việt Nam)", fields.time) { ocr.fields = fields.copy(time = it) }
            BillField("Mã giao dịch", fields.reference) { ocr.fields = fields.copy(reference = it) }
            BillField("Người nhận", fields.recipient) { ocr.fields = fields.copy(recipient = it) }
            BillField("Ngân hàng", fields.bank) { ocr.fields = fields.copy(bank = it) }
            if (review.uncertainties.isNotEmpty()) {
                Text("Thông tin cần đọc lại", style = MaterialTheme.typography.titleMedium)
                Text(review.uncertainties.joinToString("\n"))
            }
            review.discrepancies.forEach { Hint("Dấu hiệu cần đối chiếu • $it") }
            Hint("Không chấm điểm lừa đảo từ ảnh. Hãy kiểm tra giao dịch trong ứng dụng ngân hàng của chính bạn.")
            if (ocr.error.isNotEmpty()) Text(ocr.error, Modifier.semantics { liveRegion = LiveRegionMode.Polite },
                color = MaterialTheme.colorScheme.error)
            PrimaryButton("Xác nhận và đối chiếu") { compare(false) }
            if (ocr.confirmed.isBlank()) TextButton({ compare(true) }) { Text("Lưu là không đủ dữ liệu") }
        }
    }
}

@Composable
private fun BillField(label: String, value: String, money: Boolean = false, update: (String) -> Unit) {
    OutlinedTextField(value, { if (it.length <= (if (money) 48 else 100)) update(it) }, Modifier.fillMaxWidth(),
        label = { Text(label) }, singleLine = true, textStyle = MaterialTheme.typography.bodyLarge,
        keyboardOptions = KeyboardOptions(keyboardType = if (money) KeyboardType.Number else KeyboardType.Text,
            autoCorrectEnabled = false))
}

