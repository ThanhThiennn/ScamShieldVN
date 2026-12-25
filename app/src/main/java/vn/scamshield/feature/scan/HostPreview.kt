package vn.scamshield.feature.scan

import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.text.font.FontWeight
import vn.scamshield.domain.*

internal fun UrlAnalysis.Blocked.reasonForUser() = when (rule) {
    "URL_INPUT" -> "URL có khoảng trắng, dấu gạch chéo ngược hoặc ký tự không hợp lệ."
    "URL_SCHEME" -> "Chỉ hỗ trợ địa chỉ HTTP hoặc HTTPS."
    "URL_PORT" -> "Cổng không hợp lệ. Hãy nhập số từ 1 đến 65535."
    "URL_HOST" -> "Thiếu tên máy chủ hoặc tên máy chủ không hợp lệ."
    "URL_ESCAPE" -> "Mã hóa URL không hợp lệ. Sau % cần đúng hai chữ số thập lục phân."
    "URL_NUMERIC" -> "Địa chỉ số không đúng định dạng IP."
    else -> "Cấu trúc URL không hợp lệ. Hãy kiểm tra máy chủ và cổng."
} + " Không cho phép mở."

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
        HostKind.IPV4 -> "Địa chỉ IPv4"
        HostKind.IPV6 -> "Địa chỉ IPv6"
        HostKind.LOCAL -> "Máy chủ cục bộ"
        HostKind.SUFFIX_ONLY -> "Chỉ có hậu tố"
        HostKind.UNKNOWN_SUFFIX -> "Không xác định được miền đăng ký theo danh sách hậu tố (PSL)"
    })
    if (info.canonical.rawUserInfo != null) Text("Chú ý phần trước dấu @. Máy chủ nằm sau dấu @.")
    if (info.decision == NavigationDecision.BLOCK)
        Text("Chặn mở từ QR theo điều kiện điều hướng, độc lập với mức điểm cảnh báo.")
}
