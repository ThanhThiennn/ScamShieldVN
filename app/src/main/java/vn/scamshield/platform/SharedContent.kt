package vn.scamshield.platform

import android.content.ContentResolver
import android.content.Intent
import android.net.Uri
import androidx.core.content.IntentCompat
import vn.scamshield.domain.ScanInput
import vn.scamshield.domain.incomingText

internal sealed interface SharedContent {
    data class Text(val input: ScanInput) : SharedContent
    data class Image(val uri: Uri) : SharedContent
}

/** Accept one image from a content provider or the existing text share format. */
internal fun Intent.sharedContent(): SharedContent? {
    if (action != Intent.ACTION_SEND) return null
    return runCatching {
        val mime = Intent.normalizeMimeType(type ?: return null) ?: return null
        when {
            mime == "text/plain" -> incomingText(getCharSequenceExtra(Intent.EXTRA_TEXT))?.let(SharedContent::Text)
            mime.startsWith("image/") && mime.length > 6 -> {
                val clip = clipData
                if (clip != null && clip.itemCount != 1) return null
                val stream = IntentCompat.getParcelableExtra(this, Intent.EXTRA_STREAM, Uri::class.java)
                val clipUri = clip?.getItemAt(0)?.uri
                if (stream != null && clipUri != null && stream != clipUri) return null
                (stream ?: clipUri)?.takeIf { it.scheme == ContentResolver.SCHEME_CONTENT && !it.authority.isNullOrEmpty() }
                    ?.let(SharedContent::Image)
            }
            else -> null
        }
    }.getOrNull()
}
