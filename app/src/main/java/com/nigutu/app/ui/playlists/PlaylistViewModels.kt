package com.nigutu.app.ui.playlists

import android.content.Context
import android.content.Intent
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.viewModelScope
import com.nigutu.app.core.model.Playlist
import com.nigutu.app.core.model.Song
import com.nigutu.app.domain.repository.FavoritesRepository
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
class PlaylistsViewModel @Inject constructor(
    playerController: PlayerController,
    favoritesRepository: FavoritesRepository,
    playlistRepository: PlaylistRepository,
) : SongActionsViewModel(playerController, favoritesRepository, playlistRepository) {

    fun rename(playlistId: Long, name: String) {
        viewModelScope.launch { playlistRepository.rename(playlistId, name) }
    }

    fun delete(playlistId: Long) {
        viewModelScope.launch { playlistRepository.delete(playlistId) }
    }
}

@HiltViewModel
class PlaylistDetailViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    playerController: PlayerController,
    favoritesRepository: FavoritesRepository,
    playlistRepository: PlaylistRepository,
) : SongActionsViewModel(playerController, favoritesRepository, playlistRepository) {

    val playlistId: Long = savedStateHandle.get<Long>("playlistId") ?: 0L

    val playlist: StateFlow<Playlist?> = playlistRepository.observePlaylist(playlistId).stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = null,
    )

    val tracks: StateFlow<List<Song>> = playlistRepository.observeTracks(playlistId).stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = emptyList(),
    )

    fun removeTrack(songId: Long) {
        viewModelScope.launch { playlistRepository.removeSong(playlistId, songId) }
    }

    fun rename(name: String) {
        viewModelScope.launch { playlistRepository.rename(playlistId, name) }
    }

    fun exportAndShare(context: Context) {
        viewModelScope.launch {
            val m3u = playlistRepository.exportPlaylist(playlistId)
            if (m3u.isBlank()) return@launch
            val intent = Intent(Intent.ACTION_SEND).apply {
                type = "text/x-mpegurl"
                putExtra(Intent.EXTRA_SUBJECT, "${playlist.value?.name ?: "Nigutu"} playlist")
                putExtra(Intent.EXTRA_TEXT, m3u)
            }
            context.startActivity(Intent.createChooser(intent, "Export playlist"))
        }
    }
}
