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

    @Test
    fun rejectsUrlsWithWhitespaceOrUnsafeHostCharacters() {
        assertNull(validateManualM3uInput("My TV", "https://example.com/a b.m3u"))
        assertNull(validateManualM3uInput("My TV", "https://example.com/list\t.m3u"))
        assertNull(validateManualM3uInput("My TV", "https://example.com\\list.m3u"))
        assertNull(validateManualM3uInput("My TV", "https://example.com?x=1"))
        assertNull(validateManualM3uInput("My TV", "https://example.com#frag"))
    }

    @Test
    fun rejectsQueryOrFragmentCharactersInUserInfo() {
        assertNull(validateManualM3uInput("My TV", "https://user?x:pass@example.com/list.m3u"))
        assertNull(validateManualM3uInput("My TV", "https://user#frag:pass@example.com/list.m3u"))
        assertNull(validateManualM3uInput("My TV", "https://evil.com?@example.com/list.m3u"))
    }

    @Test
    fun acceptsHttpBasicCredentialUrls() {
        val basicAuth = "http://user:pass@example.com/list.m3u"
        assertEquals("My TV" to basicAuth, validateManualM3uInput("My TV", basicAuth))
        val usernameOnly = "https://user@example.com/list.m3u"
        assertEquals("My TV" to usernameOnly, validateManualM3uInput("My TV", usernameOnly))
    }
}
