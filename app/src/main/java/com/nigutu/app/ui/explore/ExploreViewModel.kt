package com.nigutu.app.ui.explore

import androidx.lifecycle.viewModelScope
import com.nigutu.app.core.model.Song
import com.nigutu.app.domain.repository.FavoritesRepository
import com.nigutu.app.domain.repository.MusicRepository
import com.nigutu.app.domain.repository.PlaylistRepository
import com.nigutu.app.playback.PlayerController
import com.nigutu.app.ui.common.SongActionsViewModel
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import javax.inject.Inject

@HiltViewModel
class ExploreViewModel @Inject constructor(
    playerController: PlayerController,
    favoritesRepository: FavoritesRepository,
    playlistRepository: PlaylistRepository,
    musicRepository: MusicRepository,
) : SongActionsViewModel(playerController, favoritesRepository, playlistRepository) {

    val songs: StateFlow<List<Song>> = musicRepository.observeSongs().stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = emptyList(),
    )
}

@HiltViewModel
class AlbumDetailViewModel @Inject constructor(
    playerController: PlayerController,
    favoritesRepository: FavoritesRepository,
    playlistRepository: PlaylistRepository,
    musicRepository: MusicRepository,
) : SongActionsViewModel(playerController, favoritesRepository, playlistRepository) {

    val songs: StateFlow<List<Song>> = musicRepository.observeSongs().stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = emptyList(),
    )
}
