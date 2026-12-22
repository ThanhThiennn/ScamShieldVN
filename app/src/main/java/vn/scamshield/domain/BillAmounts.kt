package vn.scamshield.domain

object BillAmounts : BillChecker {
    private val wholeDong = Regex("""(?:[0-9]+|[0-9]{1,3}([., ])[0-9]{3}(?:\1[0-9]{3})*)""")
    private val currency = Regex("""\s*(?:vnd|vnđ|₫|đ|d|dong|đồng)$""", RegexOption.IGNORE_CASE)

    fun parse(raw: String): Long? {
        if (raw.length > 48) return null
        val value = raw.trim().replace('\u00A0', ' ').replace('\u202F', ' ')
            .replace(currency, "").trimEnd()
        val number = if (value.endsWith(".00") || value.endsWith(",00")) {
            val integer = value.dropLast(3)
            if (value[value.length - 3] in integer) return null
            integer
        } else value
        if (!wholeDong.matches(number)) return null
        return number.filter(Char::isDigit).toLongOrNull()?.takeIf { it > 0 }
    }

    fun suggestions(text: String): List<Long> = BillParser.extract(text).amounts

    override fun checkBill(input: BillInput): Result<BillResult> = runCatching {
        require(input.expectedAmount > 0)
        val actual = input.confirmedAmount
        require(actual == null || actual > 0)
        val status = when {
            actual == null -> BillStatus.INSUFFICIENT_DATA
            actual == input.expectedAmount -> BillStatus.MATCH
            else -> BillStatus.MISMATCH
        }
        BillResult(status, input.expectedAmount, actual)
    }
}

