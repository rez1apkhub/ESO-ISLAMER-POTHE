package com.esoislamerpothe.app.core.prayer

enum class TimeRuling { FORBIDDEN, MAKRUH }

data class RestrictedPeriod(
    val title: String,
    val ruling: TimeRuling,
    val start: Long,
    val end: Long,
    val explanation: String
)

/**
 * Restricted prayer periods, following the commonly stated Hanafi framework.
 *
 * IMPORTANT: the minute offsets below are approximations that differ between institutions.
 * This content is DRAFT and must be reviewed by a qualified scholar before it is called verified
 * (see docs/ISLAMIC_REVIEW_POLICY.md). Forbidden (no prayer at all) and makruh (nafl only) are
 * kept as separate categories on purpose.
 */
object ForbiddenTimes {
    const val AFTER_SUNRISE_MINUTES = 15
    const val BEFORE_ZAWAL_MINUTES = 6
    const val BEFORE_SUNSET_MINUTES = 15
    private const val MIN = 60_000L

    fun forDay(t: PrayerTimes): List<RestrictedPeriod> {
        val list = mutableListOf<RestrictedPeriod>()
        val sunrise = t.sunrise
        val dhuhr = t.dhuhr
        val sunset = t.maghrib

        if (sunrise != null) {
            list += RestrictedPeriod(
                title = "সূর্যোদয়ের সময়",
                ruling = TimeRuling.FORBIDDEN,
                start = sunrise,
                end = sunrise + AFTER_SUNRISE_MINUTES * MIN,
                explanation = "সূর্যোদয় থেকে সূর্য কিছুটা ওপরে ওঠা পর্যন্ত নামাজ পড়া নিষিদ্ধ।"
            )
        }
        if (dhuhr != null) {
            list += RestrictedPeriod(
                title = "সূর্য মধ্যগগনে (জাওয়াল)",
                ruling = TimeRuling.FORBIDDEN,
                start = dhuhr - BEFORE_ZAWAL_MINUTES * MIN,
                end = dhuhr,
                explanation = "সূর্য ঠিক মাথার ওপরে থাকা অবস্থায়, যোহরের ওয়াক্ত শুরুর আগ পর্যন্ত নামাজ পড়া নিষিদ্ধ।"
            )
        }
        if (sunset != null) {
            list += RestrictedPeriod(
                title = "সূর্যাস্তের সময়",
                ruling = TimeRuling.FORBIDDEN,
                start = sunset - BEFORE_SUNSET_MINUTES * MIN,
                end = sunset,
                explanation = "সূর্যাস্তের আগ মুহূর্তে নামাজ পড়া নিষিদ্ধ (সেদিনের আসর এর ব্যতিক্রম)।"
            )
        }
        val fajr = t.fajr
        val asr = t.asr
        if (fajr != null && sunrise != null) {
            list += RestrictedPeriod(
                title = "ফজরের পর সূর্যোদয় পর্যন্ত",
                ruling = TimeRuling.MAKRUH,
                start = fajr,
                end = sunrise,
                explanation = "ফজরের ফরজ আদায়ের পর সূর্যোদয় পর্যন্ত নফল নামাজ মাকরুহ।"
            )
        }
        if (asr != null && sunset != null) {
            list += RestrictedPeriod(
                title = "আসরের পর সূর্যাস্ত পর্যন্ত",
                ruling = TimeRuling.MAKRUH,
                start = asr,
                end = sunset,
                explanation = "আসরের ফরজ আদায়ের পর সূর্যাস্ত পর্যন্ত নফল নামাজ মাকরুহ।"
            )
        }
        return list.sortedBy { it.start }
    }
}
