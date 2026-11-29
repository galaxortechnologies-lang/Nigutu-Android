package com.nigutu.app.ui.home

import androidx.lifecycle.viewModelScope
import com.nigutu.app.core.model.Song
import com.nigutu.app.domain.repository.FavoritesRepository
import com.nigutu.app.domain.repository.HistoryRepository
import com.nigutu.app.domain.repository.MusicRepository
import com.nigutu.app.domain.repository.PlaylistRepository
import com.nigutu.app.playback.PlayerController
import com.nigutu.app.ui.common.SongActionsViewModel
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class HomeViewModel @Inject constructor(
    playerController: PlayerController,
    favoritesRepository: FavoritesRepository,
    playlistRepository: PlaylistRepository,
    private val musicRepository: MusicRepository,
    historyRepository: HistoryRepository,
) : SongActionsViewModel(playerController, favoritesRepository, playlistRepository) {

    val songs: StateFlow<List<Song>> = musicRepository.observeSongs().stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = emptyList(),
    )

    val recentlyAdded: StateFlow<List<Song>> = musicRepository.observeRecentlyAdded(12).stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = emptyList(),
    )

    val recentlyPlayed: StateFlow<List<Song>> = historyRepository.observeRecentlyPlayed(5).stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = emptyList(),
    )

    fun rescanLibrary() {
        viewModelScope.launch { musicRepository.refresh() }
    }
}
