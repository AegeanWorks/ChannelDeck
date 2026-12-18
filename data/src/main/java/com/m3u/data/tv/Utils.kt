package com.m3u.data.tv

import java.net.InetAddress
import java.net.NetworkInterface
import java.net.ServerSocket
import java.security.SecureRandom

internal object Utils {
    private const val PIN_MIN = 100000
    private const val PIN_SPAN = 900000
    private val secureRandom = SecureRandom()

    fun findPort(): Int = ServerSocket(0).use { it.localPort }

    fun createPin(): Int = PIN_MIN + secureRandom.nextInt(PIN_SPAN)

    fun getLocalHostAddress(): String? = NetworkInterface
        .getNetworkInterfaces()
        .asSequence()
        .flatMap { networkInterface -> networkInterface.inetAddresses.asSequence() }
        .firstOrNull { it.isLocalAddress() }
        ?.hostAddress

    private fun InetAddress.isLocalAddress(): Boolean = runCatching {
        isSiteLocalAddress && !isLoopbackAddress && hostAddress?.contains(':') == false
    }.getOrDefault(false)
}
