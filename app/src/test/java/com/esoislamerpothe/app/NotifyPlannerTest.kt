package com.esoislamerpothe.app

import com.esoislamerpothe.app.core.notify.NotifyPlanner
import com.esoislamerpothe.app.core.notify.NotifySettings
import com.esoislamerpothe.app.core.prayer.PrayerSchedule
import com.esoislamerpothe.app.core.prayer.PrayerSettings
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.util.Calendar
import java.util.TimeZone

class NotifyPlannerTest {
    private val ps = PrayerSettings.default()
    private val tz = TimeZone.getTimeZone("Asia/Dhaka")
    private fun at(h: Int, m: Int): Long =
        Calendar.getInstance(tz).apply { clear(); set(2026, 11, 12, h, m, 0) }.timeInMillis

    @Test fun disabledGivesNothing() {
        assertNull(NotifyPlanner.next(ps, NotifySettings(enabled = false), at(10, 0)))
    }

    @Test fun nextIsDhuhrAfterMorning() {
        val a = NotifyPlanner.next(ps, NotifySettings(enabled = true), at(8, 0))
        assertNotNull(a)
        assertEquals("যোহর", a!!.name)
        assertEquals(0, a.minutesBefore)
        assertEquals(a.prayerTime, a.triggerAt)
    }

    @Test fun earlyReminderComesFirst() {
        val a = NotifyPlanner.next(ps, NotifySettings(enabled = true, remindBefore = 15), at(8, 0))!!
        assertEquals("যোহর", a.name)
        assertEquals(15, a.minutesBefore)
        assertEquals(a.prayerTime - 15 * 60_000L, a.triggerAt)
    }

    @Test fun disabledPrayerIsSkipped() {
        val ns = NotifySettings(enabled = true, perPrayer = listOf(true, false, true, true, true), kazaReminders = false)
        assertEquals("আসর", NotifyPlanner.next(ps, ns, at(8, 0))!!.name)
    }

    @Test fun kazaRemindersKeepAlarmsOnForDisabledPrayers() {
        val ns = NotifySettings(enabled = true, perPrayer = listOf(true, false, true, true, true), kazaReminders = true)
        assertEquals("যোহর", NotifyPlanner.next(ps, ns, at(8, 0))!!.name)
    }

    @Test fun earlyReminderOnlyForEnabledPrayers() {
        val ns = NotifySettings(enabled = true, perPrayer = listOf(true, false, true, true, true), remindBefore = 10, kazaReminders = true)
        val a = NotifyPlanner.next(ps, ns, at(8, 0))!!
        assertEquals(0, a.minutesBefore) // Dhuhr has no early reminder because it is switched off
    }

    @Test fun afterIshaGoesToTomorrowFajr() {
        val a = NotifyPlanner.next(ps, NotifySettings(enabled = true), at(23, 30))!!
        assertEquals("ফজর", a.name)
        assertTrue(a.triggerAt > at(23, 30))
    }

    @Test fun manualAdjustmentShiftsTime() {
        val base = PrayerSchedule.timesFor(ps, at(8, 0)).dhuhr!!
        val adj = PrayerSchedule.timesFor(ps.copy(adjustMinutes = listOf(0, 5, 0, 0, 0)), at(8, 0)).dhuhr!!
        assertEquals(5 * 60_000L, adj - base)
        val sunriseBase = PrayerSchedule.timesFor(ps, at(8, 0)).sunrise
        val sunriseAdj = PrayerSchedule.timesFor(ps.copy(adjustMinutes = listOf(9, 9, 9, 9, 9)), at(8, 0)).sunrise
        assertEquals(sunriseBase, sunriseAdj)
    }
}
