package vn.scamshield.domain

/** Narrow NAPAS247 account-transfer profile. No beneficiary data escapes the parser. */
internal sealed interface PaymentPreview {
    data class VietQr(val amountVnd: Long?) : PaymentPreview
    data object Unsupported : PaymentPreview
    data object Invalid : PaymentPreview
    data object BadChecksum : PaymentPreview
}

internal object VietQrParser {
    private val digits = Regex("[0-9]+")
    private val hex = Regex("[0-9A-F]{4}")
    private val ascii = ' '..'~'

    internal fun crc16(value: String): Int {
        var crc = 0xffff
        for (octet in value.toByteArray(Charsets.UTF_8)) {
            crc = crc xor ((octet.toInt() and 255) shl 8)
            repeat(8) {
                val polynomial = if ((crc and 0x8000) == 0) 0 else 0x1021
                crc = ((crc shl 1) xor polynomial) and 0xffff
            }
        }
        return crc
    }

    // The supported N and ANS subset uses one ASCII character per byte.
    private fun tlv(input: String): Map<String, String> {
        var index = 0
        val fields = linkedMapOf<String, String>()
        while (index < input.length) {
            require(index + 4 <= input.length)
            val header = input.substring(index, index + 4)
            require(digits.matches(header))
            val id = header.take(2)
            val size = header.takeLast(2).toInt()
            index += 4
            require(size > 0 && id !in fields && index + size <= input.length)
            fields[id] = input.substring(index, index + size)
            index += size
        }
        return fields
    }

    fun parse(input: String): PaymentPreview {
        if (input.length !in 12..1024) return PaymentPreview.Invalid
        if (input.any { it !in ascii }) return PaymentPreview.Unsupported
        return try {
            val root = tlv(input)
            require(root.keys.first() == "00" && root["00"] == "01")
            require(root.keys.last() == "63")
            val crc = requireNotNull(root["63"])
            require(hex.matches(crc))
            if (crc16(input.dropLast(4)) != crc.toInt(16)) return PaymentPreview.BadChecksum
            if ("38" !in root || root.keys.any { it !in setOf("00","01","38","53","54","58","62","63") })
                return PaymentPreview.Unsupported
            require(root["01"] in setOf("11","12"))
            val merchant = tlv(root.getValue("38"))
            require(merchant.keys == setOf("00","01","02"))
            if (merchant["00"] != "A000000727" || merchant["02"] != "QRIBFTTA")
                return PaymentPreview.Unsupported
            val receiver = tlv(merchant.getValue("01"))
            require(receiver.keys == setOf("00","01"))
            require(receiver.getValue("00").let { it.length == 6 && digits.matches(it) })
            require(receiver.getValue("01").let { it.length in 1..19 && digits.matches(it) })
            val currency = root["53"] ?: return PaymentPreview.Invalid
            require(currency.length == 3 && digits.matches(currency) && root["58"] == "VN")
            if (currency != "704") return PaymentPreview.Unsupported
            root["62"]?.let { extra ->
                val details = tlv(extra)
                if (details.keys != setOf("08")) return PaymentPreview.Unsupported
                require(details.getValue("08").length <= 25)
            }
            val amount = root["54"]?.let {
                val whole = it.removeSuffix(".")
                require(it.length <= 13 && digits.matches(whole))
                whole.toLong().also { value -> require(value > 0) }
            }
            PaymentPreview.VietQr(amount)
        } catch (_: IllegalArgumentException) {
            PaymentPreview.Invalid
        }
    }
}
