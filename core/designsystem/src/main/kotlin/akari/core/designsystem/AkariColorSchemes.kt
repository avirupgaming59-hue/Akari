package akari.core.designsystem

import androidx.compose.material3.ColorScheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.ui.graphics.Color
import akari.core.media.AkariThemePreset

object AkariColorSchemes {

    private val tokyoNightDark = darkColorScheme(
        primary = Color(0xFF82AAFF),
        onPrimary = Color(0xFF1B1D2B),
        primaryContainer = Color(0xFF444A73),
        onPrimaryContainer = Color(0xFF9AB8FF),
        secondary = Color(0xFF86E1FC),
        onSecondary = Color(0xFF1B1D2B),
        secondaryContainer = Color(0xFF444A73),
        onSecondaryContainer = Color(0xFFB2EBFF),
        tertiary = Color(0xFFC099FF),
        onTertiary = Color(0xFF1B1D2B),
        tertiaryContainer = Color(0xFF444A73),
        onTertiaryContainer = Color(0xFFCAABFF),
        error = Color(0xFFFF757F),
        onError = Color(0xFF1B1D2B),
        errorContainer = Color(0xFFC53B53),
        onErrorContainer = Color(0xFFFFD9DD),
        background = Color(0xFF222436),
        onBackground = Color(0xFFC8D3F5),
        surface = Color(0xFF222436),
        onSurface = Color(0xFFC8D3F5),
        surfaceVariant = Color(0xFF363B5D),
        onSurfaceVariant = Color(0xFF9BA6D4),
        outline = Color(0xFF828BB8),
        outlineVariant = Color(0xFF444A73),
        surfaceContainerLowest = Color(0xFF1E202F),
        surfaceContainerLow = Color(0xFF292C44),
        surfaceContainer = Color(0xFF2D304B),
        surfaceContainerHigh = Color(0xFF363B5D),
        surfaceContainerHighest = Color(0xFF3F466F),
    )

    private val tokyoNightLight = lightColorScheme(
        primary = Color(0xFF2E7DE9),
        onPrimary = Color(0xFFFFFFFF),
        primaryContainer = Color(0xFFD8E4FF),
        onPrimaryContainer = Color(0xFF15386A),
        secondary = Color(0xFF007197),
        onSecondary = Color(0xFFFFFFFF),
        secondaryContainer = Color(0xFFCBE8F4),
        onSecondaryContainer = Color(0xFF004D68),
        tertiary = Color(0xFF7847BD),
        onTertiary = Color(0xFFFFFFFF),
        tertiaryContainer = Color(0xFFEADDFC),
        onTertiaryContainer = Color(0xFF4A2386),
        error = Color(0xFFD6275A),
        onError = Color(0xFFFFFFFF),
        background = Color(0xFFF3F4F8),
        onBackground = Color(0xFF1E2640),
        surface = Color(0xFFF3F4F8),
        onSurface = Color(0xFF1E2640),
        surfaceVariant = Color(0xFFDCE1EE),
        onSurfaceVariant = Color(0xFF4E5B85),
        outline = Color(0xFF68709A),
        outlineVariant = Color(0xFFC4C9DA),
        surfaceContainerLowest = Color(0xFFFFFFFF),
        surfaceContainerLow = Color(0xFFECEEF5),
        surfaceContainer = Color(0xFFE2E6F0),
        surfaceContainerHigh = Color(0xFFD6DCEB),
        surfaceContainerHighest = Color(0xFFC9D1E4),
    )

    private val akariDefaultDark = darkColorScheme(
        primary = Color(0xFFB4C5FF),
        onPrimary = Color(0xFF002A78),
        primaryContainer = Color(0xFF17419A),
        onPrimaryContainer = Color(0xFFDAE2FF),
        secondary = Color(0xFF70D8CC),
        onSecondary = Color(0xFF003732),
        secondaryContainer = Color(0xFF005049),
        onSecondaryContainer = Color(0xFF8EF4E8),
        tertiary = Color(0xFFE5B8FF),
        onTertiary = Color(0xFF491568),
        background = Color(0xFF121318),
        onBackground = Color(0xFFE3E2E9),
        surface = Color(0xFF121318),
        onSurface = Color(0xFFE3E2E9),
        surfaceVariant = Color(0xFF282A36),
        onSurfaceVariant = Color(0xFFC4C6D0),
        surfaceContainerLow = Color(0xFF1A1C23),
        surfaceContainer = Color(0xFF1E2028),
        surfaceContainerHigh = Color(0xFF282B36),
    )

    private val akariDefaultLight = lightColorScheme(
        primary = Color(0xFF0058A0),
        onPrimary = Color(0xFFFFFFFF),
        primaryContainer = Color(0xFFD4E3FF),
        onPrimaryContainer = Color(0xFF001C3B),
        secondary = Color(0xFF006A62),
        onSecondary = Color(0xFFFFFFFF),
        background = Color(0xFFFDFBFF),
        onBackground = Color(0xFF1A1C1E),
        surface = Color(0xFFFDFBFF),
        onSurface = Color(0xFF1A1C1E),
        surfaceContainerLow = Color(0xFFF3F4F9),
        surfaceContainer = Color(0xFFEDEFF5),
        surfaceContainerHigh = Color(0xFFE7E9F0),
    )

