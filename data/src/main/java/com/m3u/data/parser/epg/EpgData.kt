package com.m3u.data.parser.epg

import com.m3u.data.database.model.Programme
import java.time.LocalDateTime
import java.time.ZoneOffset
import java.time.ZonedDateTime
import java.time.format.DateTimeFormatter
import java.time.format.DateTimeFormatterBuilder

data class EpgProgramme(
    val channel: String,
    // use [readEpochMilliseconds]
    val start: String? = null,
    // use [readEpochMilliseconds]
    val stop: String? = null,
    val title: String? = null,
    val desc: String? = null,
    val icon: String? = null,
    val categories: List<String>
) {
    companion object {
        fun readEpochMilliseconds(time: String): Long =
            readEpochMillisecondsOrNull(time) ?: 0L

        fun readEpochMillisecondsOrNull(time: String): Long? {
            val trimmed = time.trim()
            if (trimmed.isEmpty()) return null
            for (formatter in EPG_DATE_TIME_FORMATTERS) {
                runCatching {
                    return ZonedDateTime.parse(trimmed, formatter)
                        .toInstant()
                        .toEpochMilli()
                }
            }
            return runCatching {
                LocalDateTime.parse(trimmed, LOCAL_DATE_TIME_FORMATTER)
                    .toInstant(ZoneOffset.UTC)
                    .toEpochMilli()
            }.getOrNull()
        }

        private val LOCAL_DATE_TIME_FORMATTER =
            DateTimeFormatter.ofPattern("yyyyMMddHHmmss")

        private val EPG_DATE_TIME_FORMATTERS = listOf(
            DateTimeFormatterBuilder()
                .appendPattern("yyyyMMddHHmmss")
                .optionalStart()
                .appendPattern(" Z")
                .optionalEnd()
                .toFormatter(),
            DateTimeFormatterBuilder()
                .appendPattern("yyyyMMddHHmmss")
                .optionalStart()
                .appendPattern(" XXX")
                .optionalEnd()
                .toFormatter(),
            DateTimeFormatterBuilder()
                .appendPattern("yyyyMMddHHmmss")
                .optionalStart()
                .appendPattern(" XX")
                .optionalEnd()
                .toFormatter(),
            DateTimeFormatterBuilder()
                .appendPattern("yyyyMMddHHmmss")
                .optionalStart()
                .appendPattern(" X")
                .optionalEnd()
                .toFormatter(),
        )
    }
}

fun EpgProgramme.hasValidTimes(): Boolean {
    val hasValidStart = start != null &&
        EpgProgramme.readEpochMillisecondsOrNull(start) != null
    val hasValidStop = stop == null || EpgProgramme.readEpochMillisecondsOrNull(stop) != null
    return hasValidStart && hasValidStop
}

fun EpgProgramme.toProgramme(
    epgUrl: String
): Programme = Programme(
    epgUrl = epgUrl,
    start = start?.let {
        EpgProgramme.readEpochMilliseconds(it)
    } ?: 0L,
    end = stop?.let {
        EpgProgramme.readEpochMilliseconds(it)
    } ?: 0L,
    title = title.orEmpty(),
    description = desc.orEmpty(),
    icon = icon,
    categories = categories,
    channelId = channel
)
