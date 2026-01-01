package com.dailybox.management.util

import kotlinx.datetime.*

object DateUtils {

    fun now(): LocalDateTime = Clock.System.now().toLocalDateTime(TimeZone.currentSystemDefault())

    fun getEndOfDay(date: LocalDateTime): LocalDateTime {
        return LocalDateTime(date.year, date.month, date.dayOfMonth, 23, 59, 59, 999_999_999)
    }

    fun getStartOfDay(date: LocalDateTime): LocalDateTime {
        return LocalDateTime(date.year, date.month, date.dayOfMonth, 0, 0, 0, 0)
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
        val day = date.dayOfMonth.toString().padStart(2, '0')
        val month = date.monthNumber.toString().padStart(2, '0')
        return "$day/$month/${date.year}"
    }

    fun formatDateTimeSpanish(date: LocalDateTime): String {
        val day = date.dayOfMonth.toString().padStart(2, '0')
        val month = date.monthNumber.toString().padStart(2, '0')
        val year = date.year
        val hour = if (date.hour > 12) date.hour - 12 else if (date.hour == 0) 12 else date.hour
        val minute = date.minute.toString().padStart(2, '0')
        val amPm = if (date.hour >= 12) "PM" else "AM"
        return "$day/$month/$year $hour:$minute $amPm"
    }
}
