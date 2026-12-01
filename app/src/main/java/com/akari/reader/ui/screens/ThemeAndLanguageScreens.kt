package com.akari.reader.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.RestartAlt
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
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
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.akari.reader.core.model.AkariColorPalette
import com.akari.reader.core.model.ThemeCustomization
import com.akari.reader.core.model.ThemeMode
import com.akari.reader.data.local.CustomLanguagePackEntity
import com.akari.reader.localization.AkariStrings
import com.akari.reader.localization.LocalAkariStrings
import com.akari.reader.ui.components.AkariSquareCard
import com.akari.reader.ui.components.AkariTopBar
import com.akari.reader.ui.components.akariButtonColors
import com.akari.reader.ui.theme.AkariColorSlot
import com.akari.reader.ui.theme.AkariDesignContract
import com.akari.reader.ui.theme.AkariEbookPreset
import com.akari.reader.ui.theme.AkariEbookPresets
import com.akari.reader.ui.theme.LocalAkariDesignTokens
import com.akari.reader.ui.theme.getSlot
import com.akari.reader.ui.theme.withSlot

private val quickSlotSwatches = listOf(
    0xFF000000L,
    0xFF0B0D11L,
    0xFF14171FL,
    0xFF272C38L,
    0xFFF7F5F0L,
    0xFFF3EAD8L,
    0xFFD94436L,
    0xFF4C73F0L,
    0xFF2E7D5BL,
    0xFFD97706L,
    0xFFD6457FL,
    0xFFF2F4F8L,
)

private fun formatHexRgb(argb: Long): String {
    val rgb = argb and 0x00FFFFFFL
    return "#" + rgb.toString(16).uppercase().padStart(6, '0')
}

