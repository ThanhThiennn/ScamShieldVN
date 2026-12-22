package vn.scamshield.feature.community

import androidx.compose.runtime.*
import android.os.SystemClock.elapsedRealtime
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.*
import vn.scamshield.data.remote.DuplicateReport
import vn.scamshield.data.remote.cloudError
import vn.scamshield.domain.*
import vn.scamshield.domain.Target

class CommunityViewModel(private val repository: CommunityRepository) : ViewModel() {
    var type by mutableStateOf(Target.URL)
        private set
    var input by mutableStateOf("")
        private set
    var reason by mutableStateOf(ReportReason.IMPERSONATION)
    var busy by mutableStateOf(false)
        private set
    var notice by mutableStateOf("")
        private set
    var stats by mutableStateOf<Map<ReportReason, Long>?>(null)
        private set
    var statsError by mutableStateOf("")
        private set

    private val requests = CommunityRequests()
    private var nextStats = 0L
    private var nextHistory = 0L
    var page by mutableStateOf<ReportPage?>(null)
        private set
    var pageError by mutableStateOf("")
        private set

    fun history(next: Boolean) = run {
        val cursor = if (next) page?.next ?: return@run else null
        if (elapsedRealtime() < nextHistory) {
            pageError = "Vui lòng đợi giây lát trước khi tải tiếp."
            return@run
        }
        pageError = ""
        repository.reports(cursor).onSuccess { page = it }
            .onFailure { pageError = cloudError(it) }
        nextHistory = elapsedRealtime() + 1_000
    }
    fun edit(value: String, target: Target = type) {
        if (busy) return
        type = target
        input = value.take(2049)
        notice = ""
    }

    private fun run(action: suspend () -> Unit) {
        if (busy) return
        busy = true
        viewModelScope.launch {
            try { action() } finally { busy = false }
        }
    }

    fun refresh() = run {
        if (elapsedRealtime() < nextStats) {
            statsError = "Vui lòng chờ một lát trước khi tải lại thống kê."
            return@run
        }
        statsError = ""
        repository.trends().onSuccess { stats = it }
            .onFailure { stats = null; statsError = cloudError(it) }
        nextStats = elapsedRealtime() + if (stats == null) 5_000 else 30_000
    }
    fun check(submit: Boolean) = run {
        notice = ""
        val currentType = type
        val raw = input
        val currentReason = reason
        val normalized = withContext(Dispatchers.Default) {
            runCatching { CommunityTarget.normalize(currentType, raw) }.getOrNull()
        }
        val key = normalized?.let { withContext(Dispatchers.Default) { CommunityTarget.key(currentType, it) } }
        if (normalized == null || key == null) {
            notice = "Dữ liệu chưa hợp lệ. Kiểm tra định dạng và độ dài."
        } else if (submit && requests.alreadyReported(key)) {
            notice = "Bạn đã báo cáo mục này trước đó."
        } else if (submit && !requests.canReport(elapsedRealtime())) {
            notice = "Vui lòng đợi đủ một phút sau báo cáo gần nhất."
        } else if (submit) {
            val result = withContext(Dispatchers.Default) {
                repository.submitReport(ReportInput(currentType, normalized, currentReason.name))
            }
            notice = when (result.exceptionOrNull()) {
                null -> "Đã ghi nhận báo cáo của bạn."
                is DuplicateReport -> "Bạn đã báo cáo mục này trước đó."
                else -> cloudError(result.exceptionOrNull())
            }
            if (result.isSuccess || result.exceptionOrNull() is DuplicateReport) requests.rememberReport(key)
            if (result.isSuccess) {
                requests.submitted(elapsedRealtime())
                stats = null
                page = null
                pageError = ""
                statsError = ""
                nextStats = 0
            }
        } else {
            delay(350)
            val cached = requests.cached(key, elapsedRealtime())
            val result = if (cached != null) Result.success(cached) else
                withContext(Dispatchers.Default) { repository.lookup(currentType, raw) }
                    .onSuccess { requests.save(key, it, elapsedRealtime()) }
            notice = result.fold({ count ->
                when {
                    count == 0 -> "Chưa có báo cáo. Vẫn cần kiểm tra độc lập."
                    count >= 3 -> "$count tài khoản đã báo cáo. Hãy thận trọng và xác minh trước khi giao dịch."
                    else -> "$count tài khoản đã báo cáo. Chưa đủ căn cứ để kết luận."
                }
            }, ::cloudError) + if (cached != null) " Kết quả đã lưu trong 10 giây gần đây." else ""
        }
    }
}
