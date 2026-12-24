package vn.scamshield.feature.qr

import com.google.mlkit.vision.barcode.common.Barcode
import vn.scamshield.domain.ScanInput
import vn.scamshield.domain.ScanType
import vn.scamshield.domain.incomingText

private val scheme = Regex("^[a-zA-Z][a-zA-Z0-9+.-]*:")

internal fun decodeQr(code: Barcode): Result<ScanInput> = runCatching {
    require(code.format == Barcode.FORMAT_QR_CODE) { "Chỉ hỗ trợ mã QR." }
    require(code.valueType == Barcode.TYPE_TEXT || code.valueType == Barcode.TYPE_URL) {
        "Chỉ hỗ trợ QR văn bản và URL HTTP(S)."
    }
    parseQrText(code.rawValue, code.valueType == Barcode.TYPE_URL)
}

internal fun parseQrText(raw: String?, declaredUrl: Boolean): ScanInput {
    val input = requireNotNull(incomingText(raw)) { "QR trống, quá dài hoặc chứa URL không hợp lệ." }
    require(input.type == ScanType.URL || (!declaredUrl && !scheme.containsMatchIn(input.text))) {
        "Chỉ hỗ trợ QR văn bản và URL HTTP(S)."
    }
    return input
}
