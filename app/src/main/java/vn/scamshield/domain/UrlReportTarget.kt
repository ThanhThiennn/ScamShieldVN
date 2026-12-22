package vn.scamshield.domain

/** A lookup key for the exact target used by Community. Retains no original URL. */
internal class UrlReportTarget private constructor(internal val key: String) {
    companion object {
        private val bank = Regex("""(?i)\b(?:stk|số tài khoản|so tai khoan|tài khoản|tai khoan)\s*[:#-]?\s*(\d{6,20})(?!\d)""")
        private val phone = Regex("""(?<![\d+])(?:\+84|0)[ .-]?[35789](?:[ .-]?\d){8}(?!\d)""")

        internal fun extract(input: ScanInput): List<UrlReportTarget> {
            if (input.type == ScanType.URL) return listOfNotNull(from(input.text))
            if (input.type != ScanType.MESSAGE) return emptyList()
            val body = UrlRules.withoutLinks(input.text)
            val account = bank.find(body)?.groupValues?.get(1)
            val number = phone.find(bank.replace(body, " "))?.value
            fun hashed(type: Target, value: String?) = value?.let {
                UrlReportTarget(CommunityTarget.key(type, CommunityTarget.normalize(type, it)))
            }
            return listOfNotNull(
                UrlRules.inMessage(input.text).firstNotNullOfOrNull { from(it.toString()) },
                hashed(Target.PHONE, number), hashed(Target.BANK_ACCOUNT, account)
            )
        }

        fun from(rawUrl: String): UrlReportTarget? = runCatching {
            val normalized = CommunityTarget.normalize(Target.URL, rawUrl)
            UrlReportTarget(CommunityTarget.key(Target.URL, normalized))
        }.getOrNull()
    }
}
