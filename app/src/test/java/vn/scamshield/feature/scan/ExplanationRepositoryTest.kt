package vn.scamshield.feature.scan

import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.async
import kotlinx.coroutines.test.runTest
import org.junit.Assert.*
import org.junit.Test
import vn.scamshield.data.remote.ExplanationRepository
import vn.scamshield.domain.*

class ExplanationRepositoryTest {
    private val scan = RuleEngine().analyzeText("Gửi mã OTP ngay").getOrThrow()
    private val payload = requireNotNull(ExplanationPayload.from(scan))

    @Test fun arbitraryFieldsNeverReachThePrompt() {
        val privateValue = "otp 123456 account 0123456789 https://example.org/?secret=X a@example.org"
        val poisoned = scan.copy(id = privateValue, advice = privateValue, createdAt = 888888888,
            signals = scan.signals.map { it.copy(description = privateValue) } +
                listOf(Signal("OTP_REQUEST\n$privateValue", privateValue, 9), scan.signals.first()))
        assertEquals(payload.prompt(), ExplanationPayload.from(poisoned)?.prompt())
        assertFalse(payload.prompt().contains("123456"))
        assertEquals(guidanceBySignal.keys, signalNames.keys)
        assertNull(ExplanationPayload.from(scan.copy(bill = BillResult(BillStatus.MATCH, 1, 1))))
        assertNull(ExplanationPayload.from(scan.copy(level = Level.UNKNOWN)))
    }

    @Test fun refusesFabricatedFactsAndUnexpectedKeys() {
        val valid = payload.demoJson()
        for (bad in listOf(valid.replace("PRESSURE", "APK"), valid.replace("OTP_REQUEST", "an toàn"),
            valid.replace("PRESSURE", "OTP_REQUEST"), valid.replace("{", """{"action":"APK","""),
            valid.replace("primary", "summary"), valid.replace("PRESSURE", "NONE"))) {
            assertNull(payload.render(bad))
        }
        assertTrue(requireNotNull(payload.render(valid)).contains("Xin mã bí mật"))
    }

    @Test fun noSignalsNeverCertifySafety() {
        val empty = requireNotNull(ExplanationPayload.from(scan.copy(score = 0, level = Level.LOW, signals = emptyList())))
        assertTrue(requireNotNull(empty.render(empty.demoJson())).contains("bỏ sót"))
        assertNull(empty.render(payload.demoJson()))
    }

    @Test fun stopsWhenIdentityChangesAndRejectsConcurrentRequests() = runTest {
        var owner = "A"
        val release = CompletableDeferred<Unit>()
        val entered = CompletableDeferred<Unit>()
        val repo = ExplanationRepository({ it == owner }, { 0L }) { _, data ->
            entered.complete(Unit)
            release.await()
            data.demoJson()
        }
        val call = async { repo.explain(scan, owner) { true } }
        entered.await()
        assertEquals(GeminiOutcome.Failed(GeminiFailure.LIMIT), repo.explain(scan, owner) { true })
        owner = "B"
        release.complete(Unit)
        assertEquals(GeminiOutcome.Failed(GeminiFailure.ACCESS), call.await())
    }

    @Test fun guardedRepositoryDoesNotSpendOfflineOrLoggedOutQuota() = runTest {
        var calls = 0
        val repo = ExplanationRepository({ it == "A" }, { 0L }) { _, data ->
            calls++
            data.demoJson()
        }
        for (id in listOf(null, "", "B"))
            assertEquals(GeminiOutcome.Failed(GeminiFailure.ACCESS), repo.explain(scan, id) { true })
        assertEquals(GeminiOutcome.Failed(GeminiFailure.OFFLINE), repo.explain(scan, "A") { false })
        assertTrue(repo.explain(scan, "A") { true } is GeminiOutcome.Explained)
        assertEquals(GeminiOutcome.Failed(GeminiFailure.LIMIT), repo.explain(scan, "A") { true })
        assertEquals(1, calls)
    }
}
