package com.nigutu.app.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import com.nigutu.app.core.model.Playlist
import com.nigutu.app.core.model.Song

@Database(
    entities = [
        SongEntity::class,
        FavoriteEntity::class,
        PlaylistEntity::class,
        PlaylistTrackEntity::class,
        HistoryEntity::class,
    ],
    version = 1,
    exportSchema = true,
)
abstract class NigutuDatabase : RoomDatabase() {
    abstract fun songDao(): SongDao
    abstract fun favoriteDao(): FavoriteDao
    abstract fun playlistDao(): PlaylistDao
    abstract fun historyDao(): HistoryDao

    companion object {
        const val NAME = "nigutu.db"
    }
}

fun SongEntity.toDomain(): Song = Song(
    id = id,
    title = title,
    artist = artist,
    album = album,
    albumId = albumId,
    durationMs = durationMs,
    uri = uri,
    artworkUri = artworkUri,
    trackNumber = trackNumber,
    year = year,
    dateAdded = dateAdded,
    sizeBytes = sizeBytes,
)

fun Song.toEntity(): SongEntity = SongEntity(
    id = id,
    title = title,
    artist = artist,
    album = album,
    albumId = albumId,
    durationMs = durationMs,
    uri = uri,
    artworkUri = artworkUri,
    trackNumber = trackNumber,
    year = year,
    dateAdded = dateAdded,
    sizeBytes = sizeBytes,
)

fun List<SongEntity>.toDomain(): List<Song> = map { it.toDomain() }

fun PlaylistWithCount.toDomain(): Playlist = Playlist(
    id = playlist.id,
    name = playlist.name,
    createdAt = playlist.createdAt,
    songCount = songCount,
)
