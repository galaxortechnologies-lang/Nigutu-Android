package com.nigutu.app.data.lyrics

import com.nigutu.app.core.di.IoDispatcher
import com.nigutu.app.core.model.Lyrics
import com.nigutu.app.core.model.Song
import com.nigutu.app.core.util.LrcParser
import com.nigutu.app.domain.repository.LyricsRepository
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder
import javax.inject.Inject
import javax.inject.Singleton

/** A source of lyrics. Additional sources can be added without touching the repositories. */
interface LyricsProvider {
    val name: String
    suspend fun find(song: Song): Lyrics?
}

@Singleton
class LrcLibLyricsProvider @Inject constructor(
    @IoDispatcher private val ioDispatcher: CoroutineDispatcher,
) : LyricsProvider {

    override val name: String = "LRCLIB"

    override suspend fun find(song: Song): Lyrics? = withContext(ioDispatcher) {
        fetch(buildGetUrl(song)) ?: fetch(buildSearchUrl(song))
    }

    private fun buildGetUrl(song: Song): String = buildString {
        append("https://lrclib.net/api/get?")
        append("track_name=").append(encode(song.title))
        append("&artist_name=").append(encode(song.artist))
        if (song.album.isNotBlank()) append("&album_name=").append(encode(song.album))
        if (song.durationMs > 0) append("&duration=").append(song.durationMs / 1000)
    }

    private fun buildSearchUrl(song: Song): String =
        "https://lrclib.net/api/search?q=" + encode("${song.artist} ${song.title}")

    private fun encode(value: String): String = URLEncoder.encode(value, "UTF-8")

    private fun fetch(url: String): Lyrics? {
        var connection: HttpURLConnection? = null
        return try {
            connection = (URL(url).openConnection() as HttpURLConnection).apply {
                requestMethod = "GET"
                connectTimeout = 8_000
                readTimeout = 8_000
                setRequestProperty("Accept", "application/json")
                setRequestProperty("User-Agent", USER_AGENT)
            }
            if (connection.responseCode !in 200..299) return null
            val body = connection.inputStream.bufferedReader().use { it.readText() }
            parse(body)
        } catch (_: Exception) {
            null
        } finally {
            connection?.disconnect()
        }
    }

    private fun parse(body: String): Lyrics? {
        val trimmed = body.trim()
        if (trimmed.isEmpty()) return null
        val entries: List<JSONObject> = if (trimmed.startsWith("[")) {
            val array = org.json.JSONArray(trimmed)
            (0 until array.length()).mapNotNull { array.optJSONObject(it) }
        } else {
            listOf(JSONObject(trimmed))
        }
        entries.forEach { entry ->
            if (entry.optBoolean("instrumental", false)) return null
            val synced = entry.optString("syncedLyrics").takeIf { it.isNotBlank() }
            if (synced != null) {
                LrcParser.parse(synced, name)?.let { return it }
            }
            val plain = entry.optString("plainLyrics").takeIf { it.isNotBlank() }
            if (plain != null) return Lyrics.plain(plain, name)
        }
        return null
    }

    private companion object {
        const val USER_AGENT = "Nigutu/0.1.0 (https://github.com/galaxortechnologies-lang/Nigutu-Android)"
    }
}

@Singleton
class DefaultLyricsRepository @Inject constructor(
    private val provider: LrcLibLyricsProvider,
) : LyricsRepository {

    override suspend fun lyricsFor(song: Song): Lyrics? = provider.find(song)
}
