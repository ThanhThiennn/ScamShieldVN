package vn.scamshield.domain

/** Shared text and camera input follow the same URL rules as manual checks. */
internal fun incomingText(raw: CharSequence?): ScanInput? {
    val text = raw?.toString()?.trim() ?: return null
    if (text.isEmpty() || text.length > ScanInput.MAX_TEXT_LENGTH) return null
    val type = if (runCatching { UrlRules.parse(text) }.isSuccess) ScanType.URL else ScanType.MESSAGE
    // A malformed standalone web address must not turn into a reassuring zero-signal SMS.
    if (type == ScanType.MESSAGE && text.none { it.isWhitespace() } &&
        (text.startsWith("https:", true) || text.startsWith("http:", true))) return null
    return ScanInput(type, text)
}
