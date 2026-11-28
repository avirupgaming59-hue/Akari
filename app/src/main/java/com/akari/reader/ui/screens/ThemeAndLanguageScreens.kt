package com.akari.reader.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.akari.reader.core.model.ThemeCustomization
import com.akari.reader.core.model.ThemeMode
import com.akari.reader.data.local.CustomLanguagePackEntity
import com.akari.reader.localization.AkariStrings
import com.akari.reader.localization.LocalAkariStrings
import com.akari.reader.ui.theme.AkariPalettePresets

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ThemeStudioScreen(
    customization: ThemeCustomization,
    onSetThemeMode: (ThemeMode) -> Unit,
    onSetColors: (accentArgb: Long, secondaryArgb: Long) -> Unit,
    onSetCornerDp: (Int) -> Unit,
    onBack: () -> Unit
) {
    val strings = LocalAkariStrings.current
    val currentAccent = Color(customization.accentColorArgb)
    var red by remember(customization.accentColorArgb) { mutableFloatStateOf(currentAccent.red) }
    var green by remember(customization.accentColorArgb) { mutableFloatStateOf(currentAccent.green) }
    var blue by remember(customization.accentColorArgb) { mutableFloatStateOf(currentAccent.blue) }

    val currentSec = Color(customization.secondaryColorArgb)
    var secRed by remember(customization.secondaryColorArgb) { mutableFloatStateOf(currentSec.red) }
    var secGreen by remember(customization.secondaryColorArgb) { mutableFloatStateOf(currentSec.green) }
    var secBlue by remember(customization.secondaryColorArgb) { mutableFloatStateOf(currentSec.blue) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(strings.themeStudio) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { padding ->
        LazyColumn(
            contentPadding = PaddingValues(
                start = 16.dp,
                end = 16.dp,
                top = padding.calculateTopPadding() + 8.dp,
                bottom = 90.dp
            ),
            verticalArrangement = Arrangement.spacedBy(14.dp),
            modifier = Modifier.fillMaxSize()
        ) {
            item {
                Text(strings.themeModeLabel, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                Spacer(modifier = Modifier.height(6.dp))
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    item {
                        FilterChip(
                            selected = customization.themeMode == ThemeMode.SYSTEM,
                            onClick = { onSetThemeMode(ThemeMode.SYSTEM) },
                            label = { Text(strings.systemDefault) },
                            modifier = Modifier.testTag("theme_mode_system")
                        )
                    }
                    item {
                        FilterChip(
                            selected = customization.themeMode == ThemeMode.LIGHT,
                            onClick = { onSetThemeMode(ThemeMode.LIGHT) },
                            label = { Text(strings.lightMode) },
                            modifier = Modifier.testTag("theme_mode_light")
                        )
                    }
                    item {
                        FilterChip(
                            selected = customization.themeMode == ThemeMode.DARK,
                            onClick = { onSetThemeMode(ThemeMode.DARK) },
                            label = { Text(strings.darkMode) },
                            modifier = Modifier.testTag("theme_mode_dark")
                        )
                    }
                    item {
                        FilterChip(
                            selected = customization.themeMode == ThemeMode.AMOLED,
                            onClick = { onSetThemeMode(ThemeMode.AMOLED) },
                            label = { Text(strings.amoledBlack) },
                            modifier = Modifier.testTag("theme_mode_amoled")
                        )
                    }
                }
            }

            item {
                Text("Palette Presets", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                Spacer(modifier = Modifier.height(8.dp))
                LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    items(AkariPalettePresets.presets) { (name, accentArgb, secArgb) ->
                        val selected = customization.accentColorArgb == accentArgb
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(4.dp),
                            modifier = Modifier.clickable { onSetColors(accentArgb, secArgb) }
                        ) {
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier
                                    .size(48.dp)
                                    .clip(CircleShape)
                                    .background(Color(accentArgb))
                                    .border(
                                        width = if (selected) 3.dp else 1.dp,
                                        color = if (selected) MaterialTheme.colorScheme.onBackground else Color.Transparent,
                                        shape = CircleShape
                                    )
                            ) {
                                if (selected) {
                                    Icon(Icons.Filled.Check, contentDescription = name, tint = Color.White)
                                }
                            }
                            Text(name, style = MaterialTheme.typography.bodyMedium)
                        }
                    }
                }
            }

            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.padding(16.dp)
                    ) {
                        val customPrimary = Color(red, green, blue, 1f)
                        val customSecondary = Color(secRed, secGreen, secBlue, 1f)
                        Row(
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("Custom Accent & UI Color Mixer", style = MaterialTheme.typography.titleMedium)
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                Box(
                                    modifier = Modifier
                                        .size(28.dp)
                                        .clip(CircleShape)
                                        .background(customPrimary)
                                )
                                Box(
                                    modifier = Modifier
                                        .size(28.dp)
                                        .clip(CircleShape)
                                        .background(customSecondary)
                                )
                            }
                        }
                        Text("Primary Accent RGB", style = MaterialTheme.typography.labelMedium)
                        Slider(value = red, onValueChange = { red = it })
                        Slider(value = green, onValueChange = { green = it })
                        Slider(value = blue, onValueChange = { blue = it })

                        Text("Secondary UI Tint RGB", style = MaterialTheme.typography.labelMedium)
                        Slider(value = secRed, onValueChange = { secRed = it })
                        Slider(value = secGreen, onValueChange = { secGreen = it })
                        Slider(value = secBlue, onValueChange = { secBlue = it })

                        Button(
                            onClick = {
                                val pArgb = Color(red, green, blue, 1f).toArgb().toLong() and 0xFFFFFFFFL
                                val sArgb = Color(secRed, secGreen, secBlue, 1f).toArgb().toLong() and 0xFFFFFFFFL
                                onSetColors(pArgb, sArgb)
                            },
                            modifier = Modifier.testTag("apply_custom_colors_button")
                        ) {
                            Text("Apply Custom Colors")
                        }
                    }
                }
            }

            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.padding(16.dp)
                    ) {
                        Text(
                            text = "Card Corner Radius: ${customization.cardCornerDp}dp",
                            style = MaterialTheme.typography.titleMedium
                        )
                        Slider(
                            value = customization.cardCornerDp.toFloat(),
                            onValueChange = { onSetCornerDp(it.toInt()) },
                            valueRange = 4f..28f
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LanguageManagerScreen(
    activeLanguageCode: String,
    customPacks: List<CustomLanguagePackEntity>,
    onSelectLanguage: (String) -> Unit,
    onSaveCustomPack: (code: String, displayName: String, nativeName: String, json: String) -> Unit,
    onDeleteCustomPack: (String) -> Unit,
    onBack: () -> Unit
) {
    val strings = LocalAkariStrings.current
    var newCode by remember { mutableStateOf("") }
    var newDisplay by remember { mutableStateOf("") }
    var newNative by remember { mutableStateOf("") }
    var newJson by remember { mutableStateOf(AkariStrings.English.toJsonMapString()) }

    val builtIn = listOf(
        Triple("en", "English", "English"),
        Triple("bn", "Bengali", "বাংলা"),
        Triple("ja", "Japanese", "日本語")
    )

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(strings.languageManager) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { padding ->
        LazyColumn(
            contentPadding = PaddingValues(
                start = 16.dp,
                end = 16.dp,
                top = padding.calculateTopPadding() + 8.dp,
                bottom = 90.dp
            ),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.fillMaxSize()
        ) {
            item {
                Text("Built-in Languages", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
            }

            items(builtIn, key = { it.first }) { (code, name, nativeName) ->
                val selected = activeLanguageCode == code
                Card(
                    colors = CardDefaults.cardColors(
                        containerColor = if (selected) {
                            MaterialTheme.colorScheme.primaryContainer
                        } else {
                            MaterialTheme.colorScheme.surfaceContainerLow
                        }
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onSelectLanguage(code) }
                        .testTag("lang_option_$code")
                ) {
                    Row(
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp)
                    ) {
                        Column {
                            Text("$nativeName ($name)", style = MaterialTheme.typography.titleMedium)
                            Text("Code: $code", style = MaterialTheme.typography.bodyMedium)
                        }
                        if (selected) {
                            Icon(Icons.Filled.Check, contentDescription = "Active")
                        }
                    }
                }
            }

            if (customPacks.isNotEmpty()) {
                item {
                    Text("Custom Language Packs", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                }
                items(customPacks, key = { it.code }) { pack ->
                    val selected = activeLanguageCode == pack.code
                    Card(
                        colors = CardDefaults.cardColors(
                            containerColor = if (selected) {
                                MaterialTheme.colorScheme.primaryContainer
                            } else {
                                MaterialTheme.colorScheme.surfaceContainerLow
                            }
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onSelectLanguage(pack.code) }
                    ) {
                        Row(
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp)
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text("${pack.nativeName} (${pack.displayName})", style = MaterialTheme.typography.titleMedium)
                                Text("Code: ${pack.code}", style = MaterialTheme.typography.bodyMedium)
                            }
                            if (selected) {
                                Icon(Icons.Filled.Check, contentDescription = "Active")
                            }
                            IconButton(onClick = { onDeleteCustomPack(pack.code) }) {
                                Icon(Icons.Filled.DeleteOutline, contentDescription = "Delete language pack")
                            }
                        }
                    }
                }
            }

            item {
                Card(
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surfaceContainerLow
                    ),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.padding(16.dp)
                    ) {
                        Text("Add New Language Pack", style = MaterialTheme.typography.titleMedium)
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedTextField(
                                value = newCode,
                                onValueChange = { newCode = it },
                                label = { Text("Code (e.g. ko)") },
                                singleLine = true,
                                modifier = Modifier.weight(1f)
                            )
                            OutlinedTextField(
                                value = newDisplay,
                                onValueChange = { newDisplay = it },
                                label = { Text("English Name") },
                                singleLine = true,
                                modifier = Modifier.weight(1.4f)
                            )
                        }
                        OutlinedTextField(
                            value = newNative,
                            onValueChange = { newNative = it },
                            label = { Text("Native Display Name (e.g. 한국어)") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                        OutlinedTextField(
                            value = newJson,
                            onValueChange = { newJson = it },
                            label = { Text("Translated UI String Map (JSON)") },
                            minLines = 5,
                            maxLines = 9,
                            modifier = Modifier.fillMaxWidth()
                        )
                        Button(
                            onClick = {
                                onSaveCustomPack(newCode, newDisplay, newNative.ifBlank { newDisplay }, newJson)
                                newCode = ""
                                newDisplay = ""
                                newNative = ""
                            },
                            enabled = newCode.isNotBlank() && newDisplay.isNotBlank(),
                            modifier = Modifier.testTag("save_language_pack_button")
                        ) {
                            Icon(Icons.Filled.Add, contentDescription = null)
                            Spacer(modifier = Modifier.size(6.dp))
                            Text("Save & Activate Language")
                        }
                    }
                }
            }
        }
    }
}
