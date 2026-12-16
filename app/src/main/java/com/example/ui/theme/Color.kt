package com.example.ui.theme

import androidx.compose.material3.ColorScheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.ui.graphics.Color

val SquareEbookWhite = Color(0xFFFFFFFF)
val SquareEbookBorderBlack = Color(0xFF111111)
val SquareEbookInkSecondary = Color(0xFF3F3F46)
val SquareEbookSurfaceMuted = Color(0xFFF7F7F8)
val SquareEbookHairlineMuted = Color(0xFFE4E4E7)

enum class AkariThemePreset(val label: String, val accentPreview: Color) {
    EBOOK_INK("E-Book Ink", Color(0xFF111111)),
    COBALT("Cobalt Dawn", Color(0xFF0B57D0)),
    CRIMSON("Akari Crimson", Color(0xFFB3261E)),
    MIDNIGHT_DUSK("Midnight Dusk", Color(0xFF6B538C)),
    GREEN_APPLE("Emerald Leaf", Color(0xFF006E1B)),
    TAKO("Tako Amber", Color(0xFFB85D19)),
    NORD("Nord Frost", Color(0xFF2E5B88)),
}

enum class AppThemeMode(val label: String) {
    SQUARE_EBOOK("Square E-Book"),
    LIGHT("Light"),
    DARK("Dark"),
    SYSTEM("Follow system"),
    E_INK("E-Ink"),
}

private val SquareEbookLight = lightColorScheme(
    primary = Color(0xFF111111),
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = Color(0xFFF2F2F4),
    onPrimaryContainer = Color(0xFF111111),
    secondary = Color(0xFF0B57D0),
    onSecondary = Color(0xFFFFFFFF),
    secondaryContainer = Color(0xFFEAF0FF),
    onSecondaryContainer = Color(0xFF001945),
    tertiary = Color(0xFFB3261E),
    onTertiary = Color(0xFFFFFFFF),
    tertiaryContainer = Color(0xFFFDF0EF),
    onTertiaryContainer = Color(0xFF410002),
    background = SquareEbookWhite,
    onBackground = SquareEbookBorderBlack,
    surface = SquareEbookWhite,
    onSurface = SquareEbookBorderBlack,
    surfaceVariant = SquareEbookSurfaceMuted,
    onSurfaceVariant = SquareEbookInkSecondary,
    surfaceContainerLowest = SquareEbookWhite,
    surfaceContainerLow = SquareEbookWhite,
    surfaceContainer = SquareEbookSurfaceMuted,
    surfaceContainerHigh = Color(0xFFF1F1F3),
    surfaceContainerHighest = Color(0xFFEAEAEF),
    outline = SquareEbookBorderBlack,
    outlineVariant = SquareEbookBorderBlack,
)

private val EInkScheme = lightColorScheme(
    primary = Color(0xFF000000),
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = Color(0xFFFFFFFF),
    onPrimaryContainer = Color(0xFF000000),
    secondary = Color(0xFF000000),
    onSecondary = Color(0xFFFFFFFF),
    secondaryContainer = Color(0xFFF5F5F5),
    onSecondaryContainer = Color(0xFF000000),
    tertiary = Color(0xFF222222),
    onTertiary = Color(0xFFFFFFFF),
    tertiaryContainer = Color(0xFFEEEEEE),
    onTertiaryContainer = Color(0xFF000000),
    background = Color(0xFFFFFFFF),
    onBackground = Color(0xFF000000),
    surface = Color(0xFFFFFFFF),
    onSurface = Color(0xFF000000),
    surfaceVariant = Color(0xFFFFFFFF),
    onSurfaceVariant = Color(0xFF111111),
    surfaceContainerLowest = Color(0xFFFFFFFF),
    surfaceContainerLow = Color(0xFFFFFFFF),
    surfaceContainer = Color(0xFFFFFFFF),
    surfaceContainerHigh = Color(0xFFF6F6F6),
    surfaceContainerHighest = Color(0xFFEDEDED),
    outline = Color(0xFF000000),
    outlineVariant = Color(0xFF000000),
)

private val CobaltLight = lightColorScheme(
    primary = Color(0xFF0B57D0),
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = Color(0xFFD9E2FF),
    onPrimaryContainer = Color(0xFF001945),
    secondary = Color(0xFF565E71),
    onSecondary = Color(0xFFFFFFFF),
    secondaryContainer = Color(0xFFDAE2F9),
    onSecondaryContainer = Color(0xFF131B2C),
    tertiary = Color(0xFF006E1B),
    onTertiary = Color(0xFFFFFFFF),
    tertiaryContainer = Color(0xFF95F990),
    onTertiaryContainer = Color(0xFF002203),
    background = SquareEbookWhite,
    onBackground = SquareEbookBorderBlack,
    surface = SquareEbookWhite,
    onSurface = SquareEbookBorderBlack,
    surfaceVariant = SquareEbookSurfaceMuted,
    onSurfaceVariant = SquareEbookInkSecondary,
    surfaceContainerLowest = SquareEbookWhite,
    surfaceContainerLow = SquareEbookWhite,
    surfaceContainer = Color(0xFFF5F7FB),
    surfaceContainerHigh = Color(0xFFEDF1F9),
    surfaceContainerHighest = Color(0xFFE5EAF4),
    outline = SquareEbookBorderBlack,
    outlineVariant = Color(0xFF2B2B30),
)

