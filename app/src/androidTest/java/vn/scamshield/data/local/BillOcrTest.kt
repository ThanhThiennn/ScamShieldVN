package vn.scamshield.data.local

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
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
