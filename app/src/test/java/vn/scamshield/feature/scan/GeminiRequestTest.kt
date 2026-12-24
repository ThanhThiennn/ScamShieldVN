package vn.scamshield.feature.scan

import com.google.firebase.ai.type.ContentBlockedException
import com.google.firebase.ai.type.QuotaExceededException
import com.google.firebase.ai.type.ServerException
import com.google.firebase.ai.type.RequestTimeoutException
import com.google.firebase.ai.type.UnknownException
import java.net.UnknownHostException
import kotlinx.coroutines.awaitCancellation
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withTimeoutOrNull
import org.junit.Assert.*
import org.junit.Test
import vn.scamshield.domain.RuleEngine

class GeminiRequestTest {
    private val scan = RuleEngine().analyzeText("Gửi mã OTP ngay").getOrThrow()

    @Test fun modelAndRateErrorsAreDistinct() = runBlocking {
        assertEquals(GeminiOutcome.Failed(GeminiFailure.MODEL),
            requestGemini(scan, { true }) { throw serverError("404 model not found") })
        assertEquals(GeminiOutcome.Failed(GeminiFailure.QUOTA),
            requestGemini(scan, { true }) { throw serverError("429 RESOURCE_EXHAUSTED") })
    }

    @Test fun offlineSkipsTheProvider() = runBlocking {
        val outcome = requestGemini(scan, { false }) { error("Provider should not be called") }
        assertEquals(GeminiOutcome.Failed(GeminiFailure.OFFLINE), outcome)
    }

    @Test fun mapsQuotaWithoutAnAutomaticRetry() = runBlocking {
        var calls = 0
        val outcome = requestGemini(scan, { true }) {
            calls++
            throw sdkError(UnknownException::class.java, sdkError(QuotaExceededException::class.java))
        }
        assertEquals(GeminiOutcome.Failed(GeminiFailure.QUOTA), outcome)
        assertEquals(1, calls)
    }

    @Test fun serverFailureKeepsLocalAdviceWithoutRetryOrConfigurationBlame() = runBlocking {
        var calls = 0
        val outcome = requestGemini(scan, { true }) {
            calls++
            throw sdkError(UnknownException::class.java, sdkError(ServerException::class.java))
        }
        assertEquals(GeminiOutcome.Failed(GeminiFailure.SERVER), outcome)
        assertEquals(1, calls)
        assertFalse(GeminiFailure.SERVER.notice.contains("App Check"))
        assertTrue(offlineExplanation(scan).isNotBlank())
    }

    @Test fun blockedResponseDoesNotExposeProviderMessage() = runBlocking {
        val outcome = requestGemini(scan, { true }) { throw sdkError(ContentBlockedException::class.java) }
        assertEquals(GeminiOutcome.Failed(GeminiFailure.BLOCKED), outcome)
        assertFalse(GeminiFailure.BLOCKED.notice.contains("Synthetic SDK error"))
    }

    @Test fun mapsWrappedNetworkErrorAndConnectivityLoss() = runBlocking {
        val dns = requestGemini(scan, { true }) {
            throw sdkError(UnknownException::class.java, UnknownHostException("example.org"))
        }
        assertEquals(GeminiOutcome.Failed(GeminiFailure.OFFLINE), dns)
        var connected = true
        val disconnected = requestGemini(scan, { connected }) {
            connected = false
            throw IllegalStateException("Network disconnected")
        }
        assertEquals(GeminiOutcome.Failed(GeminiFailure.OFFLINE), disconnected)
    }

    @Test fun separateTimeoutFromAnEmptyResponse() = runBlocking {
        val expired = requestGemini(scan, { true }, timeoutMs = 20) { awaitCancellation() }
        assertEquals(GeminiOutcome.Failed(GeminiFailure.TIMEOUT), expired)
        val sdkTimeout = requestGemini(scan, { true }) {
            throw sdkError(RequestTimeoutException::class.java)
        }
        assertEquals(GeminiOutcome.Failed(GeminiFailure.TIMEOUT), sdkTimeout)
        assertEquals(GeminiOutcome.Failed(GeminiFailure.EMPTY_RESPONSE), requestGemini(scan, { true }) { "   " })
    }

    @Test fun handlesSuccessAndUnknownErrors() = runBlocking {
        val json = """{"primary":"OTP_REQUEST","secondary":"PRESSURE","action":"OTP_REQUEST"}"""
        val success = requestGemini(scan, { true }) { json } as GeminiOutcome.Explained
        assertTrue(success.text.contains("Giữ bí mật"))
        for (bad in listOf(" Giữ bí mật ", "{}", json.replace("PRESSURE", "https://example.org"),
            json.replace("PRESSURE", "123456"), json.replace("primary", "extra"), json.repeat(25))) {
            assertEquals(GeminiOutcome.Failed(GeminiFailure.INVALID), requestGemini(scan, { true }) { bad })
        }
        assertEquals(GeminiOutcome.Failed(GeminiFailure.UNAVAILABLE),
            requestGemini(scan, { true }) { throw IllegalStateException("Configuration unavailable") })
    }

