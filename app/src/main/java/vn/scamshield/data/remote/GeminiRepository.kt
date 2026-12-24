package vn.scamshield.data.remote

import android.os.SystemClock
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
    private val provider: suspend (String, ExplanationPayload) -> String?
) {
    private val limit = ExplanationLimit()
    private val active = java.util.concurrent.atomic.AtomicBoolean(false)

    suspend fun explain(result: ScanResult, uid: String?, online: () -> Boolean): GeminiOutcome {
        val denied = GeminiOutcome.Failed(GeminiFailure.ACCESS)
        val limited = GeminiOutcome.Failed(GeminiFailure.LIMIT)
        if (uid.isNullOrBlank() || !authorized(uid)) return denied
        if (!active.compareAndSet(false, true)) return limited
        try {
            if (!online()) return GeminiOutcome.Failed(GeminiFailure.OFFLINE)
            if (!limit.acquire(result.id, now())) return limited
            val answer = requestGemini(result, online, reserve = {
                authorized(uid) && limit.reserveAttempt(result.id, now())
            }) { payload -> provider(uid, payload) }
            return if (authorized(uid)) answer else denied
        } finally {
            active.set(false)
        }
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

    private val repository = ExplanationRepository(::authorized, SystemClock::elapsedRealtime) { uid, payload ->
        check(FirebaseAppCheck.getInstance().getAppCheckToken(false).await().token.isNotBlank())
        currentCoroutineContext().ensureActive()
        check(authorized(uid))
        model.generateContent(payload.prompt()).text
    }

    suspend fun explain(result: ScanResult, uid: String?, online: () -> Boolean) =
        repository.explain(result, uid, online)
}
