package com.nigutu.app.core.model

data class Song(
    val id: Long,
    val title: String,
    val artist: String,
    val album: String,
    val albumId: Long,
    val durationMs: Long,
    val uri: String,
    val artworkUri: String?,
    val trackNumber: Int = 0,
    val year: Int = 0,
    val dateAdded: Long = 0L,
    val sizeBytes: Long = 0L,
)

data class Album(
    val id: Long,
    val name: String,
    val artist: String,
    val songCount: Int,
    val artworkUri: String?,
)

data class Artist(
    val name: String,
    val songCount: Int,
    val albumCount: Int,
)

data class Playlist(
    val id: Long,
    val name: String,
    val createdAt: Long,
    val songCount: Int = 0,
)

data class LyricLine(
    val timeMs: Long,
    val text: String,
)

data class Lyrics(
    val synced: Boolean,
    val lines: List<LyricLine>,
    val source: String,
) {
    /** Index of the line that should be highlighted at [positionMs], or -1 before the first line. */
    fun activeLineIndex(positionMs: Long): Int {
        if (lines.isEmpty()) return -1
        var low = 0
        var high = lines.size - 1
        var answer = -1
        while (low <= high) {
            val mid = (low + high) / 2
            if (lines[mid].timeMs <= positionMs) {
                answer = mid
                low = mid + 1
            } else {
                high = mid - 1
            }
        }
        return answer
    }

    companion object {
        fun plain(text: String, source: String): Lyrics = Lyrics(
            synced = false,
            lines = text.lines().filter { it.isNotBlank() }.map { LyricLine(0L, it.trim()) },
            source = source,
        )
    }
}

enum class RepeatMode { OFF, ALL, ONE }