private val CobaltDark = darkColorScheme(
    primary = Color(0xFFB0C6FF),
    onPrimary = Color(0xFF002D6E),
    primaryContainer = Color(0xFF00429B),
    onPrimaryContainer = Color(0xFFD9E2FF),
    secondary = Color(0xFFBEC6DC),
    onSecondary = Color(0xFF283041),
    secondaryContainer = Color(0xFF3E4759),
    onSecondaryContainer = Color(0xFFDAE2F9),
    tertiary = Color(0xFF7ADC77),
    onTertiary = Color(0xFF003909),
    tertiaryContainer = Color(0xFF005312),
    onTertiaryContainer = Color(0xFF95F990),
    background = Color(0xFF121318),
    onBackground = Color(0xFFE3E2E6),
    surface = Color(0xFF121318),
    onSurface = Color(0xFFE3E2E6),
    surfaceVariant = Color(0xFF2A2B33),
    onSurfaceVariant = Color(0xFFC5C6D0),
    surfaceContainerLowest = Color(0xFF0D0E12),
    surfaceContainerLow = Color(0xFF191B22),
    surfaceContainer = Color(0xFF1E2028),
    surfaceContainerHigh = Color(0xFF282A33),
    surfaceContainerHighest = Color(0xFF33353F),
    outline = Color(0xFF8F9099),
    outlineVariant = Color(0xFF44464F),
)

private val CrimsonLight = lightColorScheme(
    primary = Color(0xFFB3261E),
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = Color(0xFFFFDAD6),
    onPrimaryContainer = Color(0xFF410002),
    secondary = Color(0xFF775652),
    onSecondary = Color(0xFFFFFFFF),
    secondaryContainer = Color(0xFFFFDAD6),
    onSecondaryContainer = Color(0xFF2C1512),
    tertiary = Color(0xFF705C2E),
    onTertiary = Color(0xFFFFFFFF),
    tertiaryContainer = Color(0xFFFCDFA6),
    onTertiaryContainer = Color(0xFF251A00),
    background = SquareEbookWhite,
    onBackground = SquareEbookBorderBlack,
    surface = SquareEbookWhite,
    onSurface = SquareEbookBorderBlack,
    surfaceContainerLow = SquareEbookWhite,
    surfaceContainer = Color(0xFFFFF5F4),
    surfaceContainerHigh = Color(0xFFFCEAE7),
    outline = SquareEbookBorderBlack,
    outlineVariant = SquareEbookBorderBlack,
)

private val CrimsonDark = darkColorScheme(
    primary = Color(0xFFFFB4AB),
    onPrimary = Color(0xFF690005),
    primaryContainer = Color(0xFF93000A),
    onPrimaryContainer = Color(0xFFFFDAD6),
    secondary = Color(0xFFE7BDB8),
    onSecondary = Color(0xFF442926),
    secondaryContainer = Color(0xFF5D3F3B),
    onSecondaryContainer = Color(0xFFFFDAD6),
    tertiary = Color(0xFFDFC38C),
    onTertiary = Color(0xFF3E2E04),
    tertiaryContainer = Color(0xFF564419),
    onTertiaryContainer = Color(0xFFFCDFA6),
    background = Color(0xFF181211),
    onBackground = Color(0xFFEDE0DE),
    surface = Color(0xFF181211),
    onSurface = Color(0xFFEDE0DE),
    surfaceContainerLow = Color(0xFF211A19),
    surfaceContainer = Color(0xFF251E1D),
    surfaceContainerHigh = Color(0xFF302827),
)

private val MidnightDuskLight = lightColorScheme(
    primary = Color(0xFF6B538C),
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = Color(0xFFEDDCFF),
    onPrimaryContainer = Color(0xFF250E44),
    secondary = Color(0xFF645A70),
    onSecondary = Color(0xFFFFFFFF),
    secondaryContainer = Color(0xFFEBDDF7),
    onSecondaryContainer = Color(0xFF20182A),
    tertiary = Color(0xFF80525E),
    onTertiary = Color(0xFFFFFFFF),
    tertiaryContainer = Color(0xFFFFD9E1),
    onTertiaryContainer = Color(0xFF32101B),
    background = SquareEbookWhite,
    onBackground = SquareEbookBorderBlack,
    surface = SquareEbookWhite,
    onSurface = SquareEbookBorderBlack,
    outline = SquareEbookBorderBlack,
)

