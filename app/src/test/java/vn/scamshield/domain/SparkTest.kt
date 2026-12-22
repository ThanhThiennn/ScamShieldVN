package vn.scamshield.domain

import org.junit.Assert.*
import org.junit.Test

class SparkTest {
    @Test fun lookupCacheIsShortLivedAndKeyed() {
        val requests = CommunityRequests()
        requests.save("key", 0, 100)
        assertNull(requests.cached("other", 101))
        assertEquals(0, requests.cached("key", 10_099))
        assertNull(requests.cached("key", 10_100))
    }

    @Test fun reportInvalidatesCacheAndCoolsDown() {
        val requests = CommunityRequests()
        requests.save("key", 5, 100)
        requests.submitted(500)
        assertNull(requests.cached("key", 501))
        assertFalse(requests.canReport(60_499))
        assertTrue(requests.canReport(60_500))
    }

    private fun row(i: Int) = FamilyAlert("id$i", "sender", false, i.toLong(), "sender~viewer")

    @Test fun skipBacklogDuplicatesAndReadAlerts() {
        val stream = ForegroundAlerts()
        assertNull(stream.update(listOf(row(3)), true))
        assertNull(stream.update(listOf(row(3), row(1)), true))
        assertEquals(row(4), stream.update(listOf(row(4), row(3)), true))
        assertNull(stream.update(listOf(row(4), row(3)), true))
        assertNull(stream.update(listOf(row(5).copy(read = true)), true))
    }

    @Test fun ignoreOfflineThenEstablishAFreshBaseline() {
        val stream = ForegroundAlerts()
        assertNull(stream.update(emptyList(), true))
        assertEquals(row(1), stream.update(listOf(row(1)), true))
        assertNull(stream.update(listOf(row(2)), false))
        assertNull(stream.update(listOf(row(3)), true))
        assertEquals(row(5), stream.update(listOf(row(5), row(4)), true))
    }

    @Test fun duplicateGuardHasBoundedScreenLifetime() {
        val requests = CommunityRequests()
        repeat(21) { requests.rememberReport("id-$it") }
        assertFalse(requests.alreadyReported("id-0"))
        assertTrue(requests.alreadyReported("id-20"))
        assertFalse(CommunityRequests().alreadyReported("id-20"))
    }

    @Test fun explanationContainsOnlyRuleEvidenceAndNeverBillFields() {
        val engine = RuleEngine()
        assertEquals(listOf(Level.LOW, Level.LOW, Level.SUSPICIOUS, Level.SUSPICIOUS, Level.HIGH, Level.HIGH),
            listOf(0, 34, 35, 69, 70, 100).map(engine::level))
        val result = engine.analyzeText("Gửi OTP ngay").getOrThrow()
        val input = requireNotNull(result.explanationInput())
        assertEquals(result.score, input.score)
        assertEquals(result.level, input.level)
        assertEquals(result.signals.map { it.id }, input.ruleIds)
        assertNull(result.copy(type = ScanType.BILL).explanationInput())
    }
}
