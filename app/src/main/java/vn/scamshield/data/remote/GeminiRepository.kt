package vn.scamshield.data.remote

import android.os.SystemClock
import java.util.concurrent.ConcurrentHashMap
import kotlinx.coroutines.CompletableDeferred
import vn.scamshield.data.local.AiCacheRow
import com.google.firebase.Firebase
import com.google.firebase.FirebaseApp
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.GenerativeBackend
import com.google.firebase.ai.type.Schema
import com.google.firebase.ai.type.generationConfig
import com.google.firebase.appcheck.FirebaseAppCheck
import com.google.firebase.auth.FirebaseAuth
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.tasks.await
import vn.scamshield.BuildConfig
import vn.scamshield.domain.ScanResult
import vn.scamshield.feature.scan.*

internal const val GEMINI_MODEL = "gemini-3.5-flash-lite"

internal class ExplanationRepository(
    private val authorized: (String) -> Boolean,
    private val now: () -> Long,
    private val cache: PlanCache? = null,
    private val environment: String = "cloud",
    private val clock: () -> Long = System::currentTimeMillis,
    private val ttl: Long = WEEK_MS,
    private val provider: suspend (String, ExplanationPayload) -> String?
) {
    init { require(ttl in 1..WEEK_MS) }
    private val limit = ExplanationLimit()
    private val flights = ConcurrentHashMap<String, CompletableDeferred<GeminiOutcome>>()
    private val denied = GeminiOutcome.Failed(GeminiFailure.ACCESS)

    suspend fun explain(result: ScanResult, uid: String?, online: () -> Boolean): GeminiOutcome {
        if (uid.isNullOrBlank() || !authorized(uid)) return denied
        val payload = ExplanationPayload.from(result) ?: return GeminiOutcome.Failed(GeminiFailure.INVALID)
        val id = CacheIdentity(payload)
        // Local pseudonym only. The shared key NEVER depends on a user.
        val scope = sha256("$environment|$uid")
        val key = scope + id.key
        val flight = CompletableDeferred<GeminiOutcome>()
        val pending = flights.putIfAbsent(key, flight)
        if (pending != null) {
            val answer = pending.await()
            return if (authorized(uid)) answer else denied
        }
        try {
            val answer = load(result, id, scope, uid, online)
            return (if (authorized(uid)) answer else denied).also { flight.complete(it) }
        } finally {
            flights.remove(key, flight)
            flight.cancel()
        }
    }

    private suspend fun load(result: ScanResult, id: CacheIdentity, scope: String,
                             uid: String, online: () -> Boolean): GeminiOutcome {
        val local = optionalCache { cache?.local(scope, id.key, clock()) }
        local?.let { id.accept(it, scope, clock(), ttl) }?.let {
            return GeminiOutcome.Explained(it, ExplanationSource.ROOM)
        }
        if (!online()) return GeminiOutcome.Failed(GeminiFailure.OFFLINE)
        if (!authorized(uid)) return denied
        val remote = optionalCache { cache?.shared(id, scope, uid) }
        if (!authorized(uid)) return denied
        if (remote != null) id.accept(remote, scope, clock(), ttl)?.let {
            optionalCache { cache?.save(remote, clock()) }
            return GeminiOutcome.Explained(it, ExplanationSource.SHARED)
        }
        if (!limit.acquire(result.id, now())) return GeminiOutcome.Failed(GeminiFailure.LIMIT)
        var plan: String? = null
        val answer = requestGemini(result, online, reserve = {
            authorized(uid) && limit.reserveAttempt(result.id, now())
        }) { payload -> provider(uid, payload)?.also { plan = it.trim() } }
        if (answer is GeminiOutcome.Explained && authorized(uid)) {
            val created = clock()
            val row = AiCacheRow(scope, id.key, id.canonical, requireNotNull(plan), created, created + ttl)
            if (id.accept(row, scope, created, ttl) != null) optionalCache { cache?.save(row, clock()) }
        }
        return answer
    }
}

internal object GeminiRepository {
    private val model by lazy {
        Firebase.ai(backend = GenerativeBackend.googleAI(), useLimitedUseAppCheckTokens = true)
            .generativeModel(GEMINI_MODEL, generationConfig = generationConfig {
                responseMimeType = "application/json"
                responseSchema = Schema.obj(explanationFields.associateWith { Schema.string() })
                maxOutputTokens = 1024
            })
    }
    private fun authorized(uid: String) = BuildConfig.GEMINI_ENABLED &&
        !BuildConfig.GUEST_ONLY && !BuildConfig.LOCAL_FIREBASE && runCatching {
            FirebaseApp.getInstance().options.projectId == "scamshieldvn-mmb" &&
                FirebaseAuth.getInstance().currentUser?.let { it.uid == uid && it.isEmailVerified } == true
        }.getOrDefault(false)

    private val repository = ExplanationRepository(::authorized, SystemClock::elapsedRealtime,
        cache = AndroidPlanCache(FirebaseApp.getInstance().applicationContext)) { uid, payload ->
        check(FirebaseAppCheck.getInstance().getAppCheckToken(false).await().token.isNotBlank())
        currentCoroutineContext().ensureActive()
        check(authorized(uid))
        model.generateContent(payload.prompt()).text
    }

    suspend fun explain(result: ScanResult, uid: String?, online: () -> Boolean) =
        repository.explain(result, uid, online)
}
