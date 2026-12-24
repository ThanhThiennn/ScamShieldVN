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
import kotlinx.coroutines.delay
import kotlinx.coroutines.withTimeoutOrNull
import kotlin.random.Random
import vn.scamshield.domain.ScanResult

internal enum class GeminiFailure(val notice: String) {
    LIMIT("Đã giới hạn lượt gọi. Chờ một phút hoặc đọc giải thích trên thiết bị."),
    INVALID("Phản hồi không đúng định dạng. Đang dùng giải thích trên thiết bị."),
    OFFLINE("Mất kết nối Internet. Bạn vẫn có thể đọc giải thích trên thiết bị."),
    QUOTA("Gemini đã chạm giới hạn lượt gọi hoặc hạn mức. Hãy thử lại sau."),
    ACCESS("Dịch vụ Gemini chưa cho phép yêu cầu này. Bạn vẫn có thể đọc giải thích trên thiết bị."),
    TIMEOUT("Gemini phản hồi quá thời gian chờ. Hãy thử lại sau."),
    EMPTY_RESPONSE("Gemini chưa trả về lời giải thích."),
    SERVER("Dịch vụ Gemini chưa thể trả lời. Bạn có thể thử lại sau hoặc đọc giải thích trên thiết bị."),
    BLOCKED("Gemini đã chặn yêu cầu hoặc phản hồi. Đang dùng giải thích trên thiết bị."),
    MODEL("Mô hình chưa khả dụng. Bạn vẫn có thể đọc giải thích trên thiết bị."),
    UNAVAILABLE("Chưa gọi được Gemini. Bạn vẫn có thể đọc giải thích trên thiết bị.")
}

internal enum class ExplanationSource { FRESH, ROOM, SHARED }

internal sealed interface GeminiOutcome {
    data class Explained(val text: String, val source: ExplanationSource = ExplanationSource.FRESH) : GeminiOutcome
    data class Failed(val reason: GeminiFailure) : GeminiOutcome
}

// SDK 17.5 maps a server error to its message, without a numeric HTTP status.
// Never log or display the message. Unknown errors must not trigger retries.
private val unavailable = Regex("""\b(?:503|UNAVAILABLE)\b|(?i:\b(?:temporarily unavailable|high demand|overloaded)\b)""")
private val quota = Regex("""(?i)\b(?:429|quota|resource_exhausted|rate limit)\b""")
private val restricted = Regex(
    """(?i)\b(?:billing|paid|payment|free[ _-]?tier|eligibility|restricted|app check|permission(?:_denied)?|denied|failed_precondition|40[13])\b"""
)
private val permanent = Regex("""(?i)\b(?:400|404|invalid(?:_argument)?|blocked|unsupported|not found|location|region)\b""")

private fun serverMessages(error: Throwable) = generateSequence(error) { it.cause }.take(16)
    .filterIsInstance<ServerException>().map { it.message.orEmpty().take(1024) }

private fun transientServerError(error: Throwable): Boolean {
    val messages = serverMessages(error)
    return messages.none(permanent::containsMatchIn) && messages.any(unavailable::containsMatchIn)
}

/** One deadline covers the provider, backoff and validation. */
private suspend fun fetchExplanation(
    payload: ExplanationPayload,
    online: () -> Boolean,
    reserve: () -> Boolean,
    generate: suspend (ExplanationPayload) -> String?
): GeminiOutcome {
    for (attempt in 0..2) {
        if (!online()) return GeminiOutcome.Failed(GeminiFailure.OFFLINE)
        if (!reserve()) return GeminiOutcome.Failed(GeminiFailure.LIMIT)
        try {
            val text = generate(payload).orEmpty().trim()
            if (text.isEmpty()) return GeminiOutcome.Failed(GeminiFailure.EMPTY_RESPONSE)
            return payload.render(text)?.let { GeminiOutcome.Explained(it) }
                ?: GeminiOutcome.Failed(GeminiFailure.INVALID)
        } catch (cancel: CancellationException) {
            throw cancel
        } catch (error: Exception) {
            val failure = classifyFailure(error, online)
            if (attempt == 2 || failure != GeminiFailure.SERVER || !transientServerError(error))
                return GeminiOutcome.Failed(failure)
            val base = 1_500L shl attempt
            delay(base + Random.nextLong(base / 2))
        }
    }
    return GeminiOutcome.Failed(GeminiFailure.SERVER)
}

internal suspend fun requestGemini(
    result: ScanResult,
    internetAvailable: () -> Boolean,
    timeoutMs: Long = 25_000,
    reserve: () -> Boolean = { true },
    generate: suspend (ExplanationPayload) -> String?
): GeminiOutcome {
    val payload = ExplanationPayload.from(result) ?:
        return GeminiOutcome.Failed(GeminiFailure.INVALID)
    return try {
        withTimeoutOrNull(timeoutMs) {
            fetchExplanation(payload, internetAvailable, reserve, generate)
        } ?: GeminiOutcome.Failed(GeminiFailure.TIMEOUT)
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
        serverMessages(error).any(restricted::containsMatchIn) -> GeminiFailure.ACCESS
        serverMessages(error).any(quota::containsMatchIn) -> GeminiFailure.QUOTA
        causes.any { it is QuotaExceededException || it is FirebaseTooManyRequestsException } -> GeminiFailure.QUOTA
        !runCatching(internetAvailable).getOrDefault(false) -> GeminiFailure.OFFLINE
        causes.any { it is RequestTimeoutException || it is SocketTimeoutException } -> GeminiFailure.TIMEOUT
        causes.any { it is FirebaseNetworkException || it is IOException } -> GeminiFailure.OFFLINE
        causes.any { it is ContentBlockedException || it is PromptBlockedException } -> GeminiFailure.BLOCKED
        causes.any { it is ResponseStoppedException } -> GeminiFailure.INVALID
        serverMessages(error).any { Regex("""(?i)\b(404|not[_ ]found|unsupported model|model (?:unavailable|retired))\b""").containsMatchIn(it) } -> GeminiFailure.MODEL
        causes.any { it is ServerException } -> GeminiFailure.SERVER
        else -> GeminiFailure.UNAVAILABLE
    }
}
