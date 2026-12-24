package vn.scamshield.feature.qr

import android.app.Application
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.google.mlkit.vision.barcode.BarcodeScannerOptions
import com.google.mlkit.vision.barcode.BarcodeScanning
import com.google.mlkit.vision.barcode.common.Barcode
import com.google.mlkit.vision.common.InputImage
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.tasks.await
import vn.scamshield.data.ocr.BoundedImageReader

internal data class QrState(
    val loading: Boolean = false,
    val codes: List<String> = emptyList(),
    val error: String? = null
)

internal class QrPhotoViewModel(app: Application) : AndroidViewModel(app) {
    private val reader = BoundedImageReader { requireNotNull(app.contentResolver.openInputStream(it)) }
    private val mutable = MutableStateFlow(QrState())
    val state = mutable.asStateFlow()
    private var work: Job? = null

    fun reset() {
        work?.cancel()
        mutable.value = QrState()
    }

    fun accept(values: List<String>) {
        work?.cancel()
        val codes = values.filter { it.isNotBlank() }.distinct()
        mutable.value = if (codes.isEmpty()) QrState(error = "Không tìm thấy mã QR có nội dung.")
            else QrState(codes = codes)
    }

    fun read(uri: Uri) {
        work?.cancel()
        mutable.value = QrState(loading = true)
        work = viewModelScope.launch {
            try {
                val values = withTimeout(15_000) { scanImage(reader, uri) }
                ensureActive()
                work = null
                accept(values)
            } catch (_: TimeoutCancellationException) {
                if (isActive) mutable.value = QrState(error = "Đọc ảnh quá lâu. Hãy chọn ảnh khác.")
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                if (isActive) mutable.value = QrState(error = if (e is SecurityException)
                    "Không còn quyền đọc ảnh. Hãy chọn lại." else "Ảnh lỗi hoặc quá lớn. Hãy chọn ảnh khác (tối đa 12 MiB).")
            }
        }
    }
}

internal suspend fun scanImage(reader: BoundedImageReader, uri: Uri): List<String> = withContext(Dispatchers.IO) {
    val bitmap = reader.decode(uri, pixelLimit = 4_500_000).first
    var handedOff = false
    try {
        ensureActive()
        val options = BarcodeScannerOptions.Builder().setBarcodeFormats(Barcode.FORMAT_QR_CODE).build()
        val client = BarcodeScanning.getClient(options)
        try {
            val task = client.process(InputImage.fromBitmap(bitmap, 0))
            // Cancellation of await does not stop native inference.
            task.addOnCompleteListener {
                bitmap.recycle()
                client.close()
            }
            handedOff = true
            task.await().mapNotNull { it.rawValue }
        } finally {
            if (!handedOff) client.close()
        }
    } finally {
        if (!handedOff) bitmap.recycle()
    }
}
