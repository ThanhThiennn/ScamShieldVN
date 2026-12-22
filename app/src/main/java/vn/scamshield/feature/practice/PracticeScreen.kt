package vn.scamshield.feature.practice

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.ui.unit.dp
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import vn.scamshield.core.components.Hint
import vn.scamshield.core.components.Page
import vn.scamshield.core.components.PrimaryButton
import vn.scamshield.core.components.ShieldCard

internal data class Scenario(val message: String, val choices: List<String>, val correct: Int, val feedback: String)

internal val scenarios = listOf(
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
        2, "Quyền điều khiển từ xa có thể cho người khác xem hoặc thao tác trên thiết bị của bạn."),
    Scenario("Một tài khoản mới dùng ảnh của anh trai bạn, nhắn cần chuyển tiền gấp vì vừa mất máy.",
        listOf("Gọi qua số cũ hoặc xác minh với gia đình", "Chuyển một phần trước", "Tin vì ảnh đại diện đúng"),
        0, "Tên và ảnh có thể bị sao chép. Hãy xác minh bằng một kênh độc lập đã biết."),
    Scenario("Nhà tuyển dụng hứa thu nhập cao tại nhà nhưng yêu cầu đặt cọc trước khi nhận việc.",
        listOf("Đặt cọc nếu có biên nhận", "Vay bạn để thử việc", "Dừng lại và kiểm tra đơn vị tuyển dụng"),
        2, "Yêu cầu đóng tiền trước khi làm việc là dấu hiệu đáng ngờ. Hãy đối chiếu thông tin qua kênh tuyển dụng chính thức."),
    Scenario("Tin nhắn báo đơn hàng chậm, kèm đường dẫn rút gọn để cập nhật địa chỉ.",
        listOf("Bấm xem rồi quyết định", "Mở ứng dụng mua hàng để kiểm tra đơn", "Sao chép và mở bằng trình duyệt riêng tư"),
        1, "Địa chỉ rút gọn che máy chủ đích. Hãy vào ứng dụng đã cài để kiểm tra trạng thái đơn hàng."),
    Scenario("Một người tự xưng là nhân viên ngân hàng báo thẻ sắp bị khóa và đề nghị đọc số thẻ qua điện thoại.",
        listOf("Kết thúc cuộc gọi, tự liên hệ ngân hàng", "Đọc số để được hỗ trợ", "Gửi ảnh thẻ thay cho việc đọc số"),
        0, "Người gọi có thể giả danh. Hãy tự gọi số hỗ trợ in trên thẻ hoặc trong ứng dụng chính thức.")
)

internal data class PracticeState(val answers: List<Int> = emptyList(), val reviewing: Boolean = false) {
    val index get() = answers.size - if (reviewing) 1 else 0
    val finished get() = index == scenarios.size
    val answer get() = if (reviewing) answers.last() else -1
    val score get() = answers.indices.count { answers[it] == scenarios[it].correct }

    fun choose(question: Int, choice: Int): PracticeState =
        if (!finished && !reviewing && index == question && choice in scenarios[index].choices.indices)
            PracticeState(answers + choice, true) else this

    fun next() = if (reviewing) copy(reviewing = false) else this

    fun save() = (answers + if (reviewing) 1 else 0).toIntArray()

    companion object {
        fun restore(saved: IntArray): PracticeState {
            if (saved.size !in 1..scenarios.size + 1 || saved.last() !in 0..1) return PracticeState()
            val answers = saved.dropLast(1)
            if (answers.indices.any { answers[it] !in scenarios[it].choices.indices } ||
                (answers.isEmpty() && saved.last() == 1)) return PracticeState()
            return PracticeState(answers, saved.last() == 1)
        }
    }
}

@Composable
fun PracticeScreen() {
    var saved by rememberSaveable { mutableStateOf(PracticeState().save()) }
    val state = remember(saved) { PracticeState.restore(saved) }
    val index = state.index
    val answer = state.answer

    Page {
        if (state.finished) {
            ShieldCard {
                Text("Bạn trả lời đúng ${state.score}/${scenarios.size} câu", style = MaterialTheme.typography.headlineSmall)
                Text("Khi ai đó thúc giục, hãy dừng lại và xác minh qua kênh chính thức.")
            }
            PrimaryButton("Luyện lại") { saved = PracticeState().save() }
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
                    onClick = { saved = PracticeState.restore(saved).choose(index, choice).save() },
                    enabled = answer < 0, modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)
                ) { Text(label) }
            }
            if (answer >= 0) {
                Text(if (answer == scenario.correct) "Chính xác" else "Đáp án: ${scenario.choices[scenario.correct]}",
                    style = MaterialTheme.typography.titleMedium)
                Hint(scenario.feedback)
                PrimaryButton(if (index == scenarios.lastIndex) "Xem tổng kết" else "Câu tiếp theo") {
                    saved = PracticeState.restore(saved).next().save()
                }
            }
        }
    }
}
