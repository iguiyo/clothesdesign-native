package com.clothesdesign.app.util

import java.time.LocalDate
import java.time.format.DateTimeFormatter

/** 日期区间工具，统一返回 yyyy-MM-dd 字符串，与数据库 substr(recordTime,1,10) 对齐 */
data class DateRange(val start: String, val end: String) {
    companion object {
        private val fmt = DateTimeFormatter.ofPattern("yyyy-MM-dd")

        fun today(): DateRange {
            val t = LocalDate.now().format(fmt)
            return DateRange(t, t)
        }

        fun yesterday(): DateRange {
            val y = LocalDate.now().minusDays(1).format(fmt)
            return DateRange(y, y)
        }

        fun thisMonth(): DateRange {
            val now = LocalDate.now()
            return DateRange(now.withDayOfMonth(1).format(fmt), now.format(fmt))
        }

        fun thisWeek(): DateRange {
            val now = LocalDate.now()
            val start = now.minusDays((now.dayOfWeek.value - 1).toLong())
            return DateRange(start.format(fmt), now.format(fmt))
        }

        fun of(start: LocalDate, end: LocalDate): DateRange = DateRange(start.format(fmt), end.format(fmt))
    }
}
