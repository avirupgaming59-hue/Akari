package eu.kanade.tachiyomi.ui.universal

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import eu.kanade.tachiyomi.source.universal.AkariSettingsValidator
import eu.kanade.tachiyomi.source.universal.AkariUniversalSettings
import eu.kanade.tachiyomi.source.universal.MangaReadingMode
import eu.kanade.tachiyomi.source.universal.NovelScrollMode

/**
 * Shared settings surface for Akari's manga, novel, video, and extension systems.
 * The app navigation graph must expose this composable as the Universal Settings entry.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun UniversalSettingsScreen(
    settings: AkariUniversalSettings,
    onSettingsChange: (AkariUniversalSettings) -> Unit,
    onNavigateUp: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = {
            TopAppBar(
                title = { Text("Universal Settings") },
                navigationIcon = {
                    TextButton(onClick = onNavigateUp) { Text("Back") }
                },
            )
        },
    ) { contentPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(contentPadding),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            item {
                SectionTitle("Manga & Comic Reader")
                SettingSwitch(
                    title = "Continuous vertical reading",
                    checked = settings.manga.readingMode == MangaReadingMode.CONTINUOUS_VERTICAL,
                    onCheckedChange = { enabled ->
                        onSettingsChange(
                            settings.copy(
                                manga = settings.manga.copy(
                                    readingMode = if (enabled) MangaReadingMode.CONTINUOUS_VERTICAL else MangaReadingMode.PAGED,
                                ),
                            ),
                        )
                    },
                )
                SettingSwitch(
                    title = "Dual-page mode",
                    checked = settings.manga.dualPage,
                    onCheckedChange = { enabled ->
                        onSettingsChange(settings.copy(manga = settings.manga.copy(dualPage = enabled)))
                    },
                )
                SettingSwitch(
                    title = "Crop page borders",
                    checked = settings.manga.cropBorders,
                    onCheckedChange = { enabled ->
                        onSettingsChange(settings.copy(manga = settings.manga.copy(cropBorders = enabled)))
                    },
                )
                SettingSwitch(
                    title = "Keep screen on while reading",
                    checked = settings.manga.keepScreenOn,
                    onCheckedChange = { enabled ->
                        onSettingsChange(settings.copy(manga = settings.manga.copy(keepScreenOn = enabled)))
                    },
                )
            }

            item { HorizontalDivider() }

            item {
                SectionTitle("Novel & Light Novel Reader")
                SettingSwitch(
                    title = "Continuous scrolling",
                    checked = settings.novel.scrollMode == NovelScrollMode.CONTINUOUS,
                    onCheckedChange = { enabled ->
                        onSettingsChange(
                            settings.copy(
                                novel = settings.novel.copy(
                                    scrollMode = if (enabled) NovelScrollMode.CONTINUOUS else NovelScrollMode.PAGED,
                                ),
                            ),
                        )
                    },
                )
                SettingSwitch(
                    title = "Justify text",
                    checked = settings.novel.textAlignmentJustified,
                    onCheckedChange = { enabled ->
                        onSettingsChange(settings.copy(novel = settings.novel.copy(textAlignmentJustified = enabled)))
                    },
                )
                Text("Font size: ${settings.novel.fontSizeSp} sp", modifier = Modifier.padding(horizontal = 20.dp, vertical = 4.dp))
                Slider(
                    value = settings.novel.fontSizeSp.toFloat(),
                    onValueChange = { value ->
                        onSettingsChange(
                            AkariSettingsValidator.normalize(
                                settings.copy(novel = settings.novel.copy(fontSizeSp = value.toInt())),
                            ),
                        )
                    },
                    valueRange = 10f..48f,
                    modifier = Modifier.padding(horizontal = 16.dp),
                )
            }

            item { HorizontalDivider() }

            item {
                SectionTitle("Anime & Video Player")
                SettingSwitch(
                    title = "Auto-play next episode",
                    checked = settings.video.autoPlayNextEpisode,
                    onCheckedChange = { enabled ->
                        onSettingsChange(settings.copy(video = settings.video.copy(autoPlayNextEpisode = enabled)))
                    },
                )
                SettingSwitch(
                    title = "Enable subtitles",
                    checked = settings.video.subtitlesEnabled,
                    onCheckedChange = { enabled ->
                        onSettingsChange(settings.copy(video = settings.video.copy(subtitlesEnabled = enabled)))
                    },
                )
                SettingSwitch(
                    title = "Remember playback position",
                    checked = settings.video.rememberPlaybackPosition,
                    onCheckedChange = { enabled ->
                        onSettingsChange(settings.copy(video = settings.video.copy(rememberPlaybackPosition = enabled)))
                    },
                )
                Text("Default playback speed: ${"%.2f".format(settings.video.defaultPlaybackSpeed)}×", modifier = Modifier.padding(horizontal = 20.dp, vertical = 4.dp))
                Slider(
                    value = settings.video.defaultPlaybackSpeed,
                    onValueChange = { value ->
                        onSettingsChange(
                            AkariSettingsValidator.normalize(
                                settings.copy(video = settings.video.copy(defaultPlaybackSpeed = value)),
                            ),
                        )
                    },
                    valueRange = 0.25f..3f,
                    modifier = Modifier.padding(horizontal = 16.dp),
                )
            }

            item { HorizontalDivider() }

            item {
                SectionTitle("Universal Extensions & Repositories")
                SettingSwitch(
                    title = "Show incompatible extensions",
                    checked = settings.extensions.showIncompatibleExtensions,
                    onCheckedChange = { enabled ->
                        onSettingsChange(settings.copy(extensions = settings.extensions.copy(showIncompatibleExtensions = enabled)))
                    },
                )
                SettingSwitch(
                    title = "Check repositories for updates on launch",
                    checked = settings.extensions.checkRepositoryUpdatesOnLaunch,
                    onCheckedChange = { enabled ->
                        onSettingsChange(settings.copy(extensions = settings.extensions.copy(checkRepositoryUpdatesOnLaunch = enabled)))
                    },
                )
                SettingSwitch(
                    title = "Automatically update extensions",
                    checked = settings.extensions.autoUpdateExtensions,
                    onCheckedChange = { enabled ->
                        onSettingsChange(settings.copy(extensions = settings.extensions.copy(autoUpdateExtensions = enabled)))
                    },
                )
                Text(
                    "Repositories require explicit trust. Imported settings cannot enable third-party code execution or adult content.",
                    modifier = Modifier.padding(horizontal = 20.dp, vertical = 12.dp),
                )
            }
        }
    }
}

@Composable
private fun SectionTitle(title: String) {
    Text(
        text = title,
        modifier = Modifier.padding(start = 20.dp, top = 16.dp, end = 20.dp, bottom = 4.dp),
    )
}

@Composable
private fun SettingSwitch(
    title: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 6.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(title, modifier = Modifier.weight(1f))
        Switch(checked = checked, onCheckedChange = onCheckedChange)
    }
}
