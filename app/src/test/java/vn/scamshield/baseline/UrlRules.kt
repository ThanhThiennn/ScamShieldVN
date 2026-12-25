package vn.scamshield.baseline

import vn.scamshield.domain.*

import java.net.IDN
import java.net.URI
import java.text.Normalizer
import java.util.Locale

object UrlRules {
    private val brands = mapOf("shopee" to "shopee.vn", "lazada" to "lazada.vn", "vietcombank" to "vietcombank.com.vn")
    private val shorteners = setOf("bit.ly", "tinyurl.com", "t.ly", "is.gd", "t.co", "cutt.ly", "tiny.cc")
    private val numericAddress = Regex("""(?:[0-9]+|0x[a-f0-9]+)(?:\.(?:[0-9]+|0x[a-f0-9]+)){0,3}""")
    private val credentialPath = Regex("""(?:^|/)(?:login|sign[-_]?in|password|otp|nhap[-_]?ma|dang[-_]?nhap|xac[-_]?thuc)(?:$|[./;_-])""")
    private val marks = Regex("""\p{M}+""")
    private val explicitScheme = Regex("^[a-zA-Z][a-zA-Z0-9+.-]*://")
    private val brandWords = Regex("(^|[-.])(login|verify|voucher|gift|pay|sale|secure|support)([-.]|$)")
    private val link = Regex("""(?i)https?://[^\s<>"“”]+|(?<![\p{L}\p{N}_.@:/+%-])(?:(?:[\p{L}\p{N}-]{1,63}+\.){1,126}[\p{L}]{2,63}|(?:[0-9]{1,3}\.){3}[0-9]{1,3})(?::[0-9]+)?(?:[/?#][^\s<>"“”]*)?(?![\p{L}\p{N}_@-])""")

    fun parse(raw: String): URI {
        val value = raw.trim()
        require(value.length in 1..4096 && !value.contains('\\'))
        require(value.none { it.isISOControl() || it.category == CharCategory.FORMAT })
        val explicit = explicitScheme.containsMatchIn(value)
        val uri = URI(if (explicit) value else "https://$value")
        require(uri.scheme.lowercase(Locale.ROOT) in setOf("http", "https"))
        val authority = requireNotNull(uri.rawAuthority)
        require(authority.count { it == '@' } <= 1 && !authority.endsWith(':'))
        val server = authority.substringAfterLast('@')
        val label = if (server.startsWith("[")) server else server.substringBefore(':')
        val normalized = if (label.startsWith("[")) uri else {
            val ascii = IDN.toASCII(label, IDN.USE_STD3_ASCII_RULES).lowercase(Locale.ROOT)
            require(ascii.isNotBlank() && ascii.length <= 254)
            URI(uri.toString().replaceFirst("//$authority", "//" + authority.removeSuffix(server) + ascii + server.removePrefix(label)))
        }
        val host = requireNotNull(normalized.host).trimEnd('.')
        require(host.contains('.') || host.startsWith("["))
        require(normalized.port == -1 || normalized.port in 1..65535)
        require(explicit || normalized.userInfo == null)
        require('%' !in server)
        return normalized
    }

    // Offer a hand-off only for an explicit, unambiguous HTTPS destination without risk signals.
    internal fun qrDestination(raw: String): URI? {
        if (!raw.startsWith("https://", ignoreCase = true)) return null
        val uri = runCatching { parse(raw) }.getOrNull() ?: return null
        // IDN mapping may silently change the actual destination (for example, sharp s).
        if (raw.substringAfter("://").takeWhile { it !in "/?#" }.any { it.code > 127 }) return null
        if (listOfNotNull(uri.path, uri.query, uri.fragment).any { part ->
                part.any { it.isISOControl() || it.category == CharCategory.FORMAT || it == '\\' }
            }) return null
        val host = uri.host.trimEnd('.')
        if (uri.port !in setOf(-1, 443) || host.substringAfterLast('.').none(Char::isLetter) ||
            host.substringAfterLast('.') in setOf("local", "localhost", "internal", "lan") ||
            signals(listOf(uri)).isNotEmpty()) return null
        return uri
    }

    fun inMessage(text: String) = link.findAll(text).mapNotNull {
        val candidate = it.value.trimEnd('.', ',', '!', ')', '}', ';')
        runCatching { parse(candidate) }.recoverCatching { parse(candidate.trimEnd(']')) }.getOrNull()
    }.toList()

    internal fun withoutLinks(text: String) = link.replace(text, " ")

