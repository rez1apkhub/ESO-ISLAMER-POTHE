package com.esoislamerpothe.app

import com.esoislamerpothe.app.core.amol.*
import com.esoislamerpothe.app.core.prayer.PrayerSettings
import org.junit.Assert.*
import org.junit.Test
import java.util.Calendar
import java.util.TimeZone

class AmolTest {
    private val ps = PrayerSettings.default()
    private val tz = TimeZone.getTimeZone("Asia/Dhaka")
    private fun at(day: Int, h: Int, m: Int): Long =
        Calendar.getInstance(tz).apply { clear(); set(2026, 11, day, h, m, 0) }.timeInMillis
    private val male = UserProfile(Gender.MALE, at(10, 13, 0)) // starts mid-Dhuhr on 10 Dec
    private val female = UserProfile(Gender.FEMALE, at(10, 13, 0))
    private fun day(d: Int) = LocalDay.of(at(d, 12, 0), tz)

    @Test fun fiveSlotsPerDayInOrder() {
        val s = PrayerTracking.slotsForDay(ps, day(11))
        assertEquals(5, s.size)
        for (i in 0 until 4) assertTrue(s[i].end <= s[i + 1].start + 1)
        assertTrue(s.all { it.end > it.start })
    }

    @Test fun nothingBeforeStartIsTracked() {
        val v = PrayerTracking.viewsForDay(ps, day(10), emptyMap(), emptyList(), male, at(10, 20, 0))
        assertFalse(v.any { it.slot.index == 0 }) // Fajr of 10 Dec ended before start
        assertTrue(v.any { it.slot.index == 1 })  // Dhuhr was running when tracking began
    }

    @Test fun unconfirmedWaqtBecomesPendingAfterItEnds() {
        val v = PrayerTracking.viewsForDay(ps, day(11), emptyMap(), emptyList(), male, at(11, 14, 0))
        assertEquals(SlotState.PENDING, v.first { it.slot.index == 0 }.state) // Fajr over, unconfirmed
        assertEquals(SlotState.OPEN, v.first { it.slot.index == 1 }.state)
        assertEquals(SlotState.UPCOMING, v.first { it.slot.index == 4 }.state)
    }

    @Test fun missedGoesToKazaAndCountsUntilMadeUp() {
        val slot = PrayerTracking.slotsForDay(ps, day(11))[0]
        val marks = mutableMapOf(slot.key to PrayerMark.MISSED)
        val now = at(12, 9, 0)
        val c = PrayerTracking.counts(ps, marks, emptyList(), male, now)
        assertEquals(1, c.kaza)
        marks[slot.key] = PrayerMark.KAZA_DONE
        assertEquals(0, PrayerTracking.counts(ps, marks, emptyList(), male, now).kaza)
    }

    @Test fun womanInPeriodIsExemptAndHasNoKaza() {
        val p = listOf(Period(at(11, 0, 0), at(12, 12, 0)))
        val v = PrayerTracking.viewsForDay(ps, day(11), emptyMap(), p, female, at(12, 20, 0))
        assertTrue(v.all { it.state == SlotState.EXEMPT })
        val c = PrayerTracking.counts(ps, emptyMap(), p, female, at(12, 8, 0))
        assertEquals(0, c.kaza)
    }

    @Test fun periodDoesNotExemptMen() {
        val p = listOf(Period(at(11, 0, 0), 0L))
        val v = PrayerTracking.viewsForDay(ps, day(11), emptyMap(), p, male, at(12, 20, 0))
        assertTrue(v.none { it.state == SlotState.EXEMPT })
    }

    @Test fun ongoingPeriodExemptsLaterWaqts() {
        val p = listOf(Period(at(11, 0, 0), 0L))
        val v = PrayerTracking.viewsForDay(ps, day(12), emptyMap(), p, female, at(12, 20, 0))
        assertTrue(v.all { it.state == SlotState.EXEMPT })
    }

    @Test fun codecRoundTrips() {
        val marks = mapOf(88L to PrayerMark.JAMAAT, 99L to PrayerMark.MISSED)
        assertEquals(marks, AmolCodec.decodeMarks(AmolCodec.encodeMarks(marks)))
        val per = listOf(Period(5, 10, false), Period(20, 0, true))
        assertEquals(per, AmolCodec.decodePeriods(AmolCodec.encodePeriods(per)))
        val log = mapOf(AmolCodec.logKey(5, "g_dua") to 1, AmolCodec.logKey(6, "s_lie") to 3)
        assertEquals(log, AmolCodec.decodeLog(AmolCodec.encodeLog(log)))
        val it = listOf(AmolItem("u1", "নিজের কাজ", "আমার আমল", ItemKind.GOOD, ItemUnit.TICK))
        assertEquals(it, AmolCodec.decodeItems(AmolCodec.encodeItems(it)))
        val kz = listOf(AmolCodec.KazaRoza(1448, 3, 'h', false))
        assertEquals(kz, AmolCodec.decodeKazaRoza(AmolCodec.encodeKazaRoza(kz)))
        assertTrue(AmolCodec.decodeMarks("garbage,1:z,x:a").isEmpty())
    }

    @Test fun dashboardCountsAndIndex() {
        val d11 = PrayerTracking.slotsForDay(ps, day(11))
        val marks = mutableMapOf<Long, PrayerMark>()
        d11.forEachIndexed { i, s -> marks[s.key] = if (i < 4) PrayerMark.JAMAAT else PrayerMark.MISSED }
        val log = mapOf(AmolCodec.logKey(day(11), "s_lie") to 2, AmolCodec.logKey(day(11), "g_dua") to 1)
        val st = Dashboard.compute(ps, male, marks, emptyList(), log, AmolCatalog.presets,
            day(11), day(11), at(12, 6, 0))
        assertEquals(5, st.expected); assertEquals(4, st.done); assertEquals(4, st.jamaat)
        assertEquals(1, st.missed); assertEquals(2, st.sinEntries); assertEquals(1, st.sinDays)
        assertEquals(1, st.goodTicks)
        assertEquals(0, st.streak)
        assertTrue(st.index in 0..100)
    }

    @Test fun streakCountsFullyPrayedDays() {
        val marks = mutableMapOf<Long, PrayerMark>()
        for (d in 11..12) PrayerTracking.slotsForDay(ps, day(d)).forEach { marks[it.key] = PrayerMark.ALONE }
        val st = Dashboard.compute(ps, male, marks, emptyList(), emptyMap(), AmolCatalog.presets,
            day(11), day(12), at(13, 6, 0)) // Fajr of 13 Dec not over yet?? it is open => not closed
        assertTrue(st.streak >= 2)
    }

    @Test fun indexFormula() {
        assertEquals(100, Dashboard.index(1f, 1f, 1f))
        assertEquals(0, Dashboard.index(0f, 0f, 0f))
        assertEquals(60, Dashboard.index(1f, 0f, 0f))
    }
}
