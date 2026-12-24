package vn.scamshield.domain

import org.junit.Assert.*
import org.junit.Test

class VietQrTest {
    @Test fun independentCrcAndTlv() {
        assertEquals(0x29B1, VietQrParser.crc16("123456789"))
        val rows = checkNotNull(javaClass.getResourceAsStream("/evaluation/vietqr.tsv"))
            .bufferedReader().use { it.readLines() }
        assertEquals(38, rows.size)
        rows.forEachIndexed { index, line ->
            val (label, raw) = line.split('\t')
            val expected = when (label) {
                "Invalid" -> PaymentPreview.Invalid
                "BadChecksum" -> PaymentPreview.BadChecksum
                "Unsupported" -> PaymentPreview.Unsupported
                "NONE" -> PaymentPreview.VietQr(null)
                else -> PaymentPreview.VietQr(label.toLong())
            }
            assertEquals("vector " + (index + 1), expected, VietQrParser.parse(raw))
        }
    }
}
