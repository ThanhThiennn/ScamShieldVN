package vn.scamshield.domain

import org.junit.Assert.*
import org.junit.Test

class RuleEngineRegressionTest {
    private val engine = RuleEngine()

    @Test fun vietnameseWithoutDiacriticsAndNewSignals() {
        val result = engine.analyzeText("Gui ma OTP gap! Dong phi de nhan thuong. Cai AnyDesk.").getOrThrow()
        assertEquals(setOf("OTP_REQUEST", "PRESSURE", "ADVANCE_PAYMENT", "REMOTE_ACCESS"),
            result.signals.map { it.id }.toSet())
        assertEquals(100, result.score)
    }

    @Test fun commonAdviceAndBenignUrgency() {
        val text = "Đừng gửi OTP ngay! Không được chia sẻ màn hình. Mình đi ngay bây giờ."
        assertEquals(0, engine.analyzeText(text).getOrThrow().score)
        val mixed = "Đừng cung cấp mật khẩu, nhưng hãy gửi OTP ngay."
        assertEquals(60, engine.analyzeText(mixed).getOrThrow().score)
    }

    @Test fun avoidsEmailAndWordsInUrlPath() {
        assertEquals(0, engine.analyzeText("Liên hệ demo@shoppe.vn. Xem https://example.org/gui-otp-ngay.").getOrThrow().score)
        assertEquals(15, engine.analyzeText("Xem https://[::1]").getOrThrow().score)
        assertEquals(45, engine.analyzeText("Đọc ở shoppe.vn.").getOrThrow().score)
    }

    @Test fun sharedPayloadRequiresUserInputAndFitsLimits() {
        assertEquals(ScanInput(ScanType.URL, "https://example.org"), incomingText(" https://example.org "))
        assertEquals(ScanInput(ScanType.MESSAGE, "Hãy xem https://example.org"), incomingText("Hãy xem https://example.org"))
        assertNull(incomingText(null))
        assertNull(incomingText("  "))
        assertNull(incomingText("a".repeat(5001)))
    }
}
