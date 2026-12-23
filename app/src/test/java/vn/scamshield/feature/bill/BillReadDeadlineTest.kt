package vn.scamshield.feature.bill

import kotlinx.coroutines.*
import kotlinx.coroutines.test.runTest
import org.junit.Assert.*
import org.junit.Test

class BillReadDeadlineTest {
    @Test fun deadlineAllowsColdStartAndReleasesSlowReader() = runTest {
        assertEquals(100000L, awaitBillRead { delay(22_000); 100000L })
        var closed = false
        val outcome = awaitBillRead<Long> {
            try { awaitCancellation() } finally { closed = true }
        }
        assertNull(outcome)
        assertTrue(closed)
    }

    @Test fun replacementCancelsOldReaderWithoutPublishingAnError() = runTest {
        var published = false
        val previous = launch(start = CoroutineStart.UNDISPATCHED) {
            awaitBillRead<Long> { awaitCancellation() }
            published = true
        }
        previous.cancelAndJoin()
        assertFalse(published)
        assertEquals(90000L, awaitBillRead { 90000L })
    }
}
