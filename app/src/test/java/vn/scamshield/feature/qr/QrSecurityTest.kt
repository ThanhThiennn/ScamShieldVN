package vn.scamshield.feature.qr

import org.junit.Assert.*
import org.junit.Test
import vn.scamshield.domain.NavigationDecision

class QrSecurityTest {
    @Test fun payloadMatrix() {
        val vectors = mapOf(
            QrKind.URL to listOf("https://example.org", "https://example.org/a?q=1", "http://example.org",
                "example.org", "https://shoppe.vn", "https://a.example/file.apk", "https://tài-liệu.vn",
                "https://xn--fa-hia.de", "https://example.org/%0A", "https://user@example.org",
                "https://[::1]", "https://localhost", "https://co.uk", "https://bit.ly/demo"),
            QrKind.MALFORMED to listOf("https://", "https://x..org", "https://foo bar", "https://a.org:65537",
                "https://a.org\\x", " https://example.org", "", "x".repeat(5001)),
            QrKind.TEXT to listOf("Xin chào", "Gửi mã OTP ngay", "Hẹn bạn ngày mai."),
            QrKind.WIFI to listOf("WIFI:S:Lab;;", "wifi:T:nopass;S:QA;;"),
            QrKind.TEL to listOf("TEL:000", "tel:123"),
            QrKind.SMS to listOf("SMSTO:000:DEMO", "sms:000", "MMSTO:000"),
            QrKind.PAYMENT to listOf("000201", "000201010211"),
            QrKind.UNSUPPORTED to listOf("intent://app", "javascript:void(0)", "file:///x", "geo:0,0",
                "mailto:test@example.org", "BEGIN:VCARD")
        )
        assertEquals(40, vectors.values.sumOf { it.size })
        for ((kind, values) in vectors) for (value in values) {
            val result = preview(value)
            assertEquals(value, kind, result.kind)
            assertEquals(value, value in setOf("https://example.org", "https://example.org/a?q=1"),
                result.decision == NavigationDecision.CONFIRM)
        }
    }
}
