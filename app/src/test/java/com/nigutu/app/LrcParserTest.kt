package com.nigutu.app

import com.nigutu.app.core.util.LrcParser
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class LrcParserTest {

    @Test
    fun `parses timestamped lines in order`() {
        val raw = """
            [00:12.00]First line
            [00:15.50]Second line
            [00:20.25]Third line
        """.trimIndent()

        val lyrics = LrcParser.parse(raw)

        assertNotNull(lyrics)
        requireNotNull(lyrics)
        assertTrue(lyrics.synced)
        assertEquals(3, lyrics.lines.size)
        assertEquals(12_000L, lyrics.lines[0].timeMs)
        assertEquals(15_500L, lyrics.lines[1].timeMs)
        assertEquals(20_250L, lyrics.lines[2].timeMs)
        assertEquals("First line", lyrics.lines[0].text)
    }

    @Test
    fun `expands multiple timestamps on one line`() {
        val lyrics = LrcParser.parse("[00:10.00][01:30.00]chorus")
        requireNotNull(lyrics)
        assertEquals(2, lyrics.lines.size)
        assertEquals(90_000L, lyrics.lines[1].timeMs)
        assertEquals("chorus", lyrics.lines[1].text)
    }

    @Test
    fun `applies offset tag`() {
        val lyrics = LrcParser.parse("[offset:+500]\n[00:10.00]shifted")
        requireNotNull(lyrics)
        assertEquals(10_500L, lyrics.lines[0].timeMs)
    }

    @Test
    fun `falls back to plain lyrics when unsynced`() {
        val lyrics = LrcParser.parse("just words\nno stamps")
        requireNotNull(lyrics)
        assertFalse(lyrics.synced)
        assertEquals(2, lyrics.lines.size)
    }

    @Test
    fun `returns null for blank input`() {
        assertNull(LrcParser.parse("   "))
    }

    @Test
    fun `active line index follows playback position`() {
        val lyrics = LrcParser.parse("[00:00.00]a\n[00:05.00]b\n[00:10.00]c")
        requireNotNull(lyrics)
        assertEquals(0, lyrics.activeLineIndex(0))
        assertEquals(0, lyrics.activeLineIndex(4_999))
        assertEquals(1, lyrics.activeLineIndex(5_000))
        assertEquals(2, lyrics.activeLineIndex(60_000))
        assertEquals(-1, LrcParser.parse("plain text")!!.activeLineIndex(-1))
    }
}
