package com.esoislamerpothe.app.core.common

import java.util.Calendar
import java.util.Locale
import java.util.TimeZone

/** Deterministic Bangla formatting (own digits, weekday and month names; independent of device locale data). */
object BnFormat {
    val locale: Locale = Locale("bn", "BD")

    private val bnDigits = charArrayOf('০', '১', '২', '৩', '৪', '৫', '৬', '৭', '৮', '৯')
    private val weekdays = listOf("রবিবার", "সোমবার", "মঙ্গলবার", "বুধবার", "বৃহস্পতিবার", "শুক্রবার", "শনিবার")
    private val months = listOf(
        "জানুয়ারি", "ফেব্রুয়ারি", "মার্চ", "এপ্রিল", "মে", "জুন",
        "জুলাই", "আগস্ট", "সেপ্টেম্বর", "অক্টোবর", "নভেম্বর", "ডিসেম্বর"
    )

    /** Replaces ASCII digits with Bangla digits. */
    fun digits(s: String): String {
        val sb = StringBuilder(s.length)
        for (c in s) sb.append(if (c in '0'..'9') bnDigits[c - '0'] else c)
        return sb.toString()
    }

    fun number(n: Int): String = digits(n.toString())

    /** Bangla day with ordinal suffix: ১লা, ২রা, ৩রা, ৪ঠা, ৫ই … ১৮ই, ১৯শে … ৩১শে. */
    fun ordinalDay(day: Int): String {
        val suffix = when {
            day == 1 -> "লা"
            day == 2 || day == 3 -> "রা"
            day == 4 -> "ঠা"
            day in 5..18 -> "ই"
            else -> "শে"
        }
        return number(day) + suffix
    }

    fun time(millis: Long, timeZone: TimeZone): String {
        val c = Calendar.getInstance(timeZone).apply { timeInMillis = millis }
        val h24 = c.get(Calendar.HOUR_OF_DAY)
        val h12 = if (h24 % 12 == 0) 12 else h24 % 12
        val suffix = if (h24 < 12) "AM" else "PM"
        return digits(String.format(Locale.ROOT, "%02d:%02d", h12, c.get(Calendar.MINUTE))) + " " + suffix
    }

    /** 12-hour clock with seconds, e.g. "১২:৩৪:৪৫ PM". */
    fun timeSeconds(millis: Long, timeZone: TimeZone): String {
        val c = Calendar.getInstance(timeZone).apply { timeInMillis = millis }
        val h24 = c.get(Calendar.HOUR_OF_DAY)
        val h12 = if (h24 % 12 == 0) 12 else h24 % 12
        val suffix = if (h24 < 12) "AM" else "PM"
        return digits(String.format(Locale.ROOT, "%02d:%02d:%02d", h12, c.get(Calendar.MINUTE), c.get(Calendar.SECOND))) + " " + suffix
    }

    /** Weekday name, e.g. "শনিবার". */
    fun weekday(millis: Long, timeZone: TimeZone): String {
        val c = Calendar.getInstance(timeZone).apply { timeInMillis = millis }
        return weekdays[c.get(Calendar.DAY_OF_WEEK) - 1]
    }

    /** e.g. "১২ই ডিসেম্বর". */
    fun dayAndMonth(millis: Long, timeZone: TimeZone): String {
        val c = Calendar.getInstance(timeZone).apply { timeInMillis = millis }
        return ordinalDay(c.get(Calendar.DAY_OF_MONTH)) + " " + months[c.get(Calendar.MONTH)]
    }

    fun year(millis: Long, timeZone: TimeZone): String {
        val c = Calendar.getInstance(timeZone).apply { timeInMillis = millis }
        return number(c.get(Calendar.YEAR))
    }

    /** e.g. "শনিবার, ১২ই ডিসেম্বর, ২০২৬". */
    fun date(millis: Long, timeZone: TimeZone): String =
        weekday(millis, timeZone) + ", " + dayAndMonth(millis, timeZone) + ", " + year(millis, timeZone)

    /** "০২:৩৪:১২" style clock for a remaining duration. */
    fun clock(remainingMs: Long): String {
        val total = if (remainingMs < 0) 0 else remainingMs / 1000
        return digits(String.format(Locale.ROOT, "%02d:%02d:%02d", total / 3600, (total % 3600) / 60, total % 60))
    }

    fun countdown(remainingMs: Long): String {
        val total = if (remainingMs < 0) 0 else remainingMs / 1000
        val h = total / 3600
        val m = (total % 3600) / 60
        val s = total % 60
        return digits(String.format(Locale.ROOT, "%d ঘণ্টা %d মিনিট %d সেকেন্ড", h, m, s))
    }

    fun decimal(value: Double, places: Int = 1): String =
        digits(String.format(Locale.ROOT, "%.${places}f", value))
}
