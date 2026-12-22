package vn.scamshield.domain

/** Shared text and camera input follow the same URL rules as manual checks. */
internal fun incomingText(raw: CharSequence?): ScanInput? {
    val text = raw?.toString()?.trim() ?: return null
    if (text.isEmpty() || text.length > ScanInput.MAX_TEXT_LENGTH) return null
    val type = if (runCatching { UrlRules.parse(text) }.isSuccess) ScanType.URL else ScanType.MESSAGE
    return ScanInput(type, text)
}
