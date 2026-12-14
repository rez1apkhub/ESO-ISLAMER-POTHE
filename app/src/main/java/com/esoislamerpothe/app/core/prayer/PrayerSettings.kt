package com.esoislamerpothe.app.core.prayer

import android.content.Context
import com.esoislamerpothe.app.core.location.City
import com.esoislamerpothe.app.core.location.Cities
import java.util.TimeZone

data class PrayerSettings(
    val locationName: String,
    val latitude: Double,
    val longitude: Double,
    val timeZoneId: String,
    val method: CalculationMethod,
    val asrMethod: AsrMethod,
    val usesGps: Boolean,
    /** Local moon-sighting adjustment for the Hijri date, -2..+2 days. */
    val hijriOffset: Int = 0,
    /** Manual minute tuning per prayer, order: Fajr, Dhuhr, Asr, Maghrib, Isha. Each -30..+30. */
    val adjustMinutes: List<Int> = listOf(0, 0, 0, 0, 0)
) {
    val timeZone: TimeZone get() = TimeZone.getTimeZone(timeZoneId)

    fun withCity(city: City) = copy(
        locationName = city.name,
        latitude = city.latitude,
        longitude = city.longitude,
        timeZoneId = city.timeZoneId,
        usesGps = false
    )

    companion object {
        fun default(): PrayerSettings {
            val dhaka = Cities.all.first()
            return PrayerSettings(
                locationName = dhaka.name,
                latitude = dhaka.latitude,
                longitude = dhaka.longitude,
                timeZoneId = dhaka.timeZoneId,
                // Default for Bangladesh: Karachi angles + Hanafi Asr. Both are user-selectable.
                method = CalculationMethod.KARACHI,
                asrMethod = AsrMethod.HANAFI,
                usesGps = false
            )
        }
    }
}

/** Device-local storage of prayer settings (nothing leaves the device). */
class PrayerSettingsStore(context: Context) {
    private val prefs = context.applicationContext.getSharedPreferences("prayer_settings", Context.MODE_PRIVATE)

    fun load(): PrayerSettings {
        val d = PrayerSettings.default()
        return PrayerSettings(
            locationName = prefs.getString("name", d.locationName) ?: d.locationName,
            latitude = Double.fromBits(prefs.getLong("lat", d.latitude.toRawBits())),
            longitude = Double.fromBits(prefs.getLong("lng", d.longitude.toRawBits())),
            timeZoneId = prefs.getString("tz", d.timeZoneId) ?: d.timeZoneId,
            method = enumOrDefault(prefs.getString("method", null), d.method),
            asrMethod = enumOrDefault(prefs.getString("asr", null), d.asrMethod),
            usesGps = prefs.getBoolean("gps", false),
            hijriOffset = prefs.getInt("hijri_offset", 0).coerceIn(-2, 2),
            adjustMinutes = parseAdjust(prefs.getString("adjust", null))
        )
    }

    fun save(s: PrayerSettings) {
        prefs.edit()
            .putString("name", s.locationName)
            .putLong("lat", s.latitude.toRawBits())
            .putLong("lng", s.longitude.toRawBits())
            .putString("tz", s.timeZoneId)
            .putString("method", s.method.name)
            .putString("asr", s.asrMethod.name)
            .putBoolean("gps", s.usesGps)
            .putInt("hijri_offset", s.hijriOffset)
            .putString("adjust", s.adjustMinutes.joinToString(","))
            .apply()
    }

    private fun parseAdjust(raw: String?): List<Int> {
        val parts = raw?.split(",")?.mapNotNull { it.trim().toIntOrNull() } ?: emptyList()
        return List(5) { i -> (parts.getOrNull(i) ?: 0).coerceIn(-30, 30) }
    }

    private inline fun <reified T : Enum<T>> enumOrDefault(name: String?, default: T): T =
        enumValues<T>().firstOrNull { it.name == name } ?: default
}
