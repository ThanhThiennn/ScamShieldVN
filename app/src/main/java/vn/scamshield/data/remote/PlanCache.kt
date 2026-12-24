package vn.scamshield.data.remote

import android.content.Context
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Source
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withTimeoutOrNull
import vn.scamshield.BuildConfig
import vn.scamshield.data.local.AiCacheRow
import vn.scamshield.data.local.HistoryDatabase
import vn.scamshield.feature.scan.*
import java.security.MessageDigest

internal const val WEEK_MS = 604800000L
internal const val CACHE_COLLECTION = "ai_explanation_cache"
internal fun sha256(value: String): String = MessageDigest.getInstance("SHA-256")
    .digest(value.toByteArray(Charsets.UTF_8)).joinToString("") { "%02x".format(it) }

internal data class CacheVersions(
    val model: String = GEMINI_MODEL, val prompt: Int = 1, val rules: Int = 5,
    val schema: Int = 1, val locale: String = "vi-VN"
)

internal class CacheIdentity(val payload: ExplanationPayload, val versions: CacheVersions = CacheVersions()) {
    val canonical = with(versions) {
        listOf(schema, prompt, rules, model, locale, payload.type.name, payload.level.name,
            payload.codes.sorted().joinToString(",")).joinToString("|")
    }
    val key = sha256(canonical)

    fun accept(row: AiCacheRow, scope: String, now: Long, ttl: Long): String? {
        if (ttl !in 1..WEEK_MS || row.scope != scope || row.cacheKey != key || row.canonical != canonical ||
            row.createdAt !in 1..now || row.expiresAt <= now ||
            row.expiresAt - row.createdAt !in 1..WEEK_MS || now - row.createdAt >= ttl) return null
        return payload.render(row.plan)
    }
}

internal interface PlanCache {
    suspend fun local(scope: String, key: String, now: Long): AiCacheRow?
    suspend fun save(row: AiCacheRow, now: Long)
    suspend fun shared(identity: CacheIdentity, scope: String, uid: String): AiCacheRow?
}

internal class AndroidPlanCache(context: Context) : PlanCache {
    private val dao by lazy { HistoryDatabase.get(context.applicationContext).aiCache() }
    override suspend fun local(scope: String, key: String, now: Long) = dao.find(scope, key, now)
    override suspend fun save(row: AiCacheRow, now: Long) = dao.store(row, now)

    override suspend fun shared(identity: CacheIdentity, scope: String, uid: String): AiCacheRow? {
        if (BuildConfig.GUEST_ONLY || !BuildConfig.SHARED_AI_CACHE) return null
        Cloud.requireUser(uid)
        val doc = FirebaseFirestore.getInstance().collection(CACHE_COLLECTION)
            .document(identity.key).get(Source.SERVER).await()
        Cloud.requireUser(uid)
        if (!doc.exists() || doc.data?.keys != setOf("cacheKey", "canonical", "plan", "createdAt", "expiresAt") ||
            doc.getString("cacheKey") != identity.key || doc.getString("canonical") != identity.canonical) return null
        val fields = doc.get("plan") as? Map<*, *> ?: return null
        if (fields.keys != explanationFields) return null
        val json = JsonObject(explanationFields.associateWith { key ->
            JsonPrimitive(fields[key] as? String ?: return null)
        })
        return AiCacheRow(scope, identity.key, identity.canonical, json.toString(),
            doc.getTimestamp("createdAt")?.toDate()?.time ?: return null,
            doc.getTimestamp("expiresAt")?.toDate()?.time ?: return null)
    }
}

internal suspend fun <T> optionalCache(block: suspend () -> T): T? = try {
    withTimeoutOrNull(2500) { block() }
} catch (cancel: CancellationException) {
    throw cancel
} catch (_: Exception) {
    null // Cache unavailability must not prevent the local explanation.
}
