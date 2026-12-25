package vn.scamshield.domain

import org.junit.Assert.*
import org.junit.Test

class UrlReportTargetTest {
    @Test fun neverLookupPartOfAnAmbiguousBankAccount() {
        fun keys(text: String) = UrlReportTarget.extract(ScanInput(ScanType.MESSAGE, text)).map { it.key }
        for (raw in listOf("123456-789", "123456.789", "123456ABC", "123456/0900000000")) {
            assertTrue(raw, keys("STK $raw").isEmpty())
        }
        assertEquals(listOf(CommunityTarget.key(Target.BANK_ACCOUNT, "001234")),
            keys("STK 123456-789, STK 001 234 nhận tiền"))
    }

    @Test fun usesSameExactTargetAsCommunity() {
        val raw = "https://EXAMPLE.ORG:443/a/../track?ref=hidden#top"
        val key = CommunityTarget.key(Target.URL, CommunityTarget.normalize(Target.URL, raw))
        assertEquals(key, UrlReportTarget.from(raw)?.key)
        assertEquals(key, UrlReportTarget.from("example.org/track")?.key)
        assertNotEquals(key, UrlReportTarget.from("example.org/other")?.key)
    }

    @Test fun skipsUnsupportedCommunityTargets() {
        assertNull(UrlReportTarget.from("https://account@example.org"))
        assertNull(UrlReportTarget.from("https://example.org/" + "a".repeat(2048)))
    }
}
