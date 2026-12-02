package com.example.akari.ui.screens.more

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Label
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.BarChart
import androidx.compose.material.icons.rounded.CloudOff
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.VisibilityOff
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.akari.data.repository.AkariRepository
import com.example.akari.ui.screens.ai.EInkBadge
import com.example.akari.ui.screens.ai.EInkButton
import com.example.akari.ui.screens.ai.EInkCard
import com.example.akari.ui.screens.ai.EInkOutlinedButton

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MoreScreen(
    repository: AkariRepository,
    onOpenDownloadQueue: () -> Unit,
    onOpenCategories: () -> Unit,
    onOpenStatistics: () -> Unit,
    onOpenSettings: () -> Unit,
    onOpenAbout: () -> Unit,
    onOpenAiWorkspace: () -> Unit,
    onOpenAiSpecialists: () -> Unit,
    onOpenAiDiagnostics: () -> Unit,
) {
    val downloadedOnly by repository.preferences.downloadedOnly.collectAsStateWithLifecycle()
    val incognitoMode by repository.preferences.incognitoMode.collectAsStateWithLifecycle()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("More", fontWeight = FontWeight.Bold) },
            )
        },
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 16.dp),
            contentPadding = PaddingValues(vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            item {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Rounded.CloudOff, contentDescription = null)
                        Column {
                            Text("Downloaded only", style = MaterialTheme.typography.titleMedium)
                            Text("Filter library & updates to downloaded chapters", style = MaterialTheme.typography.bodySmall)
                        }
                    }
                    Switch(
                        checked = downloadedOnly,
                        onCheckedChange = repository.preferences::setDownloadedOnly,
                    )
                }
            }
            item {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Rounded.VisibilityOff, contentDescription = null)
                        Column {
                            Text("Incognito mode", style = MaterialTheme.typography.titleMedium)
                            Text("Pause reading history updates", style = MaterialTheme.typography.bodySmall)
                        }
                    }
                    Switch(
                        checked = incognitoMode,
                        onCheckedChange = repository.preferences::setIncognitoMode,
                    )
                }
            }

            item { HorizontalDivider() }

            // AKARI AI Workspace E-Ink Entry Card
            item {
                EInkCard(modifier = Modifier.testTag("more_ai_workspace_card")) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Rounded.AutoAwesome, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                            Text("AKARI AI SYSTEM", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        }
                        EInkBadge(text = "19 SPECIALISTS", highlighted = true)
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        "Shared Low-RAM coordinator, Manga/Novel/Anime/OCR/Translation, W2E, Knowledge RAG, Security Audit & Self-Tests. Voice AI disabled.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                        EInkButton(
                            text = "AI Workspace",
                            onClick = onOpenAiWorkspace,
                            modifier = Modifier.weight(1f).testTag("more_open_ai_workspace_btn"),
                        )
                        EInkOutlinedButton(
                            text = "Specialists",
                            onClick = onOpenAiSpecialists,
                            modifier = Modifier.weight(1f).testTag("more_open_ai_specialists_btn"),
                        )
                        EInkOutlinedButton(
                            text = "Self-Test",
                            onClick = onOpenAiDiagnostics,
                            modifier = Modifier.weight(1f).testTag("more_open_ai_selftest_btn"),
                        )
                    }
                }
            }

            item { HorizontalDivider() }

            item { MoreNavRow(Icons.Rounded.Download, "Download queue", "Manage queued & active chapter downloads", onOpenDownloadQueue) }
            item { MoreNavRow(Icons.AutoMirrored.Rounded.Label, "Categories", "Create, rename, and organize library tabs", onOpenCategories) }
            item { MoreNavRow(Icons.Rounded.BarChart, "Statistics", "Reading counts, chapters & tracker summary", onOpenStatistics) }
            item { MoreNavRow(Icons.Rounded.Settings, "Settings", "Appearance, library, reader, backup & AI preferences", onOpenSettings) }
            item { MoreNavRow(Icons.Rounded.Info, "About", "AKARI version & architecture policy", onOpenAbout) }
        }
    }
}

@Composable
private fun MoreNavRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    onClick: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(vertical = 10.dp),
        horizontalArrangement = Arrangement.spacedBy(14.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
        Column(modifier = Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.titleMedium)
            Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}
