package com.esoislamerpothe.app

import com.esoislamerpothe.app.core.common.BnFormat
import org.junit.Assert.assertEquals
import org.junit.Test
import java.util.Calendar
import java.util.TimeZone

class BnFormatTest {
    private val tz = TimeZone.getTimeZone("Asia/Dhaka")
    private fun millis(y: Int, m: Int, d: Int, h: Int = 12, min: Int = 0): Long =
        Calendar.getInstance(tz).apply { clear(); set(y, m - 1, d, h, min) }.timeInMillis

    @Test fun ordinalDays() {
        assertEquals("১লা", BnFormat.ordinalDay(1))
        assertEquals("২রা", BnFormat.ordinalDay(2))
        assertEquals("৩রা", BnFormat.ordinalDay(3))
        assertEquals("৪ঠা", BnFormat.ordinalDay(4))
        assertEquals("১২ই", BnFormat.ordinalDay(12))
        assertEquals("১৮ই", BnFormat.ordinalDay(18))
        assertEquals("১৯শে", BnFormat.ordinalDay(19))
        assertEquals("৩১শে", BnFormat.ordinalDay(31))
    }

    @Test fun fullDate() {
        assertEquals("শনিবার, ১২ই ডিসেম্বর, ২০২৬", BnFormat.date(millis(2026, 12, 12), tz))
    }

    @Test fun twelveHourTime() {
        assertEquals("০৫:১০ AM", BnFormat.time(millis(2026, 12, 12, 5, 10), tz))
        assertEquals("০৩:৩৭ PM", BnFormat.time(millis(2026, 12, 12, 15, 37), tz))
        assertEquals("১২:০০ AM", BnFormat.time(millis(2026, 12, 12, 0, 0), tz))
        assertEquals("১২:৩০ PM", BnFormat.time(millis(2026, 12, 12, 12, 30), tz))
    }
}
