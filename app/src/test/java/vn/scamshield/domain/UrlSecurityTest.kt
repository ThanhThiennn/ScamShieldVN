package vn.scamshield.domain

import org.junit.Assert.*
import org.junit.Test

class UrlSecurityTest {
    @Test fun navigationMatrix() {
        val hosts = listOf("example.org", "abc.com.vn", "shop.co.uk", "blog.blogspot.com",
            "EXAMPLE.ORG:443", "tài-liệu.vn", "xn--fa-hia.de", "127.0.0.1", "[::1]",
            "localhost", "a.invalid", "a.local", "example.org:8080", "name@example.org",
            "bit.ly", "shoppe.vn", "co.uk", "a..com", "a.com:", "a.com:0", "a.com:65536",
            "a%2ecom", "x@y@a.com", "a.com\\x", "a.com\n", "a.com\u200B", "a com", "0x7f000001",
            "127.1", "a.com:-1")
        var total = 0
        for ((i, host) in hosts.withIndex()) {
            for (suffix in listOf("", "/tài-liệu?q=a%2Fb#abc", "/%0a", "/app.apk")) {
                val raw = "https://$host$suffix"
                val result = UrlRules.inspect(raw)
                assertEquals(raw, i < 17, result is UrlAnalysis.Parsed)
                assertEquals(raw, i < 5 && suffix in listOf("", "/tài-liệu?q=a%2Fb#abc"),
                    result.decision == NavigationDecision.CONFIRM)
                total++
            }
        }
        assertEquals(120, total)
    }

    @Test fun boundariesAndPsl() {
        fun info(raw: String) = UrlRules.inspect(raw) as UrlAnalysis.Parsed
        assertEquals("bank.com.vn", info("a.bank.com.vn").effective)
        assertEquals("a.co.uk", info("x.a.co.uk").effective)
        assertEquals(HostKind.PRIVATE_SUFFIX, info("x.a.blogspot.com").kind)
        assertEquals("a.blogspot.com", info("x.a.blogspot.com").effective)
        assertNull(info("x.example").effective)
        assertEquals("xn--fa-hia.de", info("faß.de").ascii)
        assertEquals("faß.de", info("xn--fa-hia.de").unicode)
        assertTrue(info("sһopee.example").mixedScript)
        assertFalse(info("tài-liệu.vn").mixedScript)
        assertTrue(info("faß.de").addedScheme)
        assertEquals("https://example.org/a%2Fb?q=%23", info("example.org/a%2Fb?q=%23").canonical.toString())
        assertTrue(UrlSecurity.confusable("раураӏ", "paypal") != 0 || UrlSecurity.confusable("сосо", "coco") != 0)
        assertEquals(3, UrlSecurity.distance("kitten","sitting"))
        for (bad in listOf("ftp://a.com", "javascript:alert(1)", "https:///x", "//example.org",
            "a.org/%Z", "a.org/" + "x".repeat(4096), " a.org"))
            assertTrue(bad, UrlRules.inspect(bad) is UrlAnalysis.Blocked)
    }
}
