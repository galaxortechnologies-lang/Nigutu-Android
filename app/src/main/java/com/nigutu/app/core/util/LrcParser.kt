package com.nigutu.app.core.util

import com.nigutu.app.core.model.LyricLine
import com.nigutu.app.core.model.Lyrics

/**
 * Parses LRC timestamped lyrics. Supports multiple timestamps per line
 * ("[00:12.00][01:20.50]chorus") and offsets ("[offset:+250]").
 */
object LrcParser {

    private val timestamp = Regex("\\[(\\d{1,3}):(\\d{1,2})(?:[.:](\\d{1,3}))?]")
    private val offsetTag = Regex("\\[offset:\\s*([+-]?\\d+)]")

    fun parse(raw: String, source: String = "LRCLIB"): Lyrics? {
        if (raw.isBlank()) return null
        val offset = offsetTag.find(raw)?.groupValues?.get(1)?.toLongOrNull() ?: 0L
        val lines = mutableListOf<LyricLine>()

        raw.lines().forEach { line ->
            val stamps = timestamp.findAll(line).toList()
            if (stamps.isEmpty()) return@forEach
            val text = line.substring(stamps.last().range.last + 1).trim()
            stamps.forEach { match ->
                val minutes = match.groupValues[1].toLongOrNull() ?: return@forEach
                val seconds = match.groupValues[2].toLongOrNull() ?: return@forEach
                val fractionRaw = match.groupValues[3]
                val fraction = when (fractionRaw.length) {
                    0 -> 0L
                    1 -> fractionRaw.toLong() * 100
                    2 -> fractionRaw.toLong() * 10
                    else -> fractionRaw.take(3).toLong()
                }
                val timeMs = minutes * 60_000 + seconds * 1_000 + fraction + offset
                lines += LyricLine(timeMs.coerceAtLeast(0L), text)
            }
        }

        if (lines.isEmpty()) {
            return if (raw.isNotBlank()) Lyrics.plain(raw, source) else null
        }
        return Lyrics(
            synced = true,
            lines = lines.sortedWith(compareBy({ it.timeMs }, { it.text })),
            source = source,
        )
    }
}
