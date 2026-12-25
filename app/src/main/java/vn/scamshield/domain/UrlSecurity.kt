package vn.scamshield.domain

import com.google.common.net.InetAddresses
import com.google.common.net.InternetDomainName
import com.ibm.icu.lang.UScript
import com.ibm.icu.text.IDNA
import com.ibm.icu.text.SpoofChecker
import java.net.URI

enum class NavigationDecision { BLOCK, CONFIRM }
enum class HostKind { DOMAIN, PRIVATE_SUFFIX, SUFFIX_ONLY, UNKNOWN_SUFFIX, IPV4, IPV6, LOCAL }

sealed interface UrlAnalysis {
    val decision: NavigationDecision
    data class Blocked(val rule: String) : UrlAnalysis {
        override val decision = NavigationDecision.BLOCK
    }
    data class Parsed(
        val display: String, val canonical: URI, val addedScheme: Boolean,
        val ascii: String, val unicode: String, val kind: HostKind,
        val suffix: String?, val effective: String?, val mixedScript: Boolean,
        val signals: List<Signal>, override val decision: NavigationDecision
    ) : UrlAnalysis
}

internal object UrlSecurity {
    private val idna by lazy {
        IDNA.getUTS46Instance(IDNA.USE_STD3_RULES or IDNA.CHECK_BIDI or IDNA.CHECK_CONTEXTJ or
            IDNA.CHECK_CONTEXTO or IDNA.NONTRANSITIONAL_TO_ASCII or IDNA.NONTRANSITIONAL_TO_UNICODE)
    }
    private val checker by lazy { SpoofChecker.Builder().setChecks(SpoofChecker.CONFUSABLE).build() }
    private val scheme = Regex("^[a-zA-Z][a-zA-Z0-9+.-]*:")
    private val hostPort = Regex("""^[^/?#:]+\.[^/?#:]+:[0-9]+(?:[/?#]|$)""")
    private val numericEnd = Regex("""(?:[0-9]+|0x[a-f0-9]*)""")
    private fun unsafe(c: Char) = c.isISOControl() || c.category == CharCategory.FORMAT ||
        c == '\\' || c == '\uFFFD' || c == '\uFE0F' || c == '\u034F'

    private fun idn(input: String, ascii: Boolean): String {
        val info = IDNA.Info()
        val out = StringBuilder()
        if (ascii) idna.nameToASCII(input, out, info) else idna.nameToUnicode(input, out, info)
        require(!info.hasErrors())
        return out.toString()
    }

    fun unicode(host: String) = if ("xn--" in host) idn(host, false) else host
    fun confusable(label: String, brand: String): Int {
        if (label == brand || checker.getSkeleton(label) != checker.getSkeleton(brand)) return 0
        return checker.areConfusable(label, brand)
    }

    fun mixed(label: String): Boolean {
        val scripts = mutableSetOf<Int>()
        var index = 0
        while (index < label.length) {
            val cp = label.codePointAt(index)
            val script = UScript.getScript(cp)
            if (script != UScript.COMMON && script != UScript.INHERITED) scripts += script
            index += Character.charCount(cp)
        }
        return scripts.size > 1
    }

