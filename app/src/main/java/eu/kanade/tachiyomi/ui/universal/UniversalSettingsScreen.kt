package eu.kanade.tachiyomi.ui.universal

import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import eu.kanade.tachiyomi.source.universal.AkariSettingsValidator
import eu.kanade.tachiyomi.source.universal.AkariUniversalSettings
import eu.kanade.tachiyomi.source.universal.MangaReadingMode
import eu.kanade.tachiyomi.source.universal.NovelScrollMode
import mihon.app.di.appGraph
import mihon.core.navigation.LocalNavigator
import mihon.core.navigation.UniversalRepositoriesRoute
import tachiyomi.presentation.core.util.collectAsState

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun UniversalSettingsScreen() {
    val context = LocalContext.current
    val navigator = LocalNavigator.current
    val settingsPreference = remember { context.appGraph.akariUniversalPreferences.settings }
    val settings by settingsPreference.collectAsState()
    val onSettingsChange: (AkariUniversalSettings) -> Unit = { updated ->
        settingsPreference.set(AkariSettingsValidator.normalize(updated))
    }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        topBar = {
            TopAppBar(
                title = { Text("Universal Settings") },
                navigationIcon = {
                    TextButton(onClick = { navigator.pop() }) { Text("Back") }
                },
                actions = {
                    TextButton(onClick = { navigator.push(UniversalRepositoriesRoute) }) {
                        Text("Repositories")
                    }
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
                        onSettingsChange(settings.copy(manga = settings.manga.copy(
                            readingMode = if (enabled) MangaReadingMode.CONTINUOUS_VERTICAL else MangaReadingMode.PAGED,
                        )))
                    },
                )
                SettingSwitch("Dual-page mode", settings.manga.dualPage) {
                    onSettingsChange(settings.copy(manga = settings.manga.copy(dualPage = it)))
                }
                SettingSwitch("Crop page borders", settings.manga.cropBorders) {
                    onSettingsChange(settings.copy(manga = settings.manga.copy(cropBorders = it)))
                }
                SettingSwitch("Keep screen on while reading", settings.manga.keepScreenOn) {
                    onSettingsChange(settings.copy(manga = settings.manga.copy(keepScreenOn = it)))
                }
            }
            item { HorizontalDivider() }
            item {
                SectionTitle("Novel & Light Novel Reader")
                SettingSwitch(
                    "Continuous scrolling",
                    settings.novel.scrollMode == NovelScrollMode.CONTINUOUS,
                ) {
                    onSettingsChange(settings.copy(novel = settings.novel.copy(
                        scrollMode = if (it) NovelScrollMode.CONTINUOUS else NovelScrollMode.PAGED,
                    )))
                }
                SettingSwitch("Justify text", settings.novel.textAlignmentJustified) {
                    onSettingsChange(settings.copy(novel = settings.novel.copy(textAlignmentJustified = it)))
                }
                Text("Font size: ${settings.novel.fontSizeSp} sp", modifier = Modifier.padding(horizontal = 20.dp, vertical = 4.dp))
                Slider(
                    value = settings.novel.fontSizeSp.toFloat(),
                    onValueChange = {
                        onSettingsChange(AkariSettingsValidator.normalize(
                            settings.copy(novel = settings.novel.copy(fontSizeSp = it.toInt())),
                        ))
                    },
                    valueRange = 10f..48f,
                    modifier = Modifier.padding(horizontal = 16.dp),
                )
            }
            item { HorizontalDivider() }
            item {
                SectionTitle("Anime & Video Player")
                SettingSwitch("Auto-play next episode", settings.video.autoPlayNextEpisode) {
                    onSettingsChange(settings.copy(video = settings.video.copy(autoPlayNextEpisode = it)))
                }
                SettingSwitch("Enable subtitles", settings.video.subtitlesEnabled) {
                    onSettingsChange(settings.copy(video = settings.video.copy(subtitlesEnabled = it)))
                }
                SettingSwitch("Remember playback position", settings.video.rememberPlaybackPosition) {
                    onSettingsChange(settings.copy(video = settings.video.copy(rememberPlaybackPosition = it)))
                }
                Text(
                    "Default playback speed: ${"%.2f".format(settings.video.defaultPlaybackSpeed)}×",
                    modifier = Modifier.padding(horizontal = 20.dp, vertical = 4.dp),
                )
                Slider(
                    value = settings.video.defaultPlaybackSpeed,
                    onValueChange = {
                        onSettingsChange(AkariSettingsValidator.normalize(
                            settings.copy(video = settings.video.copy(defaultPlaybackSpeed = it)),
                        ))
                    },
                    valueRange = 0.25f..3f,
                    modifier = Modifier.padding(horizontal = 16.dp),
                )
            }
            item { HorizontalDivider() }
            item {
                SectionTitle("Universal Extensions")
                SettingSwitch("Show incompatible extensions", settings.extensions.showIncompatibleExtensions) {
                    onSettingsChange(settings.copy(extensions = settings.extensions.copy(showIncompatibleExtensions = it)))
                }
                SettingSwitch("Check repositories for updates on launch", settings.extensions.checkRepositoryUpdatesOnLaunch) {
                    onSettingsChange(settings.copy(extensions = settings.extensions.copy(checkRepositoryUpdatesOnLaunch = it)))
                }
                SettingSwitch("Automatically update extensions", settings.extensions.autoUpdateExtensions) {
                    onSettingsChange(settings.copy(extensions = settings.extensions.copy(autoUpdateExtensions = it)))
                }
                TextButton(onClick = { navigator.push(UniversalRepositoriesRoute) }) {
                    Text("Manage repositories")
                }
                Text(
                    "Repositories start disabled. Trust is a separate, explicit action. Third-party code execution and adult content remain disabled.",
                    modifier = Modifier.padding(horizontal = 20.dp, vertical = 12.dp),
                )
            }
        }
    }
}

@Composable
private fun SectionTitle(title: String) {
    Text(title, modifier = Modifier.padding(start = 20.dp, top = 16.dp, end = 20.dp, bottom = 4.dp))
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
