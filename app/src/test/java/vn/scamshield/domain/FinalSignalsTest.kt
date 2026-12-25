package vn.scamshield.domain

import org.junit.Assert.*
import org.junit.Test

class FinalSignalsTest {
    private val engine = RuleEngine()
    private fun message(body: String) = engine.analyzeText(body).getOrThrow()
    private fun keys(body: String) =
        UrlReportTarget.extract(ScanInput(ScanType.MESSAGE, body)).map { it.key }

    @Test fun brandInUnofficialHostWithCredentialPathRestrictsQr() {
        for (url in listOf("https://vietcombank.example/dang-nhap", "https://shopee.example/OTP",
            "https://portal.lazada.example/%78ac-thuc/index.html")) {
            val result = engine.analyzeUrl(url).getOrThrow()
            assertEquals(listOf("LOOKALIKE"), result.signals.map { it.id })
            assertEquals(45, result.score)
            assertNull(UrlRules.qrDestination(url))
            assertEquals(45, message("Kiểm tra tại $url hoặc $url").score)
        }
    }

    @Test fun brandRuleRequiresHostEvidenceAndIgnoresQueryAndFragment() {
        for (url in listOf("https://portal.vietcombank.com.vn/dang-nhap", "https://example.org/shopee/login",
            "https://shopee.example/huong-dan?next=/otp", "https://lazada.example/#/login",
            "https://example.org/xac-thuc")) {
            assertEquals(url, 0, engine.analyzeUrl(url).getOrThrow().score)
        }
    }

    @Test fun repeatedRequestsAndColonDoNotHideOrDoubleCountConfirmationCodes() {
        assertEquals(40, message("Gửi cho tôi: mã OTP").score)
        assertEquals(40, message("Cung cap:ma xac nhan").score)
        val scan = message("Tôi là công an. Hãy đọc cho tôi mã xác nhận. Gửi: O.T.P ngay!")
        assertEquals(listOf("OTP_REQUEST", "AUTHORITY", "PRESSURE"), scan.signals.map { it.id })
        assertEquals(Level.HIGH, scan.level)
        assertEquals(55, message("Tôi là công an. Hãy đọc cho tôi mã xác nhận").score)
    }

    @Test fun negationAndLocalAppAdviceStillApplyToCodeRequests() {
        for (body in listOf("Không bao giờ gửi cho tôi: mã OTP.", "Đừng đọc: mã xác nhận.",
            "Trong ứng dụng bạn đang mở hãy nhập: mã xác nhận", "Lưu ý: không chia sẻ mã xác nhận.")) {
            assertEquals(body, 0, message(body).score)
        }
        assertEquals(40, message("Không đọc: mã xác nhận, nhưng hãy gửi cho tôi: OTP").score)
    }

    @Test fun labeledAccountsTakePrecedenceOverMobilePrefix() {
        val account = CommunityTarget.key(Target.BANK_ACCOUNT, "0900000000")
        val phone = CommunityTarget.key(Target.PHONE, "0900000001")
        assertEquals(listOf(account), keys("SỐ TÀI KHOẢN: 0900000000"))
        assertEquals(listOf(account), keys("STK 0900 000 000"))
        assertEquals(listOf(phone, account), keys("TÀI KHOẢN 0900 000 000, liên hệ +84 900 000 001"))
        assertEquals(listOf(phone), keys("Gọi 0900 000 001"))
    }

    @Test fun skipsAmbiguousOrOutOfRangeAccountsAndRetainsLeadingZeroes() {
        for (body in listOf("STK 00000", "STK " + "0".repeat(21), "STK 0900000000 0900000001",
            "STK 0000 0000 0000 0000 0000 00")) assertTrue(body, keys(body).isEmpty())
        assertEquals(listOf(CommunityTarget.key(Target.BANK_ACCOUNT, "001234")),
            keys("STK 123, STK 001 234"))
    }

