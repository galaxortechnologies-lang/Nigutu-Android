package com.nigutu.app.data.local

import androidx.room.Dao
import androidx.room.Embedded
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

data class PlaylistWithCount(
    @Embedded val playlist: PlaylistEntity,
    val songCount: Int,
)

@Dao
interface PlaylistDao {

    @Query(
        """
        SELECT p.*, (SELECT COUNT(*) FROM playlist_tracks AS t WHERE t.playlistId = p.id) AS songCount
        FROM playlists AS p
        ORDER BY p.createdAt DESC
        """,
    )
    fun observePlaylists(): Flow<List<PlaylistWithCount>>

    @Query(
        """
        SELECT p.*, (SELECT COUNT(*) FROM playlist_tracks AS t WHERE t.playlistId = p.id) AS songCount
        FROM playlists AS p
        WHERE p.id = :playlistId
        """,
    )
    fun observePlaylistWithCount(playlistId: Long): Flow<PlaylistWithCount?>

    @Query("SELECT * FROM playlists WHERE id = :playlistId")
    suspend fun playlistById(playlistId: Long): PlaylistEntity?

    @Query("SELECT * FROM playlists")
    suspend fun allPlaylists(): List<PlaylistEntity>

    @Insert
    suspend fun insertPlaylist(playlist: PlaylistEntity): Long

    @Query("UPDATE playlists SET name = :name WHERE id = :playlistId")
    suspend fun rename(playlistId: Long, name: String)

    @Query("DELETE FROM playlists WHERE id = :playlistId")
    suspend fun deletePlaylist(playlistId: Long)

    @Query("DELETE FROM playlist_tracks WHERE playlistId = :playlistId")
    suspend fun clearTracks(playlistId: Long)

    @Query(
        """
        SELECT s.* FROM songs AS s
        INNER JOIN playlist_tracks AS t ON s.id = t.songId
        WHERE t.playlistId = :playlistId
        ORDER BY t.position ASC
        """,
    )
    fun observeTracks(playlistId: Long): Flow<List<SongEntity>>

    @Query(
        """
        SELECT s.* FROM songs AS s
        INNER JOIN playlist_tracks AS t ON s.id = t.songId
        WHERE t.playlistId = :playlistId
        ORDER BY t.position ASC
        """,
    )
    suspend fun tracksOnce(playlistId: Long): List<SongEntity>

    @Query("SELECT COUNT(*) FROM playlist_tracks WHERE playlistId = :playlistId")
    suspend fun trackCount(playlistId: Long): Int

    @Query("SELECT COALESCE(MAX(position), -1) FROM playlist_tracks WHERE playlistId = :playlistId")
    suspend fun maxPosition(playlistId: Long): Int

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertTrack(track: PlaylistTrackEntity): Long

    @Query("DELETE FROM playlist_tracks WHERE playlistId = :playlistId AND songId = :songId")
    suspend fun removeTrack(playlistId: Long, songId: Long)

    @Query("DELETE FROM playlist_tracks WHERE songId = :songId")
    suspend fun removeSongEverywhere(songId: Long)
}
