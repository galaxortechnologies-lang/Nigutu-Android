package com.nigutu.app.ui.library

import androidx.lifecycle.viewModelScope
import com.nigutu.app.core.model.Song
import com.nigutu.app.core.util.LibraryFilters
import com.nigutu.app.core.util.SongSort
import com.nigutu.app.domain.repository.FavoritesRepository
import com.nigutu.app.domain.repository.MusicRepository
import com.nigutu.app.domain.repository.PlaylistRepository
import com.nigutu.app.playback.PlayerController
import com.nigutu.app.ui.common.SongActionsViewModel
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class LibraryViewModel @Inject constructor(
    playerController: PlayerController,
    favoritesRepository: FavoritesRepository,
    playlistRepository: PlaylistRepository,
    private val musicRepository: MusicRepository,
) : SongActionsViewModel(playerController, favoritesRepository, playlistRepository) {

    private val _sort = MutableStateFlow(SongSort.TITLE)
    val sort: StateFlow<SongSort> = _sort

    val songs: StateFlow<List<Song>> = combine(
        musicRepository.observeSongs(),
        _sort,
    ) { songs, sort ->
        LibraryFilters.sorted(songs, sort)
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = emptyList(),
    )

    fun setSort(value: SongSort) {
        _sort.value = value
    }

    fun rescan() {
        viewModelScope.launch { musicRepository.refresh() }
    }
}
