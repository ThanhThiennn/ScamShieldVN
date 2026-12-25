package vn.scamshield.domain

import org.junit.Assert.*
import org.junit.Test

class VietQrTest {
    @Test fun amountAndTruncation() {
        // Synthetic all-zero recipient, tag 54 updated from 120000. CRC by binascii.crc_hqx.
        val raw = "00020101021238520010A000000727012200060000000108000000000208QRIBFTTA530370454061500005802VN6304A6D1"
        assertEquals(PaymentPreview.VietQr(150000), VietQrParser.parse(raw))
        assertEquals(PaymentPreview.BadChecksum, VietQrParser.parse(raw.replace("150000", "151000")))
        for (invalid in listOf("000201", raw.dropLast(4), raw.dropLast(2), raw.replace("5406", "5499")))
            assertEquals(PaymentPreview.Invalid, VietQrParser.parse(invalid))
    }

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
