package com.johnny.localcaption.util

import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter

object TimeUtils {
    private val dateTimeFormat = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm")

    fun dateTime(millis: Long, zone: ZoneId = ZoneId.systemDefault()): String =
        dateTimeFormat.format(Instant.ofEpochMilli(millis).atZone(zone))

    /** Elapsed seconds, or 0.0 for incomplete or reversed ranges. */
    fun durationSeconds(startMillis: Long?, endMillis: Long?): Double {
        if (startMillis == null || endMillis == null || endMillis < startMillis) return 0.0
        return (endMillis - startMillis) / 1000.0
    }
}
