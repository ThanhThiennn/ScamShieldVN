package vn.scamshield.feature.qr

import com.google.mlkit.vision.barcode.common.Barcode
import vn.scamshield.domain.*

private val scheme = Regex("^[a-zA-Z][a-zA-Z0-9+.-]*:")
internal enum class QrKind { URL, TEXT, PAYMENT, WIFI, SMS, TEL, MALFORMED, UNSUPPORTED }

internal data class QrPreview(val kind: QrKind, val web: UrlAnalysis.Parsed? = null) {
    val decision get() = web?.decision ?: NavigationDecision.BLOCK
}

internal fun preview(raw: String): QrPreview {
    val s = raw.trim()
    if (s.isEmpty() || raw.length > ScanInput.MAX_TEXT_LENGTH) return QrPreview(QrKind.MALFORMED)
    val type = s.substringBefore(':', "").uppercase()
    when {
        // A reference to the NAPAS identifier in prose is not a payment instruction.
        s.startsWith("0002") || (s.take(4).all(Char::isDigit) && s.contains("0010A000000727")) ->
            return QrPreview(QrKind.PAYMENT)
        type == "WIFI" -> return QrPreview(QrKind.WIFI)
        type in setOf("SMSTO","SMS","MMSTO") -> return QrPreview(QrKind.SMS)
        type == "TEL" -> return QrPreview(QrKind.TEL)
        s.startsWith("BEGIN:",true) || s.startsWith("MECARD:", true) -> return QrPreview(QrKind.UNSUPPORTED)
    }
    val web = UrlRules.inspect(raw)
    if (web is UrlAnalysis.Parsed) return QrPreview(QrKind.URL, web)
    return QrPreview(when {
        type in setOf("HTTP","HTTPS") || s.startsWith("//") -> QrKind.MALFORMED
        scheme.containsMatchIn(s) -> QrKind.UNSUPPORTED
        '.' in s && s.none { it.isWhitespace() } && !s.endsWith('.') -> QrKind.MALFORMED
        else -> QrKind.TEXT
    })
}

internal fun decodeQr(code: Barcode): Result<ScanInput> = runCatching {
    require(code.format == Barcode.FORMAT_QR_CODE)
    parseQrText(code.rawValue, code.valueType == Barcode.TYPE_URL)
}

internal fun parseQrText(raw: String?, declaredUrl: Boolean): ScanInput {
    val value = requireNotNull(raw)
    return when (preview(value).kind) {
        QrKind.URL -> ScanInput(ScanType.URL, value)
        QrKind.TEXT -> {
            require(!declaredUrl)
            ScanInput(ScanType.MESSAGE, value)
        }
        else -> error("Không hỗ trợ chuyển nội dung này sang màn hình phân tích.")
    }
}
