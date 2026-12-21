package vn.scamshield.domain

import org.junit.Assert.*
import org.junit.Test

class BillAmountsTest {
    @Test fun parsesWholeVnd() {
        for (value in listOf("100000", "100.000 ₫", "100,000 VND", "100\u00a0000 đồng")) {
            assertEquals(value, 100_000L, BillAmounts.parse(value))
        }
        for (value in listOf("", "0", "-100", "1,50", "12.34", "1.234,567", "1e6", "9223372036854775808")) {
            assertNull(value, BillAmounts.parse(value))
        }
    }

    @Test fun suggestsTransferAmountWithoutFeeOrAccount() {
        assertEquals(listOf(100_000L), BillAmounts.suggestions(
            "BIÊN LAI MẪU\nSố tiền chuyển khoản: 100.000 VND\nPhí: 2.000 VND\nSố tài khoản: 1934250012"
        ))
        assertEquals(listOf(90_000L), BillAmounts.suggestions("Số tiền\n90.000 đ"))
        assertEquals(emptyList<Long>(), BillAmounts.suggestions("Mã giao dịch: 453524\nNgày: 12/12/2026"))
    }

    @Test fun onlyComparesConfirmedAmount() {
        fun check(actual: Long?) = BillAmounts.checkBill(BillInput(100_000, actual)).getOrThrow().status
        assertEquals(BillStatus.MATCH, check(100_000))
        assertEquals(BillStatus.MISMATCH, check(90_000))
        assertEquals(BillStatus.INSUFFICIENT_DATA, check(null))
        assertTrue(BillAmounts.checkBill(BillInput(0, 90_000)).isFailure)
    }
}
