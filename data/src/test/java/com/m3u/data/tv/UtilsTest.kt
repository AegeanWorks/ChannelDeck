package com.m3u.data.tv

import kotlin.test.Test
import kotlin.test.assertTrue

class UtilsTest {
    @Test
    fun createPinStaysWithinSixDigitRange() {
        repeat(100) {
            val pin = Utils.createPin()
            assertTrue(pin in 100000..999999)
        }
    }
}
