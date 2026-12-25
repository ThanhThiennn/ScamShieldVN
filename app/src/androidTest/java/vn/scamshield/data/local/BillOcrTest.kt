package vn.scamshield.data.local

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import androidx.exifinterface.media.ExifInterface
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.text.TextRecognition
import com.google.mlkit.vision.text.latin.TextRecognizerOptions
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.tasks.await
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith
import vn.scamshield.domain.BillAmounts

@RunWith(AndroidJUnit4::class)
class BillOcrTest {
    private val sample = android.net.Uri.parse("content://fixture/bill")

    @Test fun rotatesJpegFromOneSnapshotWithoutInventingAnAmount() = runBlocking {
        val cache = androidx.test.platform.app.InstrumentationRegistry.getInstrumentation().targetContext.cacheDir
        val file = java.io.File.createTempFile("synthetic-rotation", ".jpg", cache)
        try {
            val bitmap = Bitmap.createBitmap(640, 320, Bitmap.Config.ARGB_8888)
            bitmap.eraseColor(Color.WHITE)
            file.outputStream().use { check(bitmap.compress(Bitmap.CompressFormat.JPEG, 90, it)) }
            bitmap.recycle()
            ExifInterface(file).apply {
                setAttribute(ExifInterface.TAG_ORIENTATION, ExifInterface.ORIENTATION_ROTATE_90.toString())
                saveAttributes()
            }
            var opens = 0
            val result = vn.scamshield.data.ocr.MlKitBillTextRecognizer {
                check(++opens == 1)
                file.inputStream()
            }.read(sample)
            assertEquals(1, opens)
            assertEquals(320, result.image.width)
            assertEquals(640, result.image.height)
            org.junit.Assert.assertTrue(result.bill.amounts.isEmpty())
        } finally {
            file.delete()
        }
        Unit
    }

    @Test fun badImageAndUnexpectedSchemeFailClosed() = runBlocking {
        val reader = vn.scamshield.data.ocr.MlKitBillTextRecognizer { byteArrayOf(0, 1, 2).inputStream() }
        org.junit.Assert.assertTrue(runCatching { reader.read(sample) }.exceptionOrNull() is IllegalArgumentException)
        org.junit.Assert.assertTrue(runCatching { reader.read(android.net.Uri.parse("file:///invalid")) }.isFailure)
    }

    @Test fun refusesOversizedStreamBeforeDecoding() = runBlocking {
        val reader = vn.scamshield.data.ocr.MlKitBillTextRecognizer {
            object : java.io.InputStream() {
                override fun read() = 0
                override fun read(bytes: ByteArray, offset: Int, count: Int) = count
            }
        }
        org.junit.Assert.assertTrue(runCatching { reader.read(sample) }.exceptionOrNull() is IllegalArgumentException)
    }

    @Test fun largeBlankThenFixtureDoesNotReuseResults() = runBlocking {
        val assets = androidx.test.platform.app.InstrumentationRegistry.getInstrumentation().context.assets
        val large = Bitmap.createBitmap(4800, 1200, Bitmap.Config.RGB_565)
        large.eraseColor(Color.WHITE)
        val output = java.io.ByteArrayOutputStream()
        large.compress(Bitmap.CompressFormat.PNG, 100, output)
        large.recycle()
        val bytes = output.toByteArray()
        val reader = vn.scamshield.data.ocr.MlKitBillTextRecognizer {
            if (it == sample) bytes.inputStream() else assets.open("bill-mau-100000.png")
        }
        val blank = reader.read(sample)
        org.junit.Assert.assertTrue(blank.image.width <= 1200)
        org.junit.Assert.assertTrue(blank.bill.amounts.isEmpty())
        val next = reader.read(android.net.Uri.parse("content://fixture/second"))
        assertEquals(listOf(100_000L), next.bill.amounts)
        org.junit.Assert.assertTrue(reader.read(sample).bill.amounts.isEmpty())
    }

    @Test fun syntheticReceiptWithExtraRows() {
        val assets = androidx.test.platform.app.InstrumentationRegistry.getInstrumentation().context.assets
        val text = assets.open("bill-synthetic-vi.txt").bufferedReader().use { it.readText() }
        val result = vn.scamshield.domain.BillParser.extract(text)
        assertEquals(listOf(120_000L), result.amounts)
        assertEquals("TEST-0001", result.fields.reference)
        assertEquals("DEMO", result.fields.bank)
    }

    @Test fun readsVietnameseFixture() = runBlocking {
        val assets = androidx.test.platform.app.InstrumentationRegistry.getInstrumentation().context.assets
        val image = assets.open("bill-mau-100000.png").use { android.graphics.BitmapFactory.decodeStream(it)!! }
        try {
            TextRecognition.getClient(TextRecognizerOptions.DEFAULT_OPTIONS).use { recognizer ->
                val text = recognizer.process(InputImage.fromBitmap(image, 0)).await().text
                assertEquals(listOf(100_000L), BillAmounts.suggestions(text))
            }
        } finally {
            image.recycle()
        }
    }

    @Test fun negativeReceiptDoesNotSuggestUnsignedSuffix() = runBlocking {
        val image = Bitmap.createBitmap(1100, 420, Bitmap.Config.ARGB_8888)
        try {
            val canvas = Canvas(image)
            canvas.drawColor(Color.WHITE)
            val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.BLACK; textSize = 58f }
            canvas.drawText("Amount: -1 234 567 VND", 48f, 140f, paint)
            canvas.drawText("Amount: 123 000 VND", 48f, 300f, paint)
            TextRecognition.getClient(TextRecognizerOptions.DEFAULT_OPTIONS).use { recognizer ->
                val text = recognizer.process(InputImage.fromBitmap(image, 0)).await().text
                org.junit.Assert.assertTrue("OCR must retain the minus sign",
                    Regex("""[-−–—]\s*1\s*234\s*567""").containsMatchIn(text))
                assertEquals(listOf(123_000L), BillAmounts.suggestions(text))
            }
        } finally {
            image.recycle()
        }
    }

    @Test fun readsAmountFromSyntheticReceipt() = runBlocking {
        val image = Bitmap.createBitmap(960, 420, Bitmap.Config.ARGB_8888)
        try {
            val canvas = Canvas(image)
            canvas.drawColor(Color.WHITE)
            val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.BLACK; textSize = 48f }
            canvas.drawText("BIEN LAI MAU", 48f, 90f, paint)
            canvas.drawText("Amount: 100.000 VND", 48f, 205f, paint)
            canvas.drawText("Fee: 2.000 VND", 48f, 320f, paint)
            TextRecognition.getClient(TextRecognizerOptions.DEFAULT_OPTIONS).use { recognizer ->
                val text = recognizer.process(InputImage.fromBitmap(image, 0)).await().text
                assertEquals(listOf(100_000L), BillAmounts.suggestions(text))
            }
        } finally {
            image.recycle()
        }
    }
}
