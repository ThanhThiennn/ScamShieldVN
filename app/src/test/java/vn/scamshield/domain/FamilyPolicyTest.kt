package vn.scamshield.domain

import org.junit.Assert.*
import org.junit.Test

class FamilyPolicyTest {
    private val incoming = FamilyLink("pair", "samplePeer", true, false, 10)
    @Test fun eligibleRecipients() {
        val active = incoming.copy(active = true)
        assertEquals(listOf(active), FamilyPolicy.recipients(listOf(incoming, active, active)))
        assertTrue(FamilyPolicy.recipients(listOf(incoming)).isEmpty())
    }
    @Test fun onlyIncomingPendingCanBeAccepted() {
        assertTrue(FamilyPolicy.mayAccept(incoming))
        assertFalse(FamilyPolicy.mayAccept(incoming.copy(incoming = false)))
        assertFalse(FamilyPolicy.mayAccept(incoming.copy(active = true)))
    }
    @Test fun highOnlyAndNeverBill() {
        for (level in Level.entries) for (type in ScanType.entries) {
            assertEquals(level == Level.HIGH && type != ScanType.BILL, FamilyPolicy.shouldNotify(level, type))
        }
    }
    @Test fun noSelfOrMalformedCode() {
        val id = "sampleUser"
        for (peer in listOf(id, "", "a/b", "invalid~pair", "x".repeat(129))) assertFalse(FamilyPolicy.validPeer(id, peer))
        assertTrue(FamilyPolicy.validPeer(id, incoming.peer))
    }
}
