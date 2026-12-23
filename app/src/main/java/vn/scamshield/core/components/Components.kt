package vn.scamshield.core.components

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import vn.scamshield.core.navigation.*
import vn.scamshield.core.theme.*
import androidx.compose.material.icons.automirrored.filled.ArrowBack

@Composable
fun ShieldCard(onClick: (() -> Unit)? = null, content: @Composable ColumnScope.() -> Unit) {
    val modifier = Modifier.fillMaxWidth()
    Surface(
        modifier = if (onClick == null) modifier else modifier.clickable(onClick = onClick),
        shape = MaterialTheme.shapes.large,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        color = MaterialTheme.colorScheme.surface.copy(alpha = .96f)
    ) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp), content = content)
    }
}

@Composable
fun PrimaryButton(label: String, enabled: Boolean = true, action: () -> Unit) {
    Button(action, Modifier.fillMaxWidth().heightIn(min = 48.dp), enabled = enabled, shape = MaterialTheme.shapes.medium) {
        Text(label, style = MaterialTheme.typography.titleMedium)
    }
}

@Composable
fun Hint(text: String) {
    Surface(shape = MaterialTheme.shapes.medium, color = MaterialTheme.colorScheme.secondaryContainer) {
        Row(Modifier.fillMaxWidth().padding(16.dp), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            Icon(Icons.Default.Shield, null)
            Text(text, style = MaterialTheme.typography.bodyMedium)
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AppTopBar(screen: Screen, back: () -> Unit) {
    TopAppBar(title = { Text(screen.title) }, navigationIcon = {
        if (screen !in tabs) IconButton(back) {
            Icon(Icons.AutoMirrored.Filled.ArrowBack, "Quay lại")
        }
    }, windowInsets = WindowInsets(0))
}

@Composable
fun BottomNavBar(active: Screen, navigate: (Screen) -> Unit) {
    NavigationBar(containerColor = MaterialTheme.colorScheme.surface, windowInsets = WindowInsets(0)) {
        tabs.forEach { tab ->
            NavigationBarItem(
                selected = active == tab, onClick = { navigate(tab) },
                icon = { Icon(tab.icon, null) },
                label = { Text(tab.title, textAlign = androidx.compose.ui.text.style.TextAlign.Center) }
            )
        }
    }
}

@Composable
fun Page(content: @Composable ColumnScope.() -> Unit) {
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp), content = content)
}
