package vn.scamshield.data.remote

import com.google.firebase.firestore.*
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.tasks.await
import vn.scamshield.domain.*

class FirestoreFamily(private val uid: String, private val db: FirebaseFirestore = FirebaseFirestore.getInstance()) : FamilyRepository {
    private val pairs get() = db.collection("links")
    private fun inbox(user: String) = db.collection("inbox").document(user)

    private fun <T> Query.observe(decode: (DocumentSnapshot) -> T) = callbackFlow {
        Cloud.requireUser(uid)
        val listener = addSnapshotListener(MetadataChanges.INCLUDE) { snapshot, error ->
            if (error != null) close(error)
            else if (snapshot != null && !snapshot.metadata.hasPendingWrites()) {
                trySend(snapshot)
            }
        }
        awaitClose { listener.remove() }
    }.conflate().map { snapshot ->
        Cloud.requireUser(uid)
        FamilyFeed(snapshot.documents.map(decode), snapshot.metadata.isFromCache)
    }.flowOn(Dispatchers.Default)

    override fun links(after: String?) = pairs.whereArrayContains("members", uid)
        .orderBy(FieldPath.documentId()).limit(25)
        .let { if (after == null) it else it.startAfter(after) }.observe { row ->
        val members = requireNotNull(row.get("members") as? List<*>)
        require(members.size == 2 && uid in members)
        val incoming = members[1] == uid
        FamilyLink(row.id, members[if (incoming) 0 else 1] as String, incoming,
            row.getString("state") == "active", requireNotNull(row.getTimestamp("at")).toDate().time)
    }

    override fun alerts() = inbox(uid).collection("alerts").orderBy("at", Query.Direction.DESCENDING)
        .limit(20).observe {
            FamilyAlert(it.id, requireNotNull(it.getString("sender")), requireNotNull(it.getBoolean("read")),
                requireNotNull(it.getTimestamp("at")).toDate().time, requireNotNull(it.getString("link")))
        }

    override suspend fun stillLinked(alert: FamilyAlert) = cloudResult {
        Cloud.requireUser(uid)
        require(alert.link in setOf("$uid~${alert.sender}", "${alert.sender}~$uid"))
        val pair = pairs.document(alert.link).get(Source.SERVER).await()
        Cloud.requireUser(uid)
        PushPolicy.active(uid, alert.sender, alert.link, pair.get("members") as? List<*> ?: emptyList<Any>(),
            pair.getString("state"), pair.getTimestamp("at")?.toDate()?.time ?: 0L, alert.at)
    }

    // Transactions fail offline. Consent changes must not be queued for an old session.
    private suspend fun write(block: (Transaction) -> Unit) = cloudResult {
        db.runTransaction(TransactionOptions.Builder().setMaxAttempts(3).build()) { tx -> Cloud.requireUser(uid); block(tx); true }.await()
        Unit
    }

    override suspend fun invite(peer: String) = write { tx ->
        require(FamilyPolicy.validPeer(uid, peer))
        tx.set(pairs.document("$uid~$peer"), mapOf(
            "members" to listOf(uid, peer), "state" to "pending", "at" to FieldValue.serverTimestamp()))
    }

    private fun current(tx: Transaction, link: FamilyLink): DocumentReference {
        val ref = pairs.document(link.id)
        val row = tx.get(ref)
        check(row.getTimestamp("at")?.toDate()?.time == link.createdAt)
        check(row.getString("state") == if (link.active) "active" else "pending")
        return ref
    }

    override suspend fun respond(link: FamilyLink, accept: Boolean) = write { tx ->
        val ref = current(tx, link)
        if (accept) {
            require(FamilyPolicy.mayAccept(link))
            tx.update(ref, "state", "active")
        } else tx.delete(ref)
    }

    override suspend fun notify(link: FamilyLink) = write { tx ->
        require(link.active)
        current(tx, link)
        val box = inbox(link.peer)
        val event = box.collection("alerts").document()
        val now = FieldValue.serverTimestamp()
        tx.set(event, mapOf("link" to link.id, "sender" to uid, "at" to now, "read" to false))
        tx.set(box.collection("limits").document(uid), mapOf("event" to event.id, "at" to now))
    }

    override suspend fun markRead(id: String) = write { tx ->
        tx.update(inbox(uid).collection("alerts").document(id), "read", true)
    }
}
