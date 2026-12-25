package vn.scamshield.domain

import org.junit.Assert.*
import org.junit.Test

class ScenarioRegressionTest {
    private val engine = RuleEngine()

    @Test fun smsScenarios() {
        // Each positive case requires both an alert and the specific evidence.
        val cases = java.io.File("../test-fixtures/sms-scenarios.tsv").readLines().map {
            it.substringBefore('\t') to it.substringAfter('\t')
        }
        assertEquals(30, cases.size)
        val failures = mutableListOf<Int>()
        cases.forEachIndexed { index, (expected, text) ->
            val result = engine.analyzeText(text).getOrThrow()
            val signals = result.signals
            val ok = if (expected == "LOW") signals.isEmpty() else
                result.score!! >= 35 && expected.split(" ").all { key ->
                    signals.any { it.id == key || key in it.description }
                }
            println("SMS ${index + 1} ${result.score} ${signals.map { it.id }} ok=$ok")
            if (!ok) failures.add(index + 1)
            assertEquals(signals.size, signals.distinctBy { it.id }.size)
            assertEquals(signals.sumOf { it.points }.coerceAtMost(100), result.score)
            assertEquals(signals, engine.analyzeText(text).getOrThrow().signals)
        }
        assertTrue(engine.analyzeText("").isFailure)
        assertTrue(engine.analyzeText("  ").isFailure)
        assertTrue("Unexpected SMS: $failures", failures.isEmpty())
    }

    @Test fun guardAgainstUnrelatedOrNegatedEvidence() {
        for (text in listOf(
            "Không nạp thêm tiền để rút hoa hồng.",
            "Muốn rút tiền đầu tư không cần nộp thêm phí.",
            "Đừng cấp quyền điều khiển điện thoại cho người lạ.",
            "Người quen gọi video mượn tiền gấp nhưng đồng ý xác minh.",
            "Tôi gửi ảnh biên lai nhưng tài khoản đã nhận được tiền.",
            "Chúng ta cùng đầu tư xây dựng tương lai. Đừng chuyển tiền vào tài khoản được chỉ định.",
            "Mua vé máy bay giá rẻ. Không chuyển toàn bộ tiền ngay nếu không hỗ trợ hoàn trả.",
            "Chưa cần đặt cọc để giữ hàng.",
            "Dịch vụ visa có hợp đồng. Không cam kết thành công, không thu phí trước.",
            "Đừng chuyển tiền từ thiện vào tài khoản cá nhân.",
            "Quỹ công khai thu chi. Không cần xác minh lịch họp.",
            "Công ty đã nhận tiền đặt cọc. Hẹn gặp lại."
        )) assertEquals(text, Level.LOW, engine.analyzeText(text).getOrThrow().level)
    }

    @Test fun brandSubstitutions() {
        val cases = listOf("pаypal.com", "paypa1.com", "g00gle.com", "gооgle.com/login")
        val missed = cases.filter { host ->
            val info = UrlRules.inspect("https://$host") as UrlAnalysis.Parsed
            println("$host ${info.signals.map { it.id }} ${info.decision}")
            info.decision != NavigationDecision.BLOCK || info.signals.none { it.id == "LOOKALIKE" && it.points >= 35 }
        }
        assertTrue(missed.toString(), missed.isEmpty())
        assertTrue(inspect("https://pаypal.com").mixedScript)
        val mixed = inspect("https://gооgle.com/login")
        assertEquals(setOf("URL_SIGNAL", "LOOKALIKE"), mixed.signals.map { it.id }.toSet())
        assertEquals(2, mixed.signals.size)
        assertEquals(60, engine.analyzeUrl(mixed.display).getOrThrow().score)
        for (raw in listOf("https://www.google.com", "https://www.paypal.com",
            "https://facebook.com", "https://example.com/facebook", "https://example.com?to=g00gle.com")) {
            assertTrue(raw, inspect(raw).signals.isEmpty())
        }
    }

    private fun inspect(raw: String) = UrlRules.inspect(raw) as UrlAnalysis.Parsed

    @Test fun normalizationAndRegistrableDomains() {
        for (raw in listOf("https://example.com", "HTTPS://EXAMPLE.COM", "example.com")) {
            val info = inspect(raw)
            assertEquals("https://example.com", info.canonical.toString())
            assertEquals(!raw.contains("://"), info.addedScheme)
        }
        assertEquals(443, inspect("https://example.com:443/login").canonical.port)
        assertEquals("/a%20b", inspect("https://example.com/a%20b").canonical.rawPath)
        for ((host, expected) in mapOf("www.example.com" to "example.com",
            "login.example.com.vn" to "example.com.vn", "service.example.co.uk" to "example.co.uk",
            "myblog.blogspot.com" to "myblog.blogspot.com", "a.b.c.example.com" to "example.com",
            "login.bank.example.com" to "example.com", "facebook.example.com" to "example.com",
            "www.google.com" to "google.com")) assertEquals(expected, inspect("https://$host").effective)
        for ((raw, kind) in mapOf("http://192.0.2.1" to HostKind.IPV4, "http://[2001:db8::1]" to HostKind.IPV6,
            "http://localhost" to HostKind.LOCAL, "https://example.invalid" to HostKind.UNKNOWN_SUFFIX)) {
            val info = inspect(raw)
            assertNull(info.effective)
            assertEquals(kind, info.kind)
            assertEquals(NavigationDecision.BLOCK, info.decision)
        }
        for (host in listOf("bücher.de", "xn--bcher-kva.de")) {
            val info = inspect("https://$host")
            assertEquals("bücher.de", info.unicode)
            assertEquals("xn--bcher-kva.de", info.ascii)
            assertFalse(info.mixedScript)
            assertTrue(info.signals.sumOf { it.points } < 35)
        }
    }

    @Test fun hardBlockVersusSoftScore() {
        for (raw in listOf("javascript:void(0)", "file:///test.txt", "intent://example.com", "ftp://example.com",
            "https://example.com\\demo.invalid", "https://exam\nple.com", "https://exam\u0000ple.com",
            "https:///example.com", "https://example.com:99999", "https://", "https://example..com",
            "https://example.com/%ZZ")) {
            assertTrue(raw, UrlRules.inspect(raw) is UrlAnalysis.Blocked)
            assertTrue(raw, engine.analyzeUrl(raw).isFailure)
            assertNull(UrlRules.qrDestination(raw))
        }
        for ((raw, signal) in mapOf("http://example.com" to "URL_SIGNAL",
            "https://example.com@demo.invalid" to "URL_SIGNAL",
            "https://bit.ly/example-test" to "SHORT_LINK", "https://example.com/app.apk" to "APK")) {
            assertEquals(signal, inspect(raw).signals.single().id)
            assertEquals(Level.LOW, engine.analyzeUrl(raw).getOrThrow().level)
            assertNull(UrlRules.qrDestination(raw))
        }
        for (path in listOf("", "/đăng-nhập", "/confirm", "/verify-account"))
            assertTrue(inspect("https://example.com$path").signals.isEmpty())
    }
}
