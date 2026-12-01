package com.akari.reader.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Category
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.FileOpen
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Sort
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.akari.reader.R
import com.akari.reader.core.model.LibrarySort
import com.akari.reader.core.model.MediaType
import com.akari.reader.data.local.LibraryCategoryEntity
import com.akari.reader.data.local.MediaItemEntity
import com.akari.reader.localization.LocalAkariStrings
import com.akari.reader.ui.components.MediaGridCard
import com.akari.reader.ui.components.akariButtonColors
import com.akari.reader.ui.components.akariCardBorder
import com.akari.reader.ui.components.akariCardColors
import com.akari.reader.ui.components.akariFlatElevation
import com.akari.reader.ui.theme.AkariDesignContract
import com.akari.reader.ui.theme.LocalAkariDesignTokens

@Composable
fun LibraryScreen(
    items: List<MediaItemEntity>,
    categories: List<LibraryCategoryEntity> = emptyList(),
    onCreateCategory: (String) -> Unit = {},
    onDeleteCategory: (String) -> Unit = {},
    onMediaClick: (String) -> Unit,
    onNavigateBrowse: () -> Unit,
    onImportLocalFile: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val strings = LocalAkariStrings.current
    val tokens = LocalAkariDesignTokens.current
    var selectedType by remember { mutableStateOf<MediaType?>(null) }
    var selectedCategory by remember { mutableStateOf<String?>(null) }
    var favoritesOnly by remember { mutableStateOf(false) }
    var unreadOnly by remember { mutableStateOf(false) }
    var sortMode by remember { mutableStateOf(LibrarySort.LAST_READ) }
    var showSortMenu by remember { mutableStateOf(false) }
    var showManageCategories by remember { mutableStateOf(false) }
    var searchQuery by remember { mutableStateOf("") }

    val filtered = remember(items, selectedType, selectedCategory, favoritesOnly, unreadOnly, sortMode, searchQuery) {
        val base = items.filter { item ->
            val cats = item.categoriesCsv.split(",").map { it.trim() }.filter { it.isNotBlank() }
                .ifEmpty { listOf(item.category) }
            (selectedType == null || item.mediaType == selectedType) &&
                (selectedCategory == null || selectedCategory in cats) &&
                (!favoritesOnly || item.isFavorite) &&
                (!unreadOnly || item.unreadCount > 0) &&
                (
                    searchQuery.isBlank() ||
                        item.title.contains(searchQuery, ignoreCase = true) ||
                        item.author.contains(searchQuery, ignoreCase = true)
                    )
        }
        when (sortMode) {
            LibrarySort.LAST_READ -> base.sortedByDescending { it.lastReadAt }
            LibrarySort.ALPHABETICAL -> base.sortedBy { it.title.lowercase() }
            LibrarySort.UNREAD_COUNT -> base.sortedByDescending { it.unreadCount }
            LibrarySort.DATE_ADDED -> base.sortedByDescending { it.addedAt }
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(tokens.colors.appBackground)
            .padding(horizontal = 16.dp),
    ) {
        Spacer(modifier = Modifier.height(12.dp))
        Row(
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.fillMaxWidth(),
        ) {
            Text(
                text = strings.navLibrary,
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold,
                color = tokens.colors.textColor,
            )
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                Box {
                    IconButton(onClick = { showSortMenu = true }, modifier = Modifier.testTag("library_sort_button")) {
                        Icon(Icons.Filled.Sort, contentDescription = "Sort library", tint = tokens.colors.iconColor)
                    }
                    DropdownMenu(expanded = showSortMenu, onDismissRequest = { showSortMenu = false }) {
                        LibrarySort.entries.forEach { sort ->
                            DropdownMenuItem(
                                text = { Text(if (sortMode == sort) "✓ ${sort.label}" else sort.label) },
                                onClick = {
                                    sortMode = sort
                                    showSortMenu = false
                                },
                            )
                        }
                    }
                }
                IconButton(onClick = {
                    showManageCategories = true
                }, modifier = Modifier.testTag("library_categories_button")) {
                    Icon(
                        Icons.Filled.Category,
                        contentDescription = "Manage categories",
                        tint = tokens.colors.iconColor,
                    )
                }
                OutlinedButton(
                    onClick = onImportLocalFile,
                    shape = AkariDesignContract.SquareContainerShape,
                    modifier = Modifier.testTag("library_import_button"),
                ) {
                    Icon(
                        imageVector = Icons.Filled.FileOpen,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp),
                    )
                    Spacer(modifier = Modifier.size(4.dp))
                    Text(strings.importLocal)
                }
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        OutlinedTextField(
            value = searchQuery,
            onValueChange = { searchQuery = it },
            singleLine = true,
            leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
            trailingIcon = {
                if (searchQuery.isNotEmpty()) {
                    IconButton(onClick = { searchQuery = "" }) {
                        Icon(Icons.Filled.Close, contentDescription = "Clear search")
                    }
                }
            },
            placeholder = { Text(strings.searchHint) },
            shape = AkariDesignContract.SquareContainerShape,
            modifier = Modifier
                .fillMaxWidth()
                .testTag("library_search_input"),
        )

        Spacer(modifier = Modifier.height(8.dp))

        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.fillMaxWidth(),
        ) {
            item {
                FilterChip(
                    selected = selectedType == null,
                    onClick = { selectedType = null },
                    label = { Text(strings.all) },
                    modifier = Modifier.testTag("filter_all"),
                )
            }
            item {
                FilterChip(
                    selected = selectedType == MediaType.MANGA,
                    onClick = { selectedType = MediaType.MANGA },
                    label = { Text(strings.manga) },
                    modifier = Modifier.testTag("filter_manga"),
                )
            }
            item {
                FilterChip(
                    selected = selectedType == MediaType.NOVEL,
                    onClick = { selectedType = MediaType.NOVEL },
                    label = { Text(strings.novels) },
                    modifier = Modifier.testTag("filter_novels"),
                )
            }
            item {
                FilterChip(
                    selected = selectedType == MediaType.ANIME,
                    onClick = { selectedType = MediaType.ANIME },
                    label = { Text(strings.anime) },
                    modifier = Modifier.testTag("filter_anime"),
                )
            }
            item {
                FilterChip(
                    selected = favoritesOnly,
                    onClick = { favoritesOnly = !favoritesOnly },
                    leadingIcon = {
                        Icon(Icons.Filled.Star, contentDescription = null, modifier = Modifier.size(16.dp))
                    },
                    label = { Text("Favorites") },
                )
            }
            item {
                FilterChip(
                    selected = unreadOnly,
                    onClick = { unreadOnly = !unreadOnly },
                    label = { Text("Unread") },
                )
            }
        }

        if (categories.size > 1) {
            Spacer(modifier = Modifier.height(6.dp))
            Row(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
            ) {
                FilterChip(
                    selected = selectedCategory == null,
                    onClick = { selectedCategory = null },
                    label = { Text("All Categories") },
                )
                categories.forEach { cat ->
                    FilterChip(
                        selected = selectedCategory == cat.name,
                        onClick = { selectedCategory = if (selectedCategory == cat.name) null else cat.name },
                        label = { Text(cat.name) },
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        if (filtered.isEmpty()) {
            LibraryEmptyState(
                title = strings.emptyLibraryTitle,
                body = strings.emptyLibraryBody,
                browseLabel = strings.browseSources,
                importLabel = strings.importLocal,
                onBrowse = onNavigateBrowse,
                onImport = onImportLocalFile,
            )
        } else {
            LazyVerticalGrid(
                columns = GridCells.Adaptive(minSize = 148.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                contentPadding = PaddingValues(bottom = 100.dp),
                modifier = Modifier.fillMaxSize(),
            ) {
                item(span = { GridItemSpan(maxLineSpan) }) {
                    AkariHeroBanner(totalCount = items.size)
                }
                items(filtered, key = { it.id }) { item ->
                    MediaGridCard(
                        item = item,
                        onClick = { onMediaClick(item.id) },
                    )
                }
            }
        }
    }

    if (showManageCategories) {
        var newCat by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { showManageCategories = false },
            title = { Text("Library Categories") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        OutlinedTextField(
                            value = newCat,
                            onValueChange = { newCat = it },
                            label = { Text("Category Name") },
                            singleLine = true,
                            modifier = Modifier.weight(1f),
                        )
                        IconButton(
                            onClick = {
                                if (newCat.isNotBlank()) {
                                    onCreateCategory(newCat)
                                    newCat = ""
                                }
                            },
                        ) {
                            Icon(Icons.Filled.Add, contentDescription = "Create category")
                        }
                    }
                    categories.forEach { cat ->
                        Row(
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Text(cat.name, style = MaterialTheme.typography.bodyLarge)
                            if (cat.name != "Default") {
                                IconButton(onClick = { onDeleteCategory(cat.name) }) {
                                    Icon(Icons.Filled.DeleteOutline, contentDescription = "Delete ${cat.name}")
                                }
                            }
                        }
                    }
                }
            },
            confirmButton = {
                Button(onClick = { showManageCategories = false }) {
                    Text("Done")
                }
            },
        )
    }
}

@Composable
private fun AkariHeroBanner(totalCount: Int) {
    Card(
        shape = AkariDesignContract.SquareContainerShape,
        colors = akariCardColors(),
        border = akariCardBorder(),
        elevation = akariFlatElevation(),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(112.dp),
        ) {
            Image(
                painter = painterResource(id = R.drawable.img_akari_hero_1795873702535),
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize(),
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.horizontalGradient(
                            0f to Color.Black.copy(alpha = 0.78f),
                            0.72f to Color.Black.copy(alpha = 0.35f),
                            1f to Color.Transparent,
                        ),
                    ),
            )
            Column(
                verticalArrangement = Arrangement.Center,
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp),
            ) {
                Text(
                    text = "AKARI Sanctuary",
                    style = MaterialTheme.typography.titleLarge,
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                )
                Text(
                    text = "$totalCount saved titles",
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color.White.copy(alpha = 0.88f),
                )
            }
        }
    }
}

@Composable
private fun LibraryEmptyState(
    title: String,
    body: String,
    browseLabel: String,
    importLabel: String,
    onBrowse: () -> Unit,
    onImport: () -> Unit,
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 24.dp, vertical = 16.dp),
    ) {
        Image(
            painter = painterResource(id = R.drawable.img_empty_library_1795873702819),
            contentDescription = title,
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .fillMaxWidth(0.75f)
                .height(175.dp)
                .clip(AkariDesignContract.SquareContainerShape),
        )
        Spacer(modifier = Modifier.height(16.dp))
        Text(
            text = title,
            style = MaterialTheme.typography.titleLarge,
            textAlign = TextAlign.Center,
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = body,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
        )
        Spacer(modifier = Modifier.height(18.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Button(
                onClick = onBrowse,
                modifier = Modifier.testTag("empty_browse_button"),
            ) {
                Icon(Icons.Filled.Explore, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.size(6.dp))
                Text(browseLabel)
            }
            OutlinedButton(
                onClick = onImport,
                modifier = Modifier.testTag("empty_import_button"),
            ) {
                Icon(Icons.Filled.FileOpen, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.size(6.dp))
                Text(importLabel)
            }
        }
    }
}
