package io.github.ahmadrahahleh91.formx.catalog.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.unit.dp
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val light = lightColorScheme(
    primary = Color(0xFF176B5B), onPrimary = Color.White,
    primaryContainer = Color(0xFFC7F0E2), onPrimaryContainer = Color(0xFF082E26),
    secondary = Color(0xFF52635E), secondaryContainer = Color(0xFFE4EDE8), onSecondaryContainer = Color(0xFF243E35),
    background = Color(0xFFF6F8F7), onBackground = Color(0xFF18241F),
    surface = Color(0xFFF6F8F7), onSurface = Color(0xFF18241F),
    surfaceVariant = Color(0xFFE6EBE8), onSurfaceVariant = Color(0xFF475650),
    surfaceContainer = Color(0xFFEDF2EF), surfaceContainerLow = Color(0xFFFFFFFF),
    outline = Color(0xFF778780), outlineVariant = Color(0xFFCDD8D2),
)
private val dark = darkColorScheme(
    primary = Color(0xFF9ADCCB), onPrimary = Color(0xFF00382E),
    primaryContainer = Color(0xFF174B40), onPrimaryContainer = Color(0xFFD6F8ED),
    secondary = Color(0xFFBACDC3), secondaryContainer = Color(0xFF2F413A), onSecondaryContainer = Color(0xFFDCECE3),
    background = Color(0xFF111B18), onBackground = Color(0xFFE5EEE9),
    surface = Color(0xFF111B18), onSurface = Color(0xFFE5EEE9),
    surfaceVariant = Color(0xFF34443D), onSurfaceVariant = Color(0xFFC1CFC7),
    surfaceContainer = Color(0xFF1C2923), surfaceContainerLow = Color(0xFF17241E),
    outline = Color(0xFF8A9C92), outlineVariant = Color(0xFF3D5046),
)

@Composable
internal fun CatalogTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = if (isSystemInDarkTheme()) dark else light,
        shapes = Shapes(extraSmall = RoundedCornerShape(8.dp), small = CatalogDesign.fieldShape, medium = CatalogDesign.cardShape, large = RoundedCornerShape(22.dp), extraLarge = RoundedCornerShape(28.dp)),
        content = content,
    )
}
