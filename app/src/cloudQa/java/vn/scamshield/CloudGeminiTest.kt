package vn.scamshield

import android.os.SystemClock
import android.view.accessibility.AccessibilityNodeInfo
import androidx.test.core.app.ActivityScenario
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.google.firebase.FirebaseApp
import com.google.firebase.appcheck.FirebaseAppCheck
import com.google.firebase.auth.FirebaseAuth
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withTimeout
import org.junit.Assert.assertTrue
import org.junit.Assume.assumeTrue
import org.junit.Test
import org.junit.runner.RunWith

/**
 * Explicit live QA only. Run on an isolated, verified QA installation after verifying
 * Spark, AI Logic enforcement and debug registration. No token or generated text in reports.
 */
@RunWith(AndroidJUnit4::class)
class CloudGeminiTest {
    private val runner = InstrumentationRegistry.getInstrumentation()

    @Test fun explainsSyntheticMessageOnce() {
        assumeTrue(InstrumentationRegistry.getArguments().getString("liveGemini") == "synthetic-once")
        check(BuildConfig.DEBUG && BuildConfig.GEMINI_ENABLED && !BuildConfig.LOCAL_FIREBASE)
        check(BuildConfig.APPLICATION_ID == "vn.scamshield" && !BuildConfig.PUSH_ENABLED)
        check(FirebaseApp.getInstance().options.projectId == "scamshieldvn-mmb")
        check(FirebaseAuth.getInstance().currentUser?.isEmailVerified == true)

        val attested = runBlocking {
            runCatching {
                withTimeout(20_000) {
                    FirebaseAppCheck.getInstance().getAppCheckToken(false).await().token.isNotBlank()
                }
            }.getOrDefault(false)
        }
        assertTrue("App Check token unavailable", attested)
        ActivityScenario.launch(MainActivity::class.java).use {
            click("Tin nhắn")
            click("Dùng mẫu")
            click("Phân tích")
            awaitVisible("80 / 100")
            awaitVisible("Giải thích trên thiết bị")
            awaitVisible("Gemini · Thử nghiệm nội bộ")
            val root = runner.uiAutomation.rootInActiveWindow
            val box = descendants(root).first { it.isCheckable && it.isVisibleToUser }
            if (!box.isChecked) check(box.performAction(AccessibilityNodeInfo.ACTION_CLICK))
            click("Giải thích bằng Gemini")
            awaitVisible("Tóm tắt", "Dấu hiệu", "Lý do", "Khuyến nghị", timeout = 32_000)
            awaitVisible("80 / 100", backwards = true)
        }
    }

    private fun click(label: String) {
        var node: AccessibilityNodeInfo? = awaitVisible(label)
        while (node != null && !node.isClickable) node = node.parent
        check(node?.performAction(AccessibilityNodeInfo.ACTION_CLICK) == true) { "Action unavailable: $label" }
    }

    private fun awaitVisible(
        vararg labels: String, backwards: Boolean = false, timeout: Long = 15_000
    ): AccessibilityNodeInfo {
        val deadline = SystemClock.uptimeMillis() + timeout
        var nextScroll = SystemClock.uptimeMillis() + 900
        val action = if (backwards) AccessibilityNodeInfo.ACTION_SCROLL_BACKWARD
            else AccessibilityNodeInfo.ACTION_SCROLL_FORWARD
        while (SystemClock.uptimeMillis() < deadline) {
            SystemClock.sleep(250)
            val root = runner.uiAutomation.rootInActiveWindow ?: continue
            if (root.packageName?.toString() != BuildConfig.APPLICATION_ID) continue
            val nodes = descendants(root).toList()
            if (labels.size > 1) {
                val text = nodes.filter { it.isVisibleToUser }.mapNotNull { it.text?.toString() }
                // Only static labels can appear in a failure report, never generated content.
                val failure = listOf(
                    "Mất kết nối", "Phản hồi không đúng định dạng", "Gemini đã chạm giới hạn",
                    "Gemini phản hồi quá thời gian", "Chưa gọi được Gemini", "Gemini chưa trả",
                    "Dịch vụ Gemini", "Gemini đã chặn", "Tối đa hai lần", "Thử lại Gemini"
                ).firstOrNull { prefix -> text.any { it.startsWith(prefix) } }
                check(failure == null) { "Gemini fallback: $failure" }
                if (labels.all { label -> text.any { label in it.lineSequence().map(String::trim) } }) return root
            } else nodes.firstOrNull { node ->
                val text = node.text?.toString().orEmpty()
                node.isVisibleToUser && text == labels.first()
            }?.let { return it }
            if (SystemClock.uptimeMillis() >= nextScroll) {
                nodes.firstOrNull { it.isScrollable }?.performAction(action)
                nextScroll = SystemClock.uptimeMillis() + 900
            }
        }
        error("Expected QA labels missing: ${labels.joinToString()}")
    }

    private fun descendants(node: AccessibilityNodeInfo): Sequence<AccessibilityNodeInfo> = sequence {
        yield(node)
        for (i in 0 until node.childCount) node.getChild(i)?.let { yieldAll(descendants(it)) }
    }
}
