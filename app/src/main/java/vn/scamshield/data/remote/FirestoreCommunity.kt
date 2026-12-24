package vn.scamshield.data.remote

import com.google.firebase.firestore.*
import kotlinx.coroutines.*
import kotlinx.coroutines.tasks.await
import vn.scamshield.domain.*
import vn.scamshield.domain.Target

class FirestoreCommunity(private val uid: String, private val db: FirebaseFirestore = FirebaseFirestore.getInstance()) : CommunityRepository {
    private fun target(type: Target, normalized: String) =
        db.collection("targets").document(CommunityTarget.key(type, normalized))

    private val votes get() = db.collection("reportLimits").document(uid).collection("votes")

    override suspend fun reports(after: ReportCursor?) = cloudResult {
        Cloud.requireUser(uid)
        val order = Query.Direction.DESCENDING
        val base = votes.orderBy("at", order).orderBy(FieldPath.documentId(), order).limit(10)
        val query = if (after == null) base else
            base.startAfter(com.google.firebase.Timestamp(after.seconds, after.nanos), after.key)
        val docs = query.get(Source.SERVER).await().documents
        Cloud.requireUser(uid)
        val rows = docs.map {
            ReportRow(Target.valueOf(it.id.substringBeforeLast('_')),
                ReportReason.valueOf(requireNotNull(it.getString("reason"))),
                requireNotNull(it.getTimestamp("at")).toDate().time)
        }
        val cursor = if (rows.size < 10) null else docs.last().let {
            val time = requireNotNull(it.getTimestamp("at"))
            ReportCursor(time.seconds, time.nanoseconds, it.id)
        }
        ReportPage(rows, cursor)
    }

    private suspend fun count(key: String): Int {
        Cloud.requireUser(uid)
        val result = db.collection("targets").document(key).get(Source.SERVER).await()
        Cloud.requireUser(uid)
        return (result.getLong("count") ?: 0L).toInt()
    }

    override suspend fun lookup(type: Target, value: String) = cloudResult {
        count(CommunityTarget.key(type, CommunityTarget.normalize(type, value)))
    }

    internal suspend fun lookupUrl(target: UrlReportTarget) = cloudResult { count(target.key) }

    internal suspend fun lookupTargets(targets: List<UrlReportTarget>) = cloudResult {
        require(targets.size in 1..3)
        coroutineScope { targets.distinctBy { it.key }.map { async { count(it.key) } }.awaitAll().max() }
    }

    override suspend fun submitReport(input: ReportInput) = cloudResult {
        Cloud.requireUser(uid)
        val reason = ReportReason.valueOf(input.reasonCode).name
        val ref = target(input.type, input.normalizedValue)
        val vote = votes.document(ref.id)
        val trend = db.collection("trends").document(reason)
        val limit = db.collection("reportLimits").document(uid)
        db.runTransaction(TransactionOptions.Builder().setMaxAttempts(3).build()) { tx ->
            Cloud.requireUser(uid)
            if (tx.get(vote).exists()) false else {
                val data = mapOf("at" to FieldValue.serverTimestamp(), "reason" to reason)
                tx.set(vote, data)
                tx.set(limit, data + ("target" to ref.id))
                for (counter in listOf(ref, trend))
                    tx.set(counter, mapOf("count" to FieldValue.increment(1L)), SetOptions.merge())
                true
            }
        }.await().also { if (!it) throw DuplicateReport() }
        Unit
    }

    override suspend fun trends() = cloudResult {
        Cloud.requireUser(uid)
        coroutineScope {
            ReportReason.entries.map { reason ->
                async {
                    reason to (db.collection("trends").document(reason.name).get(Source.SERVER).await().getLong("count") ?: 0L)
                }
            }.awaitAll().toMap().also { Cloud.requireUser(uid) }
        }
    }
}

class DuplicateReport : Exception()
