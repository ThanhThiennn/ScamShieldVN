package vn.scamshield.domain

import kotlinx.coroutines.flow.Flow

data class FamilyLink(
    val id: String, val peer: String, val incoming: Boolean, val active: Boolean, val createdAt: Long
)
data class FamilyAlert(val id: String, val sender: String, val read: Boolean, val at: Long)
data class FamilyFeed<T>(val rows: List<T>, val offline: Boolean)
interface FamilyRepository {
    fun links(): Flow<FamilyFeed<FamilyLink>>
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
