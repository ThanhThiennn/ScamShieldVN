package vn.scamshield.domain

/** A lookup key for the exact target used by Community. Retains no original URL. */
internal class UrlReportTarget private constructor(internal val key: String) {
    companion object {
        // Respect account labels before looking for phone numbers, including uppercase Vietnamese.
        private val bank = Regex(
            """\b(?:stk|số tài khoản|so tai khoan|tài khoản|tai khoan)\s*[:#-]?\s*([0-9][0-9 ]*(?:[./-][0-9][0-9 ./-]*)?)""",
            RegexOption.IGNORE_CASE
        )
        private val groupedAccount = Regex("""[0-9]{2,4}(?: [0-9]{2,4}){1,4}""")
        private val phone = Regex("""(?<![\d+])(?:\+84|0)[ .-]?[35789](?:[ .-]?\d){8}(?!\d)""")

        internal fun extract(input: ScanInput): List<UrlReportTarget> {
            if (input.type == ScanType.URL) return listOfNotNull(from(input.text))
            if (input.type != ScanType.MESSAGE) return emptyList()
            val body = UrlRules.withoutLinks(input.text)
            val account = bank.findAll(body).firstNotNullOfOrNull {
                val raw = it.groupValues[1]
                val value = raw.trimEnd()
                // Do not hash a numeric prefix or reclassify a separated suffix as a phone.
                val next = body.getOrNull(it.range.last + 1)
                if (raw.last().isDigit() && (next?.isLetterOrDigit() == true || next == '_'))
                    return@firstNotNullOfOrNull null
                // Skip ambiguous adjacent numbers instead of concatenating them into a new key.
                if (' ' in value && !groupedAccount.matches(value)) null
                else value.replace(" ", "").takeIf { digits -> digits.length in 6..20 && digits.all(Char::isDigit) }
            }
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
