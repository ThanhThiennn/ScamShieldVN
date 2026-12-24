package vn.scamshield.feature.qr

import android.app.Activity
import android.content.Intent
import android.graphics.*
import android.net.Uri
import androidx.activity.result.contract.ActivityResultContracts
import androidx.test.platform.app.InstrumentationRegistry
import kotlinx.coroutines.*
import org.junit.Assert.*
import org.junit.Test
import vn.scamshield.data.ocr.BoundedImageReader
import java.io.ByteArrayOutputStream

class QrPhotoTest {
    private val assets = InstrumentationRegistry.getInstrumentation().context.assets
    private val uri = Uri.parse("content://qa/fixture")
    private fun bitmap(name: String) = assets.open(name).use { BitmapFactory.decodeStream(it) }
    private suspend fun scan(image: Bitmap): List<String> {
        val bytes = ByteArrayOutputStream()
        image.compress(Bitmap.CompressFormat.PNG, 100, bytes)
        image.recycle()
        return scanImage(BoundedImageReader { bytes.toByteArray().inputStream() }, uri)
    }

    @Test fun singleAndVariants() = runBlocking {
        val url = bitmap("qr-url.png")
        val expected = listOf("https://example.org")
        for (size in listOf(128, 480, 3000)) {
            assertEquals(expected, scan(Bitmap.createScaledBitmap(url, size, size, false).copy(Bitmap.Config.ARGB_8888, true)))
        }
        assertEquals(expected, scan(Bitmap.createBitmap(url, 0, 0, url.width, url.height,
            Matrix().apply { setRotate(90f) }, false)))
        val dim = url.copy(Bitmap.Config.ARGB_8888, true)
        Canvas(dim).drawColor(Color.argb(165, 0, 0, 0))
        assertEquals(expected, scan(dim))
        url.recycle()
    }

    @Test fun multipleAndEmpty() = runBlocking {
        val both = Bitmap.createBitmap(1200, 600, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(both)
        canvas.drawColor(Color.WHITE)
        listOf("qr-url.png", "qr-tin-nhan.png").forEachIndexed { i, name ->
            val source = bitmap(name)
            canvas.drawBitmap(source, null, Rect(i * 600, 0, (i + 1) * 600, 600), null)
            source.recycle()
        }
        assertEquals(setOf("https://example.org", "Gửi mã OTP ngay"), scan(both).toSet())
        assertTrue(scan(Bitmap.createBitmap(640, 480, Bitmap.Config.ARGB_8888)).isEmpty())
    }

    @Test fun pickerContractAndFaults() = runBlocking {
        val picker = ActivityResultContracts.PickVisualMedia()
        assertNull(picker.parseResult(Activity.RESULT_CANCELED, null))
        assertEquals(uri, picker.parseResult(Activity.RESULT_OK, Intent().setData(uri)))
        val denied = runCatching { scanImage(BoundedImageReader { throw SecurityException() }, uri) }
        assertTrue(denied.exceptionOrNull() is SecurityException)
        val corrupt = runCatching { scanImage(BoundedImageReader { byteArrayOf(1).inputStream() }, uri) }
        assertTrue(corrupt.isFailure)
        val started = CompletableDeferred<Unit>()
        val job = launch {
            scanImage(BoundedImageReader {
                started.complete(Unit)
                assets.open("qr-url.png")
            }, uri)
        }
        started.await()
        job.cancelAndJoin()
        assertTrue(job.isCancelled)
    }
}