    private fun String.under(domain: String) = this == domain || endsWith(".$domain")

    // Limited resemblance check for known brands only. Never use this representation
    // to open a URL, trust a domain, or derive a community key.
    private fun brandShape(label: String): String = buildString {
        for (c in IDN.toUnicode(label).lowercase(Locale.ROOT)) append(when (c) {
            '0', '\u043e', '\u03bf' -> 'o'
            '1', '\u04cf' -> 'l'
            '\u0430', '\u03b1' -> 'a'
            '\u0435' -> 'e'
            '\u0440', '\u03c1' -> 'p'
            '\u0455' -> 's'
            '\u0456', '\u03b9' -> 'i'
            '\u0441' -> 'c'
            else -> c
        })
    }

    // One insertion, deletion, substitution or adjacent transposition.
    private fun close(a: String, b: String): Boolean {
        if (a == b || kotlin.math.abs(a.length - b.length) > 1) return false
        if (a.length != b.length) {
            val (longer, shorter) = if (a.length > b.length) a to b else b to a
            return longer.indices.any { longer.removeRange(it, it + 1) == shorter }
        }
        val diff = a.indices.filter { a[it] != b[it] }
        return diff.size == 1 || (diff.size == 2 && diff[1] == diff[0] + 1 &&
            a[diff[0]] == b[diff[1]] && a[diff[1]] == b[diff[0]])
    }

    fun signals(links: List<URI>): List<Signal> {
        val structures = linkedSetOf<String>()
        val found = linkedMapOf<String, Signal>()
        fun flag(id: String, reason: String, points: Int) {
            found.putIfAbsent(id, Signal(id, reason, points))
        }
        for (uri in links) {
            val host = uri.host.lowercase(Locale.ROOT).trimEnd('.')
            val labels = host.split('.')
            val address = host.startsWith("[") || numericAddress.matches(host)
            val path = uri.path.orEmpty().lowercase(Locale.ROOT)
            // Fold only for matching known credential words. Keep URL, community key and APK path intact.
            val credentialText = if (path.all { it.code < 128 }) path else
                Normalizer.normalize(path, Normalizer.Form.NFD).replace(marks, "").replace('đ', 'd')
            val asksForCredentials = credentialPath.containsMatchIn(credentialText)
            if (address && asksForCredentials)
                flag("IP_LOGIN", "Địa chỉ IP dẫn tới đường dẫn có dấu hiệu đăng nhập hoặc nhập mã", 25)
            if (host.under("vietbank-login.example"))
                flag("BRAND_LINK", "Tên miền giả thương hiệu trong danh sách mẫu", 15)
            val words = host.split('.', '-')
            val shapes = labels.dropLast(1).flatMap { it.split('-') + it }.distinct()
                .associateWith(::brandShape)
            for ((brand, official) in brands) {
                if (host.under(official)) continue
                val misleading = host.startsWith("$official.") || host.contains(".$official.") ||
                    (brand in words && (brandWords.containsMatchIn(host) || asksForCredentials))
                val typo = shapes.any { (label, folded) ->
                    close(folded, brand) || (folded == brand && label != brand)
                }
                if (misleading || typo) flag("LOOKALIKE",
                    "Tên miền dễ nhầm với $official nhưng không thuộc tên miền này. Kiểm tra lại từng ký tự.", 45)
            }
            val reasons = listOfNotNull(
                if (uri.scheme.equals("http", true)) "HTTP không mã hóa" else null,
                if (uri.userInfo != null) "có thông tin trước dấu @" else null,
                if (address) "dùng địa chỉ IP" else null,
                if (labels.any { it.startsWith("xn--") }) "tên miền mã hóa Punycode" else null
            )
            structures.addAll(reasons)
            if (shorteners.any { host.under(it) }) flag("SHORT_LINK", "Link rút gọn ẩn địa chỉ đích", 15)
            if (path.trimEnd('/').substringAfterLast('/').substringBefore(';').endsWith(".apk"))
                flag("APK", "Đường dẫn tới tệp cài đặt Android", 35)
            if (uri.userInfo?.substringBefore(':')?.lowercase(Locale.ROOT)?.trimEnd('.')?.let { name ->
                    brands.values.any { name.under(it) }
                } == true)
                flag("MISLEADING_USER", "Tên thương hiệu nằm trước @, không phải máy chủ đích", 45)
        }
        if (structures.isNotEmpty()) flag("URL_SIGNAL", structures.joinToString(", "), 15)
        return found.values.toList()
    }
}
