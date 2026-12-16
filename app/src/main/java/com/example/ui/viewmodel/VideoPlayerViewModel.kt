package com.example.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.repository.AkariRepository
import com.example.model.Chapter
import com.example.model.Manga
import com.example.model.VideoAspectRatio
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

data class VideoPlayerUiState(
    val manga: Manga? = null,
    val episode: Chapter? = null,
    val allEpisodes: List<Chapter> = emptyList(),
    val selectedQuality: String = "1080p",
    val playbackSpeed: Float = 1.0f,
    val aspectRatio: VideoAspectRatio = VideoAspectRatio.FIT,
    val selectedAudioTrack: String = "Japanese (Original)",
    val selectedSubtitleLang: String = "English",
    val subtitleOffsetMs: Long = 0L,
    val audioOffsetMs: Long = 0L,
    val showSkipIntro: Boolean = false,
    val playerError: String? = null,
    val isLoading: Boolean = true,
)

class VideoPlayerViewModel(
    private val mangaId: Long,
    initialEpisodeId: Long,
    private val repository: AkariRepository,
) : ViewModel() {

    private val _uiState = MutableStateFlow(VideoPlayerUiState())
    val uiState: StateFlow<VideoPlayerUiState> = _uiState.asStateFlow()

    init {
        loadEpisode(initialEpisodeId)
    }

    fun loadEpisode(episodeId: Long) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, playerError = null)
            val manga = repository.observeManga(mangaId).first()
            val episodes = repository.observeChapters(mangaId).first().sortedBy { it.chapterNumber }
            val ep = repository.getChapterById(episodeId)
            val prefs = repository.preferences.state.first()
            _uiState.value = _uiState.value.copy(
                manga = manga,
                episode = ep,
                allEpisodes = episodes,
                selectedQuality = prefs.videoDefaultQuality,
                playbackSpeed = prefs.videoPlaybackSpeed,
                aspectRatio = prefs.videoAspectRatio,
                subtitleOffsetMs = prefs.videoSubtitleOffsetMs,
                audioOffsetMs = prefs.videoAudioOffsetMs,
                isLoading = false,
            )
        }
    }

    fun onPlaybackProgress(positionMs: Long, durationMs: Long) {
        val ep = _uiState.value.episode ?: return
        val inIntroWindow = positionMs in ep.introStartMs..ep.introEndMs && ep.introEndMs > ep.introStartMs
        _uiState.value = _uiState.value.copy(showSkipIntro = inIntroWindow)
        viewModelScope.launch {
            repository.updateVideoPlaybackPosition(mangaId, ep.id, positionMs, durationMs)
        }
    }

    fun setPlayerError(message: String?) {
        _uiState.value = _uiState.value.copy(playerError = message)
    }

    fun setQuality(quality: String) {
        _uiState.value = _uiState.value.copy(selectedQuality = quality)
        viewModelScope.launch {
            repository.preferences.updatePreferences { it.copy(videoDefaultQuality = quality) }
        }
    }

    fun setSpeed(speed: Float) {
        _uiState.value = _uiState.value.copy(playbackSpeed = speed)
        viewModelScope.launch {
            repository.preferences.updatePreferences { it.copy(videoPlaybackSpeed = speed) }
        }
    }

    fun setAspectRatio(ratio: VideoAspectRatio) {
        _uiState.value = _uiState.value.copy(aspectRatio = ratio)
        viewModelScope.launch {
            repository.preferences.updatePreferences { it.copy(videoAspectRatio = ratio) }
        }
    }

    fun setAudioAndSubtitles(audioTrack: String, subtitleLang: String, subOffsetMs: Long, audioOffsetMs: Long) {
        _uiState.value = _uiState.value.copy(
            selectedAudioTrack = audioTrack,
            selectedSubtitleLang = subtitleLang,
            subtitleOffsetMs = subOffsetMs,
            audioOffsetMs = audioOffsetMs,
        )
        viewModelScope.launch {
            repository.preferences.updatePreferences {
                it.copy(videoSubtitleOffsetMs = subOffsetMs, videoAudioOffsetMs = audioOffsetMs)
            }
        }
    }

    fun nextEpisodeOrNull(): Chapter? {
        val eps = _uiState.value.allEpisodes
        val idx = eps.indexOfFirst { it.id == _uiState.value.episode?.id }
        return if (idx in 0 until eps.lastIndex) eps[idx + 1] else null
    }

    fun prevEpisodeOrNull(): Chapter? {
        val eps = _uiState.value.allEpisodes
        val idx = eps.indexOfFirst { it.id == _uiState.value.episode?.id }
        return if (idx > 0) eps[idx - 1] else null
    }

    companion object {
        fun factory(mangaId: Long, episodeId: Long, repository: AkariRepository): ViewModelProvider.Factory =
            object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                    return VideoPlayerViewModel(mangaId, episodeId, repository) as T
                }
            }
    }
}
