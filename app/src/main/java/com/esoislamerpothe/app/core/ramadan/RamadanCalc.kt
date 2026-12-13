package com.esoislamerpothe.app.core.ramadan

import android.content.Context
import com.esoislamerpothe.app.core.calendar.HijriCalendar

/**
 * Where "now" sits relative to Ramadan, from the calculated (Umm al-Qura) Hijri calendar.
 * The real start depends on local moon sighting, so the user can shift the Hijri date by -2..+2 days.
 */
data class RamadanStatus(
    val inRamadan: Boolean,
    /** 1-based day of Ramadan when [inRamadan]; otherwise 0. */
    val dayOfRamadan: Int,
    /** Days until the next 1 Ramadan; 0 while in Ramadan. */
    val daysUntil: Int,
    /** Hijri year of the current/next Ramadan (used as the tracker key). */
    val hijriYear: Int,
    /** Length (29 or 30) of the current/next Ramadan as calculated. */
    val length: Int
)

object RamadanCalc {
    private const val DAY_MS = 86_400_000L
    private const val RAMADAN_MONTH_INDEX = 8

    fun status(nowMillis: Long, timeZoneId: String, offsetDays: Int): RamadanStatus {
        val today = HijriCalendar.fromMillis(nowMillis, timeZoneId, offsetDays)
        if (today.monthIndex == RAMADAN_MONTH_INDEX) {
            return RamadanStatus(
                inRamadan = true,
                dayOfRamadan = today.day,
                daysUntil = 0,
                hijriYear = today.year,
                length = lengthFrom(nowMillis - (today.day - 1) * DAY_MS, timeZoneId, offsetDays)
            )
        }
        for (i in 1..400) {
            val d = HijriCalendar.fromMillis(nowMillis + i * DAY_MS, timeZoneId, offsetDays)
            if (d.monthIndex == RAMADAN_MONTH_INDEX && d.day == 1) {
                return RamadanStatus(
                    inRamadan = false,
                    dayOfRamadan = 0,
                    daysUntil = i,
                    hijriYear = d.year,
                    length = lengthFrom(nowMillis + i * DAY_MS, timeZoneId, offsetDays)
                )
            }
        }
        return RamadanStatus(false, 0, 0, today.year, 30)
    }

    /** Counts the days of Ramadan starting at the given 1 Ramadan instant. */
    private fun lengthFrom(firstDayMillis: Long, timeZoneId: String, offsetDays: Int): Int {
        var n = 0
        for (i in 0..31) {
            val d = HijriCalendar.fromMillis(firstDayMillis + i * DAY_MS, timeZoneId, offsetDays)
            if (d.monthIndex != RAMADAN_MONTH_INDEX) break
            n++
        }
        return if (n in 29..30) n else 30
    }
}

/** Device-local Ramadan amol tracker: four checkboxes per day for up to 30 days. */
class RamadanTrackerStore(context: Context) {
    private val prefs = context.applicationContext.getSharedPreferences("ramadan_tracker", Context.MODE_PRIVATE)

    companion object {
        const val DAYS = 30
        const val KINDS = 4 // রোজা, তারাবি, তিলাওয়াত, দান
    }

    fun load(hijriYear: Int): List<Boolean> {
        val s = prefs.getString("y$hijriYear", "") ?: ""
        return List(DAYS * KINDS) { i -> i < s.length && s[i] == '1' }
    }

    fun save(hijriYear: Int, bits: List<Boolean>) {
        prefs.edit().putString("y$hijriYear", bits.joinToString("") { if (it) "1" else "0" }).apply()
    }
}
