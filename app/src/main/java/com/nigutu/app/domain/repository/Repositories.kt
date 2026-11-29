package com.nigutu.app.domain.repository

import com.nigutu.app.core.model.Lyrics
import com.nigutu.app.core.model.Playlist
import com.nigutu.app.core.model.Song
import kotlinx.coroutines.flow.Flow

interface MusicRepository {
    fun observeSongs(): Flow<List<Song>>
    fun observeRecentlyAdded(limit: Int): Flow<List<Song>>
    fun search(query: String): Flow<List<Song>>
    suspend fun refresh(): Result<Int>
    suspend fun song(id: Long): Song?
}

interface FavoritesRepository {
    fun observeFavorites(): Flow<List<Song>>
    fun observeFavoriteIds(): Flow<Set<Long>>
    fun observeIsFavorite(songId: Long): Flow<Boolean>
    suspend fun toggle(songId: Long): Boolean
}

interface PlaylistRepository {
    fun observePlaylists(): Flow<List<Playlist>>
    fun observePlaylist(playlistId: Long): Flow<Playlist?>
    fun observeTracks(playlistId: Long): Flow<List<Song>>
    suspend fun create(name: String): Long
    suspend fun rename(playlistId: Long, name: String)
    suspend fun delete(playlistId: Long)
    suspend fun addSong(playlistId: Long, songId: Long): Boolean
    suspend fun removeSong(playlistId: Long, songId: Long)
    suspend fun exportPlaylist(playlistId: Long): String
    suspend fun importPlaylist(name: String, csv: String): Long
}

interface HistoryRepository {
    fun observeRecentlyPlayed(limit: Int): Flow<List<Song>>
    fun observePlayCount(): Flow<Int>
    suspend fun record(songId: Long)
    suspend fun clear()
}

interface LyricsRepository {
    suspend fun lyricsFor(song: Song): Lyrics?
}

interface SettingsRepository {
    val settings: Flow<UserSettings>
    suspend fun setThemeMode(mode: ThemeMode)
    suspend fun setLastPlayedSongId(songId: Long?)
}

enum class ThemeMode { SYSTEM, DARK, LIGHT }

data class UserSettings(
    val themeMode: ThemeMode = ThemeMode.SYSTEM,
    val lastPlayedSongId: Long? = null,
)
