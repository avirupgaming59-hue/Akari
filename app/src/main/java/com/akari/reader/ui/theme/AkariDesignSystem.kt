package com.akari.reader.ui.theme

import androidx.compose.foundation.shape.CornerBasedShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.unit.dp
import com.akari.reader.core.model.AkariColorPalette
import com.akari.reader.core.model.ThemeCustomization
import com.akari.reader.core.model.ThemeMode

/**
 * Permanent E-Book / iLink-inspired Design Lock Contract for AKARI.
 *
 * Geometry, corner radius (2.dp crisp square containers), 1.dp hairline borders,
 * spacing hierarchy, and primary navigation structure are permanently locked here.
 * Theme presets and 14-slot custom color edits only recolor tokens; they cannot alter geometry.
 */
object AkariDesignContract {
    const val DESIGN_SYSTEM_VERSION = 1
    const val GEOMETRY_LOCKED = true

    val ContainerCornerDp = 2.dp
    val BorderWidthDp = 1.dp
    val TopBarDividerDp = 1.dp
    val NavBarDividerDp = 1.dp

    val SquareContainerShape: CornerBasedShape = RoundedCornerShape(2.dp)
    val SharpContainerShape: CornerBasedShape = RoundedCornerShape(0.dp)
    val NavIndicatorShape: CornerBasedShape = RoundedCornerShape(2.dp)
    val BadgeShape: CornerBasedShape = RoundedCornerShape(2.dp)

    object Spacing {
        val xs = 4.dp
        val sm = 8.dp
        val md = 12.dp
        val lg = 16.dp
        val xl = 24.dp
    }
}

enum class AkariColorSlot(
    val key: String,
    val label: String,
    val description: String,
) {
    APP_BACKGROUND("app_background", "App Background", "Root scaffold & screen canvas"),
    MAIN_SURFACE("main_surface", "Main Surface", "Primary panels & reader lists"),
    SECONDARY_SURFACE("secondary_surface", "Secondary Surface", "Sub-panels, inputs & filter bars"),
    NAVIGATION_BACKGROUND("navigation_background", "Navigation Background", "Bottom bar & navigation rail"),
    TOP_BAR("top_bar", "Top Bar", "Screen header & toolbar fill"),
    CARD_BACKGROUND("card_background", "Card Background", "Media, extension & settings cards"),
    PRIMARY_ACCENT("primary_accent", "Primary Accent", "Active indicators, links & emphasis"),
    SECONDARY_ACCENT("secondary_accent", "Secondary Accent", "Counters, tags & secondary highlights"),
    BUTTON("button", "Button", "Primary action button fill"),
    TEXT("text", "Text", "Primary ink & body typography"),
    ICON("icon", "Icon", "Toolbar, navigation & row icons"),
    BORDER("border", "Border", "1dp rectangular hairline dividers"),
    HIGHLIGHT("highlight", "Highlight", "Featured rows & callout fills"),
    SELECTION("selection", "Selection", "Selected navigation & chip fills"),
}

fun AkariColorPalette.getSlot(slot: AkariColorSlot): Long = when (slot) {
    AkariColorSlot.APP_BACKGROUND -> appBackgroundArgb
    AkariColorSlot.MAIN_SURFACE -> mainSurfaceArgb
    AkariColorSlot.SECONDARY_SURFACE -> secondarySurfaceArgb
    AkariColorSlot.NAVIGATION_BACKGROUND -> navigationBackgroundArgb
    AkariColorSlot.TOP_BAR -> topBarBackgroundArgb
    AkariColorSlot.CARD_BACKGROUND -> cardBackgroundArgb
    AkariColorSlot.PRIMARY_ACCENT -> primaryAccentArgb
    AkariColorSlot.SECONDARY_ACCENT -> secondaryAccentArgb
    AkariColorSlot.BUTTON -> buttonBackgroundArgb
    AkariColorSlot.TEXT -> textColorArgb
    AkariColorSlot.ICON -> iconColorArgb
    AkariColorSlot.BORDER -> borderColorArgb
    AkariColorSlot.HIGHLIGHT -> highlightColorArgb
    AkariColorSlot.SELECTION -> selectionColorArgb
}

