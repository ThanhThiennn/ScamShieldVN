package vn.scamshield.data.remote

import com.google.firebase.firestore.*
import kotlinx.coroutines.*
import kotlinx.coroutines.tasks.await
import vn.scamshield.domain.*
import vn.scamshield.domain.Target

class FirestoreCommunity(private val uid: String, private val db: FirebaseFirestore = FirebaseFirestore.getInstance()) : CommunityRepository {
    private fun target(type: Target, normalized: String) =
        db.collection("targets").document(CommunityTarget.key(type, normalized))

    override suspend fun lookup(type: Target, value: String) = cloudResult {
        Cloud.requireUser(uid)
        (target(type, CommunityTarget.normalize(type, value)).get(Source.SERVER).await().getLong("count") ?: 0L).toInt()
    }

    override suspend fun submitReport(input: ReportInput) = cloudResult {
        Cloud.requireUser(uid)
        val reason = ReportReason.valueOf(input.reasonCode).name
        val ref = target(input.type, input.normalizedValue)
        val vote = ref.collection("votes").document(uid)
        val trend = db.collection("trends").document(reason)
        val limit = db.collection("reportLimits").document(uid)
        db.runTransaction { tx ->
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
            }.awaitAll().toMap()
        }
    }
}

class DuplicateReport : Exception()
