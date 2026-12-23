package vn.scamshield

import android.content.ClipData
import android.content.ContentValues
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.SystemClock
import android.provider.MediaStore
import android.view.accessibility.AccessibilityNodeInfo
import androidx.test.core.app.ActivityScenario
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import org.junit.Assert.*
import org.junit.Assume.assumeTrue
import org.junit.Test
import org.junit.runner.RunWith
import vn.scamshield.platform.SharedContent
import vn.scamshield.platform.sharedContent

@RunWith(AndroidJUnit4::class)
class SharedImageTest {
    @Test fun acceptsOneContentUriAndRejectsOtherPayloads() {
        val first = Uri.parse("content://photos/1")
        val second = Uri.parse("content://photos/2")
        fun share() = Intent(Intent.ACTION_SEND).setType("image/png")
        assertEquals(SharedContent.Image(first), share().putExtra(Intent.EXTRA_STREAM, first).sharedContent())
        assertEquals(SharedContent.Image(first), share().apply {
            clipData = ClipData.newRawUri("photo", first)
        }.sharedContent())
        assertNull(share().putExtra(Intent.EXTRA_STREAM, Uri.parse("file:///tmp/file.png")).sharedContent())
        assertNull(share().putExtra(Intent.EXTRA_STREAM, first).apply {
            clipData = ClipData.newRawUri("other", second)
        }.sharedContent())
        assertNull(share().apply {
            clipData = ClipData.newRawUri("photos", first).apply { addItem(ClipData.Item(second)) }
        }.sharedContent())
    }

    @Test fun textAndUrlOnColdAndWarmStart() {
        val app = ApplicationProvider.getApplicationContext<android.content.Context>()
        fun send(text: String) = Intent(app, MainActivity::class.java).setAction(Intent.ACTION_SEND)
            .setType("text/plain").putExtra(Intent.EXTRA_TEXT, text)
        assertNull(send(" ").sharedContent())
        assertNull(send("a").setType(null).sharedContent())
        assertNull(send("abc").setType("application/pdf").sharedContent())
        ActivityScenario.launch<MainActivity>(send("Lời nhắn mẫu")).use { scenario ->
            awaitText("Lời nhắn mẫu")
            scenario.onActivity { it.startActivity(send("https://example.org/qa")) }
            awaitText("https://example.org/qa")
            scenario.recreate()
            awaitText("https://example.org/qa")
        }
    }

    @Test fun coldImageAndWarmReplacementReachOcr() {
        assumeTrue(Build.VERSION.SDK_INT >= 29)
        val app = ApplicationProvider.getApplicationContext<android.content.Context>()
        val assets = InstrumentationRegistry.getInstrumentation().context.assets
        val resolver = app.contentResolver
        val photos = mutableListOf<Uri>()
        fun photo(name: String): Uri {
            val values = ContentValues().apply {
                put(MediaStore.Images.Media.DISPLAY_NAME, "Shield QA ${java.util.UUID.randomUUID()}.png")
                put(MediaStore.Images.Media.MIME_TYPE, "image/png")
                put(MediaStore.Images.Media.RELATIVE_PATH, "Pictures/ScamShieldQA")
            }
            val uri = requireNotNull(resolver.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, values))
            photos += uri
            requireNotNull(resolver.openOutputStream(uri)).use { output ->
                assets.open(name).use { input -> input.copyTo(output) }
            }
            return uri
        }
        fun share(uri: Uri) = Intent(app, MainActivity::class.java)
            .setAction(Intent.ACTION_SEND).setType("image/png")
            .putExtra(Intent.EXTRA_STREAM, uri)
            .addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        try {
            val receipt = photo("bill-mau-100000.png")
            val noAmount = photo("qr-url.png")
            ActivityScenario.launch<MainActivity>(share(receipt)).use { scenario ->
                awaitText("Đối chiếu bill")
                awaitText("100.000 ₫", waitForOcr = true)
                scenario.onActivity { it.startActivity(share(noAmount)) }
                awaitText("Không nhận ra số tiền rõ ràng. Hãy đọc lại ảnh hoặc chọn ảnh khác.", waitForOcr = true)
                assertFalse(nodesContain("100.000 ₫"))
            }
        } finally {
            photos.forEach { resolver.delete(it, null, null) }
        }
    }

    private fun awaitText(text: String, waitForOcr: Boolean = false) {
        val started = SystemClock.uptimeMillis()
        var loadingMs = 0L
        // Compose only exposes visible nodes. OCR can finish between two accessibility
        // frames, so repeatedly scrolling forward can skip the result and stay at the footer.
        var round = 0
        while (SystemClock.uptimeMillis() - started - loadingMs < 20_000) {
            // A cold ML Kit load can outlast the UI search on a software-rendered AVD.
            // Do not scroll away from the loading state. Only observed loading gets
            // a separate bounded budget. Missing UI still fails after 20 seconds.
            val before = SystemClock.uptimeMillis()
            if (waitForOcr && nodesContain("Đang đọc ảnh…")) {
                SystemClock.sleep(300)
                loadingMs += SystemClock.uptimeMillis() - before
                if (loadingMs > 60_000) fail("OCR stayed in the loading state")
                continue
            }
            if (nodesContain(text)) {
                if (waitForOcr) android.util.Log.i("ShieldQaTiming",
                    "resultMs=${SystemClock.uptimeMillis() - started} observedLoadingMs=$loadingMs")
                return
            }
            val root = InstrumentationRegistry.getInstrumentation().uiAutomation.rootInActiveWindow
            if (++round % 3 == 0 && root != null) {
                val action = if (round % 6 == 0) AccessibilityNodeInfo.ACTION_SCROLL_BACKWARD
                    else AccessibilityNodeInfo.ACTION_SCROLL_FORWARD
                scrollFirst(root, action)
            }
            SystemClock.sleep(300)
        }
        fail("Text unavailable: $text")
    }

    private fun scrollFirst(node: AccessibilityNodeInfo, action: Int): Boolean {
        if (node.isScrollable && node.performAction(action)) return true
        return (0 until node.childCount).any { node.getChild(it)?.let { child -> scrollFirst(child, action) } == true }
    }

    private fun nodesContain(text: String): Boolean {
        fun has(node: AccessibilityNodeInfo): Boolean {
            if (node.text?.toString() == text) return true
            return (0 until node.childCount).any { node.getChild(it)?.let(::has) == true }
        }
        val root = InstrumentationRegistry.getInstrumentation().uiAutomation.rootInActiveWindow
        return root?.let(::has) == true
    }
}
