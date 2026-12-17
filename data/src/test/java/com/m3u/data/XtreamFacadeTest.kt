package com.m3u.data

import com.m3u.data.parser.xtream.XtreamParser
import com.m3u.data.parser.xtream.XtreamParserImpl
import dev.oxyroid.parser.xtream.XtreamInput
import kotlinx.coroutines.runBlocking
import mockwebserver3.MockResponse
import mockwebserver3.MockWebServer
import okhttp3.OkHttpClient
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith

class XtreamFacadeTest {
    @Test
    fun getXtreamOutputRejectsErrorPayloadWithoutUserInfo() {
        val server = MockWebServer()
        server.enqueue(MockResponse(body = """{"error":"invalid credentials"}"""))
        server.start()
        try {
            val parser: XtreamParser = XtreamParserImpl(OkHttpClient())
            val input = XtreamInput(
                basicUrl = server.url("/").toString().removeSuffix("/"),
                username = "demo",
                password = "wrong",
                type = null,
            )

            val error = assertFailsWith<IllegalStateException> {
                runBlocking { parser.getXtreamOutput(input) }
            }
            assertEquals("Xtream account is not active.", error.message)
        } finally {
            server.close()
        }
    }

    @Test
    fun getXtreamOutputRejectsInactiveAccount() {
        val server = MockWebServer()
        server.enqueue(
            MockResponse(
                body = """
                {
                  "user_info": {"username": "demo", "status": "Disabled"},
                  "server_info": {"server_protocol": "http", "port": "80"}
                }
                """.trimIndent()
            )
        )
        server.start()
        try {
            val parser: XtreamParser = XtreamParserImpl(OkHttpClient())
            val input = XtreamInput(
                basicUrl = server.url("/").toString().removeSuffix("/"),
                username = "demo",
                password = "pwd",
                type = null,
            )

            assertFailsWith<IllegalStateException> {
                runBlocking { parser.getXtreamOutput(input) }
            }
        } finally {
            server.close()
        }
    }
}
