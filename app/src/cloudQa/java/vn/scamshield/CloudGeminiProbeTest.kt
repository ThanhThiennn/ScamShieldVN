package vn.scamshield

import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.google.firebase.auth.FirebaseAuth
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assume.assumeTrue
import org.junit.Test
import org.junit.runner.RunWith
import vn.scamshield.domain.RuleEngine
import vn.scamshield.feature.scan.*

/** One explicit synthetic test through the same guarded repository. Never print generated text or SDK errors. */
@RunWith(AndroidJUnit4::class)
class CloudGeminiProbeTest {
    @Test fun probe() {
        val mode = InstrumentationRegistry.getArguments().getString("probe")
        assumeTrue(mode == "structured")
        check(BuildConfig.DEBUG && BuildConfig.GEMINI_ENABLED && !BuildConfig.LOCAL_FIREBASE)
        check(BuildConfig.APPLICATION_ID == "vn.scamshield" && !BuildConfig.PUSH_ENABLED)
        val user = requireNotNull(FirebaseAuth.getInstance().currentUser)
        check(user.isEmailVerified)
        val scan = RuleEngine().analyzeText("Gửi mã OTP ngay").getOrThrow()
        val result = runBlocking {
            vn.scamshield.data.remote.GeminiRepository.explain(scan, user.uid) { true }
        }
        // Never accept an offline or shared hit as evidence that Google served the request.
        val source = when (result) {
            is GeminiOutcome.Explained -> result.source.name
            is GeminiOutcome.Failed -> result.reason.name
        }
        assertEquals(ExplanationSource.FRESH.name, source)
    }
}
