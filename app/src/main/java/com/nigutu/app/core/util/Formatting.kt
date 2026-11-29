package com.nigutu.app.core.util

import java.util.Locale

object Formatting {

    /** Formats milliseconds as m:ss, or h:mm:ss for tracks longer than an hour. */
    fun duration(millis: Long): String {
        val safe = if (millis < 0) 0L else millis
        val totalSeconds = safe / 1000
        val hours = totalSeconds / 3600
        val minutes = (totalSeconds % 3600) / 60
        val seconds = totalSeconds % 60
        return if (hours > 0) {
            String.format(Locale.US, "%d:%02d:%02d", hours, minutes, seconds)
        } else {
            String.format(Locale.US, "%d:%02d", minutes, seconds)
        }
    }

    /** Human readable total length, e.g. "1 hr 12 min" / "42 min". */
    fun totalLength(millis: Long): String {
        val minutes = (if (millis < 0) 0L else millis) / 60000
        return when {
            minutes >= 60 -> String.format(Locale.US, "%d hr %d min", minutes / 60, minutes % 60)
            else -> String.format(Locale.US, "%d min", minutes)
        }
    }

    fun songCount(count: Int): String = if (count == 1) "1 song" else "$count songs"

    fun speedLabel(speed: Float): String {
        val rounded = (speed * 100).toInt() / 100f
        return if (rounded % 1f == 0f) "${rounded.toInt()}x" else "${rounded}x"
    }
}
