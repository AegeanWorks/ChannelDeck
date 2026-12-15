package com.m3u.tv

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class ManualM3uValidationTest {

    @Test
    fun acceptsValidHttpAndHttpsUrlsAndTrimsWhitespace() {
        val result = validateManualM3uInput(
            title = "  Turkey IPTV  ",
            url = "  https://raw.githubusercontent.com/AegeanWorks/tr-iptv/main/tr-verified.m3u  ",
        )
        assertEquals(
            "Turkey IPTV" to "https://raw.githubusercontent.com/AegeanWorks/tr-iptv/main/tr-verified.m3u",
            result,
        )
    }

    @Test
    fun rejectsBlankTitleOrUrl() {
        assertNull(validateManualM3uInput("", "https://example.com/list.m3u"))
        assertNull(validateManualM3uInput("   ", "https://example.com/list.m3u"))
        assertNull(validateManualM3uInput("My TV", ""))
        assertNull(validateManualM3uInput("My TV", "   "))
    }

    @Test
    fun rejectsNonHttpSchemesAndMissingHosts() {
        assertNull(validateManualM3uInput("My TV", "file:///sdcard/list.m3u"))
        assertNull(validateManualM3uInput("My TV", "ftp://example.com/list.m3u"))
        assertNull(validateManualM3uInput("My TV", "https://"))
        assertNull(validateManualM3uInput("My TV", "not-a-url"))
    }
}
