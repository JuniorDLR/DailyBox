package com.dailybox.management.util

import kotlin.time.Clock
import kotlin.time.Instant
import kotlinx.datetime.*
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalDateTime

object DateUtils {

    fun now(): LocalDateTime = Clock.System.now().toLocalDateTime(TimeZone.currentSystemDefault())

    fun getEndOfDay(date: LocalDateTime): LocalDateTime {
        return LocalDateTime(date.year, date.month, date.day, 23, 59, 59, 999_999_999)
    }

    fun getEndOfDay(date: LocalDate): LocalDateTime {
        return LocalDateTime(date.year, date.month, date.day, 23, 59, 59, 999_999_999)
    }

    fun getStartOfDay(date: LocalDateTime): LocalDateTime {
        return LocalDateTime(date.year, date.month, date.day, 0, 0, 0, 0)
    }

    fun getStartOfDay(date: LocalDate): LocalDateTime {
        return LocalDateTime(date.year, date.month, date.day, 0, 0, 0, 0)
    }

    fun getTodayRange(): Pair<LocalDateTime, LocalDateTime> {
        val now = now()
        return getStartOfDay(now) to getEndOfDay(now)
    }

    fun getThisWeekRange(): Pair<LocalDateTime, LocalDateTime> {
        val now = now()
        val today = now.date
        val daysFromMonday = today.dayOfWeek.ordinal
        val startOfWeekDate = today.minus(daysFromMonday, DateTimeUnit.DAY)
        val endOfWeekDate = startOfWeekDate.plus(6, DateTimeUnit.DAY)

        val start = getStartOfDay(startOfWeekDate.atTime(0, 0))
        val end = getEndOfDay(endOfWeekDate.atTime(0, 0))
        return start to end
    }

    fun getThisMonthRange(): Pair<LocalDateTime, LocalDateTime> {
        val now = now()
        val start = LocalDateTime(now.year, now.month, 1, 0, 0, 0)
        val end = getEndOfDay(now)
        return start to end
    }

    fun formatDateDDMMYYYY(date: LocalDateTime): String {
        val day = date.day.toString().padStart(2, '0')
        val month = date.month.number.toString().padStart(2, '0')
        return "$day/$month/${date.year}"
    }

    fun formatDateTimeSpanish(date: LocalDateTime): String {
        val day = date.day.toString().padStart(2, '0')
        val month = date.month.number.toString().padStart(2, '0')
        val year = date.year
        val hour = if (date.hour > 12) date.hour - 12 else if (date.hour == 0) 12 else date.hour
        val minute = date.minute.toString().padStart(2, '0')
        val amPm = if (date.hour >= 12) "PM" else "AM"
        return "$day/$month/$year $hour:$minute $amPm"
    }

    fun parseSpanishDateToLocalDateTime(dateString: String): LocalDateTime? {
        return try {
            val parts = dateString.split("/")
            if (parts.size == 3) {
                val day = parts[0].toInt()
                val month = parts[1].toInt()
                val year = parts[2].toInt()

                LocalDateTime(year = year,
                    month = month,
                    day = day,
                    hour = 0,
                    minute = 0,
                    second = 0,
                    nanosecond = 0
                )
            } else {
                null
            }
        } catch (e: Exception) {
            null
        }
    }

    fun formatMillisToSpanish(millis: Long?): String? {
        if (millis == null) return null
        val date = Instant.fromEpochMilliseconds(millis)
            .toLocalDateTime(TimeZone.currentSystemDefault())
            .date
        return "${date.day.toString().padStart(2, '0')}/" +
                "${date.month.number.toString().padStart(2, '0')}/" +
                "${date.year}"
    }

    fun formatMillisToMonthYear(millis: Long?): String? {
        if (millis == null) return null
        val date = Instant.fromEpochMilliseconds(millis)
            .toLocalDateTime(TimeZone.currentSystemDefault())
            .date
        return "${date.month.number.toString().padStart(2, '0')}/${date.year}"
    }

    fun formatTime12Hour(hour: Int, minute: Int): String {
        val h = if (hour > 12) hour - 12 else if (hour == 0) 12 else hour
        val m = minute.toString().padStart(2, '0')
        val amPm = if (hour >= 12) "PM" else "AM"
        return "$h:$m $amPm"
    }

    fun formatDateTimeMillis(millis: Long?): String {
        if (millis == null) return ""
        val ldt = Instant.fromEpochMilliseconds(millis)
            .toLocalDateTime(TimeZone.currentSystemDefault())
        return formatDateTimeSpanish(ldt)
    }
}
