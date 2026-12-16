package com.example.ui.viewmodel

import android.content.Context
import android.speech.tts.TextToSpeech
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.ai.AiOcrService
import com.example.data.ai.OcrTranslationResult
import com.example.data.repository.AkariRepository
import com.example.model.Chapter
import com.example.model.Manga
import com.example.model.NovelReaderTheme
import com.example.model.NovelTextAlign
import com.example.ui.theme.AppFontChoice
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import java.util.Locale

data class NovelReaderUiState(
    val manga: Manga? = null,
    val chapter: Chapter? = null,
    val allChapters: List<Chapter> = emptyList(),
    val paragraphs: List<String> = emptyList(),
    val searchQuery: String = "",
    val selectedText: String = "",
    val aiResult: OcrTranslationResult? = null,
    val dictionaryDefinition: String? = null,
    val aiBusy: Boolean = false,
    val aiError: String? = null,
    val ttsReady: Boolean = false,
    val isSpeaking: Boolean = false,
    val isLoading: Boolean = true,
)

class NovelViewModel(
    private val mangaId: Long,
    initialChapterId: Long,
    private val repository: AkariRepository,
    private val aiOcrService: AiOcrService,
) : ViewModel() {

    private val _uiState = MutableStateFlow(NovelReaderUiState())
    val uiState: StateFlow<NovelReaderUiState> = _uiState.asStateFlow()

    private var tts: TextToSpeech? = null

    init {
        loadChapter(initialChapterId)
    }

    fun initTts(context: Context) {
        if (tts != null) return
        tts = TextToSpeech(context.applicationContext) { status ->
            val ok = status == TextToSpeech.SUCCESS
            if (ok) {
                tts?.language = Locale.getDefault()
            }
            _uiState.value = _uiState.value.copy(ttsReady = ok)
        }
    }

    fun loadChapter(chapterId: Long) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true)
            val manga = repository.observeManga(mangaId).first()
            val chapters = repository.observeChapters(mangaId).first().sortedBy { it.chapterNumber }
            val chapter = repository.getChapterById(chapterId)
            val prose = chapter?.contentText.orEmpty().ifBlank {
                "No embedded prose found in this chapter."
            }
            val paras = prose.split(Regex("\n\\s*\n")).map { it.trim() }.filter { it.isNotEmpty() }
            _uiState.value = _uiState.value.copy(
                manga = manga,
                chapter = chapter,
                allChapters = chapters,
                paragraphs = paras,
                isLoading = false,
            )
            if (manga != null && chapter != null) {
                repository.recordReadingProgress(mangaId, chapter.id, 0, paras.size.coerceAtLeast(1), 5_000L)
            }
        }
    }

    fun markCompleted() {
        val ch = _uiState.value.chapter ?: return
        viewModelScope.launch {
            repository.markChaptersRead(listOf(ch.id), true)
            _uiState.value = _uiState.value.copy(chapter = ch.copy(read = true))
        }
    }

    fun updateSearch(query: String) {
        _uiState.value = _uiState.value.copy(searchQuery = query)
    }

    fun selectPassage(text: String) {
        _uiState.value = _uiState.value.copy(selectedText = text, aiError = null, dictionaryDefinition = null, aiResult = null)
    }

    fun translateSelection() {
        val text = _uiState.value.selectedText.ifBlank {
            _uiState.value.paragraphs.firstOrNull().orEmpty()
        }
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(aiBusy = true, aiError = null)
            val prefs = repository.preferences.state.first()
            aiOcrService.translateText(text, prefs.aiTargetLanguage, prefs).fold(
                onSuccess = { res ->
                    _uiState.value = _uiState.value.copy(aiBusy = false, aiResult = res)
                },
                onFailure = { err ->
                    _uiState.value = _uiState.value.copy(aiBusy = false, aiError = err.message ?: "Translation failed")
                },
            )
        }
    }

    fun lookupDictionary() {
        val text = _uiState.value.selectedText.ifBlank {
            _uiState.value.paragraphs.firstOrNull().orEmpty()
        }
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(aiBusy = true, aiError = null)
            val prefs = repository.preferences.state.first()
            aiOcrService.defineWordOrSummarize(text, prefs).fold(
                onSuccess = { def ->
                    _uiState.value = _uiState.value.copy(aiBusy = false, dictionaryDefinition = def)
                },
                onFailure = { err ->
                    _uiState.value = _uiState.value.copy(aiBusy = false, aiError = err.message ?: "Lookup failed")
                },
            )
        }
    }

    fun clearAiOverlays() {
        _uiState.value = _uiState.value.copy(aiResult = null, dictionaryDefinition = null, aiError = null)
    }

    fun toggleTts() {
        val engine = tts ?: return
        if (_uiState.value.isSpeaking) {
            engine.stop()
            _uiState.value = _uiState.value.copy(isSpeaking = false)
            return
        }
        viewModelScope.launch {
            val prefs = repository.preferences.state.first()
            engine.setSpeechRate(prefs.novelTtsRate.coerceIn(0.5f, 2.5f))
            engine.setPitch(prefs.novelTtsPitch.coerceIn(0.5f, 2.0f))
            val text = _uiState.value.paragraphs.joinToString("\n\n").take(3800)
            if (text.isNotBlank()) {
                engine.speak(text, TextToSpeech.QUEUE_FLUSH, null, "akari_novel_${_uiState.value.chapter?.id}")
                _uiState.value = _uiState.value.copy(isSpeaking = true)
            }
        }
    }

    fun updateNovelPreferences(
        fontChoice: AppFontChoice? = null,
        fontSizeSp: Float? = null,
        lineHeight: Float? = null,
        paragraphSpacing: Int? = null,
        textAlign: NovelTextAlign? = null,
        marginDp: Int? = null,
        theme: NovelReaderTheme? = null,
        pagedMode: Boolean? = null,
    ) {
        viewModelScope.launch {
            repository.preferences.updatePreferences { p ->
                p.copy(
                    novelFontChoice = fontChoice ?: p.novelFontChoice,
                    novelFontSizeSp = fontSizeSp ?: p.novelFontSizeSp,
                    novelLineHeightMultiplier = lineHeight ?: p.novelLineHeightMultiplier,
                    novelParagraphSpacingDp = paragraphSpacing ?: p.novelParagraphSpacingDp,
                    novelTextAlign = textAlign ?: p.novelTextAlign,
                    novelMarginDp = marginDp ?: p.novelMarginDp,
                    novelReaderTheme = theme ?: p.novelReaderTheme,
                    novelPagedMode = pagedMode ?: p.novelPagedMode,
                )
            }
        }
    }

    override fun onCleared() {
        tts?.stop()
        tts?.shutdown()
        tts = null
        super.onCleared()
    }

    companion object {
        fun factory(
            mangaId: Long,
            chapterId: Long,
            repository: AkariRepository,
            aiOcrService: AiOcrService,
        ): ViewModelProvider.Factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                return NovelViewModel(mangaId, chapterId, repository, aiOcrService) as T
            }
        }
    }
}
