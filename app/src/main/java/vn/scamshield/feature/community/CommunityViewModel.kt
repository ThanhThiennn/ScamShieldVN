package vn.scamshield.feature.community

import androidx.compose.runtime.*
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

    init { refresh() }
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

    private suspend fun load() {
        statsError = ""
        repository.trends().onSuccess { stats = it }
            .onFailure { stats = null; statsError = cloudError(it) }
    }
    fun refresh() = run { load() }
    fun check(submit: Boolean) = run {
        notice = ""
        val currentType = type
        val raw = input
        val currentReason = reason
        val normalized = withContext(Dispatchers.Default) {
            runCatching { CommunityTarget.normalize(currentType, raw) }.getOrNull()
        }
        if (normalized == null) {
            notice = "Dữ liệu chưa hợp lệ. Kiểm tra định dạng và độ dài."
        } else if (submit) {
            val result = withContext(Dispatchers.Default) {
                repository.submitReport(ReportInput(currentType, normalized, currentReason.name))
            }
            notice = when (result.exceptionOrNull()) {
                null -> "Đã ghi nhận báo cáo của bạn."
                is DuplicateReport -> "Bạn đã báo cáo mục này trước đó."
                else -> cloudError(result.exceptionOrNull())
            }
            if (result.isSuccess) load()
        } else {
            val result = withContext(Dispatchers.Default) { repository.lookup(currentType, raw) }
            notice = result.fold({ count ->
                when {
                    count == 0 -> "Chưa có báo cáo. Vẫn cần kiểm tra độc lập."
                    count >= 3 -> "$count tài khoản đã báo cáo. Hãy thận trọng và xác minh trước khi giao dịch."
                    else -> "$count tài khoản đã báo cáo. Chưa đủ căn cứ để kết luận."
                }
            }, ::cloudError)
        }
    }
}
