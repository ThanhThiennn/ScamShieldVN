package vn.scamshield.feature.scan

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.google.firebase.FirebaseApp
import com.google.firebase.Firebase
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.GenerativeBackend
import com.google.firebase.appcheck.FirebaseAppCheck
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeout
import vn.scamshield.BuildConfig
import vn.scamshield.core.components.ShieldCard
import vn.scamshield.domain.ScanResult
import vn.scamshield.platform.aiAppCheckProvider

private val supportedSignals = setOf(
    "OTP_REQUEST", "PRESSURE", "REWARD", "ADVANCE_PAYMENT", "REMOTE_ACCESS",
    "BRAND_LINK", "LOOKALIKE", "URL_SIGNAL", "SHORT_LINK", "APK", "MISLEADING_USER"
)

internal fun explanationPrompt(result: ScanResult): String {
    val signals = result.signals.map { it.id }.filter { it in supportedSignals }.joinToString(", ")
    return """
        Giải thích kết quả bộ luật phát hiện lừa đảo bằng tiếng Việt, tối đa 90 từ.
        Nêu dấu hiệu chính và 2 hành động an toàn cụ thể. Điểm chỉ là điểm luật, không phải xác suất.
        Nếu không có dấu hiệu, giải thích rằng các luật hiện tại có thể bỏ sót.
        Không bịa dữ kiện, không khẳng định nội dung an toàn hoặc là lừa đảo, không đưa liên kết.
        Mã dấu hiệu OTP_REQUEST: xin mã bí mật; PRESSURE: thúc giục; REWARD: hứa thưởng;
        ADVANCE_PAYMENT: đòi trả phí hoặc đặt cọc trước; REMOTE_ACCESS: yêu cầu điều khiển từ xa;
        BRAND_LINK/LOOKALIKE: tên miền dễ gây nhầm lẫn; URL_SIGNAL: bất thường về cấu trúc URL;
        SHORT_LINK: liên kết rút gọn; APK: tệp cài đặt Android; MISLEADING_USER: tên thương hiệu trước dấu @.
        Loại kiểm tra: ${result.type.name}. Mức: ${result.level.name}. Điểm: ${result.score ?: 0}/100.
        Dấu hiệu: ${signals.ifEmpty { "không có" }}.
    """.trimIndent()
}

private object GeminiExplanation {
    private val model by lazy {
        FirebaseAppCheck.getInstance().installAppCheckProviderFactory(aiAppCheckProvider())
        Firebase.ai(backend = GenerativeBackend.googleAI()).generativeModel("gemini-3.5-flash-lite")
    }

    suspend fun explain(result: ScanResult): String =
        withTimeout(25_000) { model.generateContent(explanationPrompt(result)).text.orEmpty().trim().take(1600) }
}

@Composable
internal fun GeminiExplanationCard(result: ScanResult) {
    val scope = rememberCoroutineScope()
    val configured = remember { BuildConfig.GEMINI_ENABLED && runCatching { FirebaseApp.getInstance() }.isSuccess }
    var busy by remember(result.id) { mutableStateOf(false) }
    var text by remember(result.id) { mutableStateOf("") }
    var error by remember(result.id) { mutableStateOf("") }

    ShieldCard {
        Text("Giải thích bằng Gemini", style = MaterialTheme.typography.titleMedium)
        Text("Khi bạn yêu cầu, app chỉ gửi loại kiểm tra, điểm, mức rủi ro và mã dấu hiệu.")
        if (!configured) Text("Gemini khả dụng trên bản Cloud đã cấu hình Firebase.")
        if (busy) LinearProgressIndicator(Modifier.fillMaxWidth())
        if (text.isNotEmpty()) {
            Text(text)
            Text("Giải thích tự động từ Gemini.", style = MaterialTheme.typography.bodySmall)
        }
        if (error.isNotEmpty()) Text(error, color = MaterialTheme.colorScheme.error)
        if (text.isEmpty()) Button(
            enabled = configured && !busy,
            modifier = Modifier.heightIn(min = 48.dp),
            onClick = {
                busy = true
                error = ""
                scope.launch {
                    try {
                        text = GeminiExplanation.explain(result)
                        if (text.isBlank()) error = "Gemini chưa trả về nội dung. Bạn có thể thử lại."
                    } catch (_: TimeoutCancellationException) {
                        error = "Gemini phản hồi chậm. Hãy thử lại."
                    } catch (e: CancellationException) {
                        throw e
                    } catch (_: Exception) {
                        error = "Chưa kết nối được Gemini. Kiểm tra Internet hoặc cấu hình Firebase AI Logic và App Check."
                    } finally {
                        busy = false
                    }
                }
            }
        ) { Text(if (error.isEmpty()) "Giải thích kết quả" else "Thử lại") }
    }
}
