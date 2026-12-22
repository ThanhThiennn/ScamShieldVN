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
    data class Ready(val data: ReadBill) : OcrState
}

class BillOcrViewModel(application: Application) : AndroidViewModel(application) {
    private val reader = MlKitBillTextRecognizer(application.contentResolver)
    internal var state by mutableStateOf<OcrState>(OcrState.Idle)
        private set
    var fields by mutableStateOf(BillFields())
    var expected by mutableStateOf("")
    var confirmed by mutableStateOf("")
    var error by mutableStateOf("")

    private var reading: Job? = null

    fun read(uri: Uri) {
        reading?.cancel()
        state = OcrState.Loading
        confirmed = ""
        fields = BillFields()
        error = ""
        reading = viewModelScope.launch {
            state = try {
                val data = reader.read(uri)
                ensureActive()
                fields = data.bill.fields
                OcrState.Ready(data)
            } catch (e: CancellationException) {
                throw e
            } catch (_: Exception) {
                OcrState.Error
            }
        }
    }
}
