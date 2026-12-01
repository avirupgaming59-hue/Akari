package com.akari.reader

import android.content.Context
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasScrollToNodeAction
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performScrollToNode
import androidx.test.core.app.ApplicationProvider
import com.akari.reader.core.model.MediaType
import com.akari.reader.core.model.ThemeCustomization
import com.akari.reader.core.model.ThemeMode
import com.akari.reader.data.local.MediaItemEntity
import com.akari.reader.localization.AkariStrings
import com.akari.reader.ui.components.MediaGridCard
import com.akari.reader.ui.screens.BackupRestoreScreen
import com.akari.reader.ui.theme.AkariTheme
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [30, 35])
class Api30And35CompatibilityTest {

    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun `media card and backup screen render properly across Android 11 API 30 and Android 15 API 35`() {
        val sampleItem = MediaItemEntity(
            id = "compat_manga_1",
            title = "আকারি টেস্ট মাঙ্গা",
            author = "AKARI",
            synopsis = "Compatibility check",
            mediaType = MediaType.MANGA,
            sourceId = "local",
            sourceName = "Local Device",
            coverUrl = "",
            inLibrary = true,
            unreadCount = 3,
        )

        composeRule.setContent {
            AkariTheme(
                customization = ThemeCustomization(themeMode = ThemeMode.DARK),
            ) {
                MediaGridCard(item = sampleItem, onClick = {})
            }
        }
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("media_card_compat_manga_1").assertIsDisplayed()
        composeRule.onNodeWithText("আকারি টেস্ট মাঙ্গা").assertIsDisplayed()
    }

    @Test
    fun `encrypted backup screen displays export and restore controls cleanly`() {
        composeRule.setContent {
            AkariTheme(customization = ThemeCustomization()) {
                BackupRestoreScreen(
                    isBusy = false,
                    lastStatusMessage = "Ready",
                    onExportEncryptedBackup = { _, _ -> },
                    onRestoreEncryptedBackup = { _, _ -> },
                    onBack = {},
                )
            }
        }
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("backup_export_passphrase").assertIsDisplayed()
        composeRule.onNode(hasScrollToNodeAction()).performScrollToNode(hasTestTag("backup_export_button"))
        composeRule.onNodeWithTag("backup_export_button").assertIsDisplayed()
        composeRule.onNode(hasScrollToNodeAction()).performScrollToNode(hasTestTag("backup_restore_passphrase"))
        composeRule.onNodeWithTag("backup_restore_passphrase").assertIsDisplayed()
        composeRule.onNode(hasScrollToNodeAction()).performScrollToNode(hasTestTag("backup_restore_button"))
        composeRule.onNodeWithTag("backup_restore_button").assertIsDisplayed()
    }

    @Test
    fun `localization resolves bn ja and en across API 30 and API 35`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        assertEquals("AKARI", context.getString(R.string.app_name))
        assertEquals("লাইব্রেরি", AkariStrings.resolve("bn", emptyMap()).navLibrary)
        assertEquals("ライブラリ", AkariStrings.resolve("ja", emptyMap()).navLibrary)
        assertEquals("Library", AkariStrings.resolve("en", emptyMap()).navLibrary)
    }
}
