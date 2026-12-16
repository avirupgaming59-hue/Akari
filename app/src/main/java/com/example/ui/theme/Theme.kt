package com.example.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

@Immutable
data class AkariDesignTokens(
    val borderColor: Color = SquareEbookBorderBlack,
    val borderWidth: Dp = 1.dp,
    val cornerRadius: Dp = 0.dp,
    val preserveArtworkColor: Boolean = true,
    val isEInk: Boolean = false,
    val spacingUnit: Dp = 8.dp,
    val enableAnimations: Boolean = true,
)

val LocalAkariDesignTokens = staticCompositionLocalOf { AkariDesignTokens() }

fun akariShapes(cornerRadiusDp: Int = 0): Shapes {
    val r = cornerRadiusDp.coerceIn(0, 20).dp
    val largeR = (cornerRadiusDp.coerceIn(0, 20) * 1.25f).dp
    return Shapes(
        extraSmall = RoundedCornerShape(r),
        small = RoundedCornerShape(r),
        medium = RoundedCornerShape(r),
        large = RoundedCornerShape(largeR),
        extraLarge = RoundedCornerShape(largeR),
    )
}

@Composable
fun AkariTheme(
    themeMode: AppThemeMode = AppThemeMode.SQUARE_EBOOK,
    preset: AkariThemePreset = AkariThemePreset.EBOOK_INK,
    amoledBlack: Boolean = false,
    dynamicColor: Boolean = false,
    cornerRadiusDp: Int = 0,
    borderThicknessDp: Int = 1,
    preserveArtworkColor: Boolean = true,
    fontChoice: AppFontChoice = AppFontChoice.PLUS_JAKARTA,
    fontScale: Float = 1.0f,
    fontWeightBias: Int = 400,
    spacingUnitDp: Int = 8,
    enableAnimations: Boolean = true,
    colorOverrides: CustomColorOverrides = CustomColorOverrides(),
    content: @Composable () -> Unit,
) {
    val darkTheme = when (themeMode) {
        AppThemeMode.SYSTEM -> isSystemInDarkTheme()
        AppThemeMode.LIGHT, AppThemeMode.SQUARE_EBOOK, AppThemeMode.E_INK -> false
        AppThemeMode.DARK -> true
    }

    val colorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S &&
            themeMode != AppThemeMode.SQUARE_EBOOK && themeMode != AppThemeMode.E_INK -> {
            val context = LocalContext.current
            val dyn = if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
            if (darkTheme && amoledBlack) {
                dyn.copy(
                    background = Color.Black,
                    surface = Color.Black,
                    surfaceContainerLowest = Color.Black,
                    surfaceContainerLow = Color(0xFF0A0A0D),
                    surfaceContainer = Color(0xFF111115),
                )
            } else {
                dyn
            }
        }
        else -> akariColorScheme(
            themeMode = themeMode,
            preset = preset,
            darkTheme = darkTheme,
            amoledBlack = amoledBlack,
            overrides = colorOverrides,
        )
    }

    val resolvedBorderColor = when {
        colorOverrides.borderColor != null -> Color(colorOverrides.borderColor)
        themeMode == AppThemeMode.SQUARE_EBOOK -> SquareEbookBorderBlack
        themeMode == AppThemeMode.E_INK -> Color.Black
        darkTheme -> Color(0xFF3A3B45)
        else -> SquareEbookBorderBlack
    }

    val tokens = AkariDesignTokens(
        borderColor = resolvedBorderColor,
        borderWidth = borderThicknessDp.coerceIn(0, 3).dp,
        cornerRadius = cornerRadiusDp.coerceIn(0, 20).dp,
        preserveArtworkColor = preserveArtworkColor && themeMode != AppThemeMode.E_INK,
        isEInk = themeMode == AppThemeMode.E_INK,
        spacingUnit = spacingUnitDp.coerceIn(4, 16).dp,
        enableAnimations = enableAnimations && themeMode != AppThemeMode.E_INK,
    )

    CompositionLocalProvider(LocalAkariDesignTokens provides tokens) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = buildAkariTypography(fontChoice, fontScale, fontWeightBias),
            shapes = akariShapes(cornerRadiusDp),
            content = content,
        )
    }
}
