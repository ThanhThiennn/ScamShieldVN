package vn.scamshield.domain

import java.io.File
import java.text.Normalizer
import org.junit.Assert.*
import org.junit.Test
import vn.scamshield.feature.scan.offlineExplanation
import vn.scamshield.feature.scan.riskLabel

class SmsAuditTest {
    private val engine = RuleEngine()
    private fun scan(text: String) = engine.analyzeText(text).getOrThrow()
    private val cases = File("../test-fixtures/SMS_TEST_CASES.csv").readLines().drop(1)
        .map { it.split(',', limit = 5) }

    @Test fun audit() {
        assertEquals(118, cases.size)
        assertEquals(59, cases.count { it[3] == "1" })
        assertEquals(15, cases.groupBy { it[2] }.onEach { (_, rows) ->
            assertEquals(setOf("0", "1"), rows.map { it[3] }.toSet())
        }.size)
        val wrong = mutableListOf<String>()
        File("build/bench").mkdirs()
        File("build/bench/sms.tsv").printWriter().use { out ->
            cases.forEach { (id, _, _, label, quoted) ->
                val result = scan(quoted.removeSurrounding("\"").replace("\"\"", "\""))
                val score = requireNotNull(result.score)
                val signals = result.signals
                assertEquals(id, score, signals.sumOf { it.points }.coerceIn(0, 100))
                assertEquals(id, signals.size, signals.distinctBy { it.id }.size)
                assertEquals(id, engine.level(score), result.level)
                if ((score >= 35) != (label == "1")) wrong += id
                out.println(listOf(id, score, result.level,
                    signals.joinToString("|") { it.id + "+" + it.points + " " + it.description },
                    result.advice, riskLabel(result), offlineExplanation(result).replace("\n", "\\n")
                ).joinToString("\t"))
            }
        }
        assertTrue("Unexpected classifications: $wrong", wrong.isEmpty())
    }

    @Test fun originalScenariosRequireSpecificReasons() {
        val required = listOf("cơ quan nhà nước", "cơ quan nhà nước", "ngân hàng", "nhà mạng", "người quen", "lấy lại tiền")
        cases.take(8).forEachIndexed { i, row ->
            val result = scan(row.last().removeSurrounding("\""))
            if (i < 6) {
                assertTrue(row.first(), result.level == Level.HIGH || result.level == Level.SUSPICIOUS)
                assertTrue(row.first(), result.signals.any {
                    row[2] in it.description && required[i] in it.description
                })
                if (i in 1..3) assertTrue(result.signals.any { it.id == "OTP_REQUEST" })
            } else {
                assertEquals(Level.LOW, result.level)
                assertTrue(result.signals.isEmpty())
            }
        }
    }

    @Test fun unicodeAndBoundedContext() {
        val body = "NGÂN   HÀNG\t yêu cầu cung cấp mã Ｏ\u200bＴＰ"
        assertEquals(scan("Ngân hàng yêu cầu cung cấp mã OTP").signals,
            scan(Normalizer.normalize(body, Normalizer.Form.NFD)).signals)
        assertEquals(0, scan("Thu hồi tiền. Hẹn bạn hôm sau. Đóng phí trước.").score)
        assertEquals(0, scan("Hỗ trợ lấy lại tiền " + "nếu cần ".repeat(500) + " đóng phí trước").score)
        assertTrue(scan("Cảnh báo: “Gửi OTP”. Nhưng hãy đọc mã xác thực cho tôi.").score!! >= 35)
    }

    @Test fun privateAccountAloneDoesNotEstablishSolicitation() {
        for (text in listOf("Quỹ từ thiện giải thích sự khác biệt với tài khoản cá nhân.",
            "Không ủng hộ vào tài khoản cá nhân.", "Đừng - gửi tiền vào ví riêng để cứu trợ.")) {
            assertEquals(text, Level.LOW, scan(text).level)
        }
        assertEquals(Level.SUSPICIOUS, scan("Hãy ủng hộ vào ví riêng.").level)
    }

    @Test fun requestAndDeliveryAreDifferent() {
        assertEquals(40, scan("Mời gửi OTP").score)
        assertEquals(40, scan("Vui lòng gửii mã xác nhận").score)
        assertEquals(0, scan("Đã gửi mã OTP cho bạn").score)
        assertEquals(40, scan("Ngân hàng vừa gửi OTP. Đọc OTP cho tôi.").signals.first().points)
        assertEquals(0, scan("Tôi đã chuyển tiền cho mẹ. Đừng gọi lại.").score)
    }
}
