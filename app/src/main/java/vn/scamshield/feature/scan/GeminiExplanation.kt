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
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import vn.scamshield.BuildConfig
import vn.scamshield.core.components.ShieldCard
import vn.scamshield.domain.ScanResult
import vn.scamshield.data.remote.GeminiRepository
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.Lifecycle

private fun Context.hasInternet(): Boolean {
    val connectivity = getSystemService(ConnectivityManager::class.java) ?: return false
    val network = connectivity.activeNetwork ?: return false
    val capabilities = connectivity.getNetworkCapabilities(network) ?: return false
    return capabilities.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET) &&
        capabilities.hasCapability(NetworkCapabilities.NET_CAPABILITY_VALIDATED)
}

@Composable
internal fun GeminiExplanationCard(result: ScanResult, verifiedUid: String?) {
    val context = LocalContext.current.applicationContext
    val scope = rememberCoroutineScope()
    val demo = BuildConfig.DEBUG && BuildConfig.LOCAL_FIREBASE
    val cloud = BuildConfig.GEMINI_ENABLED && !BuildConfig.GUEST_ONLY && !demo
    val localText = remember(result) { offlineExplanation(result) }
    var request by remember { mutableStateOf<Job?>(null) }
    var busy by remember { mutableStateOf(false) }
    var outcome by remember { mutableStateOf<GeminiOutcome?>(null) }
    var consent by remember { mutableStateOf(false) }
    val explanation = (outcome as? GeminiOutcome.Explained)?.text
    val failure = (outcome as? GeminiOutcome.Failed)?.reason
    LifecycleEventEffect(Lifecycle.Event.ON_STOP) {
        request?.cancel()
        consent = false
    }
    ShieldCard {
        Text("Giải thích trên thiết bị", style = MaterialTheme.typography.titleMedium)
        Text(localText)
        if (demo || cloud) {
            HorizontalDivider()
            Text(if (demo) "Mô phỏng Gemini · Không gọi API" else "Gemini · Thử nghiệm nội bộ",
                style = MaterialTheme.typography.titleMedium)
            if (cloud && verifiedUid == null) {
                Text("Cần đăng nhập và xác minh email để yêu cầu giải thích.")
            } else if (explanation != null) {
                if (!demo) Text(when ((outcome as GeminiOutcome.Explained).source) {
                    ExplanationSource.FRESH -> "Gemini vừa trả lời"
                    ExplanationSource.ROOM -> "Giải thích AI đã lưu trên thiết bị"
                    ExplanationSource.SHARED -> "Giải thích AI đã lưu và kiểm duyệt"
                }, style = MaterialTheme.typography.titleSmall)
                Text(explanation)
                Text(if (demo) "Dữ liệu mô phỏng tại máy." else "Gemini chọn thứ tự ưu tiên. Lời khuyên lấy từ bộ hướng dẫn tại máy.",
                    style = MaterialTheme.typography.bodySmall)
            } else if (busy) {
                LinearProgressIndicator(Modifier.fillMaxWidth())
                OutlinedButton(onClick = { request?.cancel() }) { Text("Hủy yêu cầu Gemini") }
            } else {
                if (failure != null) Text(failure.notice, color = MaterialTheme.colorScheme.error)
                if (cloud) {
                    Text("Ưu tiên bản lưu tối đa 7 ngày. Khi cần, tra khóa chung và chỉ gửi loại kiểm tra, mức cảnh báo và mã dấu hiệu kèm mô tả chuẩn. Không gửi nội dung gốc. Google có thể lưu, cho người đánh giá và dùng dữ liệu miễn phí để cải thiện sản phẩm. Chỉ dành cho nhóm phát triển từ 18 tuổi tại Việt Nam.",
                        style = MaterialTheme.typography.bodySmall)
                    Row(verticalAlignment = androidx.compose.ui.Alignment.CenterVertically) {
                        Checkbox(consent, { consent = it })
                        Text("Tôi đủ điều kiện và đồng ý gửi dữ liệu nêu trên.", style = MaterialTheme.typography.bodyMedium)
                    }
                }
                if (failure !in setOf(GeminiFailure.ACCESS, GeminiFailure.MODEL, GeminiFailure.BLOCKED)) {
                    Button(
                        enabled = demo || consent,
                        modifier = Modifier.heightIn(min = 48.dp),
                        onClick = {
                            if (busy || request?.isActive == true || (!demo && !consent)) return@Button
                            outcome = null
                            consent = false
                            request = scope.launch(start = kotlinx.coroutines.CoroutineStart.UNDISPATCHED) {
                                busy = true
                                try {
                                    outcome = if (demo) {
                                        requestGemini(result, { true }) {
                                            kotlinx.coroutines.delay(900)
                                            it.demoJson()
                                        }
                                    } else {
                                        GeminiRepository.explain(result, verifiedUid, context::hasInternet)
                                    }
                                } finally {
                                    busy = false
                                }
                            }
                        }
                    ) { Text(if (demo) "Xem giải thích mô phỏng" else if (failure == null) "Giải thích bằng Gemini" else "Thử lại Gemini") }
                }
            }
        }
    }
}
