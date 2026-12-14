package com.m3u.tv

import kotlin.test.Test
import kotlin.test.assertEquals

class TvChannelLabelsTest {
    @Test
    fun `strips country and quality decorators from merged playlist names`() {
        assertEquals("ATV", channelDisplayTitle("ATV (Turkiye) (1080p)"))
        assertEquals("Kanal D", channelDisplayTitle("Kanal D (Turkiye) (1080p)"))
        assertEquals("NOW", channelDisplayTitle("NOW (720p)"))
        assertEquals("TRT 1", channelDisplayTitle("TRT 1 (1440p)"))
        assertEquals("Star TV", channelDisplayTitle("Star TV (Turkiye) (720p)"))
    }

    @Test
    fun `strips bracketed availability flags`() {
        assertEquals(
            "Show TV",
            channelDisplayTitle("Show TV (1080p) [Geo-blocked]"),
        )
        assertEquals(
            "Kanal 7",
            channelDisplayTitle("Kanal 7 [Not 24/7]"),
        )
    }

    @Test
    fun `keeps meaningful parenthetical text`() {
        assertEquals(
            "Kanal 26 (Ankara)",
            channelDisplayTitle("Kanal 26 (Ankara)"),
        )
    }

    @Test
    fun `falls back to the raw name when cleanup removes everything`() {
        assertEquals("(1080p)", channelDisplayTitle("(1080p)"))
        assertEquals("", channelDisplayTitle("   "))
    }
}
