package vn.scamshield

import android.os.SystemClock
import android.util.Log
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.google.firebase.Firebase
import com.google.firebase.FirebaseApp
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.GenerativeBackend
import com.google.firebase.appcheck.FirebaseAppCheck
import com.google.firebase.auth.FirebaseAuth
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withTimeout
import org.junit.Assert.assertEquals
import org.junit.Assume.assumeTrue
import org.junit.Test
import org.junit.runner.RunWith
import vn.scamshield.domain.RuleEngine
import vn.scamshield.feature.scan.*

/** Exactly one live request per explicit invocation. Never print generated text or SDK errors. */
@RunWith(AndroidJUnit4::class)
class CloudGeminiProbeTest {
    @Test fun probe() {
        val mode = InstrumentationRegistry.getArguments().getString("probe")
        assumeTrue(mode == "minimal" || mode == "structured")
        check(BuildConfig.DEBUG && BuildConfig.GEMINI_ENABLED && !BuildConfig.LOCAL_FIREBASE)
        check(BuildConfig.APPLICATION_ID == "vn.scamshield" && !BuildConfig.PUSH_ENABLED)
        check(FirebaseApp.getInstance().options.projectId == "scamshieldvn-mmb")
        check(FirebaseAuth.getInstance().currentUser == null)
        val attested = runBlocking {
            runCatching { withTimeout(20_000) {
                FirebaseAppCheck.getInstance().getAppCheckToken(false).await().token.isNotBlank()
            } }.getOrDefault(false)
        }
        check(attested) { "App Check unavailable" }
        val model = GEMINI_MODEL
        val start = SystemClock.elapsedRealtime()
        val status = try {
            runBlocking {
                withTimeout(25_000) {
                    if (mode == "minimal") {
                        val reply = Firebase.ai(backend = GenerativeBackend.googleAI())
                            .generativeModel(model).generateContent("Chỉ trả lời bằng chữ OK.").text
                        if (reply?.trim()?.trimEnd('.') == "OK") "OK" else "FORMAT"
                    } else {
                        val scan = RuleEngine().analyzeText("Gửi mã OTP ngay").getOrThrow()
                        val prompt = explanationPrompt(scan)
                        val reply = GeminiExplanation.generate(prompt)
                        if (validatedExplanation(reply.orEmpty().trim()) != null) "OK" else "FORMAT"
                    }
                }
            }
        } catch (error: Exception) {
            val causes = generateSequence<Throwable>(error) { it.cause }.take(16).toList()
            val codes = Regex("""\b(400|401|403|404|429|500|503|504|PERMISSION_DENIED|UNAVAILABLE|RESOURCE_EXHAUSTED|INVALID_ARGUMENT)\b""")
            val matches = causes.flatMap { codes.findAll(it.message.orEmpty().take(1024)).map { m -> m.value } }
            val reasons = mapOf(
                "high demand" to "DEMAND", "overloaded" to "OVERLOAD", "temporarily" to "TEMPORARY",
                "unavailable" to "UNAVAILABLE", "not found" to "NOT_FOUND", "unsupported" to "UNSUPPORTED",
                "no longer" to "RETIRED", "permission" to "PERMISSION", "quota" to "QUOTA",
                "blocked" to "BLOCKED", "app check" to "APP_CHECK", "API key" to "KEY",
                "invalid" to "INVALID", "failed to parse" to "PARSE", "unexpected" to "UNEXPECTED",
                "internal error" to "INTERNAL", "exhausted" to "EXHAUSTED", "billing" to "BILLING",
                "location" to "LOCATION", "region" to "REGION", "try again" to "RETRY",
                "deadline" to "DEADLINE", "safety" to "SAFETY", "model" to "MODEL"
            ).filterKeys { keyword -> causes.any { it.message.orEmpty().contains(keyword, true) } }
            (listOf(error.javaClass.simpleName) + matches + reasons.values).distinct().joinToString("_")
        }
        val ms = SystemClock.elapsedRealtime() - start
        Log.i("ShieldQaProbe", "mode=$mode model=$model result=$status ms=$ms")
        assertEquals("OK", status)
    }
}
