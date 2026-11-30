package akari.core.designsystem

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.unit.dp
import akari.core.media.AkariThemePreset
import akari.core.media.ThemeMode

val AkariShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp),
)

@Composable
fun AkariTheme(
    themePreset: AkariThemePreset = AkariThemePreset.TOKYO_NIGHT,
    themeMode: ThemeMode = ThemeMode.SYSTEM,
    isAmoled: Boolean = false,
    content: @Composable () -> Unit,
) {
    val systemDark = isSystemInDarkTheme()
    val useDark = when (themeMode) {
        ThemeMode.SYSTEM -> systemDark
        ThemeMode.DARK -> true
        ThemeMode.LIGHT -> false
    }
    val colorScheme = remember(themePreset, useDark, isAmoled) {
        AkariColorSchemes.resolve(
            preset = themePreset,
            isDark = useDark,
            isAmoled = isAmoled,
        )
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = AkariTypography,
        shapes = AkariShapes,
        content = content,
    )
}
