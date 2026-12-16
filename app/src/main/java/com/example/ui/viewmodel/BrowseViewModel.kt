package com.example.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.repository.AkariRepository
import com.example.model.Manga
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class BrowseUiState(
    val query: String = "",
    val localManga: List<Manga> = emptyList(),
    val remoteManga: List<Manga> = emptyList(),
    val isLoadingRemote: Boolean = false,
    val remoteError: String? = null,
    val openingMangaId: String? = null,
)

class BrowseViewModel(
    private val repository: AkariRepository,
) : ViewModel() {

    private val _uiState = MutableStateFlow(BrowseUiState())
    val uiState: StateFlow<BrowseUiState> = _uiState.asStateFlow()

    init {
        loadLocalAndPopular()
    }

    fun loadLocalAndPopular() {
        viewModelScope.launch {
            val local = repository.getLocalCatalogManga()
            _uiState.value = _uiState.value.copy(localManga = local)
            searchRemote(_uiState.value.query)
        }
    }

    fun updateQuery(query: String) {
        _uiState.value = _uiState.value.copy(query = query)
    }

    fun searchRemote(query: String = _uiState.value.query) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoadingRemote = true, remoteError = null)
            val local = repository.getLocalCatalogManga().filter {
                query.isBlank() ||
                    it.title.contains(query, ignoreCase = true) ||
                    it.genres.any { g -> g.contains(query, ignoreCase = true) }
            }
            val result = repository.searchMangaDex(query.ifBlank { null })
            result.fold(
                onSuccess = { list ->
                    _uiState.value = _uiState.value.copy(
                        localManga = local,
                        remoteManga = list,
                        isLoadingRemote = false,
                        remoteError = null,
                    )
                },
                onFailure = { error ->
                    _uiState.value = _uiState.value.copy(
                        localManga = local,
                        isLoadingRemote = false,
                        remoteError = error.message ?: "Unable to reach MangaDex",
                    )
                },
            )
        }
    }

    fun openRemoteManga(manga: Manga, onOpened: (Long) -> Unit) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(openingMangaId = manga.remoteId)
            val result = repository.openOrImportRemoteManga(manga)
            _uiState.value = _uiState.value.copy(openingMangaId = null)
            result.onSuccess { id -> onOpened(id) }
        }
    }

    fun migrateManga(sourceMangaId: Long, targetManga: Manga, onMigrated: (Long) -> Unit) {
        viewModelScope.launch {
            val newId = repository.migrateManga(sourceMangaId, targetManga)
            onMigrated(newId)
        }
    }

    companion object {
        fun factory(repository: AkariRepository): ViewModelProvider.Factory =
            object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                    return BrowseViewModel(repository) as T
                }
            }
    }
}
