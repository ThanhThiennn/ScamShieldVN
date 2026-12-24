package vn.scamshield.data.ocr

import android.content.ContentResolver
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Matrix
import androidx.core.graphics.scale
import androidx.exifinterface.media.ExifInterface
import android.net.Uri
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.text.TextRecognition
import com.google.mlkit.vision.text.latin.TextRecognizerOptions
import kotlinx.coroutines.*
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import java.io.ByteArrayInputStream
import java.io.ByteArrayOutputStream
import vn.scamshield.domain.BillParser
import vn.scamshield.domain.ExtractedBill

internal const val MAX_IMAGE_BYTES = 12 * 1024 * 1024

internal data class ReadBill(val image: Bitmap, val bill: ExtractedBill, val editor: Boolean)

internal class MlKitBillTextRecognizer(private val open: (Uri) -> java.io.InputStream) {
    constructor(resolver: ContentResolver) : this({ uri -> requireNotNull(resolver.openInputStream(uri)) })

    private val decoding = Mutex()

    private val images = BoundedImageReader(open)

    suspend fun read(uri: Uri): ReadBill = withContext(Dispatchers.Default) {
        val (image, editor) = decoding.withLock { withContext(Dispatchers.IO) { images.decode(uri) } }
        ensureActive()
        val text = TextRecognition.getClient(TextRecognizerOptions.DEFAULT_OPTIONS).use {
            it.process(InputImage.fromBitmap(image, 0)).await().text
        }
        ensureActive()
        val maxSide = maxOf(image.width, image.height)
        val preview = if (maxSide <= 1200) image else image.scale(
            (image.width * 1200 / maxSide).coerceAtLeast(1),
            (image.height * 1200 / maxSide).coerceAtLeast(1), true
        )
        if (preview !== image) image.recycle()
        ReadBill(preview, BillParser.extract(text), editor)
    }
}

internal class BoundedImageReader(private val open: (Uri) -> java.io.InputStream) {
    // A provider may change bytes between reads. Decode metadata and pixels from one bounded snapshot.
    private class Snapshot : ByteArrayOutputStream() {
        fun stream() = ByteArrayInputStream(buf, 0, count)
    }

    suspend fun decode(uri: Uri, pixelLimit: Int = 2_500_000): Pair<Bitmap, Boolean> {
        require(uri.scheme == ContentResolver.SCHEME_CONTENT)
        val snapshot = Snapshot()
        open(uri).use { source ->
            val buffer = ByteArray(32 * 1024)
            while (true) {
                currentCoroutineContext().ensureActive()
                val size = source.read(buffer)
                if (size < 0) break
                require(size > 0 && snapshot.size() + size <= MAX_IMAGE_BYTES)
                snapshot.write(buffer, 0, size)
            }
        }
        val opts = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        snapshot.stream().use { BitmapFactory.decodeStream(it, null, opts) }
        val w = opts.outWidth
        val h = opts.outHeight
        require(opts.outMimeType?.startsWith("image/") == true)
        require(w in 1..65535 && h in 1..65535)
        opts.inJustDecodeBounds = false
        opts.inSampleSize = 1
        while (w.toLong() * h / opts.inSampleSize / opts.inSampleSize > pixelLimit ||
            maxOf(w, h) / opts.inSampleSize > 4096) opts.inSampleSize *= 2
        val exif = runCatching { snapshot.stream().use { ExifInterface(it) } }.getOrNull()
        val software = exif?.getAttribute(ExifInterface.TAG_SOFTWARE).orEmpty()
        val editor = Regex("photoshop|gimp|snapseed|lightroom", RegexOption.IGNORE_CASE).containsMatchIn(software)
        val matrix = Matrix()
        when (exif?.getAttributeInt(ExifInterface.TAG_ORIENTATION, 1)) {
            2 -> matrix.setScale(-1f, 1f)
            3 -> matrix.setRotate(180f)
            4 -> matrix.setScale(1f, -1f)
            5 -> { matrix.setRotate(90f); matrix.postScale(-1f, 1f) }
            6 -> matrix.setRotate(90f)
            7 -> { matrix.setRotate(270f); matrix.postScale(-1f, 1f) }
            8 -> matrix.setRotate(270f)
        }
        val bitmap = requireNotNull(snapshot.stream().use { BitmapFactory.decodeStream(it, null, opts) })
        val corrected = if (matrix.isIdentity) bitmap else
            Bitmap.createBitmap(bitmap, 0, 0, bitmap.width, bitmap.height, matrix, true)
        if (corrected !== bitmap) bitmap.recycle()
        return corrected to editor
    }
}
