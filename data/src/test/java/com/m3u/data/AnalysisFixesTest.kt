package com.m3u.data

import com.m3u.data.parser.epg.EpgProgramme
import com.m3u.data.parser.epg.hasValidTimes
import com.m3u.data.service.internal.buildClearKeyLicenseResponse
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

class AnalysisFixesTest {

    @Test
    fun `clear key pair is converted to a clearkey json response`() {
        val response = buildClearKeyLicenseResponse(
            "0123456789abcdef0123456789abcdef:AABBCCDDEEFF00112233445566778899"
        )
        val text = response.toString(Charsets.UTF_8)
        assertEquals(
            """{"keys":[{"kty":"oct","kid":"ASNFZ4mrze8BI0VniavN7w","k":"qrvM3e7_ABEiM0RVZneImQ"}]}""",
            text,
        )
    }

    @Test
    fun `clear key json payload is passed through unchanged`() {
        val json = """{"keys":[{"kty":"oct","kid":"a2lk","k":"a2V5"}]}"""
        assertEquals(json, buildClearKeyLicenseResponse(json).toString(Charsets.UTF_8))
    }

    @Test
    fun `clear key single value stays as provided bytes`() {
        assertEquals(
            "already-encoded-key",
            buildClearKeyLicenseResponse("already-encoded-key").toString(Charsets.UTF_8),
        )
    }

    @Test
    fun `epg timestamps accept common xmltv offset variants`() {
        assertNotNull(EpgProgramme.readEpochMillisecondsOrNull("20261215120000 +0300"))
        assertNotNull(EpgProgramme.readEpochMillisecondsOrNull("20261215120000 +03:00"))
        assertNotNull(EpgProgramme.readEpochMillisecondsOrNull("20261215120000"))
        assertNull(EpgProgramme.readEpochMillisecondsOrNull("not-a-date"))
        assertNull(EpgProgramme.readEpochMillisecondsOrNull(""))
    }

    @Test
    fun `epg programme validity skips only unparseable timestamps`() {
        val valid = EpgProgramme(
            channel = "trt1",
            start = "20261215120000 +0300",
            stop = "20261215130000 +0300",
            categories = emptyList(),
        )
        val malformed = valid.copy(start = "garbage")
        val openEnded = valid.copy(stop = null)
        val missingStart = valid.copy(start = null)
        assertTrue(valid.hasValidTimes())
        assertFalse(malformed.hasValidTimes())
        assertTrue(openEnded.hasValidTimes())
        assertFalse(missingStart.hasValidTimes())
    }
}
