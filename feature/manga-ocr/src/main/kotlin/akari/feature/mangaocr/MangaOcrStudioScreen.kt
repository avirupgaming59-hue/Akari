package akari.feature.mangaocr

import android.graphics.Bitmap
import android.graphics.ImageDecoder
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.filled.Translate
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import akari.core.database.GlossaryRepository
import akari.core.designsystem.AkariCompactButton
import akari.core.designsystem.AkariCompactTonalButton
import akari.core.designsystem.AkariCompactUi
import akari.core.designsystem.AkariEmptyState
import akari.core.designsystem.AkariStatusPill
import akari.feature.aicore.AIExecutionEngine
import akari.feature.aicore.AIRequest
import akari.feature.aicore.AIStreamEvent
import akari.feature.aicore.AITaskType
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MangaOcrStudioScreen(
    ocrEngine: MangaOcrEngine,
    aiEngine: AIExecutionEngine,
    glossaryRepository: GlossaryRepository,
    onNavigateBack: () -> Unit,
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val density = LocalDensity.current
    val glossary by glossaryRepository.observeAll().collectAsStateWithLifecycle(emptyList())

    var selectedBitmap by remember { mutableStateOf<Bitmap?>(null) }
    var scriptMode by remember { mutableStateOf(OcrScriptMode.JAPANESE) }
    var targetLanguage by remember { mutableStateOf("English") }
    var showOverlay by remember { mutableStateOf(true) }
    var isProcessing by remember { mutableStateOf(false) }
    var regions by remember { mutableStateOf<List<OcrRegionResult>>(emptyList()) }
    var statusText by remember { mutableStateOf<String?>(null) }
    var previewSize by remember { mutableStateOf(IntSize.Zero) }

    val photoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia(),
    ) { uri ->
        if (uri != null) {
            runCatching {
                val src = ImageDecoder.createSource(context.contentResolver, uri)
                val bmp = ImageDecoder.decodeBitmap(src) { decoder, _, _ ->
                    decoder.allocator = ImageDecoder.ALLOCATOR_SOFTWARE
                }
                selectedBitmap = ocrEngine.prepareBoundedBitmap(bmp)
                regions = emptyList()
                statusText = "Page loaded. Tap Run On-Device OCR."
            }.onFailure {
                statusText = "Failed to decode image: ${it.localizedMessage}"
            }
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                expandedHeight = AkariCompactUi.TopBarHeight,
                title = { Text("Manga OCR & Translation", style = MaterialTheme.typography.titleMedium) },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack, modifier = Modifier.size(40.dp).testTag("ocr_back_btn")) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", modifier = Modifier.size(19.dp))
                    }
                },
            )
        },
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(AkariCompactUi.ScreenPadding),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                AkariStatusPill(label = "On-Device ML Kit OCR", icon = Icons.Default.Translate)
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("Overlay", style = MaterialTheme.typography.labelSmall)
                    Switch(checked = showOverlay, onCheckedChange = { showOverlay = it }, modifier = Modifier.scale(0.8f))
                }
            }

            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                OcrScriptMode.entries.forEach { mode ->
                    FilterChip(
                        selected = scriptMode == mode,
                        onClick = { scriptMode = mode },
                        label = { Text(mode.label, style = MaterialTheme.typography.labelSmall) },
                        modifier = Modifier.height(28.dp),
                    )
                }
            }

            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                listOf("English", "Bengali", "Japanese").forEach { lang ->
                    FilterChip(
                        selected = targetLanguage == lang,
                        onClick = { targetLanguage = lang },
                        label = { Text("To: $lang", style = MaterialTheme.typography.labelSmall) },
                        modifier = Modifier.height(28.dp),
                    )
                }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                AkariCompactButton(
                    onClick = {
                        photoPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                    },
                    modifier = Modifier.testTag("ocr_pick_image_btn"),
                ) {
                    Icon(Icons.Default.PhotoLibrary, contentDescription = null, modifier = Modifier.size(AkariCompactUi.IconSize))
                    Text(" Pick Manga Page", style = MaterialTheme.typography.labelMedium)
                }

                AkariCompactTonalButton(
                    enabled = selectedBitmap != null && !isProcessing,
                    onClick = {
                        val bmp = selectedBitmap ?: return@AkariCompactTonalButton
                        scope.launch {
                            isProcessing = true
                            runCatching {
                                val detected = ocrEngine.recognizeRegions(bmp, scriptMode, rightToLeftReadingOrder = true)
                                val enriched = detected.map { reg ->
                                    val cached = glossaryRepository.lookup(reg.originalText, targetLanguage)
                                    if (cached != null) {
                                        reg.copy(translatedText = cached.translatedText, fromGlossary = true)
                                    } else {
                                        reg
                                    }
                                }
                                regions = enriched
                                statusText = "Detected ${enriched.size} text regions on-device."
                            }.onFailure { err ->
                                statusText = "OCR failed: ${err.localizedMessage}"
                            }
                            isProcessing = false
                        }
                    },
                    modifier = Modifier.testTag("ocr_run_btn"),
                ) {
                    Text("Run On-Device OCR", style = MaterialTheme.typography.labelMedium)
                }
            }

            if (isProcessing) {
                LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
            }

            statusText?.let {
                Text(it, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.primary)
            }

            val bmp = selectedBitmap
            if (bmp == null) {
                AkariEmptyState(
                    icon = Icons.Default.Translate,
                    title = "On-Device Manga OCR & Glossary",
                    message = "Select a manga page via Android Photo Picker. OCR runs privately on your device; cloud AI translation is strictly opt-in.",
                )
            } else {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(300.dp)
                        .onSizeChanged { previewSize = it },
                ) {
                    Image(
                        bitmap = bmp.asImageBitmap(),
                        contentDescription = "Selected manga page",
                        contentScale = ContentScale.Fit,
                        modifier = Modifier.fillMaxSize(),
                    )
                    if (showOverlay && previewSize.width > 0) {
                        regions.forEach { reg ->
                            val xPx = (reg.normalizedLeft * previewSize.width).roundToInt()
                            val yPx = (reg.normalizedTop * previewSize.height).roundToInt()
                            Box(
                                modifier = Modifier
                                    .offset { IntOffset(xPx, yPx) }
                                    .widthIn(max = with(density) { (previewSize.width * 0.55f).toDp() })
                                    .background(
                                        MaterialTheme.colorScheme.surfaceContainerHighest.copy(alpha = 0.88f),
                                        RoundedCornerShape(8.dp),
                                    )
                                    .padding(horizontal = 6.dp, vertical = 3.dp),
                            ) {
                                Text(
                                    text = reg.translatedText,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurface,
                                )
                            }
                        }
                    }
                }
            }

            if (regions.isNotEmpty()) {
                AkariCompactTonalButton(
                    onClick = {
                        scope.launch {
                            isProcessing = true
                            val joined = regions.joinToString("\n") { "${it.id}: ${it.originalText}" }
                            val prompt = "Translate each numbered manga speech bubble from ${scriptMode.label} to $targetLanguage concisely:\n$joined"
                            aiEngine.execute(AIRequest(AITaskType.OCR_TRANSLATION, prompt, imageBitmap = selectedBitmap)).collect { ev ->
                                if (ev is AIStreamEvent.Completed) {
                                    val lines = ev.finalText.lines()
                                    regions = regions.mapIndexed { idx, reg ->
                                        val match = lines.firstOrNull { it.startsWith("${reg.id}:") }
                                            ?.substringAfter(":")?.trim()
                                            ?: lines.getOrNull(idx)?.takeIf { it.isNotBlank() }
                                        if (match != null) reg.copy(translatedText = match) else reg
                                    }
                                    statusText = "Translated via ${ev.providerLabel}."
                                } else if (ev is AIStreamEvent.Failed) {
                                    statusText = ev.errorMessage
                                }
                            }
                            isProcessing = false
                        }
                    },
                ) {
                    Icon(Icons.Default.AutoAwesome, contentDescription = null, modifier = Modifier.size(AkariCompactUi.IconSize))
                    Text(" Translate Regions via AI Core", style = MaterialTheme.typography.labelMedium)
                }

                regions.forEachIndexed { idx, reg ->
                    Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerHigh)) {
                        Column(modifier = Modifier.padding(AkariCompactUi.CardPadding), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                            Text("Original: ${reg.originalText}", style = MaterialTheme.typography.labelSmall)
                            OutlinedTextField(
                                value = reg.translatedText,
                                onValueChange = { updated ->
                                    regions = regions.toMutableList().also { it[idx] = reg.copy(translatedText = updated) }
                                },
                                label = { Text("Translation ($targetLanguage)") },
                                textStyle = MaterialTheme.typography.bodySmall,
                                modifier = Modifier.fillMaxWidth(),
                            )
                            AkariCompactTonalButton(
                                onClick = {
                                    scope.launch {
                                        glossaryRepository.saveCorrection(
                                            sourceLang = scriptMode.langCode,
                                            targetLang = targetLanguage,
                                            source = reg.originalText,
                                            translated = reg.translatedText,
                                            edited = true,
                                        )
                                        statusText = "Saved correction to Translation Memory."
                                    }
                                },
                            ) {
                                Icon(Icons.Default.Save, contentDescription = null, modifier = Modifier.size(AkariCompactUi.IconSize))
                                Text(" Save to Glossary", style = MaterialTheme.typography.labelMedium)
                            }
                        }
                    }
                }
            }

            if (glossary.isNotEmpty()) {
                Text("Saved Translation Memory (${glossary.size})", style = MaterialTheme.typography.titleSmall)
                glossary.take(8).forEach { entry ->
                    Text(
                        "• ${entry.sourceText} → ${entry.translatedText} (${entry.targetLang})",
                        style = MaterialTheme.typography.bodySmall,
                    )
                }
            }
            Spacer(Modifier.height(16.dp))
        }
    }
}
