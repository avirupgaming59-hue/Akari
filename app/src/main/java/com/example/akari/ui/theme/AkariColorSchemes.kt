package com.example.akari.ui.theme

import android.content.Context
import android.os.Build
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.ui.graphics.Color
import com.example.akari.data.model.AppTheme

object AkariColorSchemes {
    fun getColorScheme(
        context: Context,
        theme: AppTheme,
        isDark: Boolean,
        isAmoled: Boolean,
        useDynamic: Boolean,
    ): ColorScheme {
        val base = if (useDynamic && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            if (isDark) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        } else {
            when (theme) {
                AppTheme.TACHIYOMI -> if (isDark) tachiyomiDark else tachiyomiLight
                AppTheme.TOKYO_NIGHT -> if (isDark) tokyoNightDark else tokyoNightLight
                AppTheme.MIDNIGHT_DUSK -> if (isDark) midnightDuskDark else midnightDuskLight
                AppTheme.CATPPUCCIN -> if (isDark) catppuccinDark else catppuccinLight
                AppTheme.NORD -> if (isDark) nordDark else nordLight
                AppTheme.GREEN_APPLE -> if (isDark) greenAppleDark else greenAppleLight
                AppTheme.STRAWBERRY -> if (isDark) strawberryDark else strawberryLight
                AppTheme.TAKO -> if (isDark) takoDark else takoLight
                AppTheme.MONET -> {
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                        if (isDark) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
                    } else {
                        if (isDark) tokyoNightDark else tokyoNightLight
                    }
                }
            }
        }
        return if (isDark && isAmoled) {
            base.copy(
                background = Color.Black,
                surface = Color.Black,
                surfaceContainerLowest = Color.Black,
                surfaceContainerLow = Color(0xFF0A0A0D),
                surfaceContainer = Color(0xFF101014),
                surfaceContainerHigh = Color(0xFF17171D),
                surfaceContainerHighest = Color(0xFF1F1F26),
            )
        } else {
            base
        }
    }

    private val tachiyomiDark = darkColorScheme(
        primary = Color(0xFFB0C6FF),
        onPrimary = Color(0xFF002D6E),
        primaryContainer = Color(0xFF00429B),
        onPrimaryContainer = Color(0xFFD9E2FF),
        secondary = Color(0xFFB0C6FF),
        onSecondary = Color(0xFF002D6E),
        secondaryContainer = Color(0xFF00429B),
        onSecondaryContainer = Color(0xFFD9E2FF),
        tertiary = Color(0xFF7ADC77),
        onTertiary = Color(0xFF003909),
        background = Color(0xFF1B1B1F),
        onBackground = Color(0xFFE3E2E6),
        surface = Color(0xFF1B1B1F),
        onSurface = Color(0xFFE3E2E6),
        surfaceVariant = Color(0xFF211F26),
        onSurfaceVariant = Color(0xFFC5C6D0),
        surfaceContainer = Color(0xFF211F26),
        surfaceContainerHigh = Color(0xFF292730),
        outline = Color(0xFF8F9099),
    )

    private val tachiyomiLight = lightColorScheme(
        primary = Color(0xFF0058CA),
        onPrimary = Color(0xFFFFFFFF),
        primaryContainer = Color(0xFFD9E2FF),
        onPrimaryContainer = Color(0xFF001945),
        secondary = Color(0xFF0058CA),
        onSecondary = Color(0xFFFFFFFF),
        secondaryContainer = Color(0xFFD9E2FF),
        onSecondaryContainer = Color(0xFF001945),
        tertiary = Color(0xFF006E1B),
        onTertiary = Color(0xFFFFFFFF),
        background = Color(0xFFFEFBFF),
        onBackground = Color(0xFF1B1B1F),
        surface = Color(0xFFFEFBFF),
        onSurface = Color(0xFF1B1B1F),
        surfaceVariant = Color(0xFFF3EDF7),
        onSurfaceVariant = Color(0xFF44464F),
        surfaceContainer = Color(0xFFF3EDF7),
        outline = Color(0xFF757780),
    )

    private val tokyoNightDark = darkColorScheme(
        primary = Color(0xFF82AAFF),
        onPrimary = Color(0xFF1B1D2B),
        primaryContainer = Color(0xFF444A73),
        onPrimaryContainer = Color(0xFF9AB8FF),
        secondary = Color(0xFF86E1FC),
        onSecondary = Color(0xFF1B1D2B),
        secondaryContainer = Color(0xFF363B5D),
        onSecondaryContainer = Color(0xFFB2EBFF),
        tertiary = Color(0xFFC099FF),
        onTertiary = Color(0xFF1B1D2B),
        tertiaryContainer = Color(0xFF444A73),
        onTertiaryContainer = Color(0xFFCAABFF),
        background = Color(0xFF1A1B26),
        onBackground = Color(0xFFC8D3F5),
        surface = Color(0xFF1A1B26),
        onSurface = Color(0xFFC8D3F5),
        surfaceVariant = Color(0xFF292C44),
        onSurfaceVariant = Color(0xFF9AA5CE),
        surfaceContainerLowest = Color(0xFF161722),
        surfaceContainerLow = Color(0xFF222436),
        surfaceContainer = Color(0xFF26293D),
        surfaceContainerHigh = Color(0xFF2F334D),
        surfaceContainerHighest = Color(0xFF393E5C),
        outline = Color(0xFF565F89),
    )

    private val tokyoNightLight = lightColorScheme(
        primary = Color(0xFF2E7DE9),
        onPrimary = Color(0xFFFFFFFF),
        primaryContainer = Color(0xFFD6E4FF),
        onPrimaryContainer = Color(0xFF15386A),
        secondary = Color(0xFF007197),
        onSecondary = Color(0xFFFFFFFF),
        secondaryContainer = Color(0xFFCBEBF8),
        onSecondaryContainer = Color(0xFF00475F),
        tertiary = Color(0xFF7847BD),
        onTertiary = Color(0xFFFFFFFF),
        background = Color(0xFFE9ECF3),
        onBackground = Color(0xFF1F2A44),
        surface = Color(0xFFE9ECF3),
        onSurface = Color(0xFF1F2A44),
        surfaceVariant = Color(0xFFD5DAE8),
        onSurfaceVariant = Color(0xFF4C597D),
        surfaceContainer = Color(0xFFDDE2EE),
        outline = Color(0xFF7A86A8),
    )

    private val midnightDuskDark = darkColorScheme(
        primary = Color(0xFFF02475),
        onPrimary = Color(0xFFFFFFFF),
        primaryContainer = Color(0xFF8F1245),
        onPrimaryContainer = Color(0xFFFFD9E2),
        secondary = Color(0xFFF02475),
        onSecondary = Color(0xFF16151D),
        secondaryContainer = Color(0xFF66183C),
        onSecondaryContainer = Color(0xFFFFB1C8),
        tertiary = Color(0xFF7ADC77),
        onTertiary = Color(0xFF003909),
        background = Color(0xFF16151D),
        onBackground = Color(0xFFE5E1E5),
        surface = Color(0xFF16151D),
        onSurface = Color(0xFFE5E1E5),
        surfaceVariant = Color(0xFF281624),
        onSurfaceVariant = Color(0xFFD6C1C4),
        surfaceContainer = Color(0xFF221622),
        surfaceContainerHigh = Color(0xFF2D1C2A),
        outline = Color(0xFF9F8C8F),
    )

    private val midnightDuskLight = lightColorScheme(
        primary = Color(0xFFBB0054),
        onPrimary = Color(0xFFFFFFFF),
        primaryContainer = Color(0xFFFFD9E1),
        onPrimaryContainer = Color(0xFF3F0017),
        secondary = Color(0xFFBB0054),
        onSecondary = Color(0xFFFFFFFF),
        secondaryContainer = Color(0xFFEFBAD4),
        onSecondaryContainer = Color(0xFF66002E),
        tertiary = Color(0xFF006638),
        onTertiary = Color(0xFFFFFFFF),
        background = Color(0xFFFFFBFF),
        onBackground = Color(0xFF1C1B1F),
        surface = Color(0xFFFFFBFF),
        onSurface = Color(0xFF1C1B1F),
        surfaceVariant = Color(0xFFF9E6F1),
        onSurfaceVariant = Color(0xFF524346),
        surfaceContainer = Color(0xFFF9E6F1),
        outline = Color(0xFF847376),
    )

    private val catppuccinDark = darkColorScheme(
        primary = Color(0xFFCBA6F7),
        onPrimary = Color(0xFF1E1E2E),
        primaryContainer = Color(0xFF45365E),
        onPrimaryContainer = Color(0xFFEAD9FF),
        secondary = Color(0xFFF5C2E7),
        onSecondary = Color(0xFF1E1E2E),
        secondaryContainer = Color(0xFF49344E),
        onSecondaryContainer = Color(0xFFFCE2F5),
        tertiary = Color(0xFFA6E3A1),
        onTertiary = Color(0xFF1E1E2E),
        background = Color(0xFF1E1E2E),
        onBackground = Color(0xFFCDD6F4),
        surface = Color(0xFF1E1E2E),
        onSurface = Color(0xFFCDD6F4),
        surfaceVariant = Color(0xFF313244),
        onSurfaceVariant = Color(0xFFBAC2DE),
        surfaceContainer = Color(0xFF262637),
        surfaceContainerHigh = Color(0xFF313244),
        outline = Color(0xFF6C7086),
    )

    private val catppuccinLight = lightColorScheme(
        primary = Color(0xFF8839EF),
        onPrimary = Color(0xFFFFFFFF),
        primaryContainer = Color(0xFFEBD9FF),
        onPrimaryContainer = Color(0xFF330075),
        secondary = Color(0xFFEA76CB),
        onSecondary = Color(0xFFFFFFFF),
        secondaryContainer = Color(0xFFFFD8F3),
        onSecondaryContainer = Color(0xFF530041),
        tertiary = Color(0xFF40A02B),
        onTertiary = Color(0xFFFFFFFF),
        background = Color(0xFFEFF1F5),
        onBackground = Color(0xFF4C4F69),
        surface = Color(0xFFEFF1F5),
        onSurface = Color(0xFF4C4F69),
        surfaceVariant = Color(0xFFDCE0E8),
        onSurfaceVariant = Color(0xFF5C5F77),
        surfaceContainer = Color(0xFFE6E9EF),
        outline = Color(0xFF8C8FA1),
    )

    private val nordDark = darkColorScheme(
        primary = Color(0xFF88C0D0),
        onPrimary = Color(0xFF2E3440),
        primaryContainer = Color(0xFF3B4F62),
        onPrimaryContainer = Color(0xFFD8F0F7),
        secondary = Color(0xFF81A1C1),
        onSecondary = Color(0xFF2E3440),
        secondaryContainer = Color(0xFF3B4252),
        onSecondaryContainer = Color(0xFFD8DEE9),
        tertiary = Color(0xFFA3BE8C),
        onTertiary = Color(0xFF2E3440),
        background = Color(0xFF2E3440),
        onBackground = Color(0xFFECEFF4),
        surface = Color(0xFF2E3440),
        onSurface = Color(0xFFECEFF4),
        surfaceVariant = Color(0xFF3B4252),
        onSurfaceVariant = Color(0xFFD8DEE9),
        surfaceContainer = Color(0xFF353C4A),
        surfaceContainerHigh = Color(0xFF434C5E),
        outline = Color(0xFF7B88A1),
    )

    private val nordLight = lightColorScheme(
        primary = Color(0xFF5E81AC),
        onPrimary = Color(0xFFFFFFFF),
        primaryContainer = Color(0xFFD8E4F3),
        onPrimaryContainer = Color(0xFF1D3552),
        secondary = Color(0xFF81A1C1),
        onSecondary = Color(0xFFFFFFFF),
        secondaryContainer = Color(0xFFE5E9F0),
        onSecondaryContainer = Color(0xFF2E3440),
        tertiary = Color(0xFF4C7A42),
        onTertiary = Color(0xFFFFFFFF),
        background = Color(0xFFECEFF4),
        onBackground = Color(0xFF2E3440),
        surface = Color(0xFFECEFF4),
        onSurface = Color(0xFF2E3440),
        surfaceVariant = Color(0xFFE5E9F0),
        onSurfaceVariant = Color(0xFF4C566A),
        surfaceContainer = Color(0xFFE5E9F0),
        outline = Color(0xFF7B88A1),
    )

    private val greenAppleDark = darkColorScheme(
        primary = Color(0xFF7ADB8F),
        onPrimary = Color(0xFF003915),
        primaryContainer = Color(0xFF005322),
        onPrimaryContainer = Color(0xFF96F8A9),
        secondary = Color(0xFF7ADB8F),
        onSecondary = Color(0xFF003915),
        secondaryContainer = Color(0xFF194B2B),
        onSecondaryContainer = Color(0xFFC1F5CB),
        tertiary = Color(0xFFFFB4AB),
        onTertiary = Color(0xFF690005),
        background = Color(0xFF141815),
        onBackground = Color(0xFFE1E3DF),
        surface = Color(0xFF141815),
        onSurface = Color(0xFFE1E3DF),
        surfaceVariant = Color(0xFF212822),
        onSurfaceVariant = Color(0xFFC1C9BF),
        surfaceContainer = Color(0xFF1D231E),
        outline = Color(0xFF8B938A),
    )

    private val greenAppleLight = lightColorScheme(
        primary = Color(0xFF006D30),
        onPrimary = Color(0xFFFFFFFF),
        primaryContainer = Color(0xFF96F8A9),
        onPrimaryContainer = Color(0xFF00210B),
        secondary = Color(0xFF006D30),
        onSecondary = Color(0xFFFFFFFF),
        secondaryContainer = Color(0xFFD0F7D8),
        onSecondaryContainer = Color(0xFF00210B),
        tertiary = Color(0xFFB3261E),
        onTertiary = Color(0xFFFFFFFF),
        background = Color(0xFFFCFDF7),
        onBackground = Color(0xFF1A1C19),
        surface = Color(0xFFFCFDF7),
        onSurface = Color(0xFF1A1C19),
        surfaceVariant = Color(0xFFE8F0E8),
        onSurfaceVariant = Color(0xFF414941),
        surfaceContainer = Color(0xFFEFF5EF),
        outline = Color(0xFF727970),
    )

    private val strawberryDark = darkColorScheme(
        primary = Color(0xFFFFB2B8),
        onPrimary = Color(0xFF67001B),
        primaryContainer = Color(0xFF91002A),
        onPrimaryContainer = Color(0xFFFFDADB),
        secondary = Color(0xFFFFB2B8),
        onSecondary = Color(0xFF67001B),
        secondaryContainer = Color(0xFF6C2232),
        onSecondaryContainer = Color(0xFFFFDADB),
        tertiary = Color(0xFF7ADC77),
        onTertiary = Color(0xFF003909),
        background = Color(0xFF1D1617),
        onBackground = Color(0xFFECE0E0),
        surface = Color(0xFF1D1617),
        onSurface = Color(0xFFECE0E0),
        surfaceVariant = Color(0xFF2D2022),
        onSurfaceVariant = Color(0xFFD7C1C2),
        surfaceContainer = Color(0xFF281D1F),
        outline = Color(0xFF9F8C8D),
    )

    private val strawberryLight = lightColorScheme(
        primary = Color(0xFFB61E40),
        onPrimary = Color(0xFFFFFFFF),
        primaryContainer = Color(0xFFFFDADB),
        onPrimaryContainer = Color(0xFF40000D),
        secondary = Color(0xFFB61E40),
        onSecondary = Color(0xFFFFFFFF),
        secondaryContainer = Color(0xFFFFDADB),
        onSecondaryContainer = Color(0xFF40000D),
        tertiary = Color(0xFF2E6B2D),
        onTertiary = Color(0xFFFFFFFF),
        background = Color(0xFFFFFBFF),
        onBackground = Color(0xFF201A1B),
        surface = Color(0xFFFFFBFF),
        onSurface = Color(0xFF201A1B),
        surfaceVariant = Color(0xFFF6E7E8),
        onSurfaceVariant = Color(0xFF524344),
        surfaceContainer = Color(0xFFFCEEEF),
        outline = Color(0xFF857374),
    )

    private val takoDark = darkColorScheme(
        primary = Color(0xFFF3B375),
        onPrimary = Color(0xFF3E2405),
        primaryContainer = Color(0xFF66421C),
        onPrimaryContainer = Color(0xFFFFDCBA),
        secondary = Color(0xFFF3B375),
        onSecondary = Color(0xFF3E2405),
        secondaryContainer = Color(0xFF483D58),
        onSecondaryContainer = Color(0xFFE7DEFF),
        tertiary = Color(0xFFA0E4CB),
        onTertiary = Color(0xFF003828),
        background = Color(0xFF21212E),
        onBackground = Color(0xFFEAE5F2),
        surface = Color(0xFF21212E),
        onSurface = Color(0xFFEAE5F2),
        surfaceVariant = Color(0xFF302E42),
        onSurfaceVariant = Color(0xFFCBC4D8),
        surfaceContainer = Color(0xFF2A293B),
        outline = Color(0xFF8F899D),
    )

    private val takoLight = lightColorScheme(
        primary = Color(0xFF66577E),
        onPrimary = Color(0xFFFFFFFF),
        primaryContainer = Color(0xFFEBDCFF),
        onPrimaryContainer = Color(0xFF211437),
        secondary = Color(0xFF9E5A1D),
        onSecondary = Color(0xFFFFFFFF),
        secondaryContainer = Color(0xFFFFDCBA),
        onSecondaryContainer = Color(0xFF331800),
        tertiary = Color(0xFF006B50),
        onTertiary = Color(0xFFFFFFFF),
        background = Color(0xFFF7F5F9),
        onBackground = Color(0xFF1D1B22),
        surface = Color(0xFFF7F5F9),
        onSurface = Color(0xFF1D1B22),
        surfaceVariant = Color(0xFFE8E2EE),
        onSurfaceVariant = Color(0xFF494552),
        surfaceContainer = Color(0xFFEEEAF4),
        outline = Color(0xFF7A7583),
    )
}
