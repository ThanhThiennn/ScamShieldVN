package vn.scamshield.domain

import org.junit.Assert.*
import org.junit.Test

class SignalContextTest {
    private val engine = RuleEngine()
    private fun message(text: String) = engine.analyzeText(text).getOrThrow().signals.map { it.id }
    private fun url(value: String) = engine.analyzeUrl(value).getOrThrow()

    @Test fun entryInKnownAppDoesNotExcuseForwardingOrLinks() {
        val text = "Trong ứng dụng bạn đang mở hãy nhập mã xác thực"
        assertTrue(message(text).isEmpty())
        assertTrue("OTP_REQUEST" in message("$text cho tôi"))
        assertTrue("OTP_REQUEST" in message("$text https://sample.example"))
        assertTrue("OTP_REQUEST" in message("Mở app của bạn, gửi mật khẩu"))
    }

    @Test fun normalizedAndNegatedRequests() {
        assertEquals(listOf("OTP_REQUEST"), message("Chuyển tiếp mã Ｏ Ｔ Ｐ, gửi O_T_P"))
        assertTrue(message("Dung chuyen tiep ma dang nhap! Thanh toán ngày mai.").isEmpty())
        assertTrue("OTP_REQUEST" in message("Cho tôi xin mã bảo mật"))
        assertTrue("OTP_REQUEST" in message("Gửi O\u200bTP"))
    }

    @Test fun combinedInvestmentAndPaymentAreNotDoubleCounted() {
        assertEquals(listOf("REWARD", "ADVANCE_PAYMENT"),
            message("Đầu tư cam kết có lãi. Nạp tiền trước. Nộp phí để nhận quà."))
        assertTrue(message("Góp vốn làm bài, chuyển khoản trước.").isEmpty())
        assertEquals(listOf("ADVANCE_PAYMENT"), message("Nhan tin rieng de lay STK dong phi."))
        assertTrue(message("Không kết bạn để lấy tài khoản đóng phí.").isEmpty())
    }

    @Test fun addressAndCredentialPathHaveSeparateExplanations() {
        assertEquals(15, url("http://192.0.2.7/news").score)
        assertEquals(0, url("https://example.org/login").score)
        assertEquals(Level.SUSPICIOUS, url("http://192.0.2.7/%6cogin").level)
        assertEquals(40, url("https://[2001:db8::7]/otp").score)
        assertEquals(0, url("https://example.org/?next=/otp").score)
        assertTrue(engine.analyzeUrl("https://[fe80::1%25wlan0]/").isFailure)
    }

    @Test fun qrNeverHandsOffAmbiguousHostsOrInstallerPaths() {
        for (raw in listOf("https://0x7f.0x0.0x0.0x1", "https://example.org/a%2EAPK;v=2",
            "https://example.org/download.apk/", "https://shopee.vn:info@example.org")) {
            assertNull(UrlRules.qrDestination(raw))
        }
        assertEquals(60, url("https://shopee.vn:info@example.org").score)
    }
}
