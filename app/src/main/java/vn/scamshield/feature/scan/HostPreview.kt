package vn.scamshield.feature.scan

import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.text.font.FontWeight
import vn.scamshield.domain.*

@Composable
internal fun HostPreview(info: UrlAnalysis.Parsed) {
    if (info.addedScheme) Text("Đã bổ sung HTTPS để phân tích.")
    Text("Tên miền đăng ký", style = MaterialTheme.typography.labelMedium)
    Text(info.effective ?: "Không xác định", fontWeight = FontWeight.Bold,
        color = MaterialTheme.colorScheme.primary, style = MaterialTheme.typography.titleMedium)
    Text("Máy chủ đầy đủ (ASCII)")
    Text(info.ascii)
    if (info.unicode != info.ascii) {
        Text("Dạng Unicode")
        Text(info.unicode)
    }
    if (info.mixedScript) Text("Một nhãn chứa nhiều hệ chữ. Hãy đối chiếu dạng ASCII.")
    Text(when (info.kind) {
        HostKind.PRIVATE_SUFFIX -> "Hậu tố riêng của nền tảng · " + info.suffix
        HostKind.DOMAIN -> "Hậu tố công cộng · " + info.suffix
        HostKind.IPV4, HostKind.IPV6 -> "Địa chỉ IP"
        HostKind.LOCAL -> "Máy chủ cục bộ"
        HostKind.SUFFIX_ONLY -> "Chỉ có hậu tố"
        HostKind.UNKNOWN_SUFFIX -> "Chưa xác định được hậu tố"
    })
}
