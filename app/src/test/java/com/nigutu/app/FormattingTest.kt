package com.nigutu.app

import com.nigutu.app.core.util.Formatting
import org.junit.Assert.assertEquals
import org.junit.Test

class FormattingTest {

    @Test
    fun `formats short durations`() {
        assertEquals("0:00", Formatting.duration(0))
        assertEquals("0:59", Formatting.duration(59_999))
        assertEquals("3:05", Formatting.duration(185_000))
    }

    @Test
    fun `formats long tracks with hours`() {
        assertEquals("1:02:03", Formatting.duration(3_723_000))
    }

    @Test
    fun `clamps negative durations`() {
        assertEquals("0:00", Formatting.duration(-5_000))
    }

    @Test
    fun `total length switches to hours`() {
        assertEquals("2 min", Formatting.totalLength(120_000))
        assertEquals("1 hr 1 min", Formatting.totalLength(3_660_000))
    }

    @Test
    fun `speed label is compact`() {
        assertEquals("1x", Formatting.speedLabel(1f))
        assertEquals("1.5x", Formatting.speedLabel(1.5f))
    }

    @Test
    fun `song count pluralises`() {
        assertEquals("1 song", Formatting.songCount(1))
        assertEquals("2 songs", Formatting.songCount(2))
    }
}
