package com.appcategories.launcher

import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/** 主页顶部时钟 / 日期 / 天气文字（纯格式化，便于测试与复用）。 */
object ClockWeather {

    /** HH:mm */
    fun time(now: Long = System.currentTimeMillis()): String =
        SimpleDateFormat("HH:mm", Locale.CHINA).format(Date(now))

    /** 12月17日周四 */
    fun date(now: Long = System.currentTimeMillis()): String =
        SimpleDateFormat("M月d日EEE", Locale.CHINA).format(Date(now))
}
