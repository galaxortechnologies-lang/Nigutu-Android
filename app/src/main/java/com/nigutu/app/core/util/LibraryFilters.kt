package com.nigutu.app.core.util

import com.nigutu.app.core.model.Album
import com.nigutu.app.core.model.Artist
import com.nigutu.app.core.model.Song

enum class SongSort(val label: String) {
    TITLE("Title"),
    ARTIST("Artist"),
    RECENT("Recent"),
    DURATION("Length"),
}

object LibraryFilters {

    private const val UNKNOWN_ARTIST = "Unknown artist"
    private const val UNKNOWN_ALBUM = "Unknown album"

    fun matches(song: Song, query: String): Boolean {
        val q = query.trim()
        if (q.isEmpty()) return true
        return song.title.contains(q, ignoreCase = true) ||
            song.artist.contains(q, ignoreCase = true) ||
            song.album.contains(q, ignoreCase = true)
    }

    fun songs(songs: List<Song>, query: String): List<Song> =
        songs.filter { matches(it, query) }

    fun albums(songs: List<Song>): List<Album> =
        songs.groupBy { it.albumId }
            .map { (albumId, tracks) ->
                val first = tracks.first()
                Album(
                    id = albumId,
                    name = first.album.ifBlank { UNKNOWN_ALBUM },
                    artist = first.artist.ifBlank { UNKNOWN_ARTIST },
                    songCount = tracks.size,
                    artworkUri = tracks.firstNotNullOfOrNull { it.artworkUri },
                )
            }
            .sortedBy { it.name.lowercase() }

    fun artists(songs: List<Song>): List<Artist> =
        songs.groupBy { it.artist.ifBlank { UNKNOWN_ARTIST } }
            .map { (name, tracks) ->
                Artist(
                    name = name,
                    songCount = tracks.size,
                    albumCount = tracks.map { it.albumId }.distinct().size,
                )
            }
            .sortedBy { it.name.lowercase() }

    fun songsOfAlbum(songs: List<Song>, albumId: Long): List<Song> =
        songs.filter { it.albumId == albumId }
            .sortedWith(compareBy({ it.trackNumber }, { it.title.lowercase() }))

    fun songsOfArtist(songs: List<Song>, artist: String): List<Song> =
        songs.filter { it.artist.equals(artist, ignoreCase = true) }
            .sortedBy { it.title.lowercase() }

    fun searchAlbums(albums: List<Album>, query: String): List<Album> {
        val q = query.trim()
        if (q.isEmpty()) return albums
        return albums.filter {
            it.name.contains(q, ignoreCase = true) || it.artist.contains(q, ignoreCase = true)
        }
    }

    fun searchArtists(artists: List<Artist>, query: String): List<Artist> {
        val q = query.trim()
        if (q.isEmpty()) return artists
        return artists.filter { it.name.contains(q, ignoreCase = true) }
    }

    fun sorted(songs: List<Song>, sort: SongSort): List<Song> = when (sort) {
        SongSort.TITLE -> songs.sortedBy { it.title.lowercase() }
        SongSort.ARTIST -> songs.sortedWith(
            compareBy({ it.artist.lowercase() }, { it.album.lowercase() }, { it.trackNumber }),
        )
        SongSort.RECENT -> songs.sortedByDescending { it.dateAdded }
        SongSort.DURATION -> songs.sortedByDescending { it.durationMs }
    }

    fun shuffleForDailyPick(songs: List<Song>, seed: Int, limit: Int): List<Song> {
        if (songs.isEmpty()) return emptyList()
        return songs.shuffled(kotlin.random.Random(seed)).take(limit)
    }
}
