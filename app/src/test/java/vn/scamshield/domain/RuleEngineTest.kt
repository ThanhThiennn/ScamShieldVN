package vn.scamshield.domain

import org.junit.Assert.*
import org.junit.Test

class RuleEngineTest {
    private val engine = RuleEngine()
    private fun scan(text: String) = engine.analyzeText(text).getOrThrow()
    @Test fun input() {
        listOf("", " ", "a".repeat(5001)).forEach { assertTrue(engine.analyzeText(it).isFailure) }
        assertEquals(0,scan("a".repeat(5000)).score)
    }
    @Test fun once() {
        assertEquals(40,scan("Gửi mã OTP, cung cấp OTP").score)
        assertEquals(0,scan("Không bao giờ cung cấp OTP").score)
    }
    @Test fun combined() {
        assertEquals(80,scan("Bạn trúng thưởng! Gửi OTP ngay").score)
        assertEquals(100,scan("Trúng thưởng! Gửi OTP gấp http://vietbank-login.example").score)
    }
    @Test fun boundaries() {
        assertEquals(listOf(Level.LOW,Level.SUSPICIOUS,Level.SUSPICIOUS,Level.HIGH),
            listOf(34,35,69,70).map(engine::level))
    }
    @Test fun urls() {
        listOf("abc","ftp://site.example","https://","https://a.example b").forEach {
            assertTrue(engine.analyzeUrl(it).isFailure)
        }
        assertEquals(15,engine.analyzeUrl("http://user@127.0.0.1").getOrThrow().score)
        assertEquals(15,engine.analyzeUrl("https://a.vietbank-login.example").getOrThrow().score)
        assertEquals(0,engine.analyzeUrl("https://notvietbank-login.example").getOrThrow().score)
    }
}
