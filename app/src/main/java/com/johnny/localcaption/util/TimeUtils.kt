package com.johnny.localcaption.util

import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object TimeUtils {
    private val clockFormat = SimpleDateFormat("HH:mm:ss", Locale.CHINA)
    private val dateTimeFormat = SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.CHINA)

    fun clock(millis: Long?): String = millis?.let { clockFormat.format(Date(it)) } ?: "--:--:--"

    fun dateTime(millis: Long): String = dateTimeFormat.format(Date(millis))

    fun durationSeconds(startMillis: Long?, endMillis: Long?): String {
        if (startMillis == null || endMillis == null || endMillis < startMillis) return "0.0 秒"
        return String.format(Locale.CHINA, "%.1f 秒", (endMillis - startMillis) / 1000.0)
    }
}
