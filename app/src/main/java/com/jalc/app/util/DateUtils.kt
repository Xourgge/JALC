package com.jalc.app.util

import java.time.DayOfWeek
import java.time.LocalDate
import java.time.format.DateTimeFormatter

object DateUtils {
    private val displayFormatter = DateTimeFormatter.ofPattern("d 'de' MMMM 'del' yyyy")

    fun formatToSpanish(date: LocalDate): String {
        val s = date.format(displayFormatter)
        return s.replace(Regex(" de ([a-z])")) { it.value.replace(it.groupValues[1], it.groupValues[1].uppercase()) }
    }

    fun isHoliday(date: LocalDate, holidaysDayMonth: Set<Pair<Int, Int>>): Boolean {
        return holidaysDayMonth.contains(Pair(date.dayOfMonth, date.monthValue))
    }

    fun addBusinessDays(start: LocalDate, businessDays: Int, holidaysDayMonth: Set<Pair<Int, Int>>): LocalDate {
        var added = 0
        var date = start
        while (added < businessDays) {
            date = date.plusDays(1)
            if (date.dayOfWeek == DayOfWeek.SATURDAY || date.dayOfWeek == DayOfWeek.SUNDAY) continue
            if (isHoliday(date, holidaysDayMonth)) continue
            added++
        }
        return date
    }

    fun businessDaysBetween(start: LocalDate, end: LocalDate, holidaysDayMonth: Set<Pair<Int, Int>>): Int {
        if (end.isBefore(start)) return 0
        var count = 0
        var date = start
        while (!date.isAfter(end)) {
            if (date.dayOfWeek != DayOfWeek.SATURDAY && date.dayOfWeek != DayOfWeek.SUNDAY && !isHoliday(date, holidaysDayMonth)) {
                count++
            }
            date = date.plusDays(1)
        }
        return count
    }
}
