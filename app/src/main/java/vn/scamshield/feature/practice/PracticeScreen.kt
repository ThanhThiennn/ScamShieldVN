package vn.scamshield.feature.practice

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import vn.scamshield.core.components.Hint
import vn.scamshield.core.components.Page
import vn.scamshield.core.components.PrimaryButton
import vn.scamshield.core.components.ShieldCard

private data class Scenario(val message: String, val choices: List<String>, val correct: Int, val feedback: String)

private val scenarios = listOf(
    Scenario("Người gọi tự xưng là nhân viên ngân hàng và xin mã OTP để hủy một giao dịch.",
        listOf("Đọc mã OTP để hủy ngay", "Cúp máy, mở app ngân hàng để kiểm tra", "Gửi ảnh màn hình chứa mã OTP"),
        1, "OTP dùng để xác nhận thao tác của bạn. Hãy kiểm tra giao dịch và gọi qua kênh chính thức."),
    Scenario("Bạn nhận link trúng thưởng và được yêu cầu chuyển 50.000 ₫ phí nhận quà.",
        listOf("Chuyển phí vì số tiền nhỏ", "Nhờ người khác chuyển hộ", "Dừng giao dịch và xác minh chương trình"),
        2, "Yêu cầu đóng phí trước để nhận quà là dấu hiệu đáng ngờ. Hãy kiểm tra chương trình qua nguồn chính thức."),
    Scenario("Một người gửi ảnh bill 100.000 ₫ và giục bạn giao hàng ngay.",
        listOf("Kiểm tra tiền đã vào tài khoản", "Giao hàng vì số tiền trên ảnh khớp", "Tin ảnh nếu có logo ngân hàng"),
        0, "Ảnh bill có thể bị sửa. Hãy kiểm tra số dư hoặc lịch sử giao dịch trong app ngân hàng trước khi giao hàng."),
    Scenario("Mã QR trên bảng thông báo mở một trang yêu cầu đăng nhập ngân hàng.",
        listOf("Đăng nhập nếu trang có HTTPS", "Đóng trang và mở app ngân hàng chính thức", "Gửi đường dẫn cho bạn bè đăng nhập thử"),
        1, "HTTPS bảo vệ kết nối. Hãy tự mở app ngân hàng để tránh nhập thông tin vào trang giả mạo."),
    Scenario("Người hỗ trợ qua chat bảo bạn cài ứng dụng điều khiển máy từ xa để giải ngân.",
        listOf("Cài nếu họ biết tên mình", "Cài rồi cấp quyền tạm thời", "Dừng trao đổi, xác minh qua tổ chức cho vay"),
        2, "Quyền điều khiển từ xa có thể cho người khác xem hoặc thao tác trên thiết bị của bạn.")
)

@Composable
fun PracticeScreen() {
    var index by rememberSaveable { mutableIntStateOf(0) }
    var answer by rememberSaveable { mutableIntStateOf(-1) }
    var score by rememberSaveable { mutableIntStateOf(0) }

    Page {
        if (index == scenarios.size) {
            ShieldCard {
                Text("Bạn trả lời đúng $score/${scenarios.size} câu", style = MaterialTheme.typography.headlineSmall)
                Text("Khi ai đó thúc giục, hãy dừng lại và xác minh qua kênh chính thức.")
            }
            PrimaryButton("Luyện lại") { index = 0; answer = -1; score = 0 }
        } else {
            val scenario = scenarios[index]
            Text("Câu ${index + 1}/${scenarios.size}", style = MaterialTheme.typography.labelLarge)
            LinearProgressIndicator(
                progress = { (index + if (answer >= 0) 1 else 0).toFloat() / scenarios.size },
                modifier = Modifier.fillMaxWidth()
            )
            ShieldCard { Text(scenario.message, style = MaterialTheme.typography.titleMedium) }
            Text("Bạn sẽ làm gì?")
            scenario.choices.forEachIndexed { choice, label ->
                OutlinedButton(
                    onClick = { answer = choice; if (choice == scenario.correct) score++ },
                    enabled = answer < 0, modifier = Modifier.fillMaxWidth()
                ) { Text(label) }
            }
            if (answer >= 0) {
                Text(if (answer == scenario.correct) "Chính xác" else "Đáp án: ${scenario.choices[scenario.correct]}",
                    style = MaterialTheme.typography.titleMedium)
                Hint(scenario.feedback)
                PrimaryButton(if (index == scenarios.lastIndex) "Xem tổng kết" else "Câu tiếp theo") {
                    answer = -1
                    index++
                }
            }
        }
    }
}
