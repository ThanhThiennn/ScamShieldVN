package vn.scamshield.feature.scan

import android.content.Context
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.google.firebase.FirebaseApp
import com.google.firebase.Firebase
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.GenerativeBackend
import com.google.firebase.appcheck.FirebaseAppCheck
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import vn.scamshield.BuildConfig
import vn.scamshield.core.components.ShieldCard
import vn.scamshield.domain.ScanResult
import com.google.firebase.ai.type.Schema
import com.google.firebase.ai.type.generationConfig
import kotlinx.coroutines.tasks.await
import vn.scamshield.domain.explanationInput

private val supportedSignals = setOf(
    "IP_LOGIN", "IDENTITY", "AUTHORITY", "NEW_ACCOUNT", "COMMUNITY",
    "OTP_REQUEST", "PRESSURE", "REWARD", "ADVANCE_PAYMENT", "REMOTE_ACCESS",
    "BRAND_LINK", "LOOKALIKE", "URL_SIGNAL", "SHORT_LINK", "APK", "MISLEADING_USER"
)

internal fun explanationPrompt(result: ScanResult): String {
    val signals = requireNotNull(result.explanationInput()).ruleIds.filter { it in supportedSignals }.joinToString(", ")
    return """
        Giải thích kết quả bộ luật phát hiện lừa đảo bằng tiếng Việt, tối đa 90 từ.
        Trả JSON với summary (tóm tắt), signs (dấu hiệu), reason (lý do), advice (khuyến nghị).
        Mỗi trường là một câu ngắn. Không đưa số, tên riêng, địa chỉ hay yêu cầu nhập dữ liệu.
        IDENTITY là xin thông tin định danh, AUTHORITY là tự xưng đại diện tổ chức,
        NEW_ACCOUNT là yêu cầu chuyển sang tài khoản mới, COMMUNITY là báo cáo chưa được xác minh.
        Điểm chỉ là điểm luật, không phải xác suất.
        Nếu không có dấu hiệu, giải thích rằng các luật hiện tại có thể bỏ sót.
        Không bịa dữ kiện, không khẳng định nội dung an toàn hoặc là lừa đảo, không đưa liên kết.
        Mã dấu hiệu OTP_REQUEST: xin mã bí mật; PRESSURE: thúc giục; REWARD: hứa thưởng;
        ADVANCE_PAYMENT: đòi trả phí hoặc đặt cọc trước; REMOTE_ACCESS: yêu cầu điều khiển từ xa;
        BRAND_LINK/LOOKALIKE: tên miền dễ gây nhầm lẫn; URL_SIGNAL: bất thường về cấu trúc URL;
        IP_LOGIN: đường dẫn đăng nhập hoặc nhập mã trên địa chỉ IP.
        SHORT_LINK: liên kết rút gọn; APK: tệp cài đặt Android; MISLEADING_USER: tên thương hiệu trước dấu @.
        Loại kiểm tra: ${result.type.name}. Mức: ${result.level.name}. Điểm: ${result.score ?: 0}/100.
        Dấu hiệu: ${signals.ifEmpty { "không có" }}.
    """.trimIndent()
}

internal const val GEMINI_MODEL = "gemini-3.5-flash-lite"

internal object GeminiExplanation {
    private val model by lazy {
        Firebase.ai(backend = GenerativeBackend.googleAI()).generativeModel(
            GEMINI_MODEL,
            generationConfig = generationConfig {
                responseMimeType = "application/json"
                responseSchema = Schema.obj(explanationSections.keys.associateWith { Schema.string() })
                maxOutputTokens = 1024
            }
        )
    }
    val limit = ExplanationLimit()

    suspend fun generate(prompt: String): String? {
        check(BuildConfig.GEMINI_ENABLED && FirebaseApp.getInstance().options.projectId == "scamshieldvn-mmb")
        check(FirebaseAppCheck.getInstance().getAppCheckToken(false).await().token.isNotBlank())
        return model.generateContent(prompt).text
    }
}

private fun Context.hasInternet(): Boolean {
    val connectivity = getSystemService(ConnectivityManager::class.java) ?: return false
    val network = connectivity.activeNetwork ?: return false
    val capabilities = connectivity.getNetworkCapabilities(network) ?: return false
    return capabilities.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET) &&
        capabilities.hasCapability(NetworkCapabilities.NET_CAPABILITY_VALIDATED)
}

@Composable
internal fun GeminiExplanationCard(result: ScanResult) {
    val context = LocalContext.current.applicationContext
    val scope = rememberCoroutineScope()
    val configured = remember { BuildConfig.GEMINI_ENABLED && runCatching { FirebaseApp.getInstance() }.isSuccess }
    val localText = remember(result) { offlineExplanation(result) }
    var request by remember(result.id) { mutableStateOf<Job?>(null) }
    var busy by remember(result.id) { mutableStateOf(false) }
    var outcome by remember(result.id) { mutableStateOf<GeminiOutcome?>(null) }
    val explanation = (outcome as? GeminiOutcome.Explained)?.text
    val failure = (outcome as? GeminiOutcome.Failed)?.reason

    ShieldCard {
        Text(if (explanation == null) "Giải thích trên thiết bị" else "Giải thích bằng Gemini",
            style = MaterialTheme.typography.titleMedium)
        Text(explanation ?: localText)

        if (failure != null) Text(failure.notice, color = MaterialTheme.colorScheme.error)
        if (busy) {
            LinearProgressIndicator(Modifier.fillMaxWidth())
            OutlinedButton(onClick = { request?.cancel() }) { Text("Hủy yêu cầu Gemini") }
        }
        if (!configured) {
            Text("Bản này dùng giải thích cục bộ. Gemini đang tắt.", style = MaterialTheme.typography.bodySmall)
        } else if (explanation == null && failure != GeminiFailure.ACCESS && failure != GeminiFailure.BLOCKED) {
            Text("Gemini chỉ nhận loại kiểm tra, điểm, mức rủi ro và mã dấu hiệu khi bạn yêu cầu. Nếu dịch vụ tạm bận, ứng dụng thử lại tối đa hai lần. Google có thể dùng dữ liệu của gói miễn phí để cải thiện sản phẩm.",
                style = MaterialTheme.typography.bodySmall)
            Button(
                enabled = !busy,
                modifier = Modifier.heightIn(min = 48.dp),
                onClick = {
                    if (busy) return@Button
                    if (!GeminiExplanation.limit.acquire(result.id, android.os.SystemClock.elapsedRealtime())) {
                        outcome = GeminiOutcome.Failed(GeminiFailure.LIMIT)
                        return@Button
                    }
                    outcome = null
                    request = scope.launch(start = kotlinx.coroutines.CoroutineStart.UNDISPATCHED) {
                        busy = true
                        try {
                            outcome = requestGemini(
                                result, context::hasInternet,
                                reserve = { GeminiExplanation.limit.reserveAttempt(result.id, android.os.SystemClock.elapsedRealtime()) },
                                generate = GeminiExplanation::generate
                            )
                        } finally {
                            busy = false
                        }
                    }
                }
            ) { Text(if (failure == null) "Giải thích bằng Gemini" else "Thử lại Gemini") }
        }
    }
}
