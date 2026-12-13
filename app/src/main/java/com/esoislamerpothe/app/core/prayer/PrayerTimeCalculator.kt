package com.esoislamerpothe.app.core.prayer

import java.util.Calendar
import java.util.TimeZone
import kotlin.math.abs
import kotlin.math.acos
import kotlin.math.asin
import kotlin.math.atan
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.floor
import kotlin.math.sin
import kotlin.math.tan

/** Fajr/Isha calculation conventions. Selectable by the user; none is hard-coded as "the" ruling. */
enum class CalculationMethod(
    val label: String,
    val fajrAngle: Double,
    val ishaAngle: Double,
    val ishaMinutesAfterMaghrib: Int = 0
) {
    KARACHI("কারাচি — ইউনিভার্সিটি অব ইসলামিক সাইন্সেস (ফজর ১৮°, এশা ১৮°)", 18.0, 18.0),
    MWL("মুসলিম ওয়ার্ল্ড লিগ (ফজর ১৮°, এশা ১৭°)", 18.0, 17.0),
    EGYPT("মিশরীয় জেনারেল অথরিটি (ফজর ১৯.৫°, এশা ১৭.৫°)", 19.5, 17.5),
    ISNA("ISNA — উত্তর আমেরিকা (ফজর ১৫°, এশা ১৫°)", 15.0, 15.0),
    UMM_AL_QURA("উম্মুল কুরা, মক্কা (ফজর ১৮.৫°, এশা মাগরিবের ৯০ মিনিট পর)", 18.5, 0.0, 90)
}

/** Asr shadow-length convention (a madhhab difference — shown to the user as a choice). */
enum class AsrMethod(val label: String, val shadowFactor: Double) {
    HANAFI("হানাফি (ছায়া মূল ছায়ার দ্বিগুণ)", 2.0),
    STANDARD("শাফেয়ি, মালেকি, হাম্বলি (ছায়া মূল ছায়ার সমান)", 1.0)
}

/** All values are epoch milliseconds, or null when the event does not occur / cannot be computed. */
data class PrayerTimes(
    val fajr: Long?,
    val sunrise: Long?,
    val dhuhr: Long?,
    val asr: Long?,
    val maghrib: Long?,
    val isha: Long?
)

/**
 * Astronomical prayer-time calculation (solar position, no fixed/made-up times).
 * Method follows the widely used algorithm of PrayTimes.org.
 */
object PrayerTimeCalculator {

    private const val SUN_RISE_SET_ANGLE = 0.833

    fun calculate(
        year: Int,
        month: Int,
        day: Int,
        latitude: Double,
        longitude: Double,
        timeZone: TimeZone,
        method: CalculationMethod,
        asrMethod: AsrMethod
    ): PrayerTimes {
        val utcMidnight = Calendar.getInstance(TimeZone.getTimeZone("UTC")).apply {
            clear()
            set(year, month - 1, day)
        }.timeInMillis
        val offsetMs = timeZone.getOffset(utcMidnight + 12 * 3_600_000L - timeZone.rawOffset)
        val offsetHours = offsetMs / 3_600_000.0

        val jd = julian(year, month, day) - longitude / (15.0 * 24.0)
        val adjust = offsetHours - longitude / 15.0

        var fajr = sunAngleTime(jd, method.fajrAngle, 5.0 / 24, true, latitude)
        var sunrise = sunAngleTime(jd, SUN_RISE_SET_ANGLE, 6.0 / 24, true, latitude)
        var dhuhr = midDay(jd, 12.0 / 24)
        var asr = asrTime(jd, asrMethod.shadowFactor, 13.0 / 24, latitude)
        var sunset = sunAngleTime(jd, SUN_RISE_SET_ANGLE, 18.0 / 24, false, latitude)
        var isha = if (method.ishaMinutesAfterMaghrib > 0) {
            sunset + method.ishaMinutesAfterMaghrib / 60.0
        } else {
            sunAngleTime(jd, method.ishaAngle, 18.0 / 24, false, latitude)
        }

        // High-latitude adjustment (angle-based night portion) for Fajr and Isha.
        if (!sunrise.isNaN() && !sunset.isNaN()) {
            val night = fixHour(sunrise - sunset)
            val fajrPortion = method.fajrAngle / 60.0 * night
            if (fajr.isNaN() || fixHour(sunrise - fajr) > fajrPortion) {
                fajr = sunrise - fajrPortion
            }
            if (method.ishaMinutesAfterMaghrib == 0) {
                val ishaPortion = method.ishaAngle / 60.0 * night
                if (isha.isNaN() || fixHour(isha - sunset) > ishaPortion) {
                    isha = sunset + ishaPortion
                }
            }
        }

        fun toMillis(hours: Double): Long? {
            if (hours.isNaN()) return null
            return utcMidnight - offsetMs + ((hours + adjust) * 3_600_000.0).toLong()
        }

        return PrayerTimes(
            fajr = toMillis(fajr),
            sunrise = toMillis(sunrise),
            dhuhr = toMillis(dhuhr),
            asr = toMillis(asr),
            maghrib = toMillis(sunset),
            isha = toMillis(isha)
        )
    }

