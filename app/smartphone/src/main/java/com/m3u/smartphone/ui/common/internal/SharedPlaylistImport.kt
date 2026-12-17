package com.m3u.smartphone.ui.common.internal

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

data class SharedPlaylistImport(
    val title: String,
    val url: String?,
    val localUri: String?,
)

object SharedPlaylistImportStore {
    private val _pending = MutableStateFlow<SharedPlaylistImport?>(null)
    val pending: StateFlow<SharedPlaylistImport?> = _pending.asStateFlow()

    fun publish(value: SharedPlaylistImport?) {
        _pending.value = value
    }

    fun consume(): SharedPlaylistImport? {
        val value = _pending.value
        _pending.value = null
        return value
    }
}
