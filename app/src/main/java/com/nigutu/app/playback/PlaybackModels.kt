package com.nigutu.app.playback

import com.nigutu.app.core.model.RepeatMode

data class QueueEntry(
    val id: Long,
    val title: String,
    val artist: String,
    val artworkUri: String?,
    val durationMs: Long,
)

data class PlayerUiState(
    val isConnected: Boolean = false,
    val currentSongId: Long? = null,
    val title: String = "",
    val artist: String = "",
    val album: String = "",
    val artworkUri: String? = null,
    val isPlaying: Boolean = false,
    val isBuffering: Boolean = false,
    val positionMs: Long = 0L,
    val durationMs: Long = 0L,
    val shuffleEnabled: Boolean = false,
    val repeatMode: RepeatMode = RepeatMode.OFF,
    val speed: Float = 1f,
    val queue: List<QueueEntry> = emptyList(),
    val currentIndex: Int = 0,
    val errorMessage: String? = null,
    val sleepTimerRemainingMs: Long? = null,
) {
    val hasTrack: Boolean get() = currentSongId != null
}
