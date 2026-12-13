package com.esoislamerpothe.app

import com.esoislamerpothe.app.core.prayer.AsrMethod
import com.esoislamerpothe.app.core.prayer.CalculationMethod
import com.esoislamerpothe.app.core.prayer.ForbiddenTimes
import com.esoislamerpothe.app.core.prayer.PrayerTimeCalculator
import com.esoislamerpothe.app.core.prayer.PrayerTimes
import com.esoislamerpothe.app.core.qibla.QiblaCalculator
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import java.util.Calendar
import java.util.TimeZone
import org.junit.Test

class PrayerCalculationTest {

    private fun minutesOfDay(millis: Long?, tz: TimeZone): Int {
        assertNotNull(millis)
        val c = Calendar.getInstance(tz).apply { timeInMillis = millis!! }
        return c.get(Calendar.HOUR_OF_DAY) * 60 + c.get(Calendar.MINUTE)
    }

    private fun assertClose(expectedHour: Int, expectedMinute: Int, millis: Long?, tz: TimeZone, tol: Int = 3) {
        val actual = minutesOfDay(millis, tz)
        val expected = expectedHour * 60 + expectedMinute
        assertTrue("expected ~$expectedHour:$expectedMinute but was ${actual / 60}:${actual % 60}", Math.abs(actual - expected) <= tol)
    }

    private fun dhaka(asr: AsrMethod): PrayerTimes = PrayerTimeCalculator.calculate(
        2026, 12, 12, 23.8103, 90.4125, TimeZone.getTimeZone("Asia/Dhaka"),
        CalculationMethod.KARACHI, asr
    )

    @Test
    fun dhakaDecemberHanafi() {
        val tz = TimeZone.getTimeZone("Asia/Dhaka")
        val t = dhaka(AsrMethod.HANAFI)
        assertClose(5, 10, t.fajr, tz)
        assertClose(6, 31, t.sunrise, tz)
        assertClose(11, 52, t.dhuhr, tz)
        assertClose(15, 37, t.asr, tz)
        assertClose(17, 13, t.maghrib, tz)
        assertClose(18, 33, t.isha, tz)
    }

    @Test
    fun standardAsrIsEarlierThanHanafiAsr() {
        val hanafi = dhaka(AsrMethod.HANAFI).asr!!
        val standard = dhaka(AsrMethod.STANDARD).asr!!
        assertTrue(standard < hanafi)
        val tz = TimeZone.getTimeZone("Asia/Dhaka")
        assertClose(14, 53, standard, tz)
    }

    @Test
    fun orderingOfPrayersIsChronological() {
        val t = dhaka(AsrMethod.HANAFI)
        val list = listOf(t.fajr!!, t.sunrise!!, t.dhuhr!!, t.asr!!, t.maghrib!!, t.isha!!)
        assertEquals(list.sorted(), list)
    }

    @Test
    fun highLatitudeSummerStillProducesTimes() {
        val t = PrayerTimeCalculator.calculate(
            2026, 6, 21, 51.5074, -0.1278, TimeZone.getTimeZone("Europe/London"),
            CalculationMethod.MWL, AsrMethod.STANDARD
        )
        assertNotNull(t.fajr)
        assertNotNull(t.isha)
        assertTrue(t.fajr!! < t.sunrise!!)
        assertTrue(t.isha!! > t.maghrib!!)
    }

    @Test
    fun forbiddenPeriodsAreProducedAndOrdered() {
        val periods = ForbiddenTimes.forDay(dhaka(AsrMethod.HANAFI))
        assertEquals(5, periods.size)
        assertEquals(periods.sortedBy { it.start }, periods)
        assertTrue(periods.all { it.end > it.start })
    }

    @Test
    fun qiblaBearingForDhaka() {
        val b = QiblaCalculator.bearingTo(23.8103, 90.4125)
        assertEquals(277.6, b, 0.3)
    }

    @Test
    fun qiblaDistanceFromDhakaIsPlausible() {
        val d = QiblaCalculator.distanceKm(23.8103, 90.4125)
        assertTrue("distance was $d", d in 4900.0..5400.0)
    }
}
