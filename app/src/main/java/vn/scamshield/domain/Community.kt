package vn.scamshield.domain

import java.security.MessageDigest
import java.util.Locale

enum class ReportReason(val label: String) {
    IMPERSONATION("Giả danh"), PHISHING("Đánh cắp thông tin"), ADVANCE_FEE("Yêu cầu phí trước"),
    INVESTMENT("Đầu tư"), JOBS("Việc làm"), OTHER("Khác")
}

object CommunityTarget {
    private val mobile = Regex("""0[35789]\d{8}""")
    private val account = Regex("""\d{6,20}""")
    private val separators = Regex("""[\s().-]""")
    fun normalize(type: Target, raw: String): String {
        require(raw.length in 1..2048)
        return when (type) {
            Target.PHONE -> {
                val value = raw.replace(separators, "")
                val national = if (value.startsWith("+84")) "0" + value.drop(3) else value
                national.also { require(mobile.matches(it)) }
            }
            Target.BANK_ACCOUNT -> raw.replace(" ", "").also { require(account.matches(it)) }
            Target.URL -> {
                val uri = UrlRules.parse(raw)
                require(uri.userInfo == null)
                val port = when {
                    uri.port == -1 || uri.port == 443 && uri.scheme.equals("https", true) ||
                        uri.port == 80 && uri.scheme.equals("http", true) -> ""
                    else -> ":" + uri.port
                }
                uri.host.lowercase(Locale.ROOT).trimEnd('.') + port + uri.normalize().rawPath.orEmpty().ifEmpty { "/" }
            }
        }
    }

    fun key(type: Target, normalized: String): String {
        val digest = MessageDigest.getInstance("SHA-256").digest((type.name + "|" + normalized).toByteArray())
        return type.name + "_" + digest.joinToString("") { "%02x".format(Locale.ROOT, it) }
    }
}

data class ReportCursor(val seconds: Long, val nanos: Int, val key: String)
data class ReportRow(val type: Target, val reason: ReportReason, val at: Long)
data class ReportPage(val rows: List<ReportRow>, val next: ReportCursor?)

// Memory only. Time comes from elapsedRealtime, independent of wall-clock adjustments.
class CommunityRequests {
    private var lookupKey = ""
    private var lastLookup = 0
    private var expires = 0L
    private var nextReport = 0L
    private val reported = linkedSetOf<String>()

    fun alreadyReported(key: String) = key in reported
    fun rememberReport(key: String) {
        reported.add(key)
        if (reported.size > 20) reported.remove(reported.first())
    }

    fun cached(key: String, now: Long) = lastLookup.takeIf { key == lookupKey && now < expires }
    fun save(key: String, count: Int, now: Long) {
        lookupKey = key
        lastLookup = count
        expires = now + 10_000
    }
    fun canReport(now: Long) = now >= nextReport
    fun submitted(now: Long) {
        expires = 0
        nextReport = now + 60_000
    }
}