private val MidnightDuskDark = darkColorScheme(
    primary = Color(0xFFD7BAFB),
    onPrimary = Color(0xFF3B255A),
    primaryContainer = Color(0xFF533B72),
    onPrimaryContainer = Color(0xFFEDDCFF),
    secondary = Color(0xFFCFC1DA),
    onSecondary = Color(0xFF352D40),
    secondaryContainer = Color(0xFF4C4357),
    onSecondaryContainer = Color(0xFFEBDDF7),
    tertiary = Color(0xFFF2B7C5),
    onTertiary = Color(0xFF4B2530),
    tertiaryContainer = Color(0xFF653B46),
    onTertiaryContainer = Color(0xFFFFD9E1),
    background = Color(0xFF151218),
    surface = Color(0xFF151218),
)

private val GreenAppleLight = lightColorScheme(
    primary = Color(0xFF006E1B),
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = Color(0xFF95F990),
    onPrimaryContainer = Color(0xFF002203),
    secondary = Color(0xFF53634E),
    onSecondary = Color(0xFFFFFFFF),
    secondaryContainer = Color(0xFFD6E8CE),
    onSecondaryContainer = Color(0xFF111F0F),
    tertiary = Color(0xFF38656A),
    onTertiary = Color(0xFFFFFFFF),
    tertiaryContainer = Color(0xFFBCEBF0),
    onTertiaryContainer = Color(0xFF002023),
    background = SquareEbookWhite,
    onBackground = SquareEbookBorderBlack,
    surface = SquareEbookWhite,
    onSurface = SquareEbookBorderBlack,
    outline = SquareEbookBorderBlack,
)

private val GreenAppleDark = darkColorScheme(
    primary = Color(0xFF7ADC77),
    onPrimary = Color(0xFF003909),
    primaryContainer = Color(0xFF005312),
    onPrimaryContainer = Color(0xFF95F990),
    secondary = Color(0xFFBACCB3),
    onSecondary = Color(0xFF253423),
    secondaryContainer = Color(0xFF3B4B38),
    onSecondaryContainer = Color(0xFFD6E8CE),
    tertiary = Color(0xFFA0CFD4),
    onTertiary = Color(0xFF00363B),
    tertiaryContainer = Color(0xFF1E4D52),
    onTertiaryContainer = Color(0xFFBCEBF0),
    background = Color(0xFF111410),
    surface = Color(0xFF111410),
)

private val TakoLight = lightColorScheme(
    primary = Color(0xFF994700),
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = Color(0xFFFFDBC7),
    onPrimaryContainer = Color(0xFF321300),
    secondary = Color(0xFF765847),
    onSecondary = Color(0xFFFFFFFF),
    secondaryContainer = Color(0xFFFFDBC7),
    onSecondaryContainer = Color(0xFF2B1709),
    tertiary = Color(0xFF636032),
    onTertiary = Color(0xFFFFFFFF),
    tertiaryContainer = Color(0xFFEAE5AB),
    onTertiaryContainer = Color(0xFF1E1C00),
    background = SquareEbookWhite,
    onBackground = SquareEbookBorderBlack,
    surface = SquareEbookWhite,
    onSurface = SquareEbookBorderBlack,
    outline = SquareEbookBorderBlack,
)

private val TakoDark = darkColorScheme(
    primary = Color(0xFFFFB68A),
    onPrimary = Color(0xFF522300),
    primaryContainer = Color(0xFF753400),
    onPrimaryContainer = Color(0xFFFFDBC7),
    secondary = Color(0xFFE5BFA9),
    onSecondary = Color(0xFF432B1C),
    secondaryContainer = Color(0xFF5C4131),
    onSecondaryContainer = Color(0xFFFFDBC7),
    tertiary = Color(0xFFCDC991),
    onTertiary = Color(0xFF343208),
    tertiaryContainer = Color(0xFF4B481D),
    onTertiaryContainer = Color(0xFFEAE5AB),
    background = Color(0xFF171310),
    surface = Color(0xFF171310),
)

private val NordLight = lightColorScheme(
    primary = Color(0xFF2E5B88),
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = Color(0xFFD1E4FF),
    onPrimaryContainer = Color(0xFF001D36),
    secondary = Color(0xFF535F70),
    onSecondary = Color(0xFFFFFFFF),
    secondaryContainer = Color(0xFFD7E3F7),
    onSecondaryContainer = Color(0xFF101C2B),
    tertiary = Color(0xFF4A6572),
    onTertiary = Color(0xFFFFFFFF),
    tertiaryContainer = Color(0xFFCDE7F5),
    onTertiaryContainer = Color(0xFF061E29),
    background = SquareEbookWhite,
    onBackground = SquareEbookBorderBlack,
    surface = SquareEbookWhite,
    onSurface = SquareEbookBorderBlack,
    outline = SquareEbookBorderBlack,
)

