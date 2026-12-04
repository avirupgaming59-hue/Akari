package com.akari.reader.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.akari.reader.data.repository.AkariRepository
import com.akari.reader.ui.screens.browse.BrowseViewModel
import com.akari.reader.ui.screens.library.LibraryViewModel
import com.akari.reader.ui.screens.manga.MangaDetailViewModel
import com.akari.reader.ui.screens.more.MoreViewModel
import com.akari.reader.ui.screens.reader.ReaderViewModel
import com.akari.reader.ui.screens.updates.UpdatesHistoryViewModel

class AkariViewModelFactory(
    private val repository: AkariRepository,
) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        return when {
            modelClass.isAssignableFrom(LibraryViewModel::class.java) -> LibraryViewModel(repository) as T
            modelClass.isAssignableFrom(UpdatesHistoryViewModel::class.java) -> UpdatesHistoryViewModel(repository) as T
            modelClass.isAssignableFrom(BrowseViewModel::class.java) -> BrowseViewModel(repository) as T
            modelClass.isAssignableFrom(MangaDetailViewModel::class.java) -> MangaDetailViewModel(repository) as T
            modelClass.isAssignableFrom(ReaderViewModel::class.java) -> ReaderViewModel(repository) as T
            modelClass.isAssignableFrom(MoreViewModel::class.java) -> MoreViewModel(repository) as T
            else -> throw IllegalArgumentException("Unknown ViewModel class: ${modelClass.name}")
        }
    }
}
