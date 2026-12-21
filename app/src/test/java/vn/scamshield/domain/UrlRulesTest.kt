package vn.scamshield.domain

import java.text.Normalizer
import org.junit.Assert.*
import org.junit.Test

class UrlRulesTest {
    private val engine = RuleEngine()
    private fun scan(s: String) = engine.analyzeUrl(s).getOrThrow()
    @Test fun shoppe() {
        for (url in listOf("www.shoppe.vn","https://SHOPPE.VN./login","shopee.vn.example", "shopee-login.example")) {
            assertEquals(url, Level.SUSPICIOUS, scan(url).level)
            assertEquals(45, scan(url).score)
        }
    }
    @Test fun boundaries() {
        for (url in listOf("shopee.vn","https://help.shopee.vn","example.org/shopee.vn","https://example.org?next=www.shoppe.vn"))
            assertEquals(url,0,scan(url).score)
    }
    @Test fun malformed() {
        for (s in listOf("http://", "www.shoppe.vn:99999", "ftp://shoppe.vn", "javascript:alert(1)", "foo bar", "a@shoppe.vn", "abc..vn"))
            assertTrue(s,engine.analyzeUrl(s).isFailure)
    }
    @Test fun suspiciousSignals() {
        assertEquals(60,scan("https://shopee.vn@evil.example").score)
        assertEquals(15,scan("bit.ly/demo").score)
        assertEquals(15,scan("https://vídụ.vn").score)
        assertEquals(80,scan("shoppe.vn/download.apk").score)
        assertEquals(45,engine.analyzeText("Xem www.shoppe.vn hoặc www.shoppe.vn.").getOrThrow().score)
    }
    @Test fun vietnamese() {
        val input = "Bạn trúng thưởng! Gửi mã OTP ngay"
        for (form in listOf(Normalizer.Form.NFC, Normalizer.Form.NFD))
            assertEquals(80, engine.analyzeText(Normalizer.normalize(input,form)).getOrThrow().score)
    }
}
