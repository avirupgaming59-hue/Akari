package com.akari.reader

import android.content.Context
import androidx.compose.foundation.shape.CornerBasedShape
import androidx.compose.foundation.shape.CornerSize
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CollectionsBookmark
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.MoreHoriz
import androidx.compose.material.icons.filled.NewReleases
import androidx.compose.material.icons.outlined.CollectionsBookmark
import androidx.compose.material.icons.outlined.Explore
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.MoreHoriz
import androidx.compose.material.icons.outlined.NewReleases
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasScrollToNodeAction
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.test.performTextReplacement
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import androidx.test.core.app.ApplicationProvider
import com.akari.reader.core.model.AkariColorPalette
import com.akari.reader.core.model.MediaType
import com.akari.reader.core.model.ThemeCustomization
import com.akari.reader.core.model.ThemeMode
import com.akari.reader.data.local.MediaItemEntity
import com.akari.reader.data.local.PreferencesRepository
import com.akari.reader.localization.AkariStrings
import com.akari.reader.localization.LocalAkariStrings
import com.akari.reader.ui.components.AkariNavTab
import com.akari.reader.ui.components.AkariNavigationBar
import com.akari.reader.ui.components.FloatingAiOrbOverlay
import com.akari.reader.ui.components.MediaGridCard
import com.akari.reader.ui.screens.ThemeStudioScreen
import com.akari.reader.ui.theme.AkariColorSlot
import com.akari.reader.ui.theme.AkariDesignContract
import com.akari.reader.ui.theme.AkariEbookPresets
import com.akari.reader.ui.theme.AkariTheme
import com.akari.reader.ui.theme.LocalAkariDesignTokens
import com.akari.reader.ui.theme.getSlot
import com.akari.reader.ui.theme.withSlot
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35])
class DesignSystemLockTest {

    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun `default black e-book theme uses pure black background dark contrast surfaces and 1dp hairline border`() {
        var resolvedBg: Color? = null
        var resolvedMainSurface: Color? = null
        var resolvedSecondarySurface: Color? = null
        var resolvedBorder: Color? = null

        composeRule.setContent {
            AkariTheme(customization = ThemeCustomization()) {
                val tokens = LocalAkariDesignTokens.current
                resolvedBg = tokens.colors.appBackground
                resolvedMainSurface = tokens.colors.mainSurface
                resolvedSecondarySurface = tokens.colors.secondarySurface
                resolvedBorder = tokens.colors.borderColor
            }
        }
        composeRule.waitForIdle()

        assertEquals(Color(0xFF000000L), resolvedBg)
        assertEquals(Color(0xFF0B0D11L), resolvedMainSurface)
        assertEquals(Color(0xFF14171FL), resolvedSecondarySurface)
        assertEquals(Color(0xFF272C38L), resolvedBorder)
        assertEquals(2.dp, AkariDesignContract.ContainerCornerDp)
        assertEquals(1.dp, AkariDesignContract.BorderWidthDp)
        assertTrue(AkariDesignContract.GEOMETRY_LOCKED)
    }

    @Test
    fun `all 5 MaterialTheme shape tiers stay permanently locked to 2dp across presets and custom themes`() {
        var shapesSnapshot: List<Float> = emptyList()
        var densityObj: Density = Density(1f)
        var activePreset by mutableStateOf(AkariEbookPresets.BlackEbook)

        composeRule.setContent {
            densityObj = LocalDensity.current
            AkariTheme(
                customization = ThemeCustomization(
                    themeMode = activePreset.themeMode,
                    presetId = activePreset.id,
                    customPalette = activePreset.palette,
                ),
            ) {
                val shapes = MaterialTheme.shapes
                val testSize = Size(400f, 200f)
                val expectedPx = with(densityObj) { 2.dp.toPx() }
                assertEquals(expectedPx, (shapes.extraSmall as CornerBasedShape).topStart.toPx(testSize, densityObj), 0.01f)
                assertEquals(expectedPx, (shapes.small as CornerBasedShape).topStart.toPx(testSize, densityObj), 0.01f)
                assertEquals(expectedPx, (shapes.medium as CornerBasedShape).topStart.toPx(testSize, densityObj), 0.01f)
                assertEquals(expectedPx, (shapes.large as CornerBasedShape).topStart.toPx(testSize, densityObj), 0.01f)
                assertEquals(expectedPx, (shapes.extraLarge as CornerBasedShape).topStart.toPx(testSize, densityObj), 0.01f)
                shapesSnapshot = listOf(
                    CornerSize(2.dp).toPx(testSize, densityObj),
                    (shapes.medium as CornerBasedShape).bottomEnd.toPx(testSize, densityObj),
                )
            }
        }
        composeRule.waitForIdle()
        assertEquals(shapesSnapshot[0], shapesSnapshot[1], 0.01f)

        composeRule.runOnIdle {
            activePreset = AkariEbookPresets.WarmSepiaEInk
        }
        composeRule.waitForIdle()
        assertEquals(shapesSnapshot[0], shapesSnapshot[1], 0.01f)
    }

