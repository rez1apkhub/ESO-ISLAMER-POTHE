package com.esoislamerpothe.app

import com.esoislamerpothe.app.core.common.BnFormat
import com.esoislamerpothe.app.core.prayer.PrayerSchedule
import com.esoislamerpothe.app.core.prayer.PrayerSettings
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.util.Calendar
import java.util.TimeZone

class ActiveWindowTest {
    private val settings = PrayerSettings.default() // Dhaka, Karachi method, Hanafi Asr
    private val tz = TimeZone.getTimeZone("Asia/Dhaka")

    private fun at(h: Int, m: Int): Long =
        Calendar.getInstance(tz).apply { clear(); set(2026, 11, 12, h, m, 0) }.timeInMillis

    @Test fun afternoonIsDhuhr() {
        val w = PrayerSchedule.activeWindow(settings, at(13, 0))
        assertNotNull(w)
        assertEquals("যোহর", w!!.name)
        assertTrue(w.isPrayerTime)
        assertTrue(w.end > at(13, 0))
        val p = w.progress(at(13, 0))
        assertTrue(p > 0f && p < 1f)
    }

    @Test fun midMorningHasNoPrayer() {
        val w = PrayerSchedule.activeWindow(settings, at(8, 0))
        assertNotNull(w)
        assertEquals(false, w!!.isPrayerTime)
    }

    @Test fun earlyMorningBeforeFajrIsStillIsha() {
        val w = PrayerSchedule.activeWindow(settings, at(3, 0))
        assertNotNull(w)
        assertEquals("এশা", w!!.name)
        assertTrue(w.start < at(3, 0))
        assertTrue(w.end > at(3, 0))
    }

    @Test fun lateEveningIsIsha() {
        val w = PrayerSchedule.activeWindow(settings, at(22, 0))
        assertEquals("এশা", w!!.name)
    }

    @Test fun clockFormat() {
        assertEquals("০২:৩৪:১২", BnFormat.clock((2 * 3600 + 34 * 60 + 12) * 1000L))
        assertEquals("০০:০০:০০", BnFormat.clock(-5))
    }
}