private val NordDark = darkColorScheme(
    primary = Color(0xFF9ECAFF),
    onPrimary = Color(0xFF003258),
    primaryContainer = Color(0xFF0E4570),
    onPrimaryContainer = Color(0xFFD1E4FF),
    secondary = Color(0xFFBBC7DB),
    onSecondary = Color(0xFF253140),
    secondaryContainer = Color(0xFF3B4858),
    onSecondaryContainer = Color(0xFFD7E3F7),
    tertiary = Color(0xFFB1CBD8),
    onTertiary = Color(0xFF1C333E),
    tertiaryContainer = Color(0xFF334A55),
    onTertiaryContainer = Color(0xFFCDE7F5),
    background = Color(0xFF111418),
    surface = Color(0xFF111418),
)

data class CustomColorOverrides(
    val primaryColor: Long? = null,
    val secondaryColor: Long? = null,
    val accentColor: Long? = null,
    val backgroundColor: Long? = null,
    val surfaceColor: Long? = null,
    val textColor: Long? = null,
    val borderColor: Long? = null,
)

fun akariColorScheme(
    themeMode: AppThemeMode,
    preset: AkariThemePreset,
    darkTheme: Boolean,
    amoledBlack: Boolean,
    overrides: CustomColorOverrides = CustomColorOverrides(),
): ColorScheme {
    val base = when (themeMode) {
        AppThemeMode.E_INK -> EInkScheme
        AppThemeMode.SQUARE_EBOOK -> when (preset) {
            AkariThemePreset.EBOOK_INK -> SquareEbookLight
            AkariThemePreset.COBALT -> SquareEbookLight.copy(secondary = Color(0xFF0B57D0))
            AkariThemePreset.CRIMSON -> SquareEbookLight.copy(secondary = Color(0xFFB3261E))
            AkariThemePreset.MIDNIGHT_DUSK -> SquareEbookLight.copy(secondary = Color(0xFF6B538C))
            AkariThemePreset.GREEN_APPLE -> SquareEbookLight.copy(secondary = Color(0xFF006E1B))
            AkariThemePreset.TAKO -> SquareEbookLight.copy(secondary = Color(0xFF994700))
            AkariThemePreset.NORD -> SquareEbookLight.copy(secondary = Color(0xFF2E5B88))
        }
        else -> when (preset) {
            AkariThemePreset.EBOOK_INK -> if (darkTheme) CobaltDark else SquareEbookLight
            AkariThemePreset.COBALT -> if (darkTheme) CobaltDark else CobaltLight
            AkariThemePreset.CRIMSON -> if (darkTheme) CrimsonDark else CrimsonLight
            AkariThemePreset.MIDNIGHT_DUSK -> if (darkTheme) MidnightDuskDark else MidnightDuskLight
            AkariThemePreset.GREEN_APPLE -> if (darkTheme) GreenAppleDark else GreenAppleLight
            AkariThemePreset.TAKO -> if (darkTheme) TakoDark else TakoLight
            AkariThemePreset.NORD -> if (darkTheme) NordDark else NordLight
        }
    }

    val withAmoled = if (darkTheme && amoledBlack && themeMode != AppThemeMode.E_INK) {
        base.copy(
            background = Color.Black,
            surface = Color.Black,
            surfaceContainerLowest = Color.Black,
            surfaceContainerLow = Color(0xFF0A0A0D),
            surfaceContainer = Color(0xFF111115),
            surfaceContainerHigh = Color(0xFF18181E),
            surfaceContainerHighest = Color(0xFF22222A),
        )
    } else {
        base
    }

    return withAmoled.copy(
        primary = overrides.primaryColor?.let { Color(it) } ?: withAmoled.primary,
        secondary = overrides.secondaryColor?.let { Color(it) } ?: withAmoled.secondary,
        tertiary = overrides.accentColor?.let { Color(it) } ?: withAmoled.tertiary,
        background = overrides.backgroundColor?.let { Color(it) } ?: withAmoled.background,
        surface = overrides.surfaceColor?.let { Color(it) } ?: withAmoled.surface,
        onBackground = overrides.textColor?.let { Color(it) } ?: withAmoled.onBackground,
        onSurface = overrides.textColor?.let { Color(it) } ?: withAmoled.onSurface,
        outline = overrides.borderColor?.let { Color(it) } ?: withAmoled.outline,
        outlineVariant = overrides.borderColor?.let { Color(it) } ?: withAmoled.outlineVariant,
    )
}