    @Test fun credentialVariantsNeedAnUnofficialBrandHostAndAWholePathSegment() {
        for (path in listOf("dangnhap", "dang_nhap", "xacThuc", "nhap_ma", "signin", "sign_in")) {
            val url = "https://vietcombank.example/$path"
            assertEquals(45, engine.analyzeUrl(url).getOrThrow().score)
            assertNull(UrlRules.qrDestination(url))
            assertEquals(45, message("Kiểm tra $url").score)
            assertEquals(0, engine.analyzeUrl("https://vietcombank.com.vn/$path").getOrThrow().score)
            assertEquals(0, engine.analyzeUrl("https://vietcombank.example/${path}guide").getOrThrow().score)
        }
    }

    @Test fun idnAndShortUrlsNeverOfferAutomaticQrHandoff() {
        for (url in listOf("https://shοpee.example/login", "https://tinyurl.com/abc", "https://bit.ly/xyz")) {
            val result = engine.analyzeUrl(url).getOrThrow()
            assertTrue(result.signals.isNotEmpty())
            assertNull(UrlRules.qrDestination(url))
        }
        assertEquals(15, engine.analyzeUrl("https://tinyurl.com/abc").getOrThrow().score)
        assertEquals(0, engine.analyzeUrl("https://notbit.ly/abc").getOrThrow().score)
    }

    @Test fun ordinaryConfirmationPathAndDirectApkRemainDifferentDecisions() {
        assertEquals(0, engine.analyzeUrl("https://shop.example/confirm").getOrThrow().score)
        assertEquals(15, engine.analyzeUrl("https://shop.example/app%2EAPK?ref=test").getOrThrow().score)
        assertNull(UrlRules.qrDestination("https://shop.example/app.apk"))
        assertNull(UrlRules.qrDestination("https://shop.example:8443/confirm"))
    }

    @Test fun auditKnownFalsePositivesAndMissesWithoutPerSiteExceptions() {
        val examples = listOf(
            "https://downloads.example/internal-tools.apk" to 15,
            "https://lazad.example/catalog" to 15,
            "https://account-service.example/confirm" to 0,
            "https://tinyurl.com/scamshield-eval-placeholder" to 15
        )
        for ((url, score) in examples) {
            val scan = engine.analyzeUrl(url).getOrThrow()
            assertEquals(score, scan.score)
            if (score > 0) assertNull(UrlRules.qrDestination(url))
        }
        assertEquals(0, engine.analyzeUrl("https://lazada.vn/catalog").getOrThrow().score)
        assertEquals(0, engine.analyzeUrl("https://shop.example/?item=package.apk").getOrThrow().score)
    }

    @Test fun vietnameseCredentialSegmentsUseTheSameRuleAsTheirAsciiForms() {
        for (path in listOf("đăng-nhập", "XÁC_THỰC", "nhập-mã", "%C4%91%C4%83ng-nh%E1%BA%ADp")) {
            val url = "https://vietcombank.example/$path"
            assertEquals(45, engine.analyzeUrl(url).getOrThrow().score)
            assertNull(UrlRules.qrDestination(url))
            assertEquals(0, engine.analyzeUrl("https://vietcombank.com.vn/$path").getOrThrow().score)
            assertEquals(0, engine.analyzeUrl("https://vietcombank.example/${path}guide").getOrThrow().score)
        }
    }

    @Test fun qrDoesNotHandOffMappedHostsOrHiddenControlCharacters() {
        for (url in listOf("https://faß.example", "https://site.example/%0A",
            "https://site.example/%5cfoo", "https://site.example/?a=%E2%80%AE")) {
            assertNull(url, UrlRules.qrDestination(url))
        }
        assertNull(UrlRules.qrDestination("https://site.example/tra-cứu"))
        assertNotNull(UrlRules.qrDestination("https://example.org/tra-cứu"))
    }

    @Test fun malformedSharedAddressIsNotAZeroRiskMessage() {
        for (raw in listOf("HTTPS://", "http://bad%host.example", "https://site.example:99999"))
            assertNull(incomingText(raw))
        assertEquals(ScanType.MESSAGE, incomingText("Hãy kiểm tra https://site.example")?.type)
    }
}
