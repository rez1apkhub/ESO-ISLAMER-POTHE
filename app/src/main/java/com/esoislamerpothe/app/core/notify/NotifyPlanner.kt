package com.esoislamerpothe.app.core.notify

import com.esoislamerpothe.app.core.prayer.PrayerSchedule
import com.esoislamerpothe.app.core.prayer.PrayerSettings

/** User's notification choices (stored on the device only). */
data class NotifySettings(
    val enabled: Boolean = false,
    /** Order: Fajr, Dhuhr, Asr, Maghrib, Isha. */
    val perPrayer: List<Boolean> = listOf(true, true, true, true, true),
    /** Extra reminder this many minutes before the prayer starts; 0 = no early reminder. */
    val remindBefore: Int = 0,
    /** Also wake at every waqt to remind about kaza / unconfirmed prayers (amol tracker). */
    val kazaReminders: Boolean = true
)

/** One alarm to be fired: [triggerAt] is when to notify; [prayerTime] is when the prayer begins. */
data class PlannedAlarm(
    val triggerAt: Long,
    val prayerTime: Long,
    val prayerIndex: Int,
    val name: String,
    val minutesBefore: Int
)

/** Pure logic (no Android classes) that decides which notification comes next. */
object NotifyPlanner {
    val NAMES = listOf("ফজর", "যোহর", "আসর", "মাগরিব", "এশা")
    private const val DAY_MS = 86_400_000L

    /** The earliest alarm strictly after [now], looking today and the next two days. */
    fun next(ps: PrayerSettings, ns: NotifySettings, now: Long): PlannedAlarm? {
        if (!ns.enabled) return null
        val found = mutableListOf<PlannedAlarm>()
        for (offset in 0..2) {
            val t = PrayerSchedule.timesFor(ps, now + offset * DAY_MS)
            val times = listOf(t.fajr, t.dhuhr, t.asr, t.maghrib, t.isha)
            for (i in 0..4) {
                val pt = times[i] ?: continue
                val announce = ns.perPrayer.getOrNull(i) == true
                if (!announce && !ns.kazaReminders) continue
                if (pt > now) found += PlannedAlarm(pt, pt, i, NAMES[i], 0)
                if (announce && ns.remindBefore > 0) {
                    val early = pt - ns.remindBefore * 60_000L
                    if (early > now) found += PlannedAlarm(early, pt, i, NAMES[i], ns.remindBefore)
                }
            }
        }
        return found.minByOrNull { it.triggerAt }
    }
}
