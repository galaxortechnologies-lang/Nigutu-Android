package com.nigutu.app.playback

import android.content.ComponentName
import android.content.Context
import android.net.Uri
import androidx.media3.common.C
import androidx.media3.common.MediaItem
import androidx.media3.common.MediaMetadata
import androidx.media3.common.PlaybackParameters
import androidx.media3.common.Player
import androidx.media3.session.MediaController
import androidx.media3.session.SessionToken
import com.google.common.util.concurrent.MoreExecutors
import com.nigutu.app.core.model.RepeatMode
import com.nigutu.app.core.model.Song
import com.nigutu.app.domain.repository.HistoryRepository
import com.nigutu.app.domain.repository.SettingsRepository
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class PlayerController @Inject constructor(
    @ApplicationContext private val context: Context,
    private val historyRepository: HistoryRepository,
    private val settingsRepository: SettingsRepository,
) {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)

    private val _state = MutableStateFlow(PlayerUiState())
    val state: StateFlow<PlayerUiState> = _state.asStateFlow()

    private var controller: MediaController? = null
    private var tickerJob: Job? = null
    private var sleepTimerJob: Job? = null
    private var sleepTimerEndsAt: Long? = null

    private val playerListener = object : Player.Listener {
        override fun onIsPlayingChanged(isPlaying: Boolean) = refresh()
        override fun onPlaybackStateChanged(playbackState: Int) = refresh()
        override fun onMediaItemTransition(mediaItem: MediaItem?, reason: Int) {
            refresh()
            mediaItem?.mediaId?.toLongOrNull()?.let { id ->
                scope.launch {
                    historyRepository.record(id)
                    settingsRepository.setLastPlayedSongId(id)
                }
            }
        }

        override fun onRepeatModeChanged(repeatMode: Int) = refresh()
        override fun onShuffleModeEnabledChanged(shuffleModeEnabled: Boolean) = refresh()
        override fun onPlaybackParametersChanged(playbackParameters: PlaybackParameters) = refresh()
        override fun onTimelineChanged(timeline: androidx.media3.common.Timeline, reason: Int) = refresh()
        override fun onPlayerError(error: androidx.media3.common.PlaybackException) {
            _state.value = _state.value.copy(errorMessage = error.message ?: "Playback failed")
        }
    }

    init {
        connect()
    }

    private fun connect() {
        val token = SessionToken(context, ComponentName(context, PlaybackService::class.java))
        val future = MediaController.Builder(context, token).buildAsync()
        future.addListener(
            {
                runCatching { future.get() }.onSuccess { mediaController ->
                    controller = mediaController
                    mediaController.addListener(playerListener)
                    _state.value = _state.value.copy(isConnected = true)
                    refresh()
                    startTicker()
                }.onFailure { error ->
                    _state.value = _state.value.copy(
                        isConnected = false,
                        errorMessage = error.message,
                    )
                }
            },
            MoreExecutors.directExecutor(),
        )
    }

    private fun startTicker() {
        tickerJob?.cancel()
        tickerJob = scope.launch {
            while (isActive) {
                refreshPosition()
                updateSleepTimer()
                delay(500L)
            }
        }
    }

    private fun refresh() {
        val player = controller ?: return
        val mediaItem = player.currentMediaItem
        val metadata = mediaItem?.mediaMetadata
        _state.value = _state.value.copy(
            isConnected = true,
            currentSongId = mediaItem?.mediaId?.toLongOrNull(),
            title = metadata?.title?.toString().orEmpty(),
            artist = metadata?.artist?.toString().orEmpty(),
            album = metadata?.albumTitle?.toString().orEmpty(),
            artworkUri = metadata?.artworkUri?.toString(),
            isPlaying = player.isPlaying,
            isBuffering = player.playbackState == Player.STATE_BUFFERING,
            durationMs = if (player.duration > 0) player.duration else 0L,
            positionMs = player.currentPosition.coerceAtLeast(0L),
            shuffleEnabled = player.shuffleModeEnabled,
            repeatMode = player.repeatMode.toDomain(),
            speed = player.playbackParameters.speed,
            currentIndex = player.currentMediaItemIndex.coerceAtLeast(0),
            queue = buildQueue(player),
            errorMessage = null,
        )
    }

    private fun refreshPosition() {
        val player = controller ?: return
        _state.value = _state.value.copy(
            positionMs = player.currentPosition.coerceAtLeast(0L),
            durationMs = if (player.duration > 0) player.duration else _state.value.durationMs,
            isPlaying = player.isPlaying,
        )
    }

    private fun buildQueue(player: Player): List<QueueEntry> = buildList {
        for (index in 0 until player.mediaItemCount) {
            val item = player.getMediaItemAt(index)
            val meta = item.mediaMetadata
            add(
                QueueEntry(
                    id = item.mediaId.toLongOrNull() ?: -1L,
                    title = meta.title?.toString().orEmpty(),
                    artist = meta.artist?.toString().orEmpty(),
                    artworkUri = meta.artworkUri?.toString(),
                    durationMs = if (meta.durationMs != null) meta.durationMs!! else 0L,
                ),
            )
        }
    }

    fun play(songs: List<Song>, startIndex: Int = 0) {
        val player = controller ?: return
        if (songs.isEmpty()) return
        val safeIndex = startIndex.coerceIn(0, songs.lastIndex)
        player.setMediaItems(songs.map { it.toMediaItem() }, safeIndex, C.TIME_UNSET)
        player.prepare()
        player.play()
        refresh()
    }

    fun playNext(song: Song) {
        val player = controller ?: return
        val index = (player.currentMediaItemIndex + 1).coerceAtLeast(0)
        player.addMediaItem(index, song.toMediaItem())
        refresh()
    }

    fun addToQueue(song: Song) {
        val player = controller ?: return
        player.addMediaItem(song.toMediaItem())
        refresh()
    }

    fun togglePlayPause() {
        val player = controller ?: return
        if (player.isPlaying) player.pause() else {
            if (player.playbackState == Player.STATE_IDLE) player.prepare()
            player.play()
        }
        refresh()
    }

    fun next() {
        controller?.seekToNextMediaItem()
        refresh()
    }

    fun previous() {
        val player = controller ?: return
        if (player.currentPosition > 4_000L) player.seekTo(0) else player.seekToPreviousMediaItem()
        refresh()
    }

    fun seekTo(positionMs: Long) {
        controller?.seekTo(positionMs)
        _state.value = _state.value.copy(positionMs = positionMs)
    }

    fun toggleShuffle() {
        val player = controller ?: return
        player.shuffleModeEnabled = !player.shuffleModeEnabled
        refresh()
    }

    fun cycleRepeatMode() {
        val player = controller ?: return
        player.repeatMode = when (player.repeatMode) {
            Player.REPEAT_MODE_OFF -> Player.REPEAT_MODE_ALL
            Player.REPEAT_MODE_ALL -> Player.REPEAT_MODE_ONE
            else -> Player.REPEAT_MODE_OFF
        }
        refresh()
    }

    fun setSpeed(speed: Float) {
        val player = controller ?: return
        player.playbackParameters = PlaybackParameters(speed.coerceIn(0.5f, 2f))
        refresh()
    }

    fun jumpToQueueIndex(index: Int) {
        val player = controller ?: return
        player.seekTo(index, 0L)
        player.play()
        refresh()
    }

    fun removeQueueIndex(index: Int) {
        val player = controller ?: return
        if (index in 0 until player.mediaItemCount) player.removeMediaItem(index)
        refresh()
    }

    /** Starts a countdown that pauses playback when it reaches zero. Null cancels it. */
    fun setSleepTimer(minutes: Int?) {
        sleepTimerJob?.cancel()
        sleepTimerJob = null
        if (minutes == null || minutes <= 0) {
            sleepTimerEndsAt = null
            _state.value = _state.value.copy(sleepTimerRemainingMs = null)
            return
        }
        sleepTimerEndsAt = System.currentTimeMillis() + minutes * 60_000L
        sleepTimerJob = scope.launch {
            while (isActive) {
                updateSleepTimer()
                if ((_state.value.sleepTimerRemainingMs ?: 0L) <= 0L) {
                    controller?.pause()
                    sleepTimerEndsAt = null
                    _state.value = _state.value.copy(sleepTimerRemainingMs = null)
                    refresh()
                    break
                }
                delay(1_000L)
            }
        }
    }

    private fun updateSleepTimer() {
        val endsAt = sleepTimerEndsAt
        if (endsAt == null) {
            if (_state.value.sleepTimerRemainingMs != null) {
                _state.value = _state.value.copy(sleepTimerRemainingMs = null)
            }
            return
        }
        val remaining = (endsAt - System.currentTimeMillis()).coerceAtLeast(0L)
        _state.value = _state.value.copy(sleepTimerRemainingMs = remaining)
    }

    private fun Int.toDomain(): RepeatMode = when (this) {
        Player.REPEAT_MODE_ALL -> RepeatMode.ALL
        Player.REPEAT_MODE_ONE -> RepeatMode.ONE
        else -> RepeatMode.OFF
    }

    private fun Song.toMediaItem(): MediaItem {
        val metadata = MediaMetadata.Builder()
            .setTitle(title)
            .setArtist(artist)
            .setAlbumTitle(album)
            .apply { artworkUri?.let { setArtworkUri(Uri.parse(it)) } }
            .build()
        return MediaItem.Builder()
            .setMediaId(id.toString())
            .setUri(uri)
            .setMediaMetadata(metadata)
            .build()
    }
}
