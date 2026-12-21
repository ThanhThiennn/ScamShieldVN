package vn.scamshield.feature.bill

import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import java.text.NumberFormat
import java.util.Locale
import vn.scamshield.core.components.ShieldCard
import vn.scamshield.domain.BillResult
import vn.scamshield.domain.BillStatus

internal fun Long.asVnd() = NumberFormat.getIntegerInstance(Locale.forLanguageTag("vi-VN")).format(this) + " ₫"

internal fun BillStatus.label() = when (this) {
    BillStatus.MATCH -> "Khớp số tiền"
    BillStatus.MISMATCH -> "Sai lệch số tiền"
    BillStatus.INSUFFICIENT_DATA -> "Không đủ dữ liệu"
}

@Composable
internal fun BillResultCard(bill: BillResult) {
    ShieldCard {
        Text(bill.status.label(), style = MaterialTheme.typography.headlineSmall,
            color = if (bill.status == BillStatus.MISMATCH) MaterialTheme.colorScheme.error
            else MaterialTheme.colorScheme.onSurface)
        Text("Số tiền dự kiến · " + bill.expectedAmount.asVnd())
        Text("Số tiền trên ảnh · " + (bill.actualAmount?.asVnd() ?: "Chưa xác nhận"))
        val actual = bill.actualAmount
        if (actual != null && bill.status == BillStatus.MISMATCH) {
            Text("Chênh lệch · " + kotlin.math.abs(actual - bill.expectedAmount).asVnd())
        }
    }
}

