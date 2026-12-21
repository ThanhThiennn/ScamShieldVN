package vn.scamshield.domain

import java.text.Normalizer
import java.util.Locale

object BillAmounts : BillChecker {
    private val wholeDong = Regex("""(?:[0-9]+|[0-9]{1,3}([., ])[0-9]{3}(?:\1[0-9]{3})*)""")
    private val currency = Regex("""\s*(?:vnd|vnđ|₫|đ|dong|đồng)$""", RegexOption.IGNORE_CASE)
    private val withCurrency = Regex("""(?<![\d.,+\-])[0-9][0-9., \u00A0\u202F]*\s*(?:vnd|vnđ|₫|đ|dong|đồng)(?!\p{L})""", RegexOption.IGNORE_CASE)
    private val amountLabel = Regex("""\b(?:so tien(?: chuyen(?: khoan)?| giao dich)?|tong tien|transfer amount|transaction amount|amount)\b""")
    private val excludedLabel = Regex("""\b(?:phi|fee|balance|so du|tai khoan|account|reference|ma giao dich)\b""")

    fun parse(raw: String): Long? {
        val number = raw.trim().replace('\u00A0', ' ').replace('\u202F', ' ')
            .replace(currency, "").trimEnd()
        if (!wholeDong.matches(number)) return null
        return number.filter(Char::isDigit).toLongOrNull()?.takeIf { it > 0 }
    }

    /** Only propose amounts marked by a currency or an amount label. */
    fun suggestions(text: String): List<Long> {
        val lines = text.lineSequence().map(String::trim).filter(String::isNotEmpty).toList()
        val labeled = linkedSetOf<Long>()
        val currencies = linkedSetOf<Long>()
        for ((index, line) in lines.withIndex()) {
            val folded = Normalizer.normalize(line, Normalizer.Form.NFD)
                .replace(Regex("""\p{M}"""), "").lowercase(Locale.ROOT).replace('đ', 'd')
            if (excludedLabel.containsMatchIn(folded)) continue
            val currencyAmounts = withCurrency.findAll(line).mapNotNull { parse(it.value) }.toList()
            currencies += currencyAmounts
            val label = amountLabel.find(folded) ?: continue
            val remainder = folded.substring(label.range.last + 1).trimStart(' ', ':', '=', '|')
            if (currencyAmounts.isNotEmpty()) {
                labeled += currencyAmounts
            } else {
                val candidate = if (remainder.isEmpty()) lines.getOrNull(index + 1) else remainder
                candidate?.let(::parse)?.let(labeled::add)
            }
        }
        return (labeled.ifEmpty { currencies }).take(6)
    }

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

