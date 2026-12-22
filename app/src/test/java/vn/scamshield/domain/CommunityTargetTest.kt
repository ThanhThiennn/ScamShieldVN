package vn.scamshield.domain

import org.junit.Assert.*
import org.junit.Test

class CommunityTargetTest {
    @Test fun phone() {
        assertEquals("0900000000", CommunityTarget.normalize(Target.PHONE, "+84 900 000 000"))
        assertEquals("0900000000", CommunityTarget.normalize(Target.PHONE, "0900-000-000"))
    }
    @Test fun keepsLeadingZeros() {
        assertEquals("00123456", CommunityTarget.normalize(Target.BANK_ACCOUNT, "0012 3456"))
    }
    @Test fun ignoresSecretsInUrl() {
        assertEquals("example.org/Pay", CommunityTarget.normalize(Target.URL, "https://Example.org:443/Pay?private=test#fragment"))
    }
    @Test fun rejectsInvalidValues() {
        for ((t, s) in listOf(Target.URL to "javascript:test", Target.URL to "https://test@example.org",
            Target.PHONE to "123", Target.BANK_ACCOUNT to "0000ABC", Target.BANK_ACCOUNT to "0".repeat(21))) {
            assertTrue(runCatching { CommunityTarget.normalize(t, s) }.isFailure)
        }
    }
    @Test fun keysSeparateTypes() {
        val x = CommunityTarget.key(Target.PHONE, "0900000000")
        assertTrue(x.matches(Regex("PHONE_[a-f0-9]{64}")))
        assertNotEquals(x, CommunityTarget.key(Target.BANK_ACCOUNT, "0900000000"))
    }
}
