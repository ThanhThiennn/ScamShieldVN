package vn.scamshield.feature.qr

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
import vn.scamshield.domain.ScanInput
import vn.scamshield.domain.ScanType

@RunWith(AndroidJUnit4::class)
class QrDecodeTest {
    private suspend fun decode(file: String): ScanInput {
        val assets = InstrumentationRegistry.getInstrumentation().context.assets
        val image = assets.open(file).use { BitmapFactory.decodeStream(it) }
        try {
            val options = BarcodeScannerOptions.Builder().setBarcodeFormats(Barcode.FORMAT_QR_CODE).build()
            return BarcodeScanning.getClient(options).use { scanner ->
                val barcode = scanner.process(InputImage.fromBitmap(image, 0)).await().single()
                decodeQr(barcode).getOrThrow()
            }
        } finally {
            image.recycle()
        }
    }

    @Test fun rejectsInvalidPayloads() {
        for (raw in listOf("", "javascript:alert(1)", "file:///bad", "https://", "a".repeat(5001))) {
            org.junit.Assert.assertTrue(runCatching { parseQrText(raw, false) }.isFailure)
        }
        org.junit.Assert.assertTrue(runCatching { parseQrText("not a URL", true) }.isFailure)
    }

    @Test fun scansUrl() = runBlocking {
        assertEquals(ScanInput(ScanType.URL, "https://example.org"), decode("qr-url.png"))
    }

    @Test fun scansVietnameseText() = runBlocking {
        assertEquals(ScanInput(ScanType.MESSAGE, "Gửi mã OTP ngay"), decode("qr-tin-nhan.png"))
    }
}
