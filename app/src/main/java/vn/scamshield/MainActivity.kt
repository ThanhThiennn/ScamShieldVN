package vn.scamshield

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import vn.scamshield.core.theme.ScamShieldTheme
import vn.scamshield.platform.SharedContent
import vn.scamshield.platform.sharedContent

class MainActivity : ComponentActivity() {
    companion object { const val OPEN_FAMILY = "vn.scamshield.OPEN_FAMILY" }

    private var openFamily by mutableStateOf(false)
    private var shared by mutableStateOf<SharedContent?>(null)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        if (savedInstanceState == null) receive(intent)
        setContent {
            ScamShieldTheme {
                ScamShieldApp(
                    openFamily = openFamily,
                    consumed = { openFamily = false },
                    shared = shared,
                    onSharedHandled = { shared = null }
                )
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        receive(intent)
    }

    private fun receive(intent: Intent) {
        if (intent.action == OPEN_FAMILY) {
            openFamily = true
            return
        }
        if (intent.action != Intent.ACTION_SEND) return
        val payload = intent.sharedContent()
        shared = if (payload is SharedContent.Image &&
            intent.flags and Intent.FLAG_GRANT_READ_URI_PERMISSION == 0) null else payload
        // Keep one-shot content out of the activity's stored intent after consumption.
        // Preserve action, type and component for lifecycle tracking and configuration changes.
        intent.replaceExtras(null as Bundle?)
        intent.clipData = null
        if (shared == null) {
            Toast.makeText(this, "Cần ảnh có quyền đọc, URL HTTP(S) hợp lệ hoặc văn bản từ 1 đến 5.000 ký tự.", Toast.LENGTH_LONG).show()
        }
    }
}
