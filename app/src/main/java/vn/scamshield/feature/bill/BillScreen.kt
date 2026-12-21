package vn.scamshield.feature.bill

import android.app.Application
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts.PickVisualMedia
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.compose.viewModel
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.text.TextRecognition
import com.google.mlkit.vision.text.latin.TextRecognizerOptions
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext
import vn.scamshield.core.components.*
import vn.scamshield.domain.BillAmounts

class BillOcrViewModel(application: Application) : AndroidViewModel(application) {
    var reading by mutableStateOf(false)
        private set
    var hasImage by mutableStateOf(false)
        private set
    var suggestions by mutableStateOf(emptyList<Long>())
        private set
    var message by mutableStateOf("")
        private set

    fun read(uri: Uri) {
        if (reading) return
        reading = true
        hasImage = true
        message = ""
        suggestions = emptyList()
        viewModelScope.launch {
            try {
                val context = getApplication<Application>()
                val image = withContext(Dispatchers.IO) { InputImage.fromFilePath(context, uri) }
                TextRecognition.getClient(TextRecognizerOptions.DEFAULT_OPTIONS).use { recognizer ->
                    val result = recognizer.process(image).await()
                    suggestions = BillAmounts.suggestions(result.text)
                }
                if (suggestions.isEmpty()) {
                    message = "Không tìm thấy số tiền rõ ràng. Hãy chọn ảnh rõ hơn hoặc nhập số tiền từ ảnh."
                }
            } catch (e: CancellationException) {
                throw e
            } catch (_: Exception) {
                message = "Không đọc được ảnh. Hãy chọn ảnh khác hoặc nhập số tiền từ ảnh nếu đọc được."
            } finally {
                reading = false
            }
        }
    }
}

@Composable
fun BillScreen(onCompare: (Long, Long?) -> Unit, ocr: BillOcrViewModel = viewModel()) {
    var expected by rememberSaveable { mutableStateOf("") }
    var confirmed by rememberSaveable { mutableStateOf("") }
    var error by rememberSaveable { mutableStateOf("") }
    val picker = rememberLauncherForActivityResult(PickVisualMedia()) { uri ->
        if (uri != null) {
            confirmed = ""
            error = ""
            ocr.read(uri)
        }
    }
    fun compare(withoutAmount: Boolean) {
        val expectedAmount = BillAmounts.parse(expected)
        val actualAmount = BillAmounts.parse(confirmed)
        error = when {
            expectedAmount == null -> "Số tiền dự kiến phải là số nguyên VND lớn hơn 0."
            !withoutAmount && actualAmount == null -> "Nhập số tiền từ ảnh bằng số nguyên VND lớn hơn 0."
            else -> ""
        }
        if (expectedAmount != null && error.isEmpty()) {
            onCompare(expectedAmount, if (withoutAmount) null else actualAmount)
        }
    }

    Page {
        Hint("Đối chiếu số tiền trên ảnh với số tiền bạn dự kiến. Hãy tự kiểm tra lại số tiền OCR đọc được.")
        OutlinedTextField(expected, { expected = it; error = "" }, Modifier.fillMaxWidth(),
            label = { Text("Số tiền dự kiến (VND)") }, singleLine = true,
            supportingText = { Text("Ví dụ 100000 hoặc 100.000") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number))
        OutlinedButton(
            onClick = { picker.launch(PickVisualMediaRequest(PickVisualMedia.ImageOnly)) },
            modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp),
            enabled = !ocr.reading
        ) { Text(if (ocr.hasImage) "Chọn ảnh khác" else "Chọn ảnh bill") }
        if (ocr.reading) {
            LinearProgressIndicator(Modifier.fillMaxWidth())
            Text("Đang đọc ảnh…")
        }
        if (ocr.hasImage && !ocr.reading) {
            if (ocr.message.isNotEmpty()) Text(ocr.message)
            if (ocr.suggestions.isNotEmpty()) {
                Text("Số tiền OCR gợi ý", style = MaterialTheme.typography.titleMedium)
                for (amount in ocr.suggestions) {
                    OutlinedButton({
                        confirmed = amount.toString()
                        error = ""
                    }, Modifier.fillMaxWidth()) { Text(amount.asVnd()) }
                }
            }
            OutlinedTextField(confirmed, { confirmed = it; error = "" }, Modifier.fillMaxWidth(),
                label = { Text("Số tiền trên ảnh (VND)") }, singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number))
            if (error.isNotEmpty()) Text(error, color = MaterialTheme.colorScheme.error)
            PrimaryButton("Xác nhận và đối chiếu") { compare(withoutAmount = false) }
            if (confirmed.isBlank()) {
                TextButton({ compare(withoutAmount = true) }) { Text("Lưu là không đủ dữ liệu") }
            }
        }
    }
}