    @Test fun gatesBillAndThrottlesRetries() = runBlocking {
        val bill = scan.copy(type = vn.scamshield.domain.ScanType.BILL)
        assertEquals(GeminiOutcome.Failed(GeminiFailure.INVALID), requestGemini(bill, { true }) { error("blocked") })
        val limit = ExplanationLimit()
        assertTrue(limit.acquire("a", 0))
        assertFalse(limit.acquire("b", 14_999))
        assertTrue(limit.acquire("a", 15_000))
        assertFalse(limit.acquire("a", 30_000))
        assertTrue(limit.acquire("a", 60_000))
    }

    // The SDK exposes these error types, but their Kotlin constructors are internal.
    private fun <T : Throwable> sdkError(type: Class<T>, cause: Throwable? = null): T =
        type.getConstructor(String::class.java, Throwable::class.java).newInstance("Synthetic SDK error", cause)

    private fun serverError(message: String): Throwable =
        ServerException::class.java.getConstructor(String::class.java, Throwable::class.java)
            .newInstance(message, null)

    @OptIn(kotlinx.coroutines.ExperimentalCoroutinesApi::class)
    @Test fun temporaryServerFailureUsesBoundedBackoffAndJitter() = kotlinx.coroutines.test.runTest {
        val times = mutableListOf<Long>()
        val result = requestGemini(scan, { true }) {
            times += testScheduler.currentTime
            throw serverError("503 UNAVAILABLE")
        }
        assertEquals(GeminiOutcome.Failed(GeminiFailure.SERVER), result)
        assertEquals(3, times.size)
        assertTrue(times[1] - times[0] in 1500L..2249L)
        assertTrue(times[2] - times[1] in 3000L..4499L)
    }

    @Test fun retryRecoversOnceAndRespectsPermanentErrors() = kotlinx.coroutines.test.runTest {
        var calls = 0
        val result = requestGemini(scan, { true }) {
            if (++calls == 1) throw serverError("UNAVAILABLE")
            """{"primary":"PRESSURE","secondary":"OTP_REQUEST","action":"OTP_REQUEST"}"""
        }
        assertTrue(result is GeminiOutcome.Explained)
        assertEquals(2, calls)
        for (code in listOf("403 PERMISSION_DENIED", "429 quota unavailable", "400 invalid")) {
            calls = 0
            requestGemini(scan, { true }) { calls++; throw serverError(code) }
            assertEquals(1, calls)
        }
    }

    @Test fun billingOrTierRestrictionOverridesUnavailableAndPreventsRetries() = kotlinx.coroutines.test.runTest {
        for (message in listOf("UNAVAILABLE billing", "Free tier unavailable", "503 PERMISSION_DENIED",
            "FAILED_PRECONDITION: free-tier", "UNAVAILABLE restricted")) {
            var calls = 0
            val outcome = requestGemini(scan, { true }) {
                calls++
                throw sdkError(UnknownException::class.java, serverError(message))
            }
            assertEquals(GeminiOutcome.Failed(GeminiFailure.ACCESS), outcome)
            assertEquals(1, calls)
        }
    }

    @Test fun backoffStopsOnCancellationAndTotalTimeout() = kotlinx.coroutines.test.runTest {
        var calls = 0
        suspend fun probe(timeout: Long) = requestGemini(scan, { true }, timeout) {
            calls++
            throw serverError("UNAVAILABLE")
        }
        assertNull(withTimeoutOrNull(100) { probe(25_000) })
        assertEquals(GeminiOutcome.Failed(GeminiFailure.TIMEOUT), probe(500))
        assertEquals(2, calls)
    }

    @Test fun capIncludesRetriesAcrossScreens() {
        val limit = ExplanationLimit()
        repeat(3) { assertTrue(limit.reserveAttempt("a", it.toLong())) }
        assertFalse(limit.reserveAttempt("a", 5))
        assertTrue(limit.reserveAttempt("b", 6))
        assertFalse(limit.reserveAttempt("c", 7))
        assertTrue(limit.reserveAttempt("a", 60_000))
    }

    @Test fun preservesCallerCancellation() = runBlocking {
        val result = withTimeoutOrNull(20) {
            requestGemini(scan, { true }, timeoutMs = 5000) { awaitCancellation() }
        }
        assertNull(result)
    }
}
