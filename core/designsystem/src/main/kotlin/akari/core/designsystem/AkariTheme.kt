package akari.core.designsystem

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import akari.core.media.AkariThemePreset
import akari.core.media.EInkVisualMode
import akari.core.media.ThemeMode

val SquareShape: RoundedCornerShape = RoundedCornerShape(0.dp)

fun SquareCornerShape(corner: Dp = 0.dp): RoundedCornerShape =
    RoundedCornerShape(corner.coerceIn(0.dp, 2.dp))

val AkariShapes = Shapes(
    extraSmall = SquareShape,
    small = SquareShape,
    medium = SquareCornerShape(1.dp),
    large = SquareCornerShape(2.dp),
    extraLarge = SquareCornerShape(2.dp),
)

@Composable
fun AkariTheme(
    themePreset: AkariThemePreset = AkariThemePreset.TOKYO_NIGHT,
    themeMode: ThemeMode = ThemeMode.SYSTEM,
    isAmoled: Boolean = false,
    einkVisualMode: EInkVisualMode = EInkVisualMode.STANDARD_OLED,
    content: @Composable () -> Unit,
) {
    val systemDark = isSystemInDarkTheme()
    val useDark = when (themeMode) {
        ThemeMode.SYSTEM -> systemDark
        ThemeMode.DARK -> true
        ThemeMode.LIGHT -> false
    }
    val colorScheme = remember(themePreset, useDark, isAmoled, einkVisualMode) {
        AkariColorSchemes.resolveWithVisualMode(
            preset = themePreset,
            isDark = useDark,
            isAmoled = isAmoled,
            visualMode = einkVisualMode,
        )
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = AkariTypography,
        shapes = AkariShapes,
        content = content,
    )
}
