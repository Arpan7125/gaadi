package gaadi

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

val Petrol = Color(0xFF0E3B43)
val Needle = Color(0xFFFFB32C)
val Dial = Color(0xFFBFD3D4)

private val Light = lightColorScheme(
    primary = Color(0xFF0E5563), onPrimary = Color.White,
    primaryContainer = Color(0xFFCBE3E5), onPrimaryContainer = Color(0xFF06262C),
    secondaryContainer = Color(0xFFCBE3E5), onSecondaryContainer = Color(0xFF06262C),
    background = Color(0xFFF2F5F3), onBackground = Color(0xFF132326),
    surface = Color(0xFFF2F5F3), onSurface = Color(0xFF132326), onSurfaceVariant = Color(0xFF4A5E61),
    surfaceContainer = Color(0xFFE4EBE9), surfaceContainerHighest = Color.White, surfaceContainerLow = Color.White,
    outline = Color(0xFF6C7F82), outlineVariant = Color(0xFFCDD8D6), error = Color(0xFFA8261B),
)
private val Dark = darkColorScheme(
    primary = Color(0xFF8CCFD8), onPrimary = Color(0xFF06262C),
    primaryContainer = Color(0xFF17505B), onPrimaryContainer = Color(0xFFD9F0F2),
    secondaryContainer = Color(0xFF17505B), onSecondaryContainer = Color(0xFFD9F0F2),
    background = Color(0xFF0B1E22), onBackground = Color(0xFFE3ECEB),
    surface = Color(0xFF0B1E22), onSurface = Color(0xFFE3ECEB), onSurfaceVariant = Color(0xFFA9BCBE),
    surfaceContainer = Color(0xFF122B30), surfaceContainerHighest = Color(0xFF15333A), surfaceContainerLow = Color(0xFF15333A),
    outline = Color(0xFF8A9DA0), outlineVariant = Color(0xFF2C474D), error = Color(0xFFFFB4A9),
)

private val Words = Typography().run {
    copy(
        headlineMedium = TextStyle(fontSize = 28.sp, lineHeight = 34.sp, fontWeight = FontWeight.Bold, letterSpacing = (-0.4).sp),
        titleMedium = titleMedium.copy(fontSize = 18.sp, lineHeight = 24.sp, fontWeight = FontWeight.SemiBold),
    )
}

@Composable
fun GaadiTheme(content: @Composable () -> Unit) =
    MaterialTheme(colorScheme = if (isSystemInDarkTheme()) Dark else Light, typography = Words, content = content)