    private val catppuccinDark = darkColorScheme(
        primary = Color(0xFFCBA6F7),
        onPrimary = Color(0xFF1E1E2E),
        primaryContainer = Color(0xFF453663),
        onPrimaryContainer = Color(0xFFEDE0FF),
        secondary = Color(0xFF89DCEB),
        onSecondary = Color(0xFF11111B),
        tertiary = Color(0xFFF5C2E7),
        onTertiary = Color(0xFF1E1E2E),
        background = Color(0xFF1E1E2E),
        onBackground = Color(0xFFCDD6F4),
        surface = Color(0xFF1E1E2E),
        onSurface = Color(0xFFCDD6F4),
        surfaceVariant = Color(0xFF313244),
        onSurfaceVariant = Color(0xFFA6ADC8),
        surfaceContainerLow = Color(0xFF181825),
        surfaceContainer = Color(0xFF252537),
        surfaceContainerHigh = Color(0xFF313244),
    )

    private val nordDark = darkColorScheme(
        primary = Color(0xFF88C0D0),
        onPrimary = Color(0xFF2E3440),
        primaryContainer = Color(0xFF3B4252),
        onPrimaryContainer = Color(0xFFD8DEE9),
        secondary = Color(0xFF81A1C1),
        onSecondary = Color(0xFF2E3440),
        tertiary = Color(0xFFB48EAD),
        background = Color(0xFF2E3440),
        onBackground = Color(0xFFECEFF4),
        surface = Color(0xFF2E3440),
        onSurface = Color(0xFFECEFF4),
        surfaceVariant = Color(0xFF3B4252),
        onSurfaceVariant = Color(0xFFD8DEE9),
        surfaceContainerLow = Color(0xFF292E39),
        surfaceContainer = Color(0xFF3B4252),
        surfaceContainerHigh = Color(0xFF434C5E),
    )

    private val monochromeDark = darkColorScheme(
        primary = Color(0xFFFFFFFF),
        onPrimary = Color(0xFF000000),
        primaryContainer = Color(0xFF333333),
        onPrimaryContainer = Color(0xFFFFFFFF),
        secondary = Color(0xFFD4D4D4),
        onSecondary = Color(0xFF000000),
        background = Color(0xFF0D0D0D),
        onBackground = Color(0xFFF5F5F5),
        surface = Color(0xFF0D0D0D),
        onSurface = Color(0xFFF5F5F5),
        surfaceVariant = Color(0xFF242424),
        onSurfaceVariant = Color(0xFFB8B8B8),
        surfaceContainerLow = Color(0xFF141414),
        surfaceContainer = Color(0xFF1C1C1C),
        surfaceContainerHigh = Color(0xFF262626),
    )

    private val monochromeLight = lightColorScheme(
        primary = Color(0xFF111111),
        onPrimary = Color(0xFFFFFFFF),
        primaryContainer = Color(0xFFE0E0E0),
        onPrimaryContainer = Color(0xFF111111),
        secondary = Color(0xFF444444),
        onSecondary = Color(0xFFFFFFFF),
        background = Color(0xFFFAFAFA),
        onBackground = Color(0xFF111111),
        surface = Color(0xFFFAFAFA),
        onSurface = Color(0xFF111111),
        surfaceVariant = Color(0xFFEAEAEA),
        onSurfaceVariant = Color(0xFF4D4D4D),
        surfaceContainerLow = Color(0xFFF2F2F2),
        surfaceContainer = Color(0xFFEBEBEB),
        surfaceContainerHigh = Color(0xFFE0E0E0),
    )

    fun resolve(preset: AkariThemePreset, isDark: Boolean, isAmoled: Boolean): ColorScheme {
        val base = when (preset) {
            AkariThemePreset.TOKYO_NIGHT -> if (isDark) tokyoNightDark else tokyoNightLight
            AkariThemePreset.AKARI_DEFAULT -> if (isDark) akariDefaultDark else akariDefaultLight
            AkariThemePreset.CATPPUCCIN -> if (isDark) catppuccinDark else tokyoNightLight
            AkariThemePreset.NORD -> if (isDark) nordDark else akariDefaultLight
            AkariThemePreset.MONOCHROME -> if (isDark) monochromeDark else monochromeLight
        }
        return if (isDark && isAmoled) {
            base.copy(
                background = Color.Black,
                surface = Color.Black,
                surfaceContainerLowest = Color.Black,
                surfaceContainerLow = Color(0xFF090A0F),
                surfaceContainer = Color(0xFF11131C),
                surfaceContainerHigh = Color(0xFF181B27),
            )
        } else {
            base
        }
    }
}
