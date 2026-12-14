package com.esoislamerpothe.app.core.amol

import com.esoislamerpothe.app.core.notify.NotifyPlanner
import com.esoislamerpothe.app.core.prayer.PrayerSchedule
import com.esoislamerpothe.app.core.prayer.PrayerSettings
import java.util.TimeZone

enum class Gender { MALE, FEMALE }

/** Chosen once at the start. [startMillis] is when tracking began: no earlier waqt is ever counted. */
data class UserProfile(val gender: Gender, val startMillis: Long)

/** What the user confirmed for a waqt. A waqt with no mark is "unconfirmed" (pending) once it has ended. */
enum class PrayerMark(val code: Char) {
    ALONE('a'), JAMAAT('j'), MISSED('m'), KAZA_DONE('k');

    companion object {
        fun fromCode(c: Char): PrayerMark? = entries.firstOrNull { it.code == c }
    }
}

enum class SlotState { UPCOMING, OPEN, PENDING, ALONE, JAMAAT, MISSED, KAZA_DONE, EXEMPT }

/** A bleeding period (haiz) or postnatal bleeding (nifas), start..end in millis; end 0 = still ongoing. */
data class Period(val start: Long, val end: Long, val nifas: Boolean = false)

/** One prayer's time window on one local day. [day] is the local epoch day. */
data class WaqtSlot(val day: Long, val index: Int, val start: Long, val end: Long) {
    val key: Long get() = day * 8 + index
}

data class SlotView(val slot: WaqtSlot, val state: SlotState)

object LocalDay {
    const val DAY_MS = 86_400_000L

    fun of(millis: Long, tz: TimeZone): Long = Math.floorDiv(millis + tz.getOffset(millis), DAY_MS)

    /** A moment around midday of the given local day (safe to feed into prayer-time calculation). */
    fun midday(day: Long, tz: TimeZone): Long {
        val guess = day * DAY_MS + 12 * 3_600_000L
        return guess - tz.getOffset(guess)
    }
}

object PrayerTracking {
    val NAMES: List<String> = NotifyPlanner.NAMES

    /** The five waqt windows of a local day: Fajr→sunrise, Dhuhr→Asr, Asr→Maghrib, Maghrib→Isha, Isha→next Fajr. */
    fun slotsForDay(ps: PrayerSettings, day: Long): List<WaqtSlot> {
        val tz = ps.timeZone
        val t = PrayerSchedule.timesFor(ps, LocalDay.midday(day, tz))
        val n = PrayerSchedule.timesFor(ps, LocalDay.midday(day + 1, tz))
        val bounds = listOf(
            t.fajr to t.sunrise,
            t.dhuhr to t.asr,
            t.asr to t.maghrib,
            t.maghrib to t.isha,
            t.isha to n.fajr
        )
        val out = mutableListOf<WaqtSlot>()
        bounds.forEachIndexed { i, (s, e) ->
            if (s != null && e != null && e > s) out += WaqtSlot(day, i, s, e)
        }
        return out
    }

    fun isExempt(slot: WaqtSlot, profile: UserProfile, periods: List<Period>): Boolean {
        if (profile.gender != Gender.FEMALE) return false
        // Exempt only when the whole waqt lies inside the period. A waqt that is partly outside needs her own confirmation.
        return periods.any { p -> slot.start >= p.start && (p.end == 0L || slot.end <= p.end) }
    }

    fun stateOf(
        slot: WaqtSlot,
        marks: Map<Long, PrayerMark>,
        periods: List<Period>,
        profile: UserProfile,
        now: Long
    ): SlotState {
        if (isExempt(slot, profile, periods)) return SlotState.EXEMPT
        val m = marks[slot.key]
        if (m != null) {
            return when (m) {
                PrayerMark.ALONE -> SlotState.ALONE
                PrayerMark.JAMAAT -> SlotState.JAMAAT
                PrayerMark.MISSED -> SlotState.MISSED
                PrayerMark.KAZA_DONE -> SlotState.KAZA_DONE
            }
        }
        return when {
            now < slot.start -> SlotState.UPCOMING
            now < slot.end -> SlotState.OPEN
            else -> SlotState.PENDING
        }
    }

    fun isTracked(slot: WaqtSlot, profile: UserProfile): Boolean = slot.end > profile.startMillis

    fun viewsForDay(
        ps: PrayerSettings, day: Long, marks: Map<Long, PrayerMark>,
        periods: List<Period>, profile: UserProfile, now: Long
    ): List<SlotView> = slotsForDay(ps, day)
        .filter { isTracked(it, profile) }
        .map { SlotView(it, stateOf(it, marks, periods, profile, now)) }

    /** Every tracked slot from the start day to the end of today, oldest first. */
    fun allViews(
        ps: PrayerSettings, marks: Map<Long, PrayerMark>, periods: List<Period>,
        profile: UserProfile, now: Long
    ): List<SlotView> {
        val tz = ps.timeZone
        val first = LocalDay.of(profile.startMillis, tz)
        val last = LocalDay.of(now, tz)
        val out = mutableListOf<SlotView>()
        var d = first
        while (d <= last) {
            out += viewsForDay(ps, d, marks, periods, profile, now)
            d++
        }
        return out
    }

    data class Counts(val kaza: Int, val unconfirmed: Int)

    fun counts(
        ps: PrayerSettings, marks: Map<Long, PrayerMark>, periods: List<Period>,
        profile: UserProfile, now: Long
    ): Counts {
        val v = allViews(ps, marks, periods, profile, now)
        return Counts(
            kaza = v.count { it.state == SlotState.MISSED },
            unconfirmed = v.count { it.state == SlotState.PENDING }
        )
    }
}
