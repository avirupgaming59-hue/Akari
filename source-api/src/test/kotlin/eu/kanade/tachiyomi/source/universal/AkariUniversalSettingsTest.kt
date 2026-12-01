package eu.kanade.tachiyomi.source.universal

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

class AkariUniversalSettingsTest {

    @Test
    fun normalizesReaderValuesToSafeBounds() {
        val normalized = AkariSettingsValidator.normalize(
            AkariUniversalSettings(
                manga = MangaReaderSettings(preloadPages = 500),
                novel = NovelReaderSettings(
                    fontSizeSp = 200,
                    lineSpacingPercent = 10,
                    paragraphSpacingDp = 500,
                    horizontalMarginDp = -5,
                    verticalMarginDp = 500,
                ),
                video = VideoPlayerSettings(
                    defaultPlaybackSpeed = 20f,
                    skipOpeningSeconds = 9999,
                    skipEndingSeconds = -1,
                ),
            ),
        )

        assertEquals(10, normalized.manga.preloadPages)
        assertEquals(48, normalized.novel.fontSizeSp)
        assertEquals(80, normalized.novel.lineSpacingPercent)
        assertEquals(48, normalized.novel.paragraphSpacingDp)
        assertEquals(0, normalized.novel.horizontalMarginDp)
        assertEquals(64, normalized.novel.verticalMarginDp)
        assertEquals(3f, normalized.video.defaultPlaybackSpeed)
        assertEquals(600, normalized.video.skipOpeningSeconds)
        assertEquals(0, normalized.video.skipEndingSeconds)
    }

    @Test
    fun importedSettingsCannotDisableSafetyDefaults() {
        val normalized = AkariSettingsValidator.normalize(
            AkariUniversalSettings(
                extensions = UniversalExtensionSettings(
                    allowUnverifiedRepositories = true,
                    requireExplicitRepositoryTrust = false,
                    allowThirdPartyCodeExecution = true,
                    safeContentFilterEnabled = false,
                    showAdultContent = true,
                ),
            ),
        )

        assertFalse(normalized.extensions.allowUnverifiedRepositories)
        assertTrue(normalized.extensions.requireExplicitRepositoryTrust)
        assertFalse(normalized.extensions.allowThirdPartyCodeExecution)
        assertTrue(normalized.extensions.safeContentFilterEnabled)
        assertFalse(normalized.extensions.showAdultContent)
    }
}
