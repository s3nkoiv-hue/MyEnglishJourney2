package com.myenglishjourney.app.core.util

import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter

/** Central date/time formatting helpers (java.time; minSdk 26). */
object TimeFormat {
    private val date = DateTimeFormatter.ofPattern("MMM d, yyyy")
    private val dateTime = DateTimeFormatter.ofPattern("MMM d, yyyy · HH:mm")

    fun formatDate(epochMillis: Long): String =
        Instant.ofEpochMilli(epochMillis).atZone(ZoneId.systemDefault()).format(date)

    fun formatDateTime(epochMillis: Long): String =
        Instant.ofEpochMilli(epochMillis).atZone(ZoneId.systemDefault()).format(dateTime)
}
