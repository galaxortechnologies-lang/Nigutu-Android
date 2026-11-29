package com.nigutu.app.ui.player

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.nigutu.app.core.model.Lyrics
import com.nigutu.app.core.model.Song
import com.nigutu.app.domain.repository.FavoritesRepository
import com.nigutu.app.domain.repository.LyricsRepository
import com.nigutu.app.playback.PlayerController
import com.nigutu.app.playback.PlayerUiState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@OptIn(ExperimentalCoroutinesApi::class)
@HiltViewModel
class PlayerViewModel @Inject constructor(
    private val playerController: PlayerController,
    private val favoritesRepository: FavoritesRepository,
    private val lyricsRepository: LyricsRepository,
) : ViewModel() {

    val state: StateFlow<PlayerUiState> = playerController.state

    @OptIn(ExperimentalCoroutinesApi::class)
    val isFavorite: StateFlow<Boolean> = playerController.state
        .flatMapLatest { state ->
            val id = state.currentSongId
            if (id == null) flowOf(false) else favoritesRepository.observeIsFavorite(id)
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), false)

    private val _lyrics = MutableStateFlow<Lyrics?>(null)
    val lyrics: StateFlow<Lyrics?> = _lyrics

    private val _lyricsLoading = MutableStateFlow(false)
    val lyricsLoading: StateFlow<Boolean> = _lyricsLoading

    private var lyricsSongId: Long? = null

    fun togglePlayPause() = playerController.togglePlayPause()
    fun next() = playerController.next()
    fun previous() = playerController.previous()
    fun seekTo(positionMs: Long) = playerController.seekTo(positionMs)
    fun toggleShuffle() = playerController.toggleShuffle()
    fun cycleRepeat() = playerController.cycleRepeatMode()
    fun setSpeed(speed: Float) = playerController.setSpeed(speed)
    fun setSleepTimer(minutes: Int?) = playerController.setSleepTimer(minutes)
    fun jumpTo(index: Int) = playerController.jumpToQueueIndex(index)
    fun removeFromQueue(index: Int) = playerController.removeQueueIndex(index)

    fun toggleFavorite() {
        val id = state.value.currentSongId ?: return
        viewModelScope.launch { favoritesRepository.toggle(id) }
    }

    /** Loads lyrics for the current track once per song. */
    fun ensureLyrics() {
        val current = state.value
        val id = current.currentSongId ?: return
        if (lyricsSongId == id) return
        lyricsSongId = id
        _lyrics.value = null
        _lyricsLoading.value = true
        viewModelScope.launch {
            val result = runCatching {
                lyricsRepository.lyricsFor(
                    Song(
                        id = id,
                        title = current.title,
                        artist = current.artist,
                        album = current.album,
                        albumId = 0L,
                        durationMs = current.durationMs,
                        uri = "",
                        artworkUri = current.artworkUri,
                    ),
                )
            }.getOrNull()
            _lyrics.value = result
            _lyricsLoading.value = false
        }
    }
}
