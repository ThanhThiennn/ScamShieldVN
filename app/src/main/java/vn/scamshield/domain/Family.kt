package vn.scamshield.domain

import kotlinx.coroutines.flow.Flow

data class FamilyLink(
    val id: String, val peer: String, val incoming: Boolean, val active: Boolean, val createdAt: Long
)
data class FamilyAlert(val id: String, val sender: String, val read: Boolean, val at: Long, val link: String)
data class FamilyFeed<T>(val rows: List<T>, val offline: Boolean)
interface FamilyRepository {
    fun links(after: String? = null): Flow<FamilyFeed<FamilyLink>>
    suspend fun stillLinked(alert: FamilyAlert): Result<Boolean>
    fun alerts(): Flow<FamilyFeed<FamilyAlert>>
    suspend fun invite(peer: String): Result<Unit>
    suspend fun respond(link: FamilyLink, accept: Boolean): Result<Unit>
    suspend fun notify(link: FamilyLink): Result<Unit>
    suspend fun markRead(id: String): Result<Unit>
}

object FamilyPolicy {
    fun validPeer(uid: String, peer: String) = uid != peer && peer.matches(Regex("[A-Za-z0-9_-]{8,128}"))
    fun mayAccept(link: FamilyLink) = link.incoming && !link.active
    fun shouldNotify(level: Level, type: ScanType) = level == Level.HIGH && type != ScanType.BILL
    fun recipients(rows: List<FamilyLink>) = rows.filter { it.active }.distinctBy { it.peer }
}

// Start with a baseline on every foreground session. Never replay backlog or cached changes.
class ForegroundAlerts {
    private var baseline: Long? = null
    private var previous = emptySet<String>()

    fun update(rows: List<FamilyAlert>, online: Boolean): FamilyAlert? {
        if (!online) {
            baseline = null
            return null
        }
        val since = baseline
        val candidate = rows.firstOrNull {
            since != null && it.at >= since && it.id !in previous && !it.read
        }
        baseline = maxOf(since ?: 0L, rows.maxOfOrNull { it.at } ?: 0L)
        previous = rows.mapTo(mutableSetOf()) { it.id }
        return candidate
    }
}