private fun parseHexRgbOrNull(input: String): Long? {
    val cleaned = input.trim().removePrefix("#")
    if (cleaned.length != 6) return null
    val rgb = cleaned.toLongOrNull(16) ?: return null
    return 0xFF000000L or rgb
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun ThemeStudioScreen(
    customization: ThemeCustomization,
    onSetThemeMode: (ThemeMode) -> Unit,
    onSelectPreset: (AkariEbookPreset) -> Unit,
    onSetColors: (accentArgb: Long, secondaryArgb: Long) -> Unit,
    onUpdateCustomPalette: (AkariColorPalette) -> Unit,
    onResetToDefault: () -> Unit,
    onBack: () -> Unit,
) {
    val strings = LocalAkariStrings.current
    val tokens = LocalAkariDesignTokens.current
    val currentPalette = tokens.palette

    var selectedSlot by remember { mutableStateOf(AkariColorSlot.PRIMARY_ACCENT) }
    val activeSlotArgb = currentPalette.getSlot(selectedSlot)
    val activeColor = Color(activeSlotArgb)

    var red by remember(selectedSlot, activeSlotArgb) { mutableFloatStateOf(activeColor.red) }
    var green by remember(selectedSlot, activeSlotArgb) { mutableFloatStateOf(activeColor.green) }
    var blue by remember(selectedSlot, activeSlotArgb) { mutableFloatStateOf(activeColor.blue) }
    var hexInput by remember(selectedSlot, activeSlotArgb) { mutableStateOf(formatHexRgb(activeSlotArgb)) }
    var hexError by remember(selectedSlot, activeSlotArgb) { mutableStateOf<String?>(null) }

    Scaffold(
        containerColor = tokens.colors.appBackground,
        contentColor = tokens.colors.textColor,
        topBar = {
            AkariTopBar(
                title = { Text(strings.themeStudio) },
                navigationIcon = {
                    IconButton(onClick = onBack, modifier = Modifier.testTag("theme_studio_back")) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
            )
        },
    ) { padding ->
        LazyColumn(
            contentPadding = PaddingValues(
                start = 16.dp,
                end = 16.dp,
                top = padding.calculateTopPadding() + 12.dp,
                bottom = 96.dp,
            ),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.fillMaxSize(),
        ) {
            item {
                AkariSquareCard(
                    containerColor = tokens.colors.highlightColor,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(12.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Lock,
                            contentDescription = "Locked UI Geometry",
                            tint = tokens.colors.primaryAccent,
                            modifier = Modifier.size(20.dp),
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "E-Book Rectangular Design Lock (${AkariDesignContract.ContainerCornerDp.value.toInt()}dp)",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.SemiBold,
                                color = tokens.colors.onHighlight,
                            )
                            Text(
                                text = "Corner geometry, 1dp hairlines, spacing, and navigation structure stay permanently locked across all themes.",
                                style = MaterialTheme.typography.bodySmall,
                                color = tokens.colors.onHighlight.copy(alpha = 0.85f),
                            )
                        }
                    }
                }
            }

            item {
                Text(
                    text = strings.themeModeLabel,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                )
                Spacer(modifier = Modifier.height(6.dp))
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    item {
                        FilterChip(
                            selected = customization.themeMode == ThemeMode.AMOLED,
                            onClick = { onSetThemeMode(ThemeMode.AMOLED) },
                            label = { Text("Black E-Book") },
                            shape = AkariDesignContract.SquareContainerShape,
                            modifier = Modifier.testTag("theme_mode_amoled"),
                        )
                    }
                    item {
                        FilterChip(
                            selected = customization.themeMode == ThemeMode.DARK,
                            onClick = { onSetThemeMode(ThemeMode.DARK) },
                            label = { Text(strings.darkMode) },
                            shape = AkariDesignContract.SquareContainerShape,
                            modifier = Modifier.testTag("theme_mode_dark"),
                        )
                    }
                    item {
                        FilterChip(
                            selected = customization.themeMode == ThemeMode.LIGHT,
                            onClick = { onSetThemeMode(ThemeMode.LIGHT) },
                            label = { Text(strings.lightMode) },
                            shape = AkariDesignContract.SquareContainerShape,
                            modifier = Modifier.testTag("theme_mode_light"),
                        )
                    }
                    item {
                        FilterChip(
                            selected = customization.themeMode == ThemeMode.SYSTEM,
                            onClick = { onSetThemeMode(ThemeMode.SYSTEM) },
                            label = { Text(strings.systemDefault) },
                            shape = AkariDesignContract.SquareContainerShape,
                            modifier = Modifier.testTag("theme_mode_system"),
                        )
                    }
                }
            }

            item {
                Text(
                    text = "E-Book Preset Themes",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                )
                Spacer(modifier = Modifier.height(8.dp))
                LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    items(AkariEbookPresets.all, key = { it.id }) { preset ->
                        val isSelected = customization.presetId == preset.id
                        AkariSquareCard(
                            containerColor = Color(preset.palette.cardBackgroundArgb),
                            borderColor = if (isSelected) Color(preset.palette.primaryAccentArgb) else Color(preset.palette.borderColorArgb),
                            onClick = { onSelectPreset(preset) },
                            modifier = Modifier
                                .width(156.dp)
                                .testTag("theme_preset_${preset.id}"),
                        ) {
                            Column(
                                verticalArrangement = Arrangement.spacedBy(8.dp),
                                modifier = Modifier.padding(10.dp),
                            ) {
                                Row(
                                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.fillMaxWidth(),
                                ) {
                                    listOf(
                                        preset.palette.appBackgroundArgb,
                                        preset.palette.mainSurfaceArgb,
                                        preset.palette.primaryAccentArgb,
                                        preset.palette.secondaryAccentArgb,
                                    ).forEach { argb ->
                                        Box(
                                            modifier = Modifier
                                                .size(18.dp)
                                                .background(Color(argb), AkariDesignContract.BadgeShape)
                                                .border(
                                                    1.dp,
                                                    Color(preset.palette.borderColorArgb),
                                                    AkariDesignContract.BadgeShape,
                                                ),
                                        )
                                    }
                                    Spacer(modifier = Modifier.weight(1f))
                                    if (isSelected) {
                                        Icon(
                                            imageVector = Icons.Filled.Check,
                                            contentDescription = "Selected preset",
                                            tint = Color(preset.palette.primaryAccentArgb),
                                            modifier = Modifier.size(16.dp),
                                        )
                                    }
                                }
                                Text(
                                    text = preset.name,
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.SemiBold,
                                    color = Color(preset.palette.textColorArgb),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                                Text(
                                    text = preset.subtitle,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = Color(preset.palette.textColorArgb).copy(alpha = 0.72f),
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                        }
                    }
                }
            }

            item {
                AkariSquareCard(modifier = Modifier.fillMaxWidth()) {
                    Column(
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.padding(14.dp),
                    ) {
                        Row(
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "14-Slot Theme Color Editor",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.SemiBold,
                                )
                                Text(
                                    text = "Customize every surface, border, button, icon & selection slot independently.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = tokens.colors.mutedText,
                                )
                            }
                            OutlinedButton(
                                onClick = onResetToDefault,
                                shape = AkariDesignContract.SquareContainerShape,
                                modifier = Modifier
                                    .defaultMinSize(minHeight = 40.dp)
                                    .testTag("reset_theme_default_button"),
                            ) {
                                Icon(Icons.Filled.RestartAlt, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.size(4.dp))
                                Text("Reset")
                            }
                        }

                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            AkariColorSlot.entries.forEach { slot ->
                                val slotSelected = selectedSlot == slot
                                val slotArgb = currentPalette.getSlot(slot)
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    modifier = Modifier
                                        .clip(AkariDesignContract.SquareContainerShape)
                                        .background(
                                            if (slotSelected) tokens.colors.selectionColor else tokens.colors.secondarySurface,
                                        )
                                        .border(
                                            width = 1.dp,
                                            color = if (slotSelected) tokens.colors.primaryAccent else tokens.colors.borderColor,
                                            shape = AkariDesignContract.SquareContainerShape,
                                        )
                                        .clickable { selectedSlot = slot }
                                        .padding(horizontal = 8.dp, vertical = 7.dp)
                                        .testTag("theme_slot_${slot.key}"),
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(14.dp)
                                            .background(Color(slotArgb), AkariDesignContract.BadgeShape)
                                            .border(1.dp, tokens.colors.borderColor, AkariDesignContract.BadgeShape),
                                    )
                                    Text(
                                        text = slot.label,
                                        style = MaterialTheme.typography.labelMedium,
                                        color = if (slotSelected) tokens.colors.onSelection else tokens.colors.textColor,
                                    )
                                }
                            }
                        }

                        val previewColor = Color(red, green, blue, 1f)
                        AkariSquareCard(
                            containerColor = tokens.colors.secondarySurface,
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Column(
                                verticalArrangement = Arrangement.spacedBy(8.dp),
                                modifier = Modifier.padding(12.dp),
                            ) {
                                Row(
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.fillMaxWidth(),
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = "Editing: ${selectedSlot.label}",
                                            style = MaterialTheme.typography.titleSmall,
                                            fontWeight = FontWeight.SemiBold,
                                        )
                                        Text(
                                            text = selectedSlot.description,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = tokens.colors.mutedText,
                                        )
                                    }
                                    Box(
                                        modifier = Modifier
                                            .size(32.dp)
                                            .background(previewColor, AkariDesignContract.SquareContainerShape)
                                            .border(1.dp, tokens.colors.borderColor, AkariDesignContract.SquareContainerShape),
                                    )
                                }

                                Row(
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.fillMaxWidth(),
                                ) {
                                    OutlinedTextField(
                                        value = hexInput,
                                        onValueChange = { next ->
                                            hexInput = next
                                            hexError = null
                                            parseHexRgbOrNull(next)?.let { parsed ->
                                                val c = Color(parsed)
                                                red = c.red
                                                green = c.green
                                                blue = c.blue
                                            }
                                        },
                                        singleLine = true,
                                        label = { Text("Hex (#RRGGBB)") },
                                        textStyle = MaterialTheme.typography.bodyMedium.copy(fontFamily = FontFamily.Monospace),
                                        shape = AkariDesignContract.SquareContainerShape,
                                        modifier = Modifier
                                            .weight(1f)
                                            .testTag("theme_slot_hex_input"),
                                    )
                                    Button(
                                        onClick = {
                                            val parsed = parseHexRgbOrNull(hexInput)
                                            if (parsed == null) {
                                                hexError = "Enter 6 hex digits, e.g. #D94436"
                                            } else {
                                                val updated = currentPalette.withSlot(selectedSlot, parsed)
                                                onUpdateCustomPalette(updated)
                                            }
                                        },
                                        colors = akariButtonColors(),
                                        shape = AkariDesignContract.SquareContainerShape,
                                        modifier = Modifier
                                            .defaultMinSize(minHeight = 48.dp)
                                            .testTag("theme_slot_apply_hex"),
                                    ) {
                                        Text("Apply Hex")
                                    }
                                }
                                if (hexError != null) {
                                    Text(
                                        text = hexError.orEmpty(),
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.error,
                                    )
                                }

                                Row(
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    modifier = Modifier.fillMaxWidth(),
                                ) {
                                    quickSlotSwatches.forEachIndexed { idx, swatchArgb ->
                                        Box(
                                            modifier = Modifier
                                                .size(22.dp)
                                                .background(Color(swatchArgb), AkariDesignContract.BadgeShape)
                                                .border(
                                                    width = if (activeSlotArgb == swatchArgb) 2.dp else 1.dp,
                                                    color = if (activeSlotArgb == swatchArgb) tokens.colors.primaryAccent else tokens.colors.borderColor,
                                                    shape = AkariDesignContract.BadgeShape,
                                                )
                                                .clickable {
                                                    val c = Color(swatchArgb)
                                                    red = c.red
                                                    green = c.green
                                                    blue = c.blue
                                                    hexInput = formatHexRgb(swatchArgb)
                                                    onUpdateCustomPalette(currentPalette.withSlot(selectedSlot, swatchArgb))
                                                }
                                                .testTag("theme_quick_swatch_$idx"),
                                        )
                                    }
                                }

                                Text(
                                    "R ${(red * 255).toInt()} • G ${(green * 255).toInt()} • B ${(blue * 255).toInt()}",
                                    style = MaterialTheme.typography.labelMedium,
                                )
                                Slider(
                                    value = red,
                                    onValueChange = {
                                        red = it
                                        hexInput = formatHexRgb(Color(red, green, blue, 1f).toArgb().toLong() and 0xFFFFFFFFL)
                                    },
                                )
                                Slider(
                                    value = green,
                                    onValueChange = {
                                        green = it
                                        hexInput = formatHexRgb(Color(red, green, blue, 1f).toArgb().toLong() and 0xFFFFFFFFL)
                                    },
                                )
                                Slider(
                                    value = blue,
                                    onValueChange = {
                                        blue = it
                                        hexInput = formatHexRgb(Color(red, green, blue, 1f).toArgb().toLong() and 0xFFFFFFFFL)
                                    },
                                )

                                Button(
                                    onClick = {
                                        val nextArgb = Color(red, green, blue, 1f).toArgb().toLong() and 0xFFFFFFFFL or 0xFF000000L
                                        val updated = currentPalette.withSlot(selectedSlot, nextArgb)
                                        onUpdateCustomPalette(updated)
                                        if (selectedSlot == AkariColorSlot.PRIMARY_ACCENT || selectedSlot == AkariColorSlot.SECONDARY_ACCENT) {
                                            onSetColors(updated.primaryAccentArgb, updated.secondaryAccentArgb)
                                        }
                                    },
                                    colors = akariButtonColors(),
                                    shape = AkariDesignContract.SquareContainerShape,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .defaultMinSize(minHeight = 48.dp)
                                        .testTag("apply_custom_colors_button"),
                                ) {
                                    Text("Apply to ${selectedSlot.label}")
                                }
                            }
                        }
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
    onBack: () -> Unit,
) {
    val strings = LocalAkariStrings.current
    val tokens = LocalAkariDesignTokens.current
    var newCode by remember { mutableStateOf("") }
    var newDisplay by remember { mutableStateOf("") }
    var newNative by remember { mutableStateOf("") }
    var newJson by remember { mutableStateOf(AkariStrings.English.toJsonMapString()) }

    val builtIn = listOf(
        Triple("en", "English", "English"),
        Triple("bn", "Bengali", "বাংলা"),
        Triple("ja", "Japanese", "日本語"),
    )

    Scaffold(
        containerColor = tokens.colors.appBackground,
        contentColor = tokens.colors.textColor,
        topBar = {
            AkariTopBar(
                title = { Text(strings.languageManager) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
            )
        },
    ) { padding ->
        LazyColumn(
            contentPadding = PaddingValues(
                start = 16.dp,
                end = 16.dp,
                top = padding.calculateTopPadding() + 12.dp,
                bottom = 90.dp,
            ),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.fillMaxSize(),
        ) {
            item {
                Text("Built-in Languages", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
            }

            items(builtIn, key = { it.first }) { (code, name, nativeName) ->
                val selected = activeLanguageCode == code
                AkariSquareCard(
                    containerColor = if (selected) tokens.colors.selectionColor else tokens.colors.cardBackground,
                    borderColor = if (selected) tokens.colors.primaryAccent else tokens.colors.borderColor,
                    onClick = { onSelectLanguage(code) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("lang_option_$code"),
                ) {
                    Row(
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                    ) {
                        Column {
                            Text("$nativeName ($name)", style = MaterialTheme.typography.titleMedium)
                            Text("Code: $code", style = MaterialTheme.typography.bodyMedium, color = tokens.colors.mutedText)
                        }
                        if (selected) {
                            Icon(Icons.Filled.Check, contentDescription = "Active", tint = tokens.colors.primaryAccent)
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
                    AkariSquareCard(
                        containerColor = if (selected) tokens.colors.selectionColor else tokens.colors.cardBackground,
                        borderColor = if (selected) tokens.colors.primaryAccent else tokens.colors.borderColor,
                        onClick = { onSelectLanguage(pack.code) },
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Row(
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text("${pack.nativeName} (${pack.displayName})", style = MaterialTheme.typography.titleMedium)
                                Text("Code: ${pack.code}", style = MaterialTheme.typography.bodyMedium, color = tokens.colors.mutedText)
                            }
                            if (selected) {
                                Icon(Icons.Filled.Check, contentDescription = "Active", tint = tokens.colors.primaryAccent)
                            }
                            IconButton(onClick = { onDeleteCustomPack(pack.code) }) {
                                Icon(Icons.Filled.DeleteOutline, contentDescription = "Delete language pack", tint = tokens.colors.iconColor)
                            }
                        }
                    }
                }
            }

            item {
                AkariSquareCard(modifier = Modifier.fillMaxWidth()) {
                    Column(
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.padding(16.dp),
                    ) {
                        Text("Add New Language Pack", style = MaterialTheme.typography.titleMedium)
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedTextField(
                                value = newCode,
                                onValueChange = { newCode = it },
                                label = { Text("Code (e.g. ko)") },
                                singleLine = true,
                                shape = AkariDesignContract.SquareContainerShape,
                                modifier = Modifier.weight(1f),
                            )
                            OutlinedTextField(
                                value = newDisplay,
                                onValueChange = { newDisplay = it },
                                label = { Text("English Name") },
                                singleLine = true,
                                shape = AkariDesignContract.SquareContainerShape,
                                modifier = Modifier.weight(1.4f),
                            )
                        }
                        OutlinedTextField(
                            value = newNative,
                            onValueChange = { newNative = it },
                            label = { Text("Native Display Name (e.g. 한국어)") },
                            singleLine = true,
                            shape = AkariDesignContract.SquareContainerShape,
                            modifier = Modifier.fillMaxWidth(),
                        )
                        OutlinedTextField(
                            value = newJson,
                            onValueChange = { newJson = it },
                            label = { Text("Translated UI String Map (JSON)") },
                            minLines = 5,
                            maxLines = 9,
                            shape = AkariDesignContract.SquareContainerShape,
                            modifier = Modifier.fillMaxWidth(),
                        )
                        Button(
                            onClick = {
                                onSaveCustomPack(newCode, newDisplay, newNative.ifBlank { newDisplay }, newJson)
                                newCode = ""
                                newDisplay = ""
                                newNative = ""
                            },
                            enabled = newCode.isNotBlank() && newDisplay.isNotBlank(),
                            colors = akariButtonColors(),
                            shape = AkariDesignContract.SquareContainerShape,
                            modifier = Modifier.testTag("save_language_pack_button"),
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
