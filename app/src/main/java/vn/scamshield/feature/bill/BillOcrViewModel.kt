package vn.scamshield.feature.bill

import android.app.Application
import android.net.Uri
import androidx.compose.runtime.*
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.*
import vn.scamshield.data.ocr.MlKitBillTextRecognizer
import vn.scamshield.data.ocr.ReadBill
import vn.scamshield.domain.*

internal sealed interface OcrState {
    data object Idle : OcrState
    data object Loading : OcrState
    data object Error : OcrState
    data object TimedOut : OcrState
    data class Ready(val data: ReadBill) : OcrState
}

// An outer cancellation (leaving the screen or replacing the image) must propagate.
internal suspend fun <T : Any> awaitBillRead(read: suspend () -> T): T? =
    withTimeoutOrNull(60_000) { read() }

class BillOcrViewModel(application: Application) : AndroidViewModel(application) {
    private val reader = MlKitBillTextRecognizer(application.contentResolver)
    internal var state by mutableStateOf<OcrState>(OcrState.Idle)
        private set
    var fields by mutableStateOf(BillFields())
    var expected by mutableStateOf("")
    var confirmed by mutableStateOf("")
    var error by mutableStateOf("")

    private var reading: Job? = null

    fun cancelRead() {
        if (state != OcrState.Loading) return
        reading?.cancel()
        state = OcrState.Idle
    }

    fun read(uri: Uri) {
        reading?.cancel()
        state = OcrState.Loading
        confirmed = ""
        fields = BillFields()
        error = ""
        reading = viewModelScope.launch {
            state = try {
                val data = awaitBillRead { reader.read(uri) }
                ensureActive()
                if (data == null) OcrState.TimedOut else {
                    fields = data.bill.fields
                    OcrState.Ready(data)
                }
            } catch (e: CancellationException) {
                throw e
            } catch (_: Exception) {
                ensureActive()
                OcrState.Error
            }
        }
    }
}
