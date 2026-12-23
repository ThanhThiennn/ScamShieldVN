package vn.scamshield.feature.scan

import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive

internal val explanationSections = linkedMapOf(
    "summary" to "Tóm tắt", "signs" to "Dấu hiệu",
    "reason" to "Lý do", "advice" to "Khuyến nghị"
)

private val forbidden = Regex(
    """[\p{N}\p{C}@/\\<>#]|[\p{L}]\.[\p{L}]|https?:|an toàn tuyệt đối|chắc chắn (?:an toàn|lừa đảo)""",
    RegexOption.IGNORE_CASE
)

internal fun validatedExplanation(text: String): String? {
    if (text.length !in 1..1600) return null
    val obj = runCatching { Json.parseToJsonElement(text) }.getOrNull() as? JsonObject ?: return null
    if (obj.keys != explanationSections.keys) return null
    val lines = explanationSections.map { (field, label) ->
        val value = obj[field] as? JsonPrimitive ?: return null
        val line = value.content.trim()
        if (!value.isString || line.length !in 5..320 || line.none { it.isLetter() } ||
            forbidden.containsMatchIn(line)) return null
        "$label\n$line"
    }
    return lines.joinToString("\n\n")
}

/** Device-local UX limits. Server quota and App Check remain necessary. */
internal class ExplanationLimit {
    private val requests = mutableListOf<Pair<String, Long>>()

    private val attempts = mutableListOf<Pair<String, Long>>()

    // Includes automatic retries, shared across screens in this process.
    @Synchronized
    fun reserveAttempt(id: String, now: Long): Boolean {
        attempts.removeAll { now - it.second >= 60_000L }
        if (attempts.size >= 4 || attempts.count { it.first == id } >= 3) return false
        attempts.add(id to now)
        return true
    }

    @Synchronized
    fun acquire(id: String, now: Long): Boolean {
        requests.removeAll { now - it.second >= 60_000L }
        if (requests.any { now - it.second < 15_000L } || requests.count { it.first == id } >= 2)
            return false
        requests.add(id to now)
        return true
    }
}
