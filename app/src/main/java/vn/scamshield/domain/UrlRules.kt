package vn.scamshield.domain

import com.ibm.icu.text.SpoofChecker
import java.net.URI
import java.text.Normalizer
import java.util.Locale

object UrlRules {
    private val brands = mapOf(
        "shopee" to "shopee.vn", "lazada" to "lazada.vn", "vietcombank" to "vietcombank.com.vn",
        "paypal" to "paypal.com", "google" to "google.com", "facebook" to "facebook.com"
    )
    private val shorteners = setOf("bit.ly", "tinyurl.com", "t.ly", "is.gd", "t.co", "cutt.ly", "tiny.cc")
    private val numericAddress = Regex("""(?:[0-9]+|0x[a-f0-9]+)(?:\.(?:[0-9]+|0x[a-f0-9]+)){0,3}""")
    private val credentialPath = Regex("""(?:^|/)(?:login|sign[-_]?in|password|otp|nhap[-_]?ma|dang[-_]?nhap|xac[-_]?thuc)(?:$|[./;_-])""")
    private val marks = Regex("""\p{M}+""")
    private val brandWords = Regex("(^|[-.])(login|verify|voucher|gift|pay|sale|secure|support)([-.]|$)")
    private val link = Regex("""(?i)https?://[^\s<>"“”]+|(?<![\p{L}\p{N}_.@:/+%-])(?:(?:[\p{L}\p{N}-]{1,63}+\.){1,126}[\p{L}]{2,63}|(?:[0-9]{1,3}\.){3}[0-9]{1,3})(?::[0-9]+)?(?:[/?#][^\s<>"“”]*)?(?![\p{L}\p{N}_@-])""")

    fun inspect(raw: String) = UrlSecurity.inspect(raw)

    fun parse(raw: String): URI =
        requireNotNull((inspect(raw) as? UrlAnalysis.Parsed)?.canonical) { "URL không hợp lệ" }

    internal fun qrDestination(raw: String): URI? =
        (inspect(raw) as? UrlAnalysis.Parsed)?.takeIf { it.decision == NavigationDecision.CONFIRM }?.canonical

    fun inMessage(text: String) = link.findAll(text).mapNotNull {
        val candidate = it.value.trimEnd('.', ',', '!', ')', '}', ';')
        runCatching { parse(candidate) }.recoverCatching { parse(candidate.trimEnd(']')) }.getOrNull()
    }.toList()

    internal fun withoutLinks(text: String) = link.replace(text, " ")

    private fun String.under(domain: String) = this == domain || endsWith(".$domain")

    private fun swapped(a: String, b: String): Boolean {
        if (a.length != b.length) return false
        val diff = a.indices.filter { a[it] != b[it] }
        return diff.size == 2 && diff[1] == diff[0] + 1 &&
            a[diff[0]] == b[diff[1]] && a[diff[1]] == b[diff[0]]
    }

    fun signals(links: List<URI>): List<Signal> {
        val structures = linkedSetOf<String>()
        val found = linkedMapOf<String, Signal>()
        fun flag(id: String, reason: String, points: Int) {
            if ((found[id]?.points ?: -1) < points) found[id] = Signal(id, reason, points)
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
            val unicodeLabels = UrlSecurity.unicode(host).split('.')
            val candidates = unicodeLabels.dropLast(1)
                .flatMap { it.split('-') + it }.distinct()
            var brandRisk = false
            for ((brand, official) in brands) {
                if (host.under(official)) continue
                val action = brandWords.containsMatchIn(host) || asksForCredentials
                val borrowed = host.startsWith("$official.") || host.contains(".$official.")
                if (borrowed || (brand in words && action)) {
                    brandRisk = true
                    flag("LOOKALIKE", "Mượn tên $official trong máy chủ khác kèm ngữ cảnh dễ nhầm", 45)
                }
                for (label in candidates) {
                    if (label == brand || label.isEmpty()) continue
                    val match = UrlSecurity.confusable(label, brand)
                    // Multiple digit substitutions can be more than one edit from the brand.
                    val digits = label.replace('0', 'o').replace('1', 'l') == brand
                    val swap = swapped(label, brand)
                    val near = kotlin.math.abs(label.length - brand.length) <= 1 &&
                        UrlSecurity.distance(label, brand) == 1
                    if (!near && !swap && !digits && match == 0) continue
                    val reason = when {
                        digits -> "thay chữ bằng chữ số dễ nhầm"
                        match and SpoofChecker.WHOLE_SCRIPT_CONFUSABLE != 0 -> "tương tự trên hai hệ chữ"
                        match != 0 -> "ký tự dễ nhầm theo ICU"
                        swap -> "đảo hai ký tự"
                        else -> "khác một ký tự"
                    }
                    val strong = action || match != 0 || swap || label.any { it.isDigit() || it.code > 127 } ||
                        host.endsWith("." + official.substringAfter('.'))
                    brandRisk = brandRisk || strong
                    val context = if (asksForCredentials) " Đường dẫn có dấu hiệu đăng nhập." else ""
                    flag("LOOKALIKE", "Gần giống $official ($reason).$context Kiểm tra lại địa chỉ.",
                        if (strong) 45 else 15)
                }
            }
            val reasons = listOfNotNull(
                if (uri.scheme.equals("http", true)) "HTTP không mã hóa" else null,
                if (uri.userInfo != null) "có thông tin trước dấu @" else null,
                if (address) "dùng địa chỉ IP" else null,
                if (unicodeLabels.any(UrlSecurity::mixed)) "một nhãn tên miền trộn nhiều hệ chữ" else null,
                if (labels.any { it.startsWith("xn--") }) "tên miền mã hóa Punycode" else null
            )
            structures.addAll(reasons)
            if (shorteners.any { host.under(it) }) flag("SHORT_LINK", "Link rút gọn ẩn địa chỉ đích", 15)
            if (path.trimEnd('/').substringAfterLast('/').substringBefore(';').endsWith(".apk"))
                flag("APK", "Đường dẫn tới tệp cài đặt Android",
                    if (brandWords.containsMatchIn(host) || words.any { it in setOf("bank", "wallet") } ||
                        path.contains("secure") || path.contains("otp") || brandRisk) 35 else 15)
            if (uri.userInfo?.substringBefore(':')?.lowercase(Locale.ROOT)?.trimEnd('.')?.let { name ->
                    brands.values.any { name.under(it) }
                } == true)
                flag("MISLEADING_USER", "Tên thương hiệu nằm trước @, không phải máy chủ đích", 45)
        }
        if (structures.isNotEmpty()) flag("URL_SIGNAL", structures.joinToString(", "), 15)
        return found.values.toList()
    }
}