    @Test
    fun `all 14 custom color slots persist independently in DataStore and resolve into AkariDesignTokens`() = runBlocking {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val prefs = PreferencesRepository(context)
        prefs.resetThemeToBlackEbook()

        var palette: AkariColorPalette = AkariEbookPresets.BlackEbook.palette
        AkariColorSlot.entries.forEachIndexed { idx, slot ->
            val uniqueColor = 0xFF102030L + (idx.toLong() * 0x00070503L)
            palette = palette.withSlot(slot, uniqueColor)
            assertEquals(uniqueColor, palette.getSlot(slot))
        }

        prefs.setCustomColorPalette(palette)
        val restored = prefs.themeCustomization.first()
        assertEquals("custom", restored.presetId)
        assertEquals(palette, restored.customPalette)

        var resolvedNavBg: Color? = null
        var resolvedTopBarBg: Color? = null
        var resolvedBorderColor: Color? = null
        composeRule.setContent {
            AkariTheme(customization = restored) {
                val tokens = LocalAkariDesignTokens.current
                resolvedNavBg = tokens.colors.navigationBackground
                resolvedTopBarBg = tokens.colors.topBarBackground
                resolvedBorderColor = tokens.colors.borderColor
            }
        }
        composeRule.waitForIdle()

        assertEquals(Color(palette.navigationBackgroundArgb), resolvedNavBg)
        assertEquals(Color(palette.topBarBackgroundArgb), resolvedTopBarBg)
        assertEquals(Color(palette.borderColorArgb), resolvedBorderColor)

        prefs.resetThemeToBlackEbook()
        val afterReset = prefs.themeCustomization.first()
        assertEquals(ThemeMode.AMOLED, afterReset.themeMode)
        assertEquals("black_ebook", afterReset.presetId)
        assertNull(afterReset.customPalette)
    }

    @Test
    fun `theme studio hides corner radius slider and exposes presets plus all 14 editable slots`() {
        var customization by mutableStateOf(ThemeCustomization())

        composeRule.setContent {
            androidx.compose.runtime.CompositionLocalProvider(
                LocalAkariStrings provides AkariStrings.English,
            ) {
                AkariTheme(customization = customization) {
                    ThemeStudioScreen(
                        customization = customization,
                        onSetThemeMode = { mode ->
                            customization = customization.copy(themeMode = mode, customPalette = null)
                        },
                        onSelectPreset = { preset ->
                            customization = ThemeCustomization(
                                themeMode = preset.themeMode,
                                presetId = preset.id,
                                accentColorArgb = preset.palette.primaryAccentArgb,
                                secondaryColorArgb = preset.palette.secondaryAccentArgb,
                                customPalette = preset.palette,
                            )
                        },
                        onSetColors = { a, s ->
                            customization = customization.copy(accentColorArgb = a, secondaryColorArgb = s)
                        },
                        onUpdateCustomPalette = { next ->
                            customization = customization.copy(presetId = "custom", customPalette = next)
                        },
                        onResetToDefault = {
                            customization = ThemeCustomization()
                        },
                        onBack = {},
                    )
                }
            }
        }
        composeRule.waitForIdle()

        // Locked corner geometry: slider must NOT exist
        composeRule.onNodeWithText("Card Corner Radius", substring = true).assertDoesNotExist()
        composeRule.onNodeWithText("E-Book Rectangular Design Lock", substring = true).assertIsDisplayed()

        // Presets work
        composeRule.onNodeWithTag("theme_preset_warm_sepia").performClick()
        composeRule.waitForIdle()
        assertEquals("warm_sepia", customization.presetId)

        // All 14 slots are exposed & editable
        composeRule.onNode(hasScrollToNodeAction()).performScrollToNode(hasTestTag("apply_custom_colors_button"))
        AkariColorSlot.entries.forEach { slot ->
            composeRule.onNodeWithTag("theme_slot_${slot.key}").assertExists()
        }

        // Select Border slot and apply custom Hex #3A4B5C
        composeRule.onNodeWithTag("theme_slot_border").performClick()
        composeRule.onNodeWithTag("theme_slot_hex_input").performTextReplacement("#3A4B5C")
        composeRule.onNodeWithTag("theme_slot_apply_hex").performClick()
        composeRule.waitForIdle()
        assertEquals(0xFF3A4B5CL, customization.customPalette?.borderColorArgb)
    }

    @Test
    fun `rectangular navigation bar media card and floating ai orb coexist cleanly`() {
        val sampleMedia = MediaItemEntity(
            id = "ebook_card_1",
            title = "Square Ink Novel",
            author = "AKARI",
            synopsis = "E-book layout test",
            mediaType = MediaType.NOVEL,
            sourceId = "local",
            sourceName = "Local",
            coverUrl = "",
            inLibrary = true,
            unreadCount = 2,
        )

        composeRule.setContent {
            AkariTheme(customization = ThemeCustomization()) {
                androidx.compose.foundation.layout.Box {
                    androidx.compose.foundation.layout.Column {
                        MediaGridCard(item = sampleMedia, onClick = {})
                        AkariNavigationBar(
                            tabs = listOf(
                                AkariNavTab("Library", Icons.Filled.CollectionsBookmark, Icons.Outlined.CollectionsBookmark, "nav_library", true) {},
                                AkariNavTab("Updates", Icons.Filled.NewReleases, Icons.Outlined.NewReleases, "nav_updates", false) {},
                                AkariNavTab("History", Icons.Filled.History, Icons.Outlined.History, "nav_history", false) {},
                                AkariNavTab("Browse", Icons.Filled.Explore, Icons.Outlined.Explore, "nav_browse", false) {},
                                AkariNavTab("More", Icons.Filled.MoreHoriz, Icons.Outlined.MoreHoriz, "nav_more", false) {},
                            ),
                        )
                    }
                    FloatingAiOrbOverlay(visible = true, onOpenAiWorkspace = {})
                }
            }
        }
        composeRule.waitForIdle()

        composeRule.onNodeWithTag("media_card_ebook_card_1").assertIsDisplayed()
        composeRule.onNodeWithTag("nav_library").assertIsDisplayed()
        composeRule.onNodeWithTag("nav_more").assertIsDisplayed()
        composeRule.onNodeWithTag("floating_ai_orb").assertIsDisplayed()
    }
}
