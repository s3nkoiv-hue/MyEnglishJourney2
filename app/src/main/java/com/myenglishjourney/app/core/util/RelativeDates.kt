package com.myenglishjourney.app.core.util

import java.time.Instant
import java.time.LocalDate
import java.time.YearMonth
import java.time.ZoneId
import java.time.format.DateTimeFormatter

/**
 * Day and month helpers for the Journal timeline and calendar. All dates use
 * the device zone; formatting matches the quiet typographic style of the app.
 */
object RelativeDates {

    private val zone: ZoneId get() = ZoneId.systemDefault()
    private val dayFormat: DateTimeFormatter = DateTimeFormatter.ofPattern("EEE, MMM d")
    private val monthTitleFormat: DateTimeFormatter = DateTimeFormatter.ofPattern("MMMM yyyy")
    private val weekDayFormat: DateTimeFormatter = DateTimeFormatter.ofPattern("EEE")

    fun toLocalDate(epochMillis: Long): LocalDate =
        Instant.ofEpochMilli(epochMillis).atZone(zone).toLocalDate()

    fun today(): LocalDate = LocalDate.now(zone)

    /** "Today" / "Yesterday" resource, or 0 when the formatted date should be used. */
    @androidx.annotation.StringRes
    fun dayLabelRes(epochMillis: Long): Int {
        val date = toLocalDate(epochMillis)
        val today = today()
        return when (date) {
            today -> com.myenglishjourney.app.R.string.journal_today
            today.minusDays(1) -> com.myenglishjourney.app.R.string.journal_yesterday
            else -> 0
        }
    }

    /** Formatted day like "Mon, Dec 22". */
    fun dayDateLabel(epochMillis: Long): String =
        Instant.ofEpochMilli(epochMillis).atZone(zone).format(dayFormat)

    /** Month title like "December 2025". */
    fun monthTitle(month: YearMonth): String = month.format(monthTitleFormat)

    /** Short weekday name for chart and calendar labels. */
    fun weekDayLabel(date: LocalDate): String = date.format(weekDayFormat)
}
