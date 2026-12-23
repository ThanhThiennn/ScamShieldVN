package vn.scamshield.feature.scan

import com.google.firebase.FirebaseNetworkException
import com.google.firebase.FirebaseTooManyRequestsException
import com.google.firebase.ai.type.ContentBlockedException
import com.google.firebase.ai.type.PromptBlockedException
import com.google.firebase.ai.type.QuotaExceededException
import com.google.firebase.ai.type.ResponseStoppedException
import com.google.firebase.ai.type.ServerException
import com.google.firebase.ai.type.RequestTimeoutException
import java.io.IOException
import java.net.SocketTimeoutException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.withTimeoutOrNull
import vn.scamshield.domain.ScanResult

internal enum class GeminiFailure(val notice: String) {
    LIMIT("Tối đa hai lần cho một kết quả mỗi phút, cách nhau ít nhất 15 giây."),
    INVALID("Phản hồi không đúng định dạng. Đang dùng giải thích trên thiết bị."),
    OFFLINE("Mất kết nối Internet. Bạn vẫn có thể đọc giải thích trên thiết bị."),
    QUOTA("Gemini đã chạm giới hạn lượt gọi hoặc hạn mức. Hãy thử lại sau."),
    TIMEOUT("Gemini phản hồi quá thời gian chờ. Hãy thử lại sau."),
    EMPTY_RESPONSE("Gemini chưa trả về lời giải thích."),
    SERVER("Dịch vụ Gemini chưa thể trả lời. Bạn có thể thử lại sau hoặc đọc giải thích trên thiết bị."),
    BLOCKED("Gemini đã chặn yêu cầu hoặc phản hồi. Đang dùng giải thích trên thiết bị."),
    UNAVAILABLE("Chưa gọi được Gemini. Bạn vẫn có thể đọc giải thích trên thiết bị.")
}

internal sealed interface GeminiOutcome {
    data class Explained(val text: String) : GeminiOutcome
    data class Failed(val reason: GeminiFailure) : GeminiOutcome
}

/** One user-initiated request. The caller keeps displaying the local explanation on failure. */
internal suspend fun requestGemini(
    result: ScanResult,
    internetAvailable: () -> Boolean,
    timeoutMs: Long = 25_000,
    generate: suspend (String) -> String?
): GeminiOutcome {
    if (result.type == vn.scamshield.domain.ScanType.BILL || result.score == null || result.score !in 0..100)
        return GeminiOutcome.Failed(GeminiFailure.INVALID)
    return try {
        if (!internetAvailable()) return GeminiOutcome.Failed(GeminiFailure.OFFLINE)
        val text = withTimeoutOrNull(timeoutMs) {
            generate(explanationPrompt(result)).orEmpty().trim()
        } ?: return GeminiOutcome.Failed(GeminiFailure.TIMEOUT)
        if (text.isEmpty()) GeminiOutcome.Failed(GeminiFailure.EMPTY_RESPONSE)
        else validatedExplanation(text)?.let { GeminiOutcome.Explained(it) }
            ?: GeminiOutcome.Failed(GeminiFailure.INVALID)
    } catch (error: CancellationException) {
        throw error
    } catch (error: Exception) {
        GeminiOutcome.Failed(classifyFailure(error, internetAvailable))
    }
}

private fun classifyFailure(error: Exception, internetAvailable: () -> Boolean): GeminiFailure {
    // SDKs can wrap transport errors inside FirebaseAIException.
    val causes = generateSequence<Throwable>(error) { it.cause }.take(16).toList()
    return when {
        causes.any { it is QuotaExceededException || it is FirebaseTooManyRequestsException } -> GeminiFailure.QUOTA
        !runCatching(internetAvailable).getOrDefault(false) -> GeminiFailure.OFFLINE
        causes.any { it is RequestTimeoutException || it is SocketTimeoutException } -> GeminiFailure.TIMEOUT
        causes.any { it is FirebaseNetworkException || it is IOException } -> GeminiFailure.OFFLINE
        causes.any { it is ContentBlockedException || it is PromptBlockedException } -> GeminiFailure.BLOCKED
        causes.any { it is ResponseStoppedException } -> GeminiFailure.INVALID
        causes.any { it is ServerException } -> GeminiFailure.SERVER
        else -> GeminiFailure.UNAVAILABLE
    }
}
