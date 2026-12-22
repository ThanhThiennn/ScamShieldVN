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
}
