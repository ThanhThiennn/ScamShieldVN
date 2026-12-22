package vn.scamshield

import android.os.Bundle
import android.content.Intent
import androidx.compose.runtime.mutableStateOf
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import vn.scamshield.core.theme.ScamShieldTheme

class MainActivity : ComponentActivity() {
    companion object { const val OPEN_FAMILY = "vn.scamshield.OPEN_FAMILY" }
    private val openFamily = mutableStateOf(false)
    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        if (intent.action == OPEN_FAMILY) openFamily.value = true
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        openFamily.value = savedInstanceState == null && intent.action == OPEN_FAMILY
        enableEdgeToEdge()
        setContent {
            ScamShieldTheme { ScamShieldApp(openFamily = openFamily.value, consumed = { openFamily.value = false }) }
        }
    }
}
