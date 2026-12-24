package vn.scamshield.feature.scan

import vn.scamshield.domain.Level
import vn.scamshield.domain.ScanResult
import vn.scamshield.domain.ScanType

internal fun riskLabel(result: ScanResult): String = when (result.level) {
    Level.HIGH -> "Nguy hiểm"
    Level.SUSPICIOUS -> "Đáng ngờ"
    Level.LOW -> if (result.signals.isEmpty()) "Chưa phát hiện bất thường" else "Mức thấp · Cần lưu ý"
    Level.UNKNOWN -> "Chưa đủ dữ liệu"
}

internal data class OfflineGuidance(val reason: String, val action: String)

internal val guidanceBySignal = mapOf(
    "IDENTITY" to OfflineGuidance("Giấy tờ tùy thân có thể bị dùng để mạo danh bạn.",
        "Không gửi ảnh giấy tờ qua cuộc trò chuyện chưa xác minh."),
    "AUTHORITY" to OfflineGuidance("Danh xưng cơ quan có thể tạo cảm giác tin cậy.",
        "Tự tìm số liên hệ công khai của cơ quan để xác minh."),
    "NEW_ACCOUNT" to OfflineGuidance("Đề nghị đổi nơi nhận tiền có thể đến từ người mạo danh.",
        "Gọi lại số đã lưu từ trước để xác nhận."),
    "COMMUNITY" to OfflineGuidance("Có người đã báo cáo một mục trùng khớp. Báo cáo có thể sai.",
        "Đối chiếu thêm với nguồn độc lập."),
    "OTP_REQUEST" to OfflineGuidance(
        "Yêu cầu cung cấp OTP, mật khẩu hoặc mã xác minh có thể giúp người khác truy cập tài khoản.",
        "Giữ bí mật các mã và tự kiểm tra yêu cầu trong ứng dụng chính thức."
    ),
    "PRESSURE" to OfflineGuidance(
        "Lời thúc giục hoặc đe dọa khiến bạn ít có thời gian kiểm tra nguồn gửi.",
        "Dừng lại và gọi số liên hệ chính thức mà bạn tự tìm được."
    ),
    "REWARD" to OfflineGuidance(
        "Lời hứa trúng thưởng, việc nhẹ lương cao hoặc lợi nhuận dễ dụ bạn đưa tiền hoặc thông tin.",
        "Xác minh chương trình hay nhà tuyển dụng qua kênh chính thức trước khi tiếp tục."
    ),
    "ADVANCE_PAYMENT" to OfflineGuidance(
        "Yêu cầu trả phí hoặc đặt cọc trước có thể là cách lấy tiền mà không cung cấp quyền lợi đã hứa.",
        "Tạm dừng chuyển tiền và kiểm tra điều kiện trực tiếp với đơn vị liên quan."
    ),
    "TRANSFER_REQUEST" to OfflineGuidance(
        "Yêu cầu chuyển tiền có dấu hiệu gây áp lực hoặc đổi nơi nhận.",
        "Gọi lại số đã biết hoặc nhờ ngân hàng tra soát."
    ),
    "RECEIPT_PRESSURE" to OfflineGuidance(
        "Ảnh giao dịch có thể khác với số tiền thực nhận.",
        "Kiểm tra biến động số dư trong ứng dụng ngân hàng trước khi giao hàng."
    ),
    "SIDELOAD" to OfflineGuidance(
        "Cài đặt từ tệp ngoài kho có thể dẫn đến cấp quyền ngoài ý muốn.",
        "Không cài theo tin nhắn. Tra cứu nhà phát hành chính thức."
    ),
    "REMOTE_ACCESS" to OfflineGuidance(
        "Chia sẻ màn hình hoặc cấp quyền điều khiển từ xa có thể để lộ dữ liệu trên thiết bị.",
        "Kết thúc phiên hỗ trợ và xác minh danh tính qua kênh chính thức."
    ),
    "BRAND_LINK" to OfflineGuidance(
        "Tên miền khớp một mẫu giả thương hiệu trong bộ luật.",
        "Tự mở ứng dụng hoặc trang chính thức để tra cứu."
    ),
    "LOOKALIKE" to OfflineGuidance(
        "Tên miền gần giống thương hiệu hoặc đặt tên thương hiệu ở vị trí dễ gây nhầm lẫn.",
        "Tự mở ứng dụng hoặc trang chính thức để tra cứu."
    ),
    "URL_SIGNAL" to OfflineGuidance(
        "Cấu trúc URL có dấu hiệu cần kiểm tra, chẳng hạn giao thức HTTP, địa chỉ IP hoặc tên miền mã hóa.",
        "Đối chiếu tên miền đích và tránh nhập dữ liệu nhạy cảm qua đường dẫn nhận được."
    ),
    "IP_LOGIN" to OfflineGuidance(
        "Liên kết đăng nhập dùng địa chỉ IP nên khó đối chiếu tên miền của tổ chức.",
        "Không nhập thông tin. Tự mở ứng dụng chính thức để kiểm tra."
    ),
    "SHORT_LINK" to OfflineGuidance(
        "Liên kết rút gọn che điểm đến nên khó xác minh trang sẽ mở.",
        "Hãy yêu cầu địa chỉ đầy đủ từ một nguồn bạn tin cậy."
    ),
    "APK" to OfflineGuidance(
        "Đường dẫn chứa tệp cài đặt Android có thể dẫn tới phần mềm ngoài nguồn phân phối chính thức.",
        "Xác minh ứng dụng trong cửa hàng hoặc qua trang công bố của nhà phát triển."
    ),
    "MISLEADING_USER" to OfflineGuidance(
        "Tên thương hiệu nằm trước dấu @, còn máy chủ đích nằm sau dấu này.",
        "So sánh tên miền đích với địa chỉ chính thức trước khi tiếp tục."
    )
)

internal fun offlineExplanation(result: ScanResult): String {
    val summary = when (result.level) {
        Level.HIGH -> "Bộ luật ghi nhận dấu hiệu rủi ro cao. Hãy tạm dừng thao tác để xác minh."
        Level.SUSPICIOUS -> "Bộ luật ghi nhận dấu hiệu đáng ngờ cần xác minh."
        Level.LOW -> if (result.signals.isEmpty()) "Bộ luật hiện tại chưa tìm thấy dấu hiệu cảnh báo."
            else "Bộ luật ghi nhận dấu hiệu cần xem lại dù điểm dưới ngưỡng cảnh báo."
        Level.UNKNOWN -> "Bộ luật chưa có đủ thông tin để đánh giá."
    }
    val guidance = result.signals.sortedByDescending { it.points }
        .mapNotNull { guidanceBySignal[it.id] }.distinct().take(2)
    val generalAdvice = if (result.type == ScanType.URL) {
        "Tự mở trang hoặc ứng dụng chính thức trước khi đăng nhập hay thanh toán."
    } else {
        "Kiểm tra người gửi qua một kênh đã biết trước khi chia sẻ thông tin hoặc chuyển tiền."
    }
    return listOf(
        summary,
        guidance.joinToString(" ") { it.reason },
        if (guidance.isEmpty()) generalAdvice else guidance.map { it.action }.distinct().joinToString(" "),
        "Điểm do bộ luật tính và có thể bỏ sót dấu hiệu."
    ).filter(String::isNotBlank).joinToString("\n\n")
}
