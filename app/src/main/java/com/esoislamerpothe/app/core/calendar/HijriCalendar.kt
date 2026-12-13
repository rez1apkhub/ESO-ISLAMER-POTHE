package com.esoislamerpothe.app.core.calendar

import android.icu.util.Calendar
import android.icu.util.IslamicCalendar
import android.icu.util.TimeZone
import com.esoislamerpothe.app.core.common.BnFormat

data class HijriDate(val day: Int, val monthIndex: Int, val year: Int) {
    val monthName: String get() = HijriCalendar.monthNames[monthIndex.coerceIn(0, 11)]

    /** e.g. "১লা রজব, ১৪৪৮ হিজরি". */
    fun format(): String = BnFormat.ordinalDay(day) + " " + monthName + ", " + BnFormat.number(year) + " হিজরি"
}

/**
 * Calculated (not moon-sighted) Hijri date using the Umm al-Qura calendar from Android's ICU.
 * Local moon sighting can differ by a day, so the user can apply an offset of -2..+2 days.
 */
object HijriCalendar {
    val monthNames = listOf(
        "মুহাররম", "সফর", "রবিউল আউয়াল", "রবিউস সানি", "জমাদিউল আউয়াল", "জমাদিউস সানি",
        "রজব", "শাবান", "রমজান", "শাওয়াল", "জিলকদ", "জিলহজ"
    )

    fun fromMillis(millis: Long, timeZoneId: String, offsetDays: Int): HijriDate {
        val cal = IslamicCalendar()
        cal.setCalculationType(IslamicCalendar.CalculationType.ISLAMIC_UMALQURA)
        cal.setTimeZone(TimeZone.getTimeZone(timeZoneId))
        cal.setTimeInMillis(millis)
        if (offsetDays != 0) cal.add(Calendar.DATE, offsetDays)
        return HijriDate(
            day = cal.get(Calendar.DAY_OF_MONTH),
            monthIndex = cal.get(Calendar.MONTH),
            year = cal.get(Calendar.YEAR)
        )
    }
}
