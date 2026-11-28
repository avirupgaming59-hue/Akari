package com.akari.reader.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.unit.dp
import com.akari.reader.core.model.ThemeCustomization
import com.akari.reader.core.model.ThemeMode

object AkariPalettePresets {
    val presets: List<Triple<String, Long, Long>> = listOf(
        Triple("AKARI Vermilion", 0xFFD94436L, 0xFF3E63DDL),
        Triple("Sumi Indigo", 0xFF4F5BD5L, 0xFFD94436L),
        Triple("Sakura Blossom", 0xFFD6457FL, 0xFF6B5CE7L),
        Triple("Matcha Forest", 0xFF2E7D5BL, 0xFFB4690EL),
        Triple("Amber Lantern", 0xFFD97706L, 0xFF0F766EL),
        Triple("Cyber Cyan", 0xFF0097B2L, 0xFFE5484DL)
    )
}

fun buildAkariColorScheme(
    customization: ThemeCustomization,
    systemDark: Boolean
): ColorScheme {
    val accent = Color(customization.accentColorArgb)
    val secondary = Color(customization.secondaryColorArgb)
    val onAccent = if (accent.luminance() > 0.5f) Color(0xFF14161D) else Color(0xFFFFFFFF)
    val onSecondary = if (secondary.luminance() > 0.5f) Color(0xFF14161D) else Color(0xFFFFFFFF)

    val effectiveMode = when (customization.themeMode) {
        ThemeMode.SYSTEM -> if (systemDark) ThemeMode.DARK else ThemeMode.LIGHT
        else -> customization.themeMode
    }

    return when (effectiveMode) {
        ThemeMode.LIGHT -> lightColorScheme(
            primary = accent,
            onPrimary = onAccent,
            primaryContainer = accent.copy(alpha = 0.14f),
            onPrimaryContainer = accent,
            secondary = secondary,
            onSecondary = onSecondary,
            secondaryContainer = secondary.copy(alpha = 0.14f),
            onSecondaryContainer = secondary,
            background = Color(0xFFFAF8F5),
            onBackground = Color(0xFF16181D),
            surface = Color(0xFFFAF8F5),
            onSurface = Color(0xFF16181D),
            surfaceVariant = Color(0xFFF0ECE4),
            onSurfaceVariant = Color(0xFF555966),
            surfaceContainerLow = Color(0xFFFFFFFF),
            surfaceContainer = Color(0xFFF5F2EB),
            surfaceContainerHigh = Color(0xFFECE8DF),
            outlineVariant = Color(0xFFE0DACF)
        )

        ThemeMode.DARK -> darkColorScheme(
            primary = accent,
            onPrimary = onAccent,
            primaryContainer = accent.copy(alpha = 0.22f),
            onPrimaryContainer = Color(0xFFFFD8D4),
            secondary = secondary,
            onSecondary = onSecondary,
            secondaryContainer = secondary.copy(alpha = 0.22f),
            onSecondaryContainer = Color(0xFFD6E2FF),
            background = Color(0xFF111318),
            onBackground = Color(0xFFEDEFF5),
            surface = Color(0xFF111318),
            onSurface = Color(0xFFEDEFF5),
            surfaceVariant = Color(0xFF1E222B),
            onSurfaceVariant = Color(0xFFA7AEBE),
            surfaceContainerLow = Color(0xFF171A21),
            surfaceContainer = Color(0xFF1B1E26),
            surfaceContainerHigh = Color(0xFF242833),
            outlineVariant = Color(0xFF2D3240)
        )

        ThemeMode.AMOLED, ThemeMode.SYSTEM -> darkColorScheme(
            primary = accent,
            onPrimary = onAccent,
            primaryContainer = accent.copy(alpha = 0.24f),
            onPrimaryContainer = Color(0xFFFFDFDC),
            secondary = secondary,
            onSecondary = onSecondary,
            secondaryContainer = secondary.copy(alpha = 0.22f),
            onSecondaryContainer = Color(0xFFDCE5FF),
            background = Color(0xFF000000),
            onBackground = Color(0xFFF5F6FA),
            surface = Color(0xFF000000),
            onSurface = Color(0xFFF5F6FA),
            surfaceVariant = Color(0xFF101116),
            onSurfaceVariant = Color(0xFFA8AFBF),
            surfaceContainerLow = Color(0xFF07080B),
            surfaceContainer = Color(0xFF0C0D10),
            surfaceContainerHigh = Color(0xFF14161C),
            outlineVariant = Color(0xFF1F222B)
        )
    }
}

@Composable
fun AkariTheme(
    customization: ThemeCustomization,
    content: @Composable () -> Unit
) {
    val systemDark = isSystemInDarkTheme()
    val colorScheme = buildAkariColorScheme(customization, systemDark)
    val corner = customization.cardCornerDp.dp
    val shapes = Shapes(
        small = RoundedCornerShape((corner / 2).coerceAtLeast(4.dp)),
        medium = RoundedCornerShape(corner),
        large = RoundedCornerShape((corner + 6.dp).coerceAtMost(28.dp))
    )

    MaterialTheme(
        colorScheme = colorScheme,
        typography = AkariTypography,
        shapes = shapes,
        content = content
    )
}
