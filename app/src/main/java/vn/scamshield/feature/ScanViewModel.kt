package vn.scamshield.feature

import androidx.compose.runtime.*
import androidx.compose.ui.text.input.TextFieldValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import vn.scamshield.domain.*

data class HistoryState(
    val rows: List<ScanResult> = emptyList(),
    val loading: Boolean = true,
    val failed: Boolean = false
)

class ScanViewModel(private val repository: HistoryRepository) : ViewModel() {
    private val highRisk = MutableSharedFlow<Unit>(extraBufferCapacity = 1)
    val highRiskEvents = highRisk.asSharedFlow()

    fun clearPrivateState() {
        edit(TextFieldValue(), false)
        edit(TextFieldValue(), true)
        messageQr = false
        urlQr = false
        selected = null
        urlReportTarget = null
        warning = null
    }

    private val engine = RuleEngine()
    private val writes = Mutex()
    private val retry = MutableStateFlow(0)
    @OptIn(ExperimentalCoroutinesApi::class)
    private fun observe(source: () -> Flow<Result<List<ScanResult>>>) = retry.transformLatest {
        emit(HistoryState())
        source().collect { result ->
            emit(HistoryState(result.getOrDefault(emptyList()), false, result.isFailure))
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000, 0), HistoryState())

    val history = observe(repository::observeHistory)
    val recent = observe(repository::observeRecent)

    fun reload() { retry.value++ }

    var message by mutableStateOf(TextFieldValue())
        private set
    var url by mutableStateOf(TextFieldValue())
        private set
    private var messageQr = false
    private var urlQr = false

    fun edit(value: TextFieldValue, isUrl: Boolean, fromQr: Boolean? = null) {
        if (isUrl) {
            urlQr = fromQr ?: (urlQr && url.text == value.text)
            url = value
        } else {
            messageQr = fromQr ?: (messageQr && message.text == value.text)
            message = value
        }
    }

    var selected by mutableStateOf<ScanResult?>(null)
        private set
    internal var urlReportTarget by mutableStateOf<UrlReportTarget?>(null)
        private set

    fun openHistory(scan: ScanResult) {
        urlReportTarget = null
        selected = scan
    }
    var warning by mutableStateOf<String?>(null)

    // Shared text and QR must be reviewed by the user before analysis.
    fun prepareDraft(text: String, isUrl: Boolean, fromQr: Boolean = false): Boolean {
        if (text.isBlank() || text.length > (if (isUrl) 4096 else 5000)) return false
        if (isUrl && runCatching { UrlRules.parse(text) }.isFailure) return false
        edit(TextFieldValue(text, androidx.compose.ui.text.TextRange(text.length)), isUrl, fromQr)
        return true
    }

    fun analyze(isUrl: Boolean): Boolean {
        val input = if (isUrl) url.text else message.text
        val result = if (isUrl) engine.analyzeUrl(input) else engine.analyzeText(input)
        val scan = result.getOrNull()?.copy(fromQr = if (isUrl) urlQr else messageQr) ?: return false
        record(scan, if (isUrl) UrlReportTarget.from(input.trim()) else null)
        if (FamilyPolicy.shouldNotify(scan.level, scan.type)) highRisk.tryEmit(Unit)
        return true
    }

    fun checkBill(expected: Long, actual: Long?) {
        val bill = BillAmounts.checkBill(BillInput(expected, actual)).getOrThrow()
        record(ScanResult(
            id = java.util.UUID.randomUUID().toString(),
            type = ScanType.BILL,
            score = null,
            level = Level.UNKNOWN,
            signals = emptyList(),
            advice = "Kiểm tra số dư và lịch sử giao dịch trong ứng dụng ngân hàng.",
            status = if (bill.status == BillStatus.INSUFFICIENT_DATA) Status.PARTIAL else Status.COMPLETE,
            createdAt = System.currentTimeMillis(),
            bill = bill
        ))
    }

    private fun record(scan: ScanResult, target: UrlReportTarget? = null) {
        urlReportTarget = target
        selected = scan
        viewModelScope.launch {
            writes.withLock {
                if (repository.saveScan(scan).isFailure) warning = "Không lưu được kết quả vào lịch sử."
            }
        }
    }

    fun remove(id: String?) {
        viewModelScope.launch {
            writes.withLock {
                val result = if (id == null) repository.clearHistory() else repository.deleteScan(id)
                if (result.isFailure) warning = "Không xóa được lịch sử. Vui lòng thử lại."
                else if (id == null || selected?.id == id) {
                    selected = null
                    urlReportTarget = null
                }
            }
        }
    }
}
