package vn.scamshield.domain

import org.junit.Assert.*
import org.junit.Test

class SmsContextTest {
    private fun scan(s: String) = RuleEngine().analyzeText(s).getOrThrow()
    @Test fun contextualEvidence() {
        for (s in listOf("Ngân hàng xác nhận chuyển khoản", "CTV không cần đặt cọc",
            "Cảnh báo lừa đảo vay nhanh nộp phí để giải ngân", "Đừng cài file APK",
            "Ngân hàng không bao giờ yêu cầu đọc mã OTP", "Công an nhắc không chuyển tiền gấp")) {
            assertEquals(s, Level.LOW, scan(s).level)
        }
        for (s in listOf("CTV nạp tiền nhận hoa hồng", "Gửi O_T_P", "Cài file APK",
            "Chuyển nhầm, chuyển lại vào ví khác", "Đầu tư cam kết lợi nhuận",
            "Thu hồi tiền hãy nộp phí", "Video bị lỗi, chuyển tiền gấp",
            "Biên lai đây, giao hàng ngay đừng đợi báo có", "Cứu trợ gửi tiền vào ví riêng")) {
            assertNotEquals(s, Level.LOW, scan(s).level)
        }
        assertEquals(1, scan("CTV đặt cọc mở đơn, đóng phí để nhận quà").signals.size)
    }
    @Test(timeout = 5000) fun bounded() {
        scan("không nên ".repeat(490) + "đọc mã OTP")
        scan("x".repeat(4980) + " Gửi OTP ngay")
    }
}
