package com.m3u.data.tv.http

import com.m3u.data.tv.http.endpoint.DefRep
import com.m3u.data.tv.http.endpoint.Playlists
import com.m3u.data.tv.http.endpoint.Remotes
import com.m3u.data.tv.http.endpoint.SayHellos
import io.ktor.http.HttpStatusCode
import io.ktor.serialization.kotlinx.KotlinxWebsocketSerializationConverter
import io.ktor.serialization.kotlinx.json.json
import io.ktor.server.application.Application
import io.ktor.server.application.ApplicationCallPipeline
import io.ktor.server.application.call
import io.ktor.server.application.install
import io.ktor.server.cio.CIO
import io.ktor.server.engine.EmbeddedServer
import io.ktor.server.engine.embeddedServer
import io.ktor.server.plugins.contentnegotiation.ContentNegotiation
import io.ktor.server.response.respond
import io.ktor.server.routing.routing
import io.ktor.server.websocket.WebSockets
import io.ktor.server.websocket.pingPeriod
import io.ktor.server.websocket.timeout
import kotlinx.serialization.json.Json
import java.security.MessageDigest
import javax.inject.Inject
import kotlin.time.Duration.Companion.seconds

internal const val TV_PAIRING_PIN_HEADER = "X-ChannelDeck-Pin"

internal class HttpServerImpl @Inject constructor(
    private val sayHellos: SayHellos,
    private val playlists: Playlists,
    private val remotes: Remotes
) : HttpServer {
    private val lock = Any()
    private var server: EmbeddedServer<*, *>? = null

    override fun start(port: Int, pinProvider: () -> String?) {
        synchronized(lock) {
            if (server != null) return
            server = embeddedServer(CIO, port = port) {
                configureSerialization()
                configureSockets()
                configurePinAuthentication(pinProvider)
                routing {
                    sayHellos.apply(this)
                    playlists.apply(this)
                    remotes.apply(this)
                }
            }.apply { start(wait = false) }
        }
    }

    override fun stop() {
        synchronized(lock) {
            server?.stop()
            server = null
        }
    }

    private fun Application.configureSerialization() {
        install(ContentNegotiation) {
            json(Json { ignoreUnknownKeys = true })
        }
    }

    private fun Application.configureSockets() {
        install(WebSockets) {
            val json = Json { ignoreUnknownKeys = true }
            contentConverter = KotlinxWebsocketSerializationConverter(json)
            pingPeriod = 15.seconds
            timeout = 15.seconds
        }
    }

    private fun Application.configurePinAuthentication(pinProvider: () -> String?) {
        intercept(ApplicationCallPipeline.Plugins) {
            val expected = pinProvider()?.takeIf(String::isNotBlank)
            val provided = call.request.headers[TV_PAIRING_PIN_HEADER]
            if (expected == null || provided == null || !pinEquals(expected, provided)) {
                call.respond(
                    HttpStatusCode.Unauthorized,
                    DefRep(result = false, reason = "Pairing PIN is missing or invalid.")
                )
                finish()
            }
        }
    }

    private fun pinEquals(expected: String, provided: String): Boolean =
        MessageDigest.isEqual(expected.toByteArray(Charsets.UTF_8), provided.toByteArray(Charsets.UTF_8))
}
