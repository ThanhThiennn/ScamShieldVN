package vn.scamshield.feature.scan

import org.junit.Assert.*
import org.junit.Test
import vn.scamshield.domain.RuleEngine

class OfflineExplanationTest {
    @Test fun badgeSeparatesNoSignalsFromAPositiveLowScore() {
        val engine = RuleEngine()
        val clean = engine.analyzeUrl("https://example.org").getOrThrow()
        val low = engine.analyzeUrl("https://bit.ly/test-placeholder").getOrThrow()
        assertEquals("Chưa phát hiện bất thường", riskLabel(clean))
        assertEquals("Mức thấp · Cần lưu ý", riskLabel(low))
        assertEquals("Mức thấp · Cần lưu ý", riskLabel(engine.withCommunity(clean, 1)))
        assertEquals("Đáng ngờ", riskLabel(engine.analyzeText("Gửi mã OTP").getOrThrow()))
        assertEquals("Nguy hiểm", riskLabel(engine.analyzeText("Bạn trúng thưởng! Gửi mã OTP ngay.").getOrThrow()))
    }

    @Test fun explainsRiskAndGivesPracticalActions() {
        val result = RuleEngine().analyzeText("Bạn trúng thưởng! Gửi mã OTP ngay.").getOrThrow()
        val explanation = offlineExplanation(result)
        assertTrue(explanation.contains("rủi ro cao"))
        assertTrue(explanation.contains("OTP"))
        assertTrue(explanation.contains("ứng dụng chính thức"))
        assertTrue(explanation.contains("có thể bỏ sót"))
        assertEquals(80, result.score)
    }

    @Test fun distinguishesLowScoresWithAndWithoutSignals() {
        val engine = RuleEngine()
        val empty = offlineExplanation(engine.analyzeUrl("https://example.org").getOrThrow())
        val short = offlineExplanation(engine.analyzeUrl("https://bit.ly/test-placeholder").getOrThrow())
        assertTrue(empty.contains("chưa tìm thấy"))
        assertTrue(short.contains("Liên kết rút gọn"))
        assertFalse(short.contains("chưa tìm thấy"))
    }
}
