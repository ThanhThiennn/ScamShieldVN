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
import kotlinx.coroutines.launch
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

    suspend fun generate(prompt: String): String? = model.generateContent(prompt).text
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
    var busy by remember(result.id) { mutableStateOf(false) }
    var outcome by remember(result.id) { mutableStateOf<GeminiOutcome?>(null) }
    val explanation = (outcome as? GeminiOutcome.Explained)?.text
    val failure = (outcome as? GeminiOutcome.Failed)?.reason

    ShieldCard {
        Text(if (explanation == null) "Giải thích trên thiết bị" else "Giải thích bằng Gemini",
            style = MaterialTheme.typography.titleMedium)
        Text(explanation ?: localText)

        if (failure != null) Text(failure.notice, color = MaterialTheme.colorScheme.error)
        if (busy) LinearProgressIndicator(Modifier.fillMaxWidth())
        if (!configured) {
            Text("Gemini khả dụng trên bản Cloud đã cấu hình Firebase.", style = MaterialTheme.typography.bodySmall)
        } else if (explanation == null) {
            Text("Gemini chỉ nhận loại kiểm tra, điểm, mức rủi ro và mã dấu hiệu khi bạn yêu cầu.",
                style = MaterialTheme.typography.bodySmall)
            Button(
                enabled = !busy,
                modifier = Modifier.heightIn(min = 48.dp),
                onClick = {
                    busy = true
                    outcome = null
                    scope.launch {
                        try {
                            outcome = requestGemini(result, context::hasInternet, generate = GeminiExplanation::generate)
                        } finally {
                            busy = false
                        }
                    }
                }
            ) { Text(if (failure == null) "Giải thích bằng Gemini" else "Thử lại Gemini") }
        }
    }
}
