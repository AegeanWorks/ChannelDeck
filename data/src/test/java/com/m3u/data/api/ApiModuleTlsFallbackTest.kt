package com.m3u.data.api

import java.io.IOException
import java.net.InetAddress
import java.net.SocketTimeoutException
import java.security.cert.CertificateExpiredException
import javax.net.ssl.SSLHandshakeException
import javax.net.ssl.SSLPeerUnverifiedException
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse
import kotlin.test.assertTrue
import mockwebserver3.MockResponse
import mockwebserver3.MockWebServer
import okhttp3.Request
import okhttp3.tls.HandshakeCertificates
import okhttp3.tls.HeldCertificate

class ApiModuleTlsFallbackTest {
    @Test
    fun `certificate failures are distinguished from other IO failures`() {
        val handshake = SSLHandshakeException("certificate failed").apply {
            initCause(CertificateExpiredException())
        }

        assertTrue(isCertificateFailure(handshake))
        assertTrue(isCertificateFailure(SSLPeerUnverifiedException("hostname mismatch")))
        assertFalse(isCertificateFailure(SocketTimeoutException("timeout")))
        assertFalse(isCertificateFailure(IOException("connection reset")))
    }

    @Test
    fun `provided client retries untrusted stream certificate with permissive TLS`() {
        val certificate = HeldCertificate.Builder()
            .addSubjectAlternativeName("127.0.0.1")
            .commonName("127.0.0.1")
            .build()
        val serverCertificates = HandshakeCertificates.Builder()
            .heldCertificate(certificate)
            .build()
        val server = MockWebServer()
        server.useHttps(serverCertificates.sslSocketFactory())
        server.enqueue(MockResponse(body = "ok"))
        server.start(InetAddress.getByName("127.0.0.1"), 0)
        try {
            val url = server.url("/playlist.m3u8").newBuilder()
                .host("127.0.0.1")
                .build()
            val request = Request.Builder().url(url).build()
            val strictError = assertFailsWith<IOException> {
                okhttp3.OkHttpClient().newCall(request).execute()
            }
            assertTrue(isCertificateFailure(strictError), "unexpected strict error: $strictError")

            val client = ApiModule.provideOkhttpClient()
            val response = client.newCall(request).execute()

            response.use {
                assertEquals(200, it.code, it.peekBody(512).string())
                assertEquals("ok", it.body.string())
            }
        } finally {
            server.close()
        }
    }
}