fun AkariColorPalette.withSlot(slot: AkariColorSlot, argb: Long): AkariColorPalette {
    val clean = argb or 0xFF000000L
    return when (slot) {
        AkariColorSlot.APP_BACKGROUND -> copy(appBackgroundArgb = clean)
        AkariColorSlot.MAIN_SURFACE -> copy(mainSurfaceArgb = clean)
        AkariColorSlot.SECONDARY_SURFACE -> copy(secondarySurfaceArgb = clean)
        AkariColorSlot.NAVIGATION_BACKGROUND -> copy(navigationBackgroundArgb = clean)
        AkariColorSlot.TOP_BAR -> copy(topBarBackgroundArgb = clean)
        AkariColorSlot.CARD_BACKGROUND -> copy(cardBackgroundArgb = clean)
        AkariColorSlot.PRIMARY_ACCENT -> copy(primaryAccentArgb = clean)
        AkariColorSlot.SECONDARY_ACCENT -> copy(secondaryAccentArgb = clean)
        AkariColorSlot.BUTTON -> copy(buttonBackgroundArgb = clean)
        AkariColorSlot.TEXT -> copy(textColorArgb = clean)
        AkariColorSlot.ICON -> copy(iconColorArgb = clean)
        AkariColorSlot.BORDER -> copy(borderColorArgb = clean)
        AkariColorSlot.HIGHLIGHT -> copy(highlightColorArgb = clean)
        AkariColorSlot.SELECTION -> copy(selectionColorArgb = clean)
    }
}

data class AkariEbookPreset(
    val id: String,
    val name: String,
    val subtitle: String,
    val themeMode: ThemeMode,
    val palette: AkariColorPalette,
)

object AkariEbookPresets {
    val BlackEbook = AkariEbookPreset(
        id = "black_ebook",
        name = "Black E-Book",
        subtitle = "Pure black OLED canvas, crisp dark surfaces & 1dp hairlines",
        themeMode = ThemeMode.AMOLED,
        palette = AkariColorPalette(
            appBackgroundArgb = 0xFF000000L,
            mainSurfaceArgb = 0xFF0B0D11L,
            secondarySurfaceArgb = 0xFF14171FL,
            navigationBackgroundArgb = 0xFF07090DL,
            topBarBackgroundArgb = 0xFF0B0D11L,
            cardBackgroundArgb = 0xFF0E1117L,
            primaryAccentArgb = 0xFFD94436L,
            secondaryAccentArgb = 0xFF4C73F0L,
            buttonBackgroundArgb = 0xFFD94436L,
            textColorArgb = 0xFFF2F4F8L,
            iconColorArgb = 0xFFD6DCE8L,
            borderColorArgb = 0xFF272C38L,
            highlightColorArgb = 0xFF2A1518L,
            selectionColorArgb = 0xFF1D2536L,
        ),
    )

    val DeepSlateEInk = AkariEbookPreset(
        id = "deep_slate",
        name = "Deep Slate E-Ink",
        subtitle = "Low-glare charcoal ink slate with cool sapphire focus",
        themeMode = ThemeMode.DARK,
        palette = AkariColorPalette(
            appBackgroundArgb = 0xFF101318L,
            mainSurfaceArgb = 0xFF161A22L,
            secondarySurfaceArgb = 0xFF1E232EL,
            navigationBackgroundArgb = 0xFF12161DL,
            topBarBackgroundArgb = 0xFF161A22L,
            cardBackgroundArgb = 0xFF181C25L,
            primaryAccentArgb = 0xFF4F8CF5L,
            secondaryAccentArgb = 0xFFE06C75L,
            buttonBackgroundArgb = 0xFF4F8CF5L,
            textColorArgb = 0xFFECEFF6L,
            iconColorArgb = 0xFFC5CDD9L,
            borderColorArgb = 0xFF2C3444L,
            highlightColorArgb = 0xFF1F2D45L,
            selectionColorArgb = 0xFF243149L,
        ),
    )

