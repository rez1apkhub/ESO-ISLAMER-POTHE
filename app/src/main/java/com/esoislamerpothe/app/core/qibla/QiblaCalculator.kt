package com.esoislamerpothe.app.core.qibla

import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.floor
import kotlin.math.sin
import kotlin.math.sqrt

object QiblaCalculator {
    // Kaaba coordinates, Masjid al-Haram, Makkah.
    const val KAABA_LATITUDE = 21.4225
    const val KAABA_LONGITUDE = 39.8262

    /** Initial great-circle bearing to the Kaaba in degrees clockwise from true north, [0, 360). */
    fun bearingTo(latitude: Double, longitude: Double): Double {
        val p1 = Math.toRadians(latitude)
        val p2 = Math.toRadians(KAABA_LATITUDE)
        val dl = Math.toRadians(KAABA_LONGITUDE - longitude)
        val y = sin(dl) * cos(p2)
        val x = cos(p1) * sin(p2) - sin(p1) * cos(p2) * cos(dl)
        val deg = Math.toDegrees(atan2(y, x))
        return deg - 360.0 * floor(deg / 360.0)
    }

    /** Great-circle distance to the Kaaba in kilometres. */
    fun distanceKm(latitude: Double, longitude: Double): Double {
        val r = 6371.0
        val p1 = Math.toRadians(latitude)
        val p2 = Math.toRadians(KAABA_LATITUDE)
        val dp = p2 - p1
        val dl = Math.toRadians(KAABA_LONGITUDE - longitude)
        val a = sin(dp / 2) * sin(dp / 2) + cos(p1) * cos(p2) * sin(dl / 2) * sin(dl / 2)
        val bounded = a.coerceIn(0.0, 1.0)
        return 2 * r * atan2(sqrt(bounded), sqrt(1 - bounded))
    }
}
