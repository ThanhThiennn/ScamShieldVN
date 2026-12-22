package vn.scamshield.domain

import org.junit.Assert.*
import org.junit.Test

class IntegrationSignalsTest {
    private val engine = RuleEngine()
    private fun scan(input: String) = engine.analyzeText(input).getOrThrow()

    @Test fun unicodeAndAuthority() {
        assertEquals(75, scan("Tôi là nhân viên ngân hàng. Gửi ＯＴＰ ngay").score)
        assertEquals(40, scan("Gu\u200bi OTP").score)
        assertEquals(35, scan("Chụp ảnh căn cước").score)
        assertEquals(0, scan("Không gửi ảnh CCCD. Tôi là nhân viên ngân hàng.").score)
        assertEquals(35, scan("Mẹ chuyển cho con vào tài khoản mới").score)
        assertTrue(engine.analyzeText("\u200b").isFailure)
    }

    @Test fun messageTargetsAreBoundedAndNeverContainRawText() {
        val body = "STK: 0900000000. +84 900 000 001 https://example.org/x?token=secret https://example.net"
        val keys = UrlReportTarget.extract(ScanInput(ScanType.MESSAGE, body)).map { it.key }
        assertEquals(listOf("URL", "PHONE", "BANK_ACCOUNT"), keys.map { it.substringBeforeLast('_') })
        assertEquals(CommunityTarget.key(Target.PHONE, "0900000001"), keys[1])
        assertEquals(UrlReportTarget.from("example.org/x")?.key, keys.first())
        assertEquals(1, UrlReportTarget.extract(ScanInput(ScanType.MESSAGE, "STK 0900000000")).size)
        assertTrue(UrlReportTarget.extract(ScanInput(ScanType.BILL, body)).isEmpty())
    }

    @Test fun optInReclassifiesOnlyOnce() {
        val scan = scan("Gửi OTP ngay")
        assertSame(scan, engine.withCommunity(scan, 0))
        val updated = engine.withCommunity(scan, 1)
        assertEquals(70, updated.score)
        assertEquals(Level.HIGH, updated.level)
        assertSame(updated, engine.withCommunity(updated, 99))
        assertEquals(80, engine.withCommunity(scan, 3).score)
    }

    @Test fun qrRequiresExplicitHttpsAndNoSignal() {
        assertEquals("example.org", UrlRules.qrDestination("https://example.org")?.host)
        for (url in listOf("http://example.org", "example.org", "https://localhost", "https://192.0.2.1",
            "https://shoppe.vn", "https://bit.ly/a", "https://name@example.org", "file:///a"))
            assertNull(url, UrlRules.qrDestination(url))
    }

    @Test fun hostAndLongInputBoundaries() {
        assertEquals("example.org", UrlRules.parse("EXAMPLE.ORG").host)
        assertTrue(engine.analyzeUrl("https://exa\u202emple.org").isFailure)
        assertEquals(15, scan("Địa chỉ 192.0.2.5").score)
        assertEquals(45, engine.analyzeUrl("sh0pee.example").getOrThrow().score)
        assertEquals(60, engine.analyzeUrl("shopeé.example").getOrThrow().score)
        assertTrue(scan("a.".repeat(2500)).score!! in 0..100)
    }
}
