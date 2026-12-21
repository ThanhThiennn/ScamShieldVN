package vn.scamshield.core.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

val Navy = Color(0xFF0F172A)
val Teal = Color(0xFF0F766E)
private val Light = lightColorScheme(
    primary = Teal, onPrimary = Color.White,
    background = Color(0xFFF1F5F9), onBackground = Navy,
    surface = Color.White, onSurface = Navy, onSurfaceVariant = Color(0xFF516479),
    secondaryContainer = Color(0xFFD9F3EF), onSecondaryContainer = Color(0xFF075F59),
    outlineVariant = Color(0xFFDCE6EE)
)
private val Dark = darkColorScheme(
    primary = Color(0xFF65DFCA), onPrimary = Navy,
    background = Navy, onBackground = Color(0xFFEEF6FF),
    surface = Color(0xFF1B2A40), onSurface = Color(0xFFEEF6FF),
    onSurfaceVariant = Color(0xFFB8C8DB), outlineVariant = Color(0xFF33465E),
    secondaryContainer = Color(0xFF134B4A), onSecondaryContainer = Color(0xFFA4F5E7)
)
private val base = Typography()
@Composable
fun ScamShieldTheme(dark: Boolean = isSystemInDarkTheme(), content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = if (dark) Dark else Light,
        shapes = Shapes(medium = RoundedCornerShape(16.dp), large = RoundedCornerShape(20.dp)),
        typography = Typography(
            headlineSmall = base.headlineSmall.copy(fontSize = 24.sp, fontWeight = FontWeight.Bold),
            titleMedium = base.titleMedium.copy(fontWeight = FontWeight.SemiBold),
            bodyLarge = base.bodyLarge.copy(fontSize = 16.sp)
        ),
        content = content
    )
}
