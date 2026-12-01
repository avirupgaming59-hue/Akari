package com.akari.reader.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.graphics.Color
import com.akari.reader.core.model.ThemeCustomization

object AkariPalettePresets {
    val presets: List<Triple<String, Long, Long>> = listOf(
        Triple("AKARI Vermilion", 0xFFD94436L, 0xFF4C73F0L),
        Triple("Sumi Indigo", 0xFF4F5BD5L, 0xFFD94436L),
        Triple("Sakura Blossom", 0xFFD6457FL, 0xFF6B5CE7L),
        Triple("Matcha Forest", 0xFF2E7D5BL, 0xFFB4690EL),
        Triple("Amber Lantern", 0xFFD97706L, 0xFF0F766EL),
        Triple("Cyber Cyan", 0xFF0097B2L, 0xFFE5484DL),
    )
}

fun buildAkariColorScheme(
    customization: ThemeCustomization,
    systemDark: Boolean,
): ColorScheme {
    val palette = resolveAkariPalette(customization, systemDark)
    val c = palette.toResolvedColors()

    return if (c.isDark) {
        darkColorScheme(
            primary = c.primaryAccent,
            onPrimary = c.onPrimary,
            primaryContainer = c.highlightColor,
            onPrimaryContainer = c.onHighlight,
            secondary = c.secondaryAccent,
            onSecondary = c.onSecondary,
            secondaryContainer = c.selectionColor,
            onSecondaryContainer = c.onSelection,
            background = c.appBackground,
            onBackground = c.textColor,
            surface = c.mainSurface,
            onSurface = c.textColor,
            surfaceVariant = c.secondarySurface,
            onSurfaceVariant = c.mutedText,
            surfaceContainerLowest = c.appBackground,
            surfaceContainerLow = c.cardBackground,
            surfaceContainer = c.mainSurface,
            surfaceContainerHigh = c.secondarySurface,
            surfaceContainerHighest = c.selectionColor,
            outline = c.borderColor,
            outlineVariant = c.borderColor,
            error = Color(0xFFEF5350),
            onError = Color(0xFF1A0707),
            errorContainer = Color(0xFF3A1214),
            onErrorContainer = Color(0xFFFFDADA),
        )
    } else {
        lightColorScheme(
            primary = c.primaryAccent,
            onPrimary = c.onPrimary,
            primaryContainer = c.highlightColor,
            onPrimaryContainer = c.onHighlight,
            secondary = c.secondaryAccent,
            onSecondary = c.onSecondary,
            secondaryContainer = c.selectionColor,
            onSecondaryContainer = c.onSelection,
            background = c.appBackground,
            onBackground = c.textColor,
            surface = c.mainSurface,
            onSurface = c.textColor,
            surfaceVariant = c.secondarySurface,
            onSurfaceVariant = c.mutedText,
            surfaceContainerLowest = c.appBackground,
            surfaceContainerLow = c.cardBackground,
            surfaceContainer = c.mainSurface,
            surfaceContainerHigh = c.secondarySurface,
            surfaceContainerHighest = c.selectionColor,
            outline = c.borderColor,
            outlineVariant = c.borderColor,
            error = Color(0xFFB3261E),
            onError = Color.White,
            errorContainer = Color(0xFFF9DEDC),
            onErrorContainer = Color(0xFF410E0B),
        )
    }
}

@Composable
fun AkariTheme(
    customization: ThemeCustomization,
    content: @Composable () -> Unit,
) {
    val systemDark = isSystemInDarkTheme()
    val palette = resolveAkariPalette(customization, systemDark)
    val resolvedColors = palette.toResolvedColors()
    val colorScheme = buildAkariColorScheme(customization, systemDark)
    val tokens = AkariDesignTokens(
        colors = resolvedColors,
        palette = palette,
        presetId = customization.presetId,
    )

    // Permanently locked 2.dp crisp square E-book shapes across all 5 M3 shape scales.
    val lockedSquareShapes = Shapes(
        extraSmall = AkariDesignContract.SquareContainerShape,
        small = AkariDesignContract.SquareContainerShape,
        medium = AkariDesignContract.SquareContainerShape,
        large = AkariDesignContract.SquareContainerShape,
        extraLarge = AkariDesignContract.SquareContainerShape,
    )

    CompositionLocalProvider(LocalAkariDesignTokens provides tokens) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = AkariTypography,
            shapes = lockedSquareShapes,
            content = content,
        )
    }
}
