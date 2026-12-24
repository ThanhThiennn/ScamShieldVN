package vn.scamshield.domain

import org.junit.Assert.*
import org.junit.Test
import java.time.LocalDateTime

class BillParserTest {
    @Test fun signedAmountCannotBecomeAnUnsignedSuffix() {
        for (amount in listOf("-1 234 567", "- 100.000", "−1\u202f234\u202f567", "+ 120000")) {
            assertTrue(amount, BillAmounts.suggestions("Số tiền: $amount VND").isEmpty())
        }
        assertEquals(listOf(123000L), BillAmounts.suggestions("Số tiền: -1 234 567 VND\nSố tiền: 123 000 VND"))
    }

    private val now = LocalDateTime.of(2026, 12, 22, 10, 0)
    @Test fun noFeeOrBalance() {
        listOf("Phí", "Số dư", "Số tài khoản", "Mã giao dịch", "Balance", "Fee").forEach {
            assertTrue(it, BillAmounts.suggestions("$it\n2.000 VND").isEmpty())
        }
        assertEquals(listOf(100000L), BillAmounts.suggestions("Số tiền: 100.000 VND Phí: 2.000 VND"))
        assertEquals(listOf(50000L), BillAmounts.suggestions("Phí: 1.000 đ Số tiền: 50.000 VNĐ"))
    }
    @Test fun multipleCandidatesAndFees() {
        assertEquals(listOf(90000L, 100000L), BillAmounts.suggestions(
            "Số tiền: 90.000 đ\nSố tiền: 100.000 đồng\nPhí dịch vụ\n2.000 VNĐ"))
        assertTrue(BillAmounts.suggestions("Số tiền còn lại\n5.000.000 VND").isEmpty())
        assertTrue(BillAmounts.suggestions("Phí dịch vụ\n20.000 dong").isEmpty())
    }
    @Test fun unicodeAndAmbiguousTimestamps() {
        val text = "Số tiền nhận: 120\u202f000 ₫\n01/12/2026 10:00\n02/12/2026 11:00"
        val bill = BillParser.extract(java.text.Normalizer.normalize(text, java.text.Normalizer.Form.NFD))
        assertEquals(listOf(120000L), bill.amounts)
        assertEquals("", bill.fields.time)
        assertTrue(BillParser.extract("").amounts.isEmpty())
    }
    @Test fun formats() {
        listOf("1.000.000,00 VNĐ", "1,000,000.00 VND", "1 000 000 ₫", "1000000").forEach {
            assertEquals(it, 1000000L, BillAmounts.parse(it))
        }
        listOf("1.000,50", "12.1", "-5000", "0", "1,000,00").forEach { assertNull(it, BillAmounts.parse(it)) }
    }
    @Test fun labelsAndValues() {
        val result = BillParser.extract("""
            SỐ TIỀN CHUYỂN KHOẢN
            2.500.000 VNĐ
            Ngày giao dịch: 21/12/2026 14:05:32
            Mã giao dịch: TEST-001
            Người thụ hưởng: NGUYỄN VĂN MẪU
            Ngân hàng thụ hưởng: Vietcombank
            Phí: 500 VND
        """.trimIndent())
        assertEquals(listOf(2500000L), result.amounts)
        assertEquals(BillFields("21/12/2026 14:05:32", "TEST-001", "NGUYỄN VĂN MẪU", "Vietcombank"), result.fields)
        assertTrue(BillParser.review(result.fields, now).uncertainties.isEmpty())
    }
    @Test fun accountNumberIsNotRecipient() {
        val bill = BillParser.extract("Số tài khoản người nhận: 123456789\nTên người nhận: NGUYỄN MẪU\nThời gian: 10:30\n22/12/2026")
        assertEquals("NGUYỄN MẪU", bill.fields.recipient)
        assertEquals("22/12/2026 10:30", bill.fields.time)
        assertTrue(bill.amounts.isEmpty())
    }
    @Test fun reverseDateAndMultiline() {
        val b = BillParser.extract("Transfer amount: 50,000 VND\n10:01 22-12-2026\nRecipient\nTEST USER\nReference\nABCDE")
        assertEquals("22-12-2026 10:01", b.fields.time)
        assertEquals("TEST USER", b.fields.recipient)
        assertEquals("ABCDE", b.fields.reference)
        assertEquals(listOf(50000L), b.amounts)
    }
    @Test fun missingFieldsAndMetadataAreNotFraud() {
        val review = BillParser.review(BillFields("31/02/2026 11:11", "?"), now, true)
        assertEquals(5, review.uncertainties.size)
        assertTrue(review.discrepancies.isEmpty())
    }
    @Test fun futureTimeGracePeriod() {
        fun issues(s: String) = BillParser.review(BillFields(time = s), now).discrepancies.size
        assertEquals(0, issues("22/12/2026 10:05"))
        assertEquals(1, issues("2026-12-22 10:06:00"))
    }
}
