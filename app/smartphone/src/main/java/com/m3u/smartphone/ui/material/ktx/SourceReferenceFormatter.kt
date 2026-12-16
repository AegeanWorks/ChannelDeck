package com.m3u.smartphone.ui.material.ktx

import com.m3u.core.foundation.util.basic.sanitizeDisplayText

private const val MAX_SOURCE_REFERENCE_LENGTH = 256

/**
 * Returns only the part of a source reference that is useful for identification
 * without exposing credentials commonly embedded in URLs.
 */
/**
 * Removes embedded URL credentials (user:password@) while keeping the full
 * address so users can still copy a playlist source without leaking secrets.
 */
internal fun String.redactedSourceUrl(): String {
    val clean = trim()
    val schemeSeparator = clean.indexOf("://")
    if (schemeSeparator <= 0) return clean
    val scheme = clean.substring(0, schemeSeparator)
    val remainder = clean.substring(schemeSeparator + 3)
    val authorityEnd = remainder.indexOfAny(charArrayOf('/', '?', '#'))
        .let { if (it == -1) remainder.length else it }
    val authority = remainder.substring(0, authorityEnd)
    val userInfoEnd = authority.lastIndexOf('@')
    if (userInfoEnd == -1) return clean
    val host = authority.substring(userInfoEnd + 1)
    return "$scheme://$host${remainder.substring(authorityEnd)}"
}

internal fun String.safeSourceReference(): String? {
    // Strip unsafe controls without truncating first. Truncating before removing URL user info
    // could turn a long credential into what looks like a safe authority.
    val clean = sanitizeDisplayText(
        maximumCharacters = length,
        maximumUtf8Bytes = Int.MAX_VALUE,
    ).trim()
    if (clean.isEmpty()) return null

    val schemeSeparator = clean.indexOf("://")
    if (schemeSeparator <= 0) return null
    val scheme = clean.substring(0, schemeSeparator).lowercase()
    val remainder = clean.substring(schemeSeparator + 3)

    return when (scheme) {
        "http", "https" -> {
            val authority = remainder
                .substringBefore('/')
                .substringBefore('?')
                .substringBefore('#')
                .substringAfterLast('@')
                .takeIf(String::isNotBlank)
                ?: return null
            "$scheme://$authority"
                .take(MAX_SOURCE_REFERENCE_LENGTH)
        }

        "content", "file" -> remainder
            .substringBefore('?')
            .substringBefore('#')
            .trimEnd('/')
            .substringAfterLast('/')
            .substringAfterLast(':')
            .takeIf(String::isNotBlank)
            ?.take(MAX_SOURCE_REFERENCE_LENGTH)

        else -> null
    }
}
