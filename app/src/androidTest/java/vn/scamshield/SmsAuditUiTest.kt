package vn.scamshield

import android.content.Intent
import android.os.SystemClock
import android.view.accessibility.AccessibilityNodeInfo
import androidx.test.core.app.ActivityScenario
import androidx.test.platform.app.InstrumentationRegistry
import org.junit.Assume.assumeTrue
import org.junit.Test
import vn.scamshield.domain.Level
import vn.scamshield.domain.RuleEngine
import java.io.File

class SmsAuditUiTest {
    private val instrumentation = InstrumentationRegistry.getInstrumentation()

    @Test fun sharedDraftToResult() {
        val app = instrumentation.targetContext
        assumeTrue(app.packageName == "vn.scamshield.guest")
        val cases = instrumentation.context.assets.open("SMS_TEST_CASES.csv")
            .bufferedReader().use { it.readLines() }.drop(1).take(8)
        check(cases.size == 8)
        val report = File(app.cacheDir, "sms-ui.tsv")
        report.writeText("")
        for (row in cases) {
            val id = row.substringBefore(',')
            val text = row.split(',', limit = 5).last().removeSurrounding("\"")
            val expected = RuleEngine().analyzeText(text).getOrThrow()
            val label = when (expected.level) {
                Level.HIGH -> "Nguy hiểm"
                Level.SUSPICIOUS -> "Đáng ngờ"
                Level.LOW -> if (expected.signals.isEmpty()) "Chưa phát hiện bất thường" else "Mức thấp · Cần lưu ý"
                else -> error(id)
            }
            val intent = Intent(app, MainActivity::class.java).setAction(Intent.ACTION_SEND)
                .setType("text/plain").putExtra(Intent.EXTRA_TEXT, text)
            ActivityScenario.launch<MainActivity>(intent).use {
                awaitNode(text)
                var button: AccessibilityNodeInfo? = awaitNode("Phân tích")
                while (button != null && !button.isClickable) button = button.parent
                check(button?.performAction(AccessibilityNodeInfo.ACTION_CLICK) == true)
                val score = "${expected.score} / 100"
                awaitNode(score)
                awaitNode(label)
                awaitNode("Dấu hiệu (${expected.signals.size})")
                if (expected.signals.isEmpty()) awaitNode("Không có dấu hiệu nào khớp với bộ luật hiện tại.")
                expected.signals.forEach { signal ->
                    awaitNode("${signal.id} · ${signal.description}")
                    awaitNode("+${signal.points}")
                }
                awaitNode(expected.advice)
                report.appendText("$id\t$score\t$label\t" +
                    expected.signals.joinToString("|") { s -> "${s.id}+${s.points}" } + "\n")
            }
        }
    }

    private fun awaitNode(text: String): AccessibilityNodeInfo {
        fun find(n: AccessibilityNodeInfo): AccessibilityNodeInfo? {
            if (n.text?.toString()?.lines()?.contains(text) == true) return n
            return (0 until n.childCount).firstNotNullOfOrNull { n.getChild(it)?.let(::find) }
        }
        fun scroll(n: AccessibilityNodeInfo): Boolean =
            (n.isScrollable && n.performAction(AccessibilityNodeInfo.ACTION_SCROLL_FORWARD)) ||
                (0 until n.childCount).any { n.getChild(it)?.let(::scroll) == true }

        repeat(80) { attempt ->
            instrumentation.uiAutomation.rootInActiveWindow?.let { root ->
                find(root)?.let { return it }
                if (attempt % 5 == 4) scroll(root)
            }
            SystemClock.sleep(250)
        }
        error("Missing UI text: $text")
    }
}
