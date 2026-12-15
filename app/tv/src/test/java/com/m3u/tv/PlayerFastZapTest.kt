package com.m3u.tv

import androidx.media3.common.MimeTypes
import com.m3u.data.service.internal.FAST_ZAP_BUFFER_FOR_PLAYBACK_AFTER_REBUFFER_MS
import com.m3u.data.service.internal.FAST_ZAP_BUFFER_FOR_PLAYBACK_MS
import com.m3u.data.service.internal.FAST_ZAP_MAX_BUFFER_MS
import com.m3u.data.service.internal.FAST_ZAP_MIN_BUFFER_MS
import com.m3u.data.service.internal.inferInitialMimetype
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue

class PlayerFastZapTest {

    @Test
    fun infersHlsForM3u8UrlsWithOrWithoutQueryParameters() {
        assertEquals(
            MimeTypes.APPLICATION_M3U8,
            inferInitialMimetype("https://tv-trt1.medya.trt.com.tr/master.m3u8"),
        )
        assertEquals(
            MimeTypes.APPLICATION_M3U8,
            inferInitialMimetype("https://demiroren.daioncdn.net/kanald/kanald.m3u8?app=kanald_web&ce=3"),
        )
        assertEquals(
            MimeTypes.APPLICATION_M3U8,
            inferInitialMimetype("  HTTPS://EXAMPLE.COM/LIVE.M3U8#top  "),
        )
    }

    @Test
    fun infersDashAndRtspAndReturnsNullForOpaqueUrls() {
        assertEquals(
            MimeTypes.APPLICATION_MPD,
            inferInitialMimetype("https://example.com/stream/manifest.mpd?hd=1"),
        )
        assertEquals(
            MimeTypes.APPLICATION_RTSP,
            inferInitialMimetype("rtsp://192.168.1.50:554/live"),
        )
        assertNull(inferInitialMimetype("https://example.com/live/channel1"))
        assertNull(inferInitialMimetype(""))
    }

    @Test
    fun fastZapBufferThresholdsAreLowerThanMedia3Defaults() {
        assertTrue(FAST_ZAP_BUFFER_FOR_PLAYBACK_MS in 200..1_000)
        assertTrue(FAST_ZAP_BUFFER_FOR_PLAYBACK_AFTER_REBUFFER_MS in 500..2_500)
        assertTrue(FAST_ZAP_MIN_BUFFER_MS >= FAST_ZAP_BUFFER_FOR_PLAYBACK_AFTER_REBUFFER_MS)
        assertTrue(FAST_ZAP_MAX_BUFFER_MS >= FAST_ZAP_MIN_BUFFER_MS)
    }
}
