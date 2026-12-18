package com.m3u.data.parser

import com.m3u.data.api.SYNTHETIC_NETWORK_FAILURE_CODE
import java.io.IOException
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertNull
import kotlinx.coroutines.runBlocking
import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Protocol
import okhttp3.Response
import okhttp3.ResponseBody.Companion.toResponseBody

class ParserUtilsTest {
    private val json = Json { ignoreUnknownKeys = true }

    @Test
    fun `newCallOrThrow reports synthetic network failure as IOException`() {
        val utils = ParserUtils(json, syntheticFailureClient())

        val error = assertFailsWith<IOException> {
            runBlocking { utils.newCallOrThrow<Map<String, String>>("https://example.invalid") }
        }

        assertEquals("Network request failed", error.message)
    }

    @Test
    fun `newCall returns null for synthetic network failure`() {
        val utils = ParserUtils(json, syntheticFailureClient())

        assertNull(runBlocking { utils.newCall<Map<String, String>>("https://example.invalid") })
    }

    @Test
    fun `newSequenceCall yields nothing for synthetic network failure`() {
        val utils = ParserUtils(json, syntheticFailureClient())

        val result = utils.newSequenceCall<Map<String, String>>("https://example.invalid").toList()

        assertEquals(emptyList(), result)
    }

    private fun syntheticFailureClient(): OkHttpClient = OkHttpClient.Builder()
        .addInterceptor { chain ->
            Response.Builder()
                .request(chain.request())
                .protocol(Protocol.HTTP_1_1)
                .code(SYNTHETIC_NETWORK_FAILURE_CODE)
                .message("Network request failed")
                .body(
                    """{"error":"Network request failed"}"""
                        .toResponseBody("application/json".toMediaType())
                )
                .build()
        }
        .build()
}
