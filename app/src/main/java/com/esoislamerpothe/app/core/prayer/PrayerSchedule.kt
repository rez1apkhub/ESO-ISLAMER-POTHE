package com.esoislamerpothe.app.core.prayer

import java.util.Calendar

data class NextPrayer(val name: String, val time: Long)

/** One prayer's time window: [start, end). */
data class PrayerWindow(val name: String, val start: Long, val end: Long)

data class DaySchedule(
    val times: PrayerTimes,
    val windows: List<PrayerWindow>,
    /** Name of the prayer whose window contains "now", or null (e.g. between sunrise and dhuhr). */
    val currentName: String?
)

/** The time span "now" falls in. [isPrayerTime] is false for the gap between sunrise and Dhuhr. */
data class ActiveWindow(val name: String, val start: Long, val end: Long, val isPrayerTime: Boolean) {
    fun progress(now: Long): Float {
        val total = (end - start).toFloat()
        return if (total <= 0f) 0f else ((now - start) / total).coerceIn(0f, 1f)
    }
}

object PrayerSchedule {
    private const val DAY_MS = 86_400_000L

    /** Prayer times for the calendar day (in the settings' time zone) that contains [dayMillis]. */
    fun timesFor(settings: PrayerSettings, dayMillis: Long): PrayerTimes {
        val cal = Calendar.getInstance(settings.timeZone).apply { timeInMillis = dayMillis }
        val raw = PrayerTimeCalculator.calculate(
            year = cal.get(Calendar.YEAR),
            month = cal.get(Calendar.MONTH) + 1,
            day = cal.get(Calendar.DAY_OF_MONTH),
            latitude = settings.latitude,
            longitude = settings.longitude,
            timeZone = settings.timeZone,
            method = settings.method,
            asrMethod = settings.asrMethod
        )
        return applyAdjustments(raw, settings.adjustMinutes)
    }

    /** Manual minute tuning (Fajr, Dhuhr, Asr, Maghrib, Isha). Sunrise is never shifted. */
    fun applyAdjustments(t: PrayerTimes, adj: List<Int>): PrayerTimes {
        fun sh(v: Long?, i: Int): Long? = v?.plus((adj.getOrNull(i) ?: 0) * 60_000L)
        return t.copy(
            fajr = sh(t.fajr, 0),
            dhuhr = sh(t.dhuhr, 1),
            asr = sh(t.asr, 2),
            maghrib = sh(t.maghrib, 3),
            isha = sh(t.isha, 4)
        )
    }

    /**
     * Start–end windows: Fajr until sunrise, Dhuhr until Asr begins, Asr until sunset,
     * Maghrib until Isha begins, Isha until the next day's Fajr.
     * (Forbidden/makruh periods inside these windows are listed on the prayer-times page.)
     */
    fun daySchedule(settings: PrayerSettings, now: Long): DaySchedule {
        val t = timesFor(settings, now)
        val tomorrow = timesFor(settings, now + DAY_MS)
        val fajr = t.fajr
        val sunrise = t.sunrise
        val dhuhr = t.dhuhr
        val asr = t.asr
        val maghrib = t.maghrib
        val isha = t.isha
        val nextFajr = tomorrow.fajr

        val windows = mutableListOf<PrayerWindow>()
        if (fajr != null && sunrise != null) windows += PrayerWindow("ফজর", fajr, sunrise)
        if (dhuhr != null && asr != null) windows += PrayerWindow("যোহর", dhuhr, asr)
        if (asr != null && maghrib != null) windows += PrayerWindow("আসর", asr, maghrib)
        if (maghrib != null && isha != null) windows += PrayerWindow("মাগরিব", maghrib, isha)
        if (isha != null && nextFajr != null) windows += PrayerWindow("এশা", isha, nextFajr)

        var current = windows.firstOrNull { now >= it.start && now < it.end }?.name
        // After midnight but before Fajr, last night's Isha is still running.
        if (current == null && fajr != null && now < fajr) current = "এশা"
        return DaySchedule(t, windows, current)
    }

    /** The prayer window (or the sunrise-to-Dhuhr gap) that contains [now]. */
    fun activeWindow(settings: PrayerSettings, now: Long): ActiveWindow? {
        val y = timesFor(settings, now - DAY_MS)
        val t = timesFor(settings, now)
        val n = timesFor(settings, now + DAY_MS)
        fun w(name: String, s: Long?, e: Long?, prayer: Boolean): ActiveWindow? =
            if (s != null && e != null && now >= s && now < e) ActiveWindow(name, s, e, prayer) else null
        return w("ফজর", t.fajr, t.sunrise, true)
            ?: w("ওয়াক্ত নেই", t.sunrise, t.dhuhr, false)
            ?: w("যোহর", t.dhuhr, t.asr, true)
            ?: w("আসর", t.asr, t.maghrib, true)
            ?: w("মাগরিব", t.maghrib, t.isha, true)
            ?: w("এশা", t.isha, n.fajr, true)
            ?: w("এশা", y.isha, t.fajr, true)
    }

    /** The next of the five daily prayers after [now] (looks into tomorrow if needed). */
    fun next(settings: PrayerSettings, now: Long): NextPrayer? {
        for (offset in 0..1) {
            val t = timesFor(settings, now + offset * DAY_MS)
            val upcoming = listOf(
                NamedTime("ফজর", t.fajr),
                NamedTime("যোহর", t.dhuhr),
                NamedTime("আসর", t.asr),
                NamedTime("মাগরিব", t.maghrib),
                NamedTime("এশা", t.isha)
            ).filter { (it.time ?: Long.MIN_VALUE) > now }
            val first = upcoming.minByOrNull { it.time ?: Long.MAX_VALUE }
            val firstTime = first?.time
            if (first != null && firstTime != null) return NextPrayer(first.name, firstTime)
        }
        return null
    }

    private data class NamedTime(val name: String, val time: Long?)
}
