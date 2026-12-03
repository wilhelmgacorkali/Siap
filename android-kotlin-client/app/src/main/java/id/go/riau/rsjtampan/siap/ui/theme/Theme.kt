package id.go.riau.rsjtampan.siap.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

object SiapColors {
    val Primary = Color(0xFF0284C7)      // #0284C7
    val Success = Color(0xFF059669)      // #059669
    val Warning = Color(0xFFD97706)      // #D97706
    val Danger = Color(0xFFDC2626)       // #DC2626
    val Background = Color(0xFFF8FAFC)   // #F8FAFC
    val Surface = Color(0xFFFFFFFF)
    val TextPrimary = Color(0xFF0F172A)
    val TextSecondary = Color(0xFF475569)
    val Border = Color(0xFFE2E8F0)
}

val SiapCardShape = RoundedCornerShape(16.dp)

private val SiapColorScheme = lightColorScheme(
    primary = SiapColors.Primary,
    onPrimary = Color.White,
    background = SiapColors.Background,
    onBackground = SiapColors.TextPrimary,
    surface = SiapColors.Surface,
    onSurface = SiapColors.TextPrimary,
    error = SiapColors.Danger,
    onError = Color.White
)

private val SiapShapes = Shapes(
    medium = SiapCardShape,
    large = SiapCardShape
)

@Composable
fun SiapTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = SiapColorScheme,
        shapes = SiapShapes,
        content = content
    )
}
