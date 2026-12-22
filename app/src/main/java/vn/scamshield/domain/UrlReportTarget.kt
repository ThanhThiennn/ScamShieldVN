package vn.scamshield.domain

/** A lookup key for the exact target used by Community. Retains no original URL. */
internal class UrlReportTarget private constructor(internal val key: String) {
    companion object {
        fun from(rawUrl: String): UrlReportTarget? = runCatching {
            val normalized = CommunityTarget.normalize(Target.URL, rawUrl)
            UrlReportTarget(CommunityTarget.key(Target.URL, normalized))
        }.getOrNull()
    }
}
