package com.akari.reader.ui.screens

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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Extension
import androidx.compose.material.icons.filled.FileOpen
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import com.akari.reader.core.model.MediaType
import com.akari.reader.data.local.EcosystemSourceEntity
import com.akari.reader.data.local.ExtensionManifestEntity
import com.akari.reader.localization.LocalAkariStrings
import com.akari.reader.ui.components.MediaGridCard
import com.akari.reader.ui.components.akariButtonColors
import com.akari.reader.ui.components.akariCardBorder
import com.akari.reader.ui.components.akariFlatElevation
import com.akari.reader.ui.theme.AkariDesignContract
import com.akari.reader.ui.theme.LocalAkariDesignTokens
import com.akari.reader.ui.viewmodel.BrowseState

@Composable
fun BrowseScreen(
    state: BrowseState,
    installedExtensions: List<ExtensionManifestEntity>,
    ecosystemSources: List<EcosystemSourceEntity>,
    onSelectType: (MediaType) -> Unit,
    onSelectEcosystemSource: (EcosystemSourceEntity?) -> Unit,
    onQueryChange: (String) -> Unit,
    onSearch: () -> Unit,
    onMediaClick: (String) -> Unit,
    onImportLocalFile: () -> Unit,
    onOpenExtensions: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val strings = LocalAkariStrings.current
    val tokens = LocalAkariDesignTokens.current
    val liveSearchableSources = ecosystemSources.filter {
        it.ecosystemId in setOf("suwayomi", "sumidoku", "moku", "legado")
    }

    LaunchedEffect(Unit) {
        if (state.results.isEmpty() && !state.isLoading && state.errorMessage == null) {
            onSearch()
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
    ) {
        Spacer(modifier = Modifier.height(12.dp))
        Row(
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.fillMaxWidth(),
        ) {
            Text(
                text = strings.navBrowse,
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold,
            )
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(
                    onClick = onImportLocalFile,
                    modifier = Modifier.testTag("browse_import_button"),
                ) {
                    Icon(Icons.Filled.FileOpen, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.size(4.dp))
                    Text(strings.importLocal)
                }
                IconButton(
                    onClick = onOpenExtensions,
                    modifier = Modifier.testTag("browse_extensions_button"),
                ) {
                    Icon(Icons.Filled.Extension, contentDescription = strings.extensions)
                }
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            item {
                FilterChip(
                    selected = state.selectedEcosystemSourceId == null && state.selectedType == MediaType.MANGA,
                    onClick = { onSelectType(MediaType.MANGA) },
                    label = { Text("${strings.manga} • MangaDex") },
                    modifier = Modifier.testTag("browse_tab_manga"),
                )
            }
            item {
                FilterChip(
                    selected = state.selectedEcosystemSourceId == null && state.selectedType == MediaType.NOVEL,
                    onClick = { onSelectType(MediaType.NOVEL) },
                    label = { Text("${strings.novels} • Gutendex") },
                    modifier = Modifier.testTag("browse_tab_novels"),
                )
            }
            item {
                FilterChip(
                    selected = state.selectedEcosystemSourceId == null && state.selectedType == MediaType.ANIME,
                    onClick = { onSelectType(MediaType.ANIME) },
                    label = { Text("${strings.anime} • AniList") },
                    modifier = Modifier.testTag("browse_tab_anime"),
                )
            }
            items(liveSearchableSources, key = { it.id }) { ecoSrc ->
                FilterChip(
                    selected = state.selectedEcosystemSourceId == ecoSrc.id,
                    onClick = { onSelectEcosystemSource(ecoSrc) },
                    label = { Text("${ecoSrc.ecosystemId.replaceFirstChar { it.uppercase() }} • ${ecoSrc.name}") },
                )
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.fillMaxWidth(),
        ) {
            OutlinedTextField(
                value = state.query,
                onValueChange = onQueryChange,
                singleLine = true,
                placeholder = { Text(strings.searchHint) },
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                keyboardActions = KeyboardActions(onSearch = { onSearch() }),
                shape = AkariDesignContract.SquareContainerShape,
                modifier = Modifier
                    .weight(1f)
                    .testTag("browse_search_input"),
            )
            Button(
                onClick = onSearch,
                colors = akariButtonColors(),
                shape = AkariDesignContract.SquareContainerShape,
                modifier = Modifier.testTag("browse_search_button"),
            ) {
                Icon(Icons.Filled.Search, contentDescription = "Search")
            }
        }

        Text(
            text = "${installedExtensions.size} built-in/manifest + ${ecosystemSources.size} ecosystem source(s) active",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(vertical = 6.dp),
        )

        when {
            state.isLoading -> {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier.fillMaxSize(),
                ) {
                    CircularProgressIndicator()
                }
            }
            state.errorMessage != null && state.results.isEmpty() -> {
                Card(
                    shape = AkariDesignContract.SquareContainerShape,
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.errorContainer,
                    ),
                    border = akariCardBorder(MaterialTheme.colorScheme.error),
                    elevation = akariFlatElevation(),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.padding(16.dp),
                    ) {
                        Text(
                            text = state.errorMessage,
                            color = MaterialTheme.colorScheme.onErrorContainer,
                            style = MaterialTheme.typography.bodyLarge,
                        )
                        Button(onClick = onSearch) {
                            Text("Retry")
                        }
                    }
                }
            }
            else -> {
                LazyVerticalGrid(
                    columns = GridCells.Adaptive(minSize = 148.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    contentPadding = PaddingValues(bottom = 100.dp),
                    modifier = Modifier.fillMaxSize(),
                ) {
                    items(state.results, key = { it.id }) { item ->
                        MediaGridCard(
                            item = item,
                            onClick = { onMediaClick(item.id) },
                        )
                    }
                }
            }
        }
    }
}
