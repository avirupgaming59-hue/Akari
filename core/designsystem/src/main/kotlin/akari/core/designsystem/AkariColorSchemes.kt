package akari.core.designsystem

import androidx.compose.material3.ColorScheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import akari.core.media.AkariThemePreset
import akari.core.media.EInkVisualMode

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

    fun resolveWithVisualMode(
        preset: AkariThemePreset,
        isDark: Boolean,
        isAmoled: Boolean,
        visualMode: EInkVisualMode = EInkVisualMode.STANDARD_OLED,
    ): ColorScheme {
        val base = resolve(preset = preset, isDark = isDark, isAmoled = isAmoled)
        return when (visualMode) {
            EInkVisualMode.STANDARD_OLED -> base

            EInkVisualMode.EINK_WHITE -> lightColorScheme(
                primary = Color(0xFF111111),
                onPrimary = Color(0xFFFFFFFF),
                primaryContainer = Color(0xFFE6E6E6),
                onPrimaryContainer = Color(0xFF111111),
                secondary = Color(0xFF2B2B2B),
                onSecondary = Color(0xFFFFFFFF),
                secondaryContainer = Color(0xFFEEEEEE),
                onSecondaryContainer = Color(0xFF1A1A1A),
                tertiary = Color(0xFF3A3A3A),
                onTertiary = Color(0xFFFFFFFF),
                tertiaryContainer = Color(0xFFE0E0E0),
                onTertiaryContainer = Color(0xFF1A1A1A),
                error = Color(0xFF111111),
                onError = Color(0xFFFFFFFF),
                errorContainer = Color(0xFFDCDCDC),
                onErrorContainer = Color(0xFF000000),
                background = Color(0xFFFFFFFF),
                onBackground = Color(0xFF111111),
                surface = Color(0xFFFFFFFF),
                onSurface = Color(0xFF111111),
                surfaceVariant = Color(0xFFF0F0F0),
                onSurfaceVariant = Color(0xFF333333),
                outline = Color(0xFF222222),
                outlineVariant = Color(0xFFBDBDBD),
                surfaceContainerLowest = Color(0xFFFFFFFF),
                surfaceContainerLow = Color(0xFFF8F8F8),
                surfaceContainer = Color(0xFFF2F2F2),
                surfaceContainerHigh = Color(0xFFE9E9E9),
                surfaceContainerHighest = Color(0xFFE0E0E0),
            )

            EInkVisualMode.GRAYSCALE -> base.toGrayscale()

            EInkVisualMode.HIGH_CONTRAST -> if (isDark) {
                darkColorScheme(
                    primary = Color(0xFFFFFFFF),
                    onPrimary = Color(0xFF000000),
                    primaryContainer = Color(0xFF262626),
                    onPrimaryContainer = Color(0xFFFFFFFF),
                    secondary = Color(0xFFE5E5E5),
                    onSecondary = Color(0xFF000000),
                    secondaryContainer = Color(0xFF1F1F1F),
                    onSecondaryContainer = Color(0xFFFFFFFF),
                    tertiary = Color(0xFFD4D4D4),
                    onTertiary = Color(0xFF000000),
                    error = Color(0xFFFFFFFF),
                    onError = Color(0xFF000000),
                    background = Color(0xFF000000),
                    onBackground = Color(0xFFFFFFFF),
                    surface = Color(0xFF000000),
                    onSurface = Color(0xFFFFFFFF),
                    surfaceVariant = Color(0xFF161616),
                    onSurfaceVariant = Color(0xFFF0F0F0),
                    outline = Color(0xFFFFFFFF),
                    outlineVariant = Color(0xFF8C8C8C),
                    surfaceContainerLowest = Color(0xFF000000),
                    surfaceContainerLow = Color(0xFF0D0D0D),
                    surfaceContainer = Color(0xFF141414),
                    surfaceContainerHigh = Color(0xFF1E1E1E),
                    surfaceContainerHighest = Color(0xFF2A2A2A),
                )
            } else {
                lightColorScheme(
                    primary = Color(0xFF000000),
                    onPrimary = Color(0xFFFFFFFF),
                    primaryContainer = Color(0xFFE0E0E0),
                    onPrimaryContainer = Color(0xFF000000),
                    secondary = Color(0xFF1A1A1A),
                    onSecondary = Color(0xFFFFFFFF),
                    secondaryContainer = Color(0xFFEAEAEA),
                    onSecondaryContainer = Color(0xFF000000),
                    tertiary = Color(0xFF262626),
                    onTertiary = Color(0xFFFFFFFF),
                    error = Color(0xFF000000),
                    onError = Color(0xFFFFFFFF),
                    background = Color(0xFFFFFFFF),
                    onBackground = Color(0xFF000000),
                    surface = Color(0xFFFFFFFF),
                    onSurface = Color(0xFF000000),
                    surfaceVariant = Color(0xFFEBEBEB),
                    onSurfaceVariant = Color(0xFF141414),
                    outline = Color(0xFF000000),
                    outlineVariant = Color(0xFF666666),
                    surfaceContainerLowest = Color(0xFFFFFFFF),
                    surfaceContainerLow = Color(0xFFF5F5F5),
                    surfaceContainer = Color(0xFFEDEDED),
                    surfaceContainerHigh = Color(0xFFE3E3E3),
                    surfaceContainerHighest = Color(0xFFD6D6D6),
                )
            }

            EInkVisualMode.AMOLED_BLACK -> base.copy(
                background = Color.Black,
                onBackground = Color(0xFFF5F5F5),
                surface = Color.Black,
                onSurface = Color(0xFFF5F5F5),
                surfaceContainerLowest = Color.Black,
                surfaceContainerLow = Color(0xFF08080A),
                surfaceContainer = Color(0xFF101116),
                surfaceContainerHigh = Color(0xFF181920),
                surfaceContainerHighest = Color(0xFF22242D),
                outlineVariant = Color(0xFF333642),
            )
        }
    }

    private fun Color.gray(): Color {
        val lum = luminance().coerceIn(0f, 1f)
        return Color(red = lum, green = lum, blue = lum, alpha = alpha)
    }

    private fun ColorScheme.toGrayscale(): ColorScheme = copy(
        primary = primary.gray(),
        onPrimary = onPrimary.gray(),
        primaryContainer = primaryContainer.gray(),
        onPrimaryContainer = onPrimaryContainer.gray(),
        secondary = secondary.gray(),
        onSecondary = onSecondary.gray(),
        secondaryContainer = secondaryContainer.gray(),
        onSecondaryContainer = onSecondaryContainer.gray(),
        tertiary = tertiary.gray(),
        onTertiary = onTertiary.gray(),
        tertiaryContainer = tertiaryContainer.gray(),
        onTertiaryContainer = onTertiaryContainer.gray(),
        background = background.gray(),
        onBackground = onBackground.gray(),
        surface = surface.gray(),
        onSurface = onSurface.gray(),
        surfaceVariant = surfaceVariant.gray(),
        onSurfaceVariant = onSurfaceVariant.gray(),
        surfaceTint = surfaceTint.gray(),
        inverseSurface = inverseSurface.gray(),
        inverseOnSurface = inverseOnSurface.gray(),
        error = error.gray(),
        onError = onError.gray(),
        errorContainer = errorContainer.gray(),
        onErrorContainer = onErrorContainer.gray(),
        outline = outline.gray(),
        outlineVariant = outlineVariant.gray(),
        surfaceContainerLowest = surfaceContainerLowest.gray(),
        surfaceContainerLow = surfaceContainerLow.gray(),
        surfaceContainer = surfaceContainer.gray(),
        surfaceContainerHigh = surfaceContainerHigh.gray(),
        surfaceContainerHighest = surfaceContainerHighest.gray(),
    )
}
