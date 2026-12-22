package vn.scamshield

import android.graphics.BitmapFactory
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.google.mlkit.vision.barcode.BarcodeScannerOptions
import com.google.mlkit.vision.barcode.BarcodeScanning
import com.google.mlkit.vision.barcode.common.Barcode
import com.google.mlkit.vision.common.InputImage
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.tasks.await
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith
import vn.scamshield.domain.RuleEngine

@RunWith(AndroidJUnit4::class)
class FixtureRegressionTest {
    private fun decode(asset: String): String = runBlocking {
        val assets = InstrumentationRegistry.getInstrumentation().context.assets
        val bitmap = assets.open(asset).use { requireNotNull(BitmapFactory.decodeStream(it)) }
        try {
            val options = BarcodeScannerOptions.Builder().setBarcodeFormats(Barcode.FORMAT_QR_CODE).build()
            BarcodeScanning.getClient(options).use { scanner ->
                val result = scanner.process(InputImage.fromBitmap(bitmap, 0)).await().single()
                requireNotNull(result.rawValue)
            }
        } finally {
            bitmap.recycle()
        }
    }

    @Test fun qrMessagePreservesVietnamese() {
        val message = decode("qr-tin-nhan.png")
        assertEquals("Gửi mã OTP ngay", message)
        assertEquals(60, RuleEngine().analyzeText(message).getOrThrow().score)
    }

    @Test fun qrLinkCanBeAnalyzedOffline() {
        val url = decode("qr-url.png")
        assertEquals("https://example.org", url)
        assertEquals(0, RuleEngine().analyzeUrl(url).getOrThrow().score)
    }
}