    // Parse with the platform URL handler, then insist on an exact authority round trip.
    // No URL equality, DNS or connection is used.
    fun inspect(raw: String): UrlAnalysis {
        if (raw.length !in 1..4096 || raw.any { unsafe(it) || it.isWhitespace() })
            return UrlAnalysis.Blocked("URL_INPUT")
        val explicit = scheme.containsMatchIn(raw) && !hostPort.containsMatchIn(raw)
        if (explicit && !raw.startsWith("https://", true) && !raw.startsWith("http://", true))
            return UrlAnalysis.Blocked("URL_SCHEME")
        if (badEscape.containsMatchIn(raw)) return UrlAnalysis.Blocked("URL_ESCAPE")
        return try {
            val input = URI(if (explicit) raw else "https://$raw")
            val authority = input.rawAuthority ?: return UrlAnalysis.Blocked("URL_HOST")
            require('%' !in authority && authority.count { it == '@' } <= 1)
            val parsed = input.toURL()
            val user = parsed.userInfo
            require(user == null || explicit && user.isNotEmpty())
            val prefix = user?.let { "$it@" }.orEmpty()
            val port = if (parsed.port == -1) "" else ":" + parsed.port
            if (parsed.port != -1 && parsed.port !in 1..65535) return UrlAnalysis.Blocked("URL_PORT")
            require(authority == prefix + parsed.host + port && parsed.host.isNotBlank())
            val ipv6 = parsed.host.startsWith("[")
            val ascii = if (ipv6) parsed.host.lowercase() else try {
                idn(parsed.host, true).lowercase()
            } catch (_: IllegalArgumentException) {
                return UrlAnalysis.Blocked("URL_HOST")
            }
            val host = ascii.removeSuffix(".")
            require(host.isNotBlank() && host.length <= 253)
            val normalized = URI(input.scheme.lowercase() + "://" + prefix + ascii + port +
                input.rawPath.orEmpty() + input.rawQuery?.let { "?$it" }.orEmpty() +
                input.rawFragment?.let { "#$it" }.orEmpty())
            require(normalized.host == ascii && normalized.port == parsed.port && normalized.rawUserInfo == user)
            val decoded = listOfNotNull(normalized.path, normalized.query, normalized.fragment)
            val hidden = decoded.any { it.any(::unsafe) }
            var suffix: String? = null
            var effective: String? = null
            val kind = when {
                ipv6 -> {
                    require(InetAddresses.isUriInetAddress(host))
                    HostKind.IPV6
                }
                InetAddresses.isInetAddress(host) -> HostKind.IPV4
                numericEnd.matches(host.substringAfterLast('.')) -> return UrlAnalysis.Blocked("URL_NUMERIC")
                host == "localhost" || host.substringAfterLast('.') in setOf("localhost", "local", "internal", "lan") -> {
                    require(explicit || '.' in host)
                    HostKind.LOCAL
                }
                else -> {
                    require('.' in host)
                    val domain = InternetDomainName.from(host)
                    suffix = domain.publicSuffix()?.toString()
                    if (domain.isUnderPublicSuffix) effective = domain.topPrivateDomain().toString()
                    when {
                        suffix == null -> HostKind.UNKNOWN_SUFFIX
                        effective == null -> HostKind.SUFFIX_ONLY
                        domain.registrySuffix()?.toString() != suffix -> HostKind.PRIVATE_SUFFIX
                        else -> HostKind.DOMAIN
                    }
                }
            }
            val human = unicode(host)
            val signals = UrlRules.signals(listOf(normalized))
            val confirm = explicit && normalized.scheme == "https" && user == null && !hidden &&
                effective != null && normalized.port in setOf(-1,443) && signals.isEmpty() &&
                parsed.host.all { it.code < 128 }
            UrlAnalysis.Parsed(raw, normalized, !explicit, host, human, kind, suffix, effective,
                human.split('.').any(::mixed), signals,
                if (confirm) NavigationDecision.CONFIRM else NavigationDecision.BLOCK)
        } catch (_: Exception) {
            UrlAnalysis.Blocked("URL_SYNTAX")
        }
    }

    private val badEscape = Regex("%(?![a-fA-F0-9]{2})")

    fun distance(a: String, b: String): Int {
        val row = IntArray(b.length + 1) { it }
        for (i in a.indices) {
            var diagonal = row[0]
            row[0] = i + 1
            for (j in b.indices) {
                val before = row[j + 1]
                row[j + 1] = minOf(before + 1, row[j] + 1, diagonal + if (a[i] == b[j]) 0 else 1)
                diagonal = before
            }
        }
        return row.last()
    }
}
