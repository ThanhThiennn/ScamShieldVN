package vn.scamshield.feature

import androidx.compose.runtime.*
import androidx.compose.ui.text.input.TextFieldValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import java.net.URI
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import vn.scamshield.domain.*

data class HistoryState(
    val rows: List<ScanResult> = emptyList(),
    val loading: Boolean = true,
    val failed: Boolean = false,
    val query: HistoryQuery = HistoryQuery(),
    val more: Boolean = false
)

class ScanViewModel(private val repository: HistoryRepository) : ViewModel() {
    private val highRisk = MutableSharedFlow<Unit>(extraBufferCapacity = 1)
    val highRiskEvents = highRisk.asSharedFlow()

    fun clearPrivateState() {
        edit(TextFieldValue(), false)
        edit(TextFieldValue(), true)
        messageQr = false
        urlQr = false
        showResult(null)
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

    private val query = MutableStateFlow(HistoryQuery())
    fun selectPage(value: HistoryQuery) { query.value = value }

    @OptIn(ExperimentalCoroutinesApi::class)
    val history = combine(query, retry) { q, _ -> q }.transformLatest { q ->
        emit(HistoryState(query = q))
        repository.observeHistory(q).collect { result ->
            val rows = result.getOrDefault(emptyList())
            if (result.isSuccess && rows.isEmpty() && q.page > 0) {
                query.compareAndSet(q, q.copy(page = 0))
            } else {
                emit(HistoryState(rows.take(HISTORY_PAGE), false, result.isFailure, q, rows.size > HISTORY_PAGE))
            }
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000, 0), HistoryState())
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
    internal var reportTargets by mutableStateOf<List<UrlReportTarget>>(emptyList())
        private set
    internal var checkedVotes by mutableStateOf<Int?>(null)
        private set
    private var communityLookup by mutableStateOf<Any?>(null)
    internal val checkingCommunity get() = communityLookup != null
    internal var familyAlertConfirmationId by mutableStateOf<String?>(null)
        private set
    internal var familyAlertRetry by mutableStateOf(false)
        private set
    private var analyzedQrDestination by mutableStateOf<URI?>(null)

    internal fun qrDestination(resultId: String): URI? {
        val result = selected ?: return null
        return analyzedQrDestination.takeIf {
            result.id == resultId && result.score == 0 && !checkingCommunity
        }
    }

    internal fun openQrLink(resultId: String, previewed: URI, open: (URI) -> Unit) {
        val destination = qrDestination(resultId)
        if (destination != null && destination == previewed) open(destination)
    }

    fun openHistory(scan: ScanResult) = showResult(scan)
    var warning by mutableStateOf<String?>(null)

    // Shared text and QR must be reviewed by the user before analysis.
    fun prepareDraft(text: String, isUrl: Boolean, fromQr: Boolean = false): Boolean {
        if (text.isBlank() || text.length > (if (isUrl) 4096 else 5000)) return false
        if (isUrl && runCatching { UrlRules.parse(text) }.isFailure) return false
        edit(TextFieldValue(text, androidx.compose.ui.text.TextRange(text.length)), isUrl, fromQr)
        return true
    }

    private fun calculate(input: ScanInput, qr: Boolean): Pair<ScanResult, List<UrlReportTarget>>? {
        val result = if (input.type == ScanType.URL) engine.analyzeUrl(input.text) else engine.analyzeText(input.text)
        val scan = result.getOrNull()?.copy(fromQr = qr) ?: return null
        return scan to UrlReportTarget.extract(input)
    }

    private fun current(isUrl: Boolean) = if (isUrl) ScanInput(ScanType.URL, url.text) to urlQr
        else ScanInput(ScanType.MESSAGE, message.text) to messageQr

    suspend fun analyze(isUrl: Boolean): Boolean {
        val draft = current(isUrl)
        val result = withContext(Dispatchers.Default) { calculate(draft.first, draft.second) }
        if (draft != current(isUrl) || result == null) return false
        val (scan, targets) = result
        val destination = if (isUrl && scan.fromQr && scan.score == 0)
            UrlRules.qrDestination(draft.first.text) else null
        showResult(scan, targets, destination)
        save(scan)
        if (FamilyPolicy.shouldNotify(scan.level, scan.type)) requestAlert(scan.id)
        return true
    }

    internal suspend fun checkCommunity(
        id: String,
        lookup: suspend (List<UrlReportTarget>) -> Result<Int>
    ): Result<Unit>? {
        if (selected?.id != id || reportTargets.isEmpty() || checkedVotes != null || checkingCommunity) return null
        val request = Any()
        communityLookup = request
        try {
            val result = lookup(reportTargets)
            if (communityLookup !== request) return null
            return result.map { votes -> applyVotes(votes) }
        } finally {
            if (communityLookup === request) communityLookup = null
        }
    }

    private fun applyVotes(votes: Int) {
        val previous = selected ?: return
        if (votes < 0) return
        val next = engine.withCommunity(previous, votes)
        checkedVotes = votes
        if (next != previous) {
            selected = next
            save(next)
            if (previous.level != Level.HIGH && FamilyPolicy.shouldNotify(next.level, next.type)) {
                if (votes >= COMMUNITY_STRONG_VOTE_THRESHOLD) requestAlert(next.id)
                else familyAlertConfirmationId = next.id
            }
        }
    }

    private fun requestAlert(resultId: String) {
        // Never replay a backlog. Only the current result can offer a manual retry.
        if (highRisk.subscriptionCount.value > 0 && highRisk.tryEmit(Unit)) {
            familyAlertConfirmationId = null
            familyAlertRetry = false
        } else {
            familyAlertConfirmationId = resultId
            familyAlertRetry = true
        }
    }

    internal fun confirmFamilyAlert(resultId: String) {
        if (selected?.id != resultId || familyAlertConfirmationId != resultId) return
        requestAlert(resultId)
        if (familyAlertRetry) warning = "Chưa gửi được cảnh báo này. Vui lòng thử lại sau."
    }

    fun checkBill(expected: Long, actual: Long?) {
        val bill = BillAmounts.checkBill(BillInput(expected, actual)).getOrThrow()
        val scan = ScanResult(
            id = java.util.UUID.randomUUID().toString(),
            type = ScanType.BILL,
            score = null,
            level = Level.UNKNOWN,
            signals = emptyList(),
            advice = "Kiểm tra số dư và lịch sử giao dịch trong ứng dụng ngân hàng.",
            status = if (bill.status == BillStatus.INSUFFICIENT_DATA) Status.PARTIAL else Status.COMPLETE,
            createdAt = System.currentTimeMillis(),
            bill = bill
        )
        showResult(scan)
        save(scan)
    }

    private fun showResult(
        scan: ScanResult?,
        targets: List<UrlReportTarget> = emptyList(),
        qrDestination: URI? = null
    ) {
        reportTargets = targets
        checkedVotes = null
        communityLookup = null
        familyAlertConfirmationId = null
        familyAlertRetry = false
        analyzedQrDestination = qrDestination
        selected = scan
    }

    private fun save(scan: ScanResult) {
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
                    showResult(null)
                }
            }
        }
    }
}
