package vn.scamshield.domain

import org.junit.Assert.*
import org.junit.Test
import java.net.IDN

class ReleaseSignalsTest {
    private val engine = RuleEngine()

    @Test fun severalCyrillicLettersRemainDistinctFromOfficialHost() {
        val impostor = "sh\u043e\u0440\u0435\u0435.example"
        for (name in listOf(impostor, IDN.toASCII(impostor))) {
            val raw = "https://$name/"
            val result = engine.analyzeUrl(raw).getOrThrow()
            assertEquals(listOf("LOOKALIKE", "URL_SIGNAL"), result.signals.map { it.id })
            assertEquals(60, result.score)
            assertNull(UrlRules.qrDestination(raw))
            assertEquals(IDN.toASCII(impostor), UrlRules.parse(raw).host)
        }
    }

    @Test fun legitimateUnicodeDoesNotImplyImpersonation() {
        assertEquals(15, engine.analyzeUrl("https://càphê.example").getOrThrow().score)
        assertEquals(0, engine.analyzeUrl("https://help.shopee.vn").getOrThrow().score)
    }

    @Test fun dottedOtpBeforeClauseSplitHonoursNegationAndDeduplication() {
        assertEquals(40, engine.analyzeText("Gửi mã O.T.P, đọc O. T. P").getOrThrow().score)
        assertEquals(0, engine.analyzeText("Không chia sẻ O.T.P.").getOrThrow().score)
    }

    @Test fun shortenersScoreOnceAndOnlyAtDomainBoundary() {
        assertEquals(15, engine.analyzeText("https://t.co/a https://tiny.cc/x").getOrThrow().score)
        assertEquals(0, engine.analyzeUrl("https://examplet.co/").getOrThrow().score)
        assertNull(UrlRules.qrDestination("https://cutt.ly/a"))
    }
}