    // ---- astronomy ----

    private fun julian(yearIn: Int, monthIn: Int, day: Int): Double {
        var year = yearIn
        var month = monthIn
        if (month <= 2) {
            year -= 1
            month += 12
        }
        val a = floor(year / 100.0)
        val b = 2 - a + floor(a / 4.0)
        return floor(365.25 * (year + 4716)) + floor(30.6001 * (month + 1)) + day + b - 1524.5
    }

    private data class Sun(val declination: Double, val equation: Double)

    private fun sunPosition(jd: Double): Sun {
        val d = jd - 2451545.0
        val g = fixAngle(357.529 + 0.98560028 * d)
        val q = fixAngle(280.459 + 0.98564736 * d)
        val l = fixAngle(q + 1.915 * sinD(g) + 0.020 * sinD(2 * g))
        val e = 23.439 - 0.00000036 * d
        val ra = fixHour(Math.toDegrees(atan2(cosD(e) * sinD(l), cosD(l))) / 15.0)
        val equation = q / 15.0 - ra
        val declination = Math.toDegrees(asin(sinD(e) * sinD(l)))
        // keep the equation of time in [-12, 12) hours
        return Sun(declination, fixHour(equation + 12.0) - 12.0)
    }

    private fun midDay(jd: Double, t: Double): Double = fixHour(12.0 - sunPosition(jd + t).equation)

    /** Time when the sun is [angle] degrees below the horizon. ccw = before noon. */
    private fun sunAngleTime(jd: Double, angle: Double, t: Double, ccw: Boolean, lat: Double): Double {
        val decl = sunPosition(jd + t).declination
        val noon = midDay(jd, t)
        val x = (-sinD(angle) - sinD(decl) * sinD(lat)) / (cosD(decl) * cosD(lat))
        if (x > 1.0 || x < -1.0) return Double.NaN
        val h = Math.toDegrees(acos(x)) / 15.0
        return if (ccw) noon - h else noon + h
    }

    private fun asrTime(jd: Double, factor: Double, t: Double, lat: Double): Double {
        val decl = sunPosition(jd + t).declination
        val angle = -Math.toDegrees(atan(1.0 / (factor + tan(Math.toRadians(abs(lat - decl))))))
        return sunAngleTime(jd, angle, t, false, lat)
    }

    private fun sinD(d: Double) = sin(Math.toRadians(d))
    private fun cosD(d: Double) = cos(Math.toRadians(d))
    private fun fixAngle(a: Double) = a - 360.0 * floor(a / 360.0)
    private fun fixHour(a: Double) = a - 24.0 * floor(a / 24.0)
}