    val WarmSepiaEInk = AkariEbookPreset(
        id = "warm_sepia",
        name = "Warm Sepia E-Ink",
        subtitle = "Classic e-reader parchment tones for long reading sessions",
        themeMode = ThemeMode.LIGHT,
        palette = AkariColorPalette(
            appBackgroundArgb = 0xFFF3EAD8L,
            mainSurfaceArgb = 0xFFFAF3E3L,
            secondarySurfaceArgb = 0xFFEADEC6L,
            navigationBackgroundArgb = 0xFFEFE4CEL,
            topBarBackgroundArgb = 0xFFF7EFDDL,
            cardBackgroundArgb = 0xFFFBF6EAL,
            primaryAccentArgb = 0xFF9A4322L,
            secondaryAccentArgb = 0xFF3D6457L,
            buttonBackgroundArgb = 0xFF9A4322L,
            textColorArgb = 0xFF221C16L,
            iconColorArgb = 0xFF493C30L,
            borderColorArgb = 0xFFCFC1A7L,
            highlightColorArgb = 0xFFE9D6BEL,
            selectionColorArgb = 0xFFDFCEB4L,
        ),
    )

    val PaperDaylight = AkariEbookPreset(
        id = "paper_daylight",
        name = "Paper Daylight",
        subtitle = "Crisp daylight e-paper with high-contrast vermilion ink",
        themeMode = ThemeMode.LIGHT,
        palette = AkariColorPalette(
            appBackgroundArgb = 0xFFF7F5F0L,
            mainSurfaceArgb = 0xFFFFFFFFL,
            secondarySurfaceArgb = 0xFFECEAE3L,
            navigationBackgroundArgb = 0xFFF2EFE9L,
            topBarBackgroundArgb = 0xFFFFFFFFL,
            cardBackgroundArgb = 0xFFFFFFFFL,
            primaryAccentArgb = 0xFFC93B2FL,
            secondaryAccentArgb = 0xFF2B54C9L,
            buttonBackgroundArgb = 0xFFC93B2FL,
            textColorArgb = 0xFF15171CL,
            iconColorArgb = 0xFF3B404CL,
            borderColorArgb = 0xFFD4CFC4L,
            highlightColorArgb = 0xFFF8E2DFL,
            selectionColorArgb = 0xFFE3E8F7L,
        ),
    )

    val CrimsonInk = AkariEbookPreset(
        id = "crimson_ink",
        name = "Crimson Ink",
        subtitle = "AMOLED obsidian & editorial crimson borders",
        themeMode = ThemeMode.AMOLED,
        palette = AkariColorPalette(
            appBackgroundArgb = 0xFF000000L,
            mainSurfaceArgb = 0xFF0C090AL,
            secondarySurfaceArgb = 0xFF181013L,
            navigationBackgroundArgb = 0xFF080506L,
            topBarBackgroundArgb = 0xFF0C090AL,
            cardBackgroundArgb = 0xFF110B0DL,
            primaryAccentArgb = 0xFFE53935L,
            secondaryAccentArgb = 0xFFF59E0BL,
            buttonBackgroundArgb = 0xFFE53935L,
            textColorArgb = 0xFFF7F1F2L,
            iconColorArgb = 0xFFE6D5D8L,
            borderColorArgb = 0xFF352026L,
            highlightColorArgb = 0xFF311216L,
            selectionColorArgb = 0xFF2A151AL,
        ),
    )

    val all: List<AkariEbookPreset> = listOf(
        BlackEbook,
        DeepSlateEInk,
        WarmSepiaEInk,
        PaperDaylight,
        CrimsonInk,
    )

