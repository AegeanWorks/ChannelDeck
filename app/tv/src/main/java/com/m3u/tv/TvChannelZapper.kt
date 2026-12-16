package com.m3u.tv

import android.view.KeyEvent

object TvChannelZapper {
    @Volatile
    var onNext: (() -> Unit)? = null

    @Volatile
    var onPrevious: (() -> Unit)? = null

    @Volatile
    var enabled: Boolean = true

    fun handle(event: KeyEvent): Boolean {
        if (!enabled) return false
        if (event.action != KeyEvent.ACTION_DOWN || event.repeatCount > 0) return false
        return when (event.keyCode) {
            KeyEvent.KEYCODE_CHANNEL_UP,
            KeyEvent.KEYCODE_PAGE_UP,
            KeyEvent.KEYCODE_MEDIA_PREVIOUS -> {
                val handler = onPrevious ?: return false
                handler()
                true
            }

            KeyEvent.KEYCODE_CHANNEL_DOWN,
            KeyEvent.KEYCODE_PAGE_DOWN,
            KeyEvent.KEYCODE_MEDIA_NEXT -> {
                val handler = onNext ?: return false
                handler()
                true
            }

            else -> false
        }
    }
}
