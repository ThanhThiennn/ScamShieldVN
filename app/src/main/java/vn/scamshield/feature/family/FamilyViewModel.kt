package vn.scamshield.feature.family

import androidx.compose.runtime.*
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.*
import vn.scamshield.data.remote.cloudError
import vn.scamshield.domain.*

data class FeedState<T>(
    val rows: List<T> = emptyList(), val loading: Boolean = true, val offline: Boolean = false, val error: String? = null
)

class FamilyViewModel(val uid: String, private val repository: FamilyRepository) : ViewModel() {
    var localAlerts by mutableStateOf(false)
    private val refresh = MutableStateFlow(0)
    @OptIn(ExperimentalCoroutinesApi::class)
    private fun <T> observe(source: () -> Flow<FamilyFeed<T>>) = refresh.flatMapLatest {
        source().map { FeedState(it.rows, false, it.offline) }
            .catch { emit(FeedState(loading = false, error = cloudError(it))) }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(0, 0), FeedState())

    private val after = MutableStateFlow<String?>(null)
    @OptIn(ExperimentalCoroutinesApi::class)
    val links = observe {
        after.flatMapLatest { cursor -> repository.links(cursor) }
    }
    fun page(cursor: String?) { after.value = cursor }
    val cursor = after.asStateFlow()
    suspend fun stillLinked(alert: FamilyAlert) = repository.stillLinked(alert).getOrDefault(false)
    val alerts = observe(repository::alerts)
    var busy by mutableStateOf(false)
        private set
    var notice by mutableStateOf("")
        private set
    fun reload() { refresh.value++ }
    private fun change(success: String, action: suspend () -> Result<Unit>) {
        if (busy) return
        busy = true
        notice = ""
        viewModelScope.launch {
            try {
                notice = action().fold({ success }, ::cloudError)
            } finally { busy = false }
        }
    }
    fun invite(peer: String) {
        if (!FamilyPolicy.validPeer(uid, peer) || links.value.rows.any { it.peer == peer }) {
            notice = "Kiểm tra mã tài khoản. Không thể tự mời hoặc mời lại khi đã có liên kết."
            return
        }
        change("Đã gửi lời mời. Chỉ bắt đầu chia sẻ khi người thân đồng ý.") { repository.invite(peer) }
    }
    fun respond(link: FamilyLink, accept: Boolean) =
        change(if (accept) "Đã bật cảnh báo hai chiều." else "Đã gỡ liên kết hoặc lời mời.") {
            repository.respond(link, accept)
        }
    fun read(id: String) {
        if (alerts.value.rows.any { it.id == id && !it.read }) {
            change("Đã đánh dấu đã đọc.") { repository.markRead(id) }
        }
    }

    suspend fun highRisk(): String? {
        val rows = try {
            withTimeoutOrNull(10_000) {
                val result = mutableListOf<FamilyLink>()
                var cursor: String? = null
                do {
                    val cached = links.value
                    val page = if (cursor == null && after.value == null && !cached.loading &&
                        cached.error == null && !cached.offline) cached.rows
                    else repository.links(cursor).first { !it.offline }.rows
                    result.addAll(page)
                    cursor = page.lastOrNull()?.id
                } while (page.size == 25)
                result
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            return cloudError(e) + " Cảnh báo gia đình chưa gửi."
        } ?: return "Chưa thể kiểm tra liên kết. Cảnh báo gia đình chưa gửi."
        val active = FamilyPolicy.recipients(rows)
        if (active.isEmpty()) return null
        val sent = withTimeoutOrNull(20_000) {
            coroutineScope {
                active.chunked(4).sumOf { group ->
                    group.map { link -> async { repository.notify(link).isSuccess } }.awaitAll().count { it }
                }
            }
        } ?: return "Hết thời gian chờ. Một số cảnh báo có thể đã được gửi."
        return "Đã gửi cảnh báo chung tới $sent/${active.size} người thân." +
            if (sent < active.size) " Kiểm tra mạng và giới hạn 1 lần/phút." else ""
    }
}
