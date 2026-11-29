package com.nigutu.app.ui.common

import android.content.Context
import android.content.Intent
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.nigutu.app.core.model.Playlist
import com.nigutu.app.core.model.Song
import com.nigutu.app.domain.repository.FavoritesRepository
import com.nigutu.app.domain.repository.PlaylistRepository
import com.nigutu.app.playback.PlayerController
import com.nigutu.app.playback.PlayerUiState
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

abstract class SongActionsViewModel(
    protected val playerController: PlayerController,
    protected val favoritesRepository: FavoritesRepository,
    protected val playlistRepository: PlaylistRepository,
) : ViewModel() {

    val playerState: StateFlow<PlayerUiState> = playerController.state

    val favoriteIds: StateFlow<Set<Long>> = favoritesRepository.observeFavoriteIds().stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = emptySet(),
    )

    val playlists: StateFlow<List<Playlist>> = playlistRepository.observePlaylists().stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = emptyList(),
    )

    fun playSong(song: Song, list: List<Song>) {
        val index = list.indexOfFirst { it.id == song.id }.coerceAtLeast(0)
        playerController.play(list, index)
    }

    fun playAll(list: List<Song>) {
        if (list.isNotEmpty()) playerController.play(list, 0)
    }

    fun toggleFavorite(songId: Long) {
        viewModelScope.launch { favoritesRepository.toggle(songId) }
    }

    fun playNext(song: Song) = playerController.playNext(song)

    fun addToQueue(song: Song) = playerController.addToQueue(song)

    fun addToPlaylist(playlistId: Long, songId: Long, onResult: (Boolean) -> Unit = {}) {
        viewModelScope.launch {
            val added = playlistRepository.addSong(playlistId, songId)
            onResult(added)
        }
    }

    fun createPlaylistWithSong(name: String, songId: Long) {
        if (name.isBlank()) return
        viewModelScope.launch {
            val id = playlistRepository.create(name)
            playlistRepository.addSong(id, songId)
        }
    }

    fun createPlaylist(name: String) {
        if (name.isBlank()) return
        viewModelScope.launch { playlistRepository.create(name) }
    }

    fun shareSong(context: Context, song: Song) {
        val text = buildString {
            append(song.title)
            if (song.artist.isNotBlank()) append(" — ").append(song.artist)
            append("\nShared from Nigutu")
        }
        val sendIntent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_TEXT, text)
        }
        context.startActivity(Intent.createChooser(sendIntent, "Share song"))
    }
}
