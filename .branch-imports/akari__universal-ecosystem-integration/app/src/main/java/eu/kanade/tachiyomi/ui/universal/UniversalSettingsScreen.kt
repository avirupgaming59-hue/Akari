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
                Text(
                    "Use Mihon's existing reader settings. Akari's separate manga settings are not connected to the reader.",
                    modifier = Modifier.padding(horizontal = 20.dp, vertical = 8.dp),
                )
            }
            item { HorizontalDivider() }
            item {
                SectionTitle("Novel & Light Novel Reader")
                Text(
                    "Not available: Akari does not yet include a novel import or reading runtime.",
                    modifier = Modifier.padding(horizontal = 20.dp, vertical = 8.dp),
                )
            }
            item { HorizontalDivider() }
            item {
                SectionTitle("Anime & Video Player")
                Text(
                    "Not available: Akari does not yet include an anime catalogue or video playback runtime.",
                    modifier = Modifier.padding(horizontal = 20.dp, vertical = 8.dp),
                )
            }
            item { HorizontalDivider() }
            item {
                SectionTitle("Universal Extensions")
                SettingSwitch("Show entries without an adapter match", settings.extensions.showIncompatibleExtensions) {
                    onSettingsChange(
                        settings.copy(extensions = settings.extensions.copy(showIncompatibleExtensions = it)),
                    )
                }
                TextButton(onClick = { navigator.push(UniversalRepositoriesRoute) }) {
                    Text("Manage repositories")
                }
                Text(
                    "Repository synchronization is manual. Foreign catalogue entries do not execute; native Mihon APK trust remains separate.",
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
