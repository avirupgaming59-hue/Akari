package com.example

import android.content.Context
import androidx.compose.material3.MaterialTheme
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.unit.dp
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.data.local.AkariDatabase
import com.example.data.local.PreferencesRepository
import com.example.data.repository.AkariRepository
import com.example.data.storage.StorageAndSafManager
import com.example.ui.screens.SettingsGridHubScreen
import com.example.ui.theme.AkariTheme
import com.example.ui.theme.LocalAkariDesignTokens
import com.example.ui.theme.SquareEbookBorderBlack
import com.example.ui.viewmodel.MainViewModel
import com.example.universal.ContentType
import com.example.universal.DeclarativeParserSpec
import com.example.universal.EcosystemId
import com.example.universal.PackageFormat
import com.example.universal.UniversalExtensionManifest
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36], qualifiers = "w412dp-h915dp")
class AkariRepositoryAndUiTest {

    @get:Rule
    val composeRule = createComposeRule()

    private lateinit var context: Context
    private lateinit var db: AkariDatabase
    private lateinit var repository: AkariRepository

    @Before
    fun setUp() {
        context = ApplicationProvider.getApplicationContext()
        db = Room.inMemoryDatabaseBuilder(context, AkariDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        val prefs = PreferencesRepository(context)
        val storage = StorageAndSafManager(context)
        repository = AkariRepository(
            dao = db.akariDao(),
            preferences = prefs,
            storageManager = storage,
        )
    }

    @After
    fun tearDown() {
        db.close()
    }

    @Test
    fun databaseIntegritySeedBackupRestoreAndExtensionCircuitBreakerWork() = runBlocking {
        assertTrue(db.checkIntegrity())
        repository.seedIfNeeded()

        val initialLibrary = repository.libraryItems.first()
        assertTrue(initialLibrary.size >= 5)

        val manifest = UniversalExtensionManifest(
            id = "org.akari.test.circuit",
            name = "Circuit Test Adapter",
            version = "1.0.0",
            ecosystem = EcosystemId.WEB_API,
            contentTypes = listOf(ContentType.MANGA),
            packageFormat = PackageFormat.DECLARATIVE_JSON,
            permissions = listOf("INTERNET"),
            parserSpec = DeclarativeParserSpec(baseUrl = "https://example.org"),
        )
        repository.installExtension(manifest, approvePermissions = true)
        repeat(3) {
            repository.recordExtensionCrash(manifest.id, "HTTP 503 overload")
        }
        val crashed = repository.installedExtensions.first().first { it.manifest.id == manifest.id }
        assertTrue(crashed.circuitOpen)
        assertFalse(crashed.enabled)

        repository.recoverExtensionCircuit(manifest.id)
        val recovered = repository.installedExtensions.first().first { it.manifest.id == manifest.id }
        assertFalse(recovered.circuitOpen)
        assertTrue(recovered.enabled)

        val backupJson = repository.exportBackupJson(includeSettings = true, includeExtensions = true)
        val importRes = repository.importBackupJson(
            rawJson = backupJson,
            restoreLibrary = true,
            restoreSettings = true,
            restoreExtensions = true,
            conflictPolicy = "MERGE_NEWEST",
        )
        assertTrue(importRes.isSuccess)
        assertTrue(importRes.getOrThrow() >= 5)
    }

    @Test
    fun permanentSquareEbookThemeExposesExactWhiteBackgroundBlackBorderAndSharpCorners() {
        var capturedBg = Color.Transparent
        var capturedBorder = Color.Transparent
        var capturedRadius = 99.dp
        var capturedPreserveColor = false

        composeRule.setContent {
            AkariTheme {
                val tokens = LocalAkariDesignTokens.current
                capturedBg = MaterialTheme.colorScheme.background
                capturedBorder = tokens.borderColor
                capturedRadius = tokens.cornerRadius
                capturedPreserveColor = tokens.preserveArtworkColor
            }
        }
        composeRule.waitForIdle()

        assertEquals(Color.White, capturedBg)
        assertEquals(SquareEbookBorderBlack, capturedBorder)
        assertEquals(0.dp, capturedRadius)
        assertTrue(capturedPreserveColor)
    }

    @Test
    fun settingsGridHubSearchFiltersAndOpensCategory() {
        val mainVm = MainViewModel(
            appContext = context,
            repository = repository,
            storageManager = StorageAndSafManager(context),
            database = db,
        )
        var openedCategory: String? = null
        var openedCloudBackup = false

        composeRule.setContent {
            AkariTheme {
                SettingsGridHubScreen(
                    mainViewModel = mainVm,
                    onBack = {},
                    onOpenCategory = { openedCategory = it },
                    onOpenCloudBackup = { openedCloudBackup = true },
                    onOpenExtensionManager = {},
                    onOpenUniversalRepositories = {},
                )
            }
        }
        composeRule.waitForIdle()

        composeRule.onNodeWithTag("settings_tile_appearance").assertIsDisplayed()
        composeRule.onNodeWithTag("settings_tile_appearance").performClick()
        composeRule.waitForIdle()
        assertEquals("appearance", openedCategory)

        composeRule.onNodeWithTag("settings_search_input").performTextInput("Backup")
        composeRule.waitForIdle()

        composeRule.onNodeWithTag("settings_tile_backup_drive").assertIsDisplayed()
        composeRule.onNodeWithTag("settings_tile_backup_drive").performClick()
        composeRule.waitForIdle()

        assertTrue(openedCloudBackup)
    }
}
