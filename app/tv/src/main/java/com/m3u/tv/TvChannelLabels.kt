package com.m3u.tv

import com.m3u.core.foundation.util.basic.title
import com.m3u.data.database.model.Channel

private val bracketedFlagPattern = Regex("""\[[^\]]*]""")

private val qualityGroupPattern = Regex(
    """\(\s*[^()]*\b(?:2160p?|1440p?|1080[pi]?|900p?|720p?|576p?|480p?|4k|uhd|fhd)\b[^()]*\)""",
    RegexOption.IGNORE_CASE
)

private val countryGroupPattern = Regex(
    """\(\s*(?:turkey|t[üu]rkiye|tr)\s*\)""",
    RegexOption.IGNORE_CASE
)

private val whitespaceRunPattern = Regex("""\s+""")

private val edgeSeparatorChars = charArrayOf(' ', '-', '–', '—', '|', '/', ':', ',')

/**
 * Strips playlist bookkeeping decorators such as quality tags, country
 * qualifiers, and bracketed flags from a channel name so the TV UI shows the
 * recognisable station name only.
 */
internal fun channelDisplayTitle(raw: String): String {
    val trimmed = raw.trim()
    if (trimmed.isEmpty()) return trimmed
    val cleaned = trimmed
        .replace(bracketedFlagPattern, " ")
        .replace(qualityGroupPattern, " ")
        .replace(countryGroupPattern, " ")
        .replace(whitespaceRunPattern, " ")
        .trim(*edgeSeparatorChars)
        .trim()
    return cleaned.ifEmpty { trimmed }
}

internal fun Channel.displayTitle(): String = channelDisplayTitle(title).title()
