package vn.scamshield.feature.scan

import org.junit.Assert.*
import org.junit.Test
import vn.scamshield.domain.*

class ExplanationPromptTest {
    @Test fun sendsOnlyStaticSignalCodesAndLevel() {
        val result = ScanResult("private-id", ScanType.MESSAGE, 40, Level.SUSPICIOUS,
            listOf(Signal("OTP_REQUEST", "private-description", 40), Signal("private-custom-id", "", 0)),
            "private-advice", Status.PARTIAL, 123456789)
        val prompt = requireNotNull(ExplanationPayload.from(result)).prompt()
        assertTrue(prompt.contains("Dấu hiệu: OTP_REQUEST"))
        assertFalse(prompt.contains("40/100"))
        assertFalse(prompt.contains("private-"))
        assertFalse(prompt.contains("123456789"))
    }
}
