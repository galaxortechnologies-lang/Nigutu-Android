package com.nigutu.app

import com.nigutu.app.core.model.Song
import com.nigutu.app.core.util.LibraryFilters
import com.nigutu.app.core.util.SongSort
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class LibraryFiltersTest {

    private fun song(
        id: Long,
        title: String,
        artist: String = "Anup",
        album: String = "Nigutu Sessions",
        albumId: Long = 1L,
        track: Int = 1,
        duration: Long = 180_000L,
        dateAdded: Long = id,
    ) = Song(
        id = id,
        title = title,
        artist = artist,
        album = album,
        albumId = albumId,
        durationMs = duration,
        uri = "content://media/external/audio/media/$id",
        artworkUri = null,
        trackNumber = track,
        year = 2026,
        dateAdded = dateAdded,
        sizeBytes = 1_000L,
    )

    private val library = listOf(
        song(1, "Midnight Drive", "Anup", track = 2, duration = 200_000L),
        song(2, "Golden Hour", "Anup", track = 1, duration = 120_000L),
        song(3, "Charcoal Sky", "Riya", album = "Other", albumId = 2L, duration = 300_000L),
    )

    @Test
    fun `search matches title artist and album case insensitively`() {
        assertEquals(listOf("Midnight Drive"), LibraryFilters.songs(library, "midnight").map { it.title })
        assertEquals(listOf("Midnight Drive", "Golden Hour"), LibraryFilters.songs(library, "ANUP").map { it.title })
        assertEquals(listOf("Charcoal Sky"), LibraryFilters.songs(library, "other").map { it.title })
    }

    @Test
    fun `blank search returns everything`() {
        assertEquals(3, LibraryFilters.songs(library, "  ").size)
    }

    @Test
    fun `albums group songs and count them`() {
        val albums = LibraryFilters.albums(library)
        assertEquals(2, albums.size)
        val sessions = albums.first { it.id == 1L }
        assertEquals(2, sessions.songCount)
        assertEquals("Nigutu Sessions", sessions.name)
    }

    @Test
    fun `artists are aggregated across albums`() {
        val artists = LibraryFilters.artists(library)
        assertEquals(2, artists.size)
        val anup = artists.first { it.name == "Anup" }
        assertEquals(2, anup.songCount)
    }

    @Test
    fun `album songs follow track numbers`() {
        val ordered = LibraryFilters.songsOfAlbum(library, 1L)
        assertEquals(listOf("Golden Hour", "Midnight Drive"), ordered.map { it.title })
    }

    @Test
    fun `sorting by title artist and length`() {
        assertEquals(
            listOf("Charcoal Sky", "Golden Hour", "Midnight Drive"),
            LibraryFilters.sorted(library, SongSort.TITLE).map { it.title },
        )
        assertEquals("Anup", LibraryFilters.sorted(library, SongSort.ARTIST).first().artist)
        assertEquals("Charcoal Sky", LibraryFilters.sorted(library, SongSort.DURATION).first().title)
    }

    @Test
    fun `shuffle pick is deterministic and bounded`() {
        val a = LibraryFilters.shuffleForDailyPick(library, seed = 42, limit = 2)
        val b = LibraryFilters.shuffleForDailyPick(library, seed = 42, limit = 2)
        assertEquals(a.map { it.id }, b.map { it.id })
        assertEquals(2, a.size)
        assertFalse(a.isEmpty())
        assertTrue(LibraryFilters.shuffleForDailyPick(emptyList(), 1, 5).isEmpty())
    }
}
