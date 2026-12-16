package com.example.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.HelpOutline
import androidx.compose.material.icons.rounded.Backup
import androidx.compose.material.icons.rounded.CloudOff
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.Extension
import androidx.compose.material.icons.rounded.Hub
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Label
import androidx.compose.material.icons.rounded.QueryStats
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Storefront
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.ui.viewmodel.MainViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MoreScreen(
    mainViewModel: MainViewModel,
    onOpenDownloadQueue: () -> Unit,
    onOpenCategories: () -> Unit,
    onOpenStats: () -> Unit,
    onOpenSettings: () -> Unit,
    onOpenCloudBackup: () -> Unit,
    onOpenExtensionManager: () -> Unit,
    onOpenUniversalRepositories: () -> Unit,
    onOpenUniversalSettings: () -> Unit,
    onOpenExtensionStores: () -> Unit,
    onOpenOnboarding: () -> Unit,
    onOpenAbout: () -> Unit,
) {
    val prefs by mainViewModel.preferences.collectAsStateWithLifecycle()
    val downloads by mainViewModel.downloadQueue.collectAsStateWithLifecycle()

    Scaffold(
        topBar = {
            TopAppBar(title = { Text(stringResource(R.string.tab_more)) })
        },
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            contentPadding = PaddingValues(bottom = 24.dp),
        ) {
            item {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 8.dp),
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(132.dp),
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.img_akari_hero),
                            contentDescription = "AKARI header illustration",
                            modifier = Modifier
                                .fillMaxSize()
                                .clip(MaterialTheme.shapes.medium),
                            contentScale = ContentScale.Crop,
                        )
                    }
                    Column(modifier = Modifier.padding(14.dp)) {
                        Text(
                            text = stringResource(R.string.app_name),
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                        )
                        Text(
                            text = stringResource(R.string.app_tagline),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }

            item {
                MoreToggleRow(
                    icon = Icons.Rounded.CloudOff,
                    title = stringResource(R.string.more_downloaded_only),
                    subtitle = stringResource(R.string.more_downloaded_only_desc),
                    checked = prefs.downloadedOnlyMode,
                    testTag = "more_downloaded_only_switch",
                    onCheckedChange = mainViewModel::setDownloadedOnlyMode,
                )
                MoreToggleRow(
                    icon = Icons.Rounded.VisibilityOff,
                    title = stringResource(R.string.more_incognito_mode),
                    subtitle = stringResource(R.string.more_incognito_mode_desc),
                    checked = prefs.incognitoMode,
                    testTag = "more_incognito_switch",
                    onCheckedChange = mainViewModel::setIncognitoMode,
                )
                HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))
            }

            item {
                val activeCount = downloads.count { it.status.name == "QUEUED" || it.status.name == "DOWNLOADING" }
                MoreActionRow(
                    icon = Icons.Rounded.Download,
                    title = stringResource(R.string.more_download_queue),
                    subtitle = if (activeCount > 0) "$activeCount active download(s)" else "Manage offline chapters",
                    testTag = "more_download_queue",
                    onClick = onOpenDownloadQueue,
                )
                MoreActionRow(
                    icon = Icons.Rounded.Label,
                    title = stringResource(R.string.more_categories),
                    subtitle = "Organize library tabs and order",
                    testTag = "more_categories",
                    onClick = onOpenCategories,
                )
                MoreActionRow(
                    icon = Icons.Rounded.QueryStats,
                    title = stringResource(R.string.more_stats),
                    subtitle = "Chapters read, completion & reading duration",
                    testTag = "more_stats",
                    onClick = onOpenStats,
                )
                HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))
            }

            item {
                Text(
                    text = "AKARI Universal Hub",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.padding(horizontal = 20.dp, vertical = 6.dp),
                )
                MoreActionRow(
                    icon = Icons.Rounded.Extension,
                    title = "Extension Manager & Builder",
                    subtitle = "33 ecosystems, permissions, crash recovery & builder",
                    testTag = "more_extension_manager",
                    onClick = onOpenExtensionManager,
                )
                MoreActionRow(
                    icon = Icons.Rounded.Hub,
                    title = stringResource(R.string.more_universal_hub),
                    subtitle = "Signed HTTPS repositories & metadata catalogues",
                    testTag = "more_universal_repositories",
                    onClick = onOpenUniversalRepositories,
                )
                MoreActionRow(
                    icon = Icons.Rounded.Tune,
                    title = stringResource(R.string.more_universal_settings),
                    subtitle = "Ecosystem compatibility & media runtime boundaries",
                    testTag = "more_universal_settings",
                    onClick = onOpenUniversalSettings,
                )
                MoreActionRow(
                    icon = Icons.Rounded.Storefront,
                    title = "Native Mihon Extension Stores",
                    subtitle = "Manage connected Mihon index endpoints",
                    testTag = "more_extension_stores",
                    onClick = onOpenExtensionStores,
                )
                HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))
            }

            item {
                MoreActionRow(
                    icon = Icons.Rounded.Backup,
                    title = stringResource(R.string.more_data_backup),
                    subtitle = "Google Drive 15 GB, Living Master & AES-256 SAF backup",
                    testTag = "more_cloud_backup",
                    onClick = onOpenCloudBackup,
                )
                MoreActionRow(
                    icon = Icons.Rounded.Settings,
                    title = stringResource(R.string.more_settings),
                    subtitle = "5-column settings grid, themes, readers & security",
                    testTag = "more_settings",
                    onClick = onOpenSettings,
                )
                MoreActionRow(
                    icon = Icons.AutoMirrored.Rounded.HelpOutline,
                    title = stringResource(R.string.more_onboarding),
                    subtitle = "Replay welcome setup & trust overview",
                    testTag = "more_onboarding",
                    onClick = onOpenOnboarding,
                )
                MoreActionRow(
                    icon = Icons.Rounded.Info,
                    title = stringResource(R.string.more_about),
                    subtitle = "Version, Apache-2.0 attribution & licenses",
                    testTag = "more_about",
                    onClick = onOpenAbout,
                )
            }
        }
    }
}

@Composable
private fun MoreToggleRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    checked: Boolean,
    testTag: String,
    onCheckedChange: (Boolean) -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onCheckedChange(!checked) }
            .padding(horizontal = 20.dp, vertical = 12.dp)
            .testTag(testTag),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
        Column(modifier = Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.bodyLarge)
            Text(
                subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        Switch(checked = checked, onCheckedChange = onCheckedChange)
    }
}

@Composable
private fun MoreActionRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    testTag: String,
    onClick: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 20.dp, vertical = 14.dp)
            .testTag(testTag),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
        Column(modifier = Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.bodyLarge)
            Text(
                subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}