    fun findById(id: String): AkariEbookPreset? = all.firstOrNull { it.id == id }
}

data class AkariResolvedColors(
    val appBackground: Color,
    val mainSurface: Color,
    val secondarySurface: Color,
    val navigationBackground: Color,
    val topBarBackground: Color,
    val cardBackground: Color,
    val primaryAccent: Color,
    val secondaryAccent: Color,
    val buttonBackground: Color,
    val textColor: Color,
    val iconColor: Color,
    val borderColor: Color,
    val highlightColor: Color,
    val selectionColor: Color,
) {
    val isDark: Boolean get() = appBackground.luminance() < 0.45f
    val mutedText: Color get() = textColor.copy(alpha = 0.70f)
    val onPrimary: Color get() = contrastOn(primaryAccent)
    val onSecondary: Color get() = contrastOn(secondaryAccent)
    val onButton: Color get() = contrastOn(buttonBackground)
    val onHighlight: Color get() = contrastOn(highlightColor)
    val onSelection: Color get() = contrastOn(selectionColor)

    private fun contrastOn(bg: Color): Color =
        if (bg.luminance() > 0.5f) Color(0xFF12141A) else Color(0xFFFFFFFF)
}

fun AkariColorPalette.toResolvedColors(): AkariResolvedColors = AkariResolvedColors(
    appBackground = Color(appBackgroundArgb),
    mainSurface = Color(mainSurfaceArgb),
    secondarySurface = Color(secondarySurfaceArgb),
    navigationBackground = Color(navigationBackgroundArgb),
    topBarBackground = Color(topBarBackgroundArgb),
    cardBackground = Color(cardBackgroundArgb),
    primaryAccent = Color(primaryAccentArgb),
    secondaryAccent = Color(secondaryAccentArgb),
    buttonBackground = Color(buttonBackgroundArgb),
    textColor = Color(textColorArgb),
    iconColor = Color(iconColorArgb),
    borderColor = Color(borderColorArgb),
    highlightColor = Color(highlightColorArgb),
    selectionColor = Color(selectionColorArgb),
)

data class AkariDesignTokens(
    val colors: AkariResolvedColors,
    val palette: AkariColorPalette,
    val presetId: String,
    val contract: AkariDesignContract = AkariDesignContract,
)

val LocalAkariDesignTokens = staticCompositionLocalOf {
    val defaultPalette = AkariEbookPresets.BlackEbook.palette
    AkariDesignTokens(
        colors = defaultPalette.toResolvedColors(),
        palette = defaultPalette,
        presetId = AkariEbookPresets.BlackEbook.id,
    )
}

fun resolveAkariPalette(
    customization: ThemeCustomization,
    systemDark: Boolean,
): AkariColorPalette {
    customization.customPalette?.let { return it }

    val effectiveMode = when (customization.themeMode) {
        ThemeMode.SYSTEM -> if (systemDark) ThemeMode.AMOLED else ThemeMode.LIGHT
        else -> customization.themeMode
    }

    val preset = AkariEbookPresets.findById(customization.presetId)
    val base = when (effectiveMode) {
        ThemeMode.LIGHT -> when (preset?.id) {
            AkariEbookPresets.WarmSepiaEInk.id -> preset.palette
            else -> AkariEbookPresets.PaperDaylight.palette
        }
        ThemeMode.DARK -> AkariEbookPresets.DeepSlateEInk.palette
        ThemeMode.AMOLED, ThemeMode.SYSTEM -> when (preset?.id) {
            AkariEbookPresets.CrimsonInk.id -> preset.palette
            else -> AkariEbookPresets.BlackEbook.palette
        }
    }

    return base.copy(
        primaryAccentArgb = customization.accentColorArgb,
        secondaryAccentArgb = customization.secondaryColorArgb,
        buttonBackgroundArgb = customization.accentColorArgb,
    )
}
