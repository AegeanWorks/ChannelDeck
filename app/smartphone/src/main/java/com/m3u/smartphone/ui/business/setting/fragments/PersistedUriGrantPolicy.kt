package com.m3u.smartphone.ui.business.setting.fragments

private const val CONTENT_SCHEME = "content"

internal fun requiresPersistableUriGrant(scheme: String?): Boolean =
    scheme.equals(CONTENT_SCHEME, ignoreCase = true)
