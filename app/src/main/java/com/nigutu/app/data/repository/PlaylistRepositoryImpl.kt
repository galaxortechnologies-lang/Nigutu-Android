package com.nigutu.app.data.repository

import com.nigutu.app.core.di.IoDispatcher
import com.nigutu.app.core.model.Playlist
import com.nigutu.app.core.model.Song
import com.nigutu.app.data.local.PlaylistDao
import com.nigutu.app.data.local.PlaylistEntity
import com.nigutu.app.data.local.PlaylistTrackEntity
import com.nigutu.app.data.local.SongDao
import com.nigutu.app.data.local.toDomain
import com.nigutu.app.domain.repository.PlaylistRepository
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class PlaylistRepositoryImpl @Inject constructor(
    private val playlistDao: PlaylistDao,
    private val songDao: SongDao,
    @IoDispatcher private val ioDispatcher: CoroutineDispatcher,
) : PlaylistRepository {

    override fun observePlaylists(): Flow<List<Playlist>> =
        playlistDao.observePlaylists().map { list -> list.map { it.toDomain() } }
            .flowOn(ioDispatcher)

    override fun observePlaylist(playlistId: Long): Flow<Playlist?> =
        playlistDao.observePlaylistWithCount(playlistId)
            .map { it?.toDomain() }
            .flowOn(ioDispatcher)

    override fun observeTracks(playlistId: Long): Flow<List<Song>> =
        playlistDao.observeTracks(playlistId).map { it.toDomain() }.flowOn(ioDispatcher)

    override suspend fun create(name: String): Long = withContext(ioDispatcher) {
        playlistDao.insertPlaylist(
            PlaylistEntity(name = name.trim(), createdAt = System.currentTimeMillis()),
        )
    }

    override suspend fun rename(playlistId: Long, name: String) = withContext(ioDispatcher) {
        val clean = name.trim()
        if (clean.isNotEmpty()) playlistDao.rename(playlistId, clean)
    }

    override suspend fun delete(playlistId: Long) = withContext(ioDispatcher) {
        playlistDao.clearTracks(playlistId)
        playlistDao.deletePlaylist(playlistId)
    }

    override suspend fun addSong(playlistId: Long, songId: Long): Boolean = withContext(ioDispatcher) {
        val position = playlistDao.maxPosition(playlistId) + 1
        val rowId = playlistDao.insertTrack(
            PlaylistTrackEntity(
                playlistId = playlistId,
                songId = songId,
                position = position,
                addedAt = System.currentTimeMillis(),
            ),
        )
        rowId > 0
    }

    override suspend fun removeSong(playlistId: Long, songId: Long) = withContext(ioDispatcher) {
        playlistDao.removeTrack(playlistId, songId)
    }

    override suspend fun exportPlaylist(playlistId: Long): String = withContext(ioDispatcher) {
        val playlist = playlistDao.playlistById(playlistId) ?: return@withContext ""
        val tracks = playlistDao.tracksOnce(playlistId)
        buildString {
            appendLine("#EXTM3U")
            appendLine("#PLAYLIST:${playlist.name}")
            tracks.forEach { song ->
                appendLine("#EXTINF:${song.durationMs / 1000},${song.artist} - ${song.title}")
                appendLine(song.uri)
            }
        }
    }

    override suspend fun importPlaylist(name: String, csv: String): Long = withContext(ioDispatcher) {
        val playlistId = create(name)
        val library = songDao.all()
        var index = 0
        csv.lineSequence().forEach { rawLine ->
            val line = rawLine.trim()
            if (line.isEmpty() || line.startsWith("#EXTM3U") || line.startsWith("#PLAYLIST")) return@forEach
            if (line.startsWith("#EXTINF")) {
                val meta = line.substringAfter(',', "")
                val artist = meta.substringBefore(" - ", "").trim()
                val title = meta.substringAfter(" - ", meta).trim()
                if (title.isNotEmpty()) {
                    val match = library.firstOrNull {
                        it.title.equals(title, ignoreCase = true) &&
                            (artist.isEmpty() || it.artist.equals(artist, ignoreCase = true))
                    }
                    if (match != null) {
                        playlistDao.insertTrack(
                            PlaylistTrackEntity(
                                playlistId = playlistId,
                                songId = match.id,
                                position = index++,
                                addedAt = System.currentTimeMillis(),
                            ),
                        )
                    }
                }
            }
        }
        playlistId
    }
}
