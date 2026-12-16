package com.example.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.example.R

val OutfitFontFamily = FontFamily(
    Font(R.font.outfit, FontWeight.Normal),
    Font(R.font.outfit, FontWeight.Medium),
    Font(R.font.outfit, FontWeight.SemiBold),
    Font(R.font.outfit, FontWeight.Bold),
)

val PlusJakartaSansFontFamily = FontFamily(
    Font(R.font.plus_jakarta_sans, FontWeight.Normal),
    Font(R.font.plus_jakarta_sans, FontWeight.Medium),
    Font(R.font.plus_jakarta_sans, FontWeight.SemiBold),
    Font(R.font.plus_jakarta_sans, FontWeight.Bold),
)

val JetBrainsMonoFontFamily = FontFamily(
    Font(R.font.jetbrains_mono, FontWeight.Normal),
    Font(R.font.jetbrains_mono, FontWeight.Medium),
)

enum class AppFontChoice(val label: String) {
    PLUS_JAKARTA("Plus Jakarta Sans"),
    OUTFIT("Outfit"),
    SERIF("Editorial Serif"),
    MONO("JetBrains Mono"),
    SYSTEM("System Sans"),
}

fun AppFontChoice.resolveFamily(): FontFamily = when (this) {
    AppFontChoice.PLUS_JAKARTA -> PlusJakartaSansFontFamily
    AppFontChoice.OUTFIT -> OutfitFontFamily
    AppFontChoice.SERIF -> FontFamily.Serif
    AppFontChoice.MONO -> JetBrainsMonoFontFamily
    AppFontChoice.SYSTEM -> FontFamily.SansSerif
}

fun buildAkariTypography(
    fontChoice: AppFontChoice = AppFontChoice.PLUS_JAKARTA,
    fontScale: Float = 1.0f,
    weightBias: Int = 400,
): Typography {
    val bodyFamily = fontChoice.resolveFamily()
    val displayFamily = if (fontChoice == AppFontChoice.SERIF) FontFamily.Serif else OutfitFontFamily
    val clampedScale = fontScale.coerceIn(0.85f, 1.4f)
    val bodyWeight = when {
        weightBias >= 600 -> FontWeight.SemiBold
        weightBias >= 500 -> FontWeight.Medium
        else -> FontWeight.Normal
    }

    return Typography(
        displaySmall = TextStyle(
            fontFamily = displayFamily,
            fontWeight = FontWeight.Bold,
            fontSize = (30f * clampedScale).sp,
            lineHeight = (38f * clampedScale).sp,
            letterSpacing = (-0.25).sp,
        ),
        headlineMedium = TextStyle(
            fontFamily = displayFamily,
            fontWeight = FontWeight.Bold,
            fontSize = (24f * clampedScale).sp,
            lineHeight = (30f * clampedScale).sp,
        ),
        headlineSmall = TextStyle(
            fontFamily = displayFamily,
            fontWeight = FontWeight.SemiBold,
            fontSize = (21f * clampedScale).sp,
            lineHeight = (27f * clampedScale).sp,
        ),
        titleLarge = TextStyle(
            fontFamily = displayFamily,
            fontWeight = FontWeight.SemiBold,
            fontSize = (19f * clampedScale).sp,
            lineHeight = (25f * clampedScale).sp,
        ),
        titleMedium = TextStyle(
            fontFamily = bodyFamily,
            fontWeight = FontWeight.SemiBold,
            fontSize = (16f * clampedScale).sp,
            lineHeight = (22f * clampedScale).sp,
            letterSpacing = 0.1.sp,
        ),
        titleSmall = TextStyle(
            fontFamily = bodyFamily,
            fontWeight = FontWeight.Medium,
            fontSize = (14f * clampedScale).sp,
            lineHeight = (20f * clampedScale).sp,
        ),
        bodyLarge = TextStyle(
            fontFamily = bodyFamily,
            fontWeight = bodyWeight,
            fontSize = (16f * clampedScale).sp,
            lineHeight = (24f * clampedScale).sp,
        ),
        bodyMedium = TextStyle(
            fontFamily = bodyFamily,
            fontWeight = bodyWeight,
            fontSize = (14f * clampedScale).sp,
            lineHeight = (20f * clampedScale).sp,
        ),
        bodySmall = TextStyle(
            fontFamily = bodyFamily,
            fontWeight = bodyWeight,
            fontSize = (12f * clampedScale).sp,
            lineHeight = (16f * clampedScale).sp,
        ),
        labelLarge = TextStyle(
            fontFamily = bodyFamily,
            fontWeight = FontWeight.SemiBold,
            fontSize = (14f * clampedScale).sp,
            lineHeight = (20f * clampedScale).sp,
        ),
        labelMedium = TextStyle(
            fontFamily = bodyFamily,
            fontWeight = FontWeight.Medium,
            fontSize = (12f * clampedScale).sp,
            lineHeight = (16f * clampedScale).sp,
        ),
        labelSmall = TextStyle(
            fontFamily = bodyFamily,
            fontWeight = FontWeight.Medium,
            fontSize = (11f * clampedScale).sp,
            lineHeight = (14f * clampedScale).sp,
        ),
    )
}

val AkariTypography = buildAkariTypography()
