package com.clothesdesign.app.util

import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/** 与现有 uni-app 版保持一致的时间格式：yyyy-MM-dd HH:mm:ss */
object DateUtils {
    private val fullFmt = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault())
    private val dayFmt = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())

    fun nowStr(): String = fullFmt.format(Date())

    fun today(): String = dayFmt.format(Date())

    /** 取日期部分 yyyy-MM-dd，用于按天分组 / 区间筛选 */
    fun dayOf(time: String?): String {
        if (time.isNullOrBlank()) return ""
        return if (time.length >= 10) time.substring(0, 10) else time
    }

    fun formatDay(time: String?): String = dayOf(time)

    /** 当月第一天 yyyy-MM-dd */
    fun monthStart(): String {
        val s = dayFmt.format(Date())
        return s.substring(0, 8) + "01"
    }
}
