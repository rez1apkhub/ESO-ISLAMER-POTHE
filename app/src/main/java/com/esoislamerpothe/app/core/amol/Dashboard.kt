package com.esoislamerpothe.app.core.amol

import com.esoislamerpothe.app.core.prayer.PrayerSettings

enum class DashRange(val label: String, val days: Int) {
    DAY("আজ", 1), WEEK("সপ্তাহ", 7), MONTH("মাস", 30), YEAR("বছর", 365)
}

data class DashStats(
    val fromDay: Long,
    val toDay: Long,
    val expected: Int,        // closed, non-exempt waqts
    val done: Int,            // prayed (alone + jamaat)
    val jamaat: Int,
    val missed: Int,          // marked missed (including those later made up)
    val kazaMadeUp: Int,
    val unconfirmed: Int,
    val exempt: Int,
    val goodTicks: Int,       // total good-deed entries (ticks + counts>0 counted as 1 per item per day)
    val goodDays: Int,        // days with at least 3 good deeds
    val sinEntries: Int,      // total sin count
    val sinDays: Int,         // days with any sin recorded
    val days: Int,
    val perDayPrayers: List<Int>,
    val perDayGood: List<Int>,
    val perDaySin: List<Int>,
    val streak: Int,          // consecutive days (ending today/yesterday) with every closed waqt prayed
    val index: Int            // consistency index 0..100
) {
    val prayerRate: Float get() = if (expected == 0) 0f else done.toFloat() / expected
    val jamaatRate: Float get() = if (done == 0) 0f else jamaat.toFloat() / done
}

object Dashboard {
    const val GOOD_DAY_MIN = 3

    /**
     * Consistency index = 60% prayer rate + 25% days with at least [GOOD_DAY_MIN] good deeds
     * + 15% sin-free days. It only compares the user's own records over time; it is not a measure of faith.
     */
    fun index(prayerRate: Float, goodDayRate: Float, sinFreeRate: Float): Int =
        Math.round((0.60f * prayerRate + 0.25f * goodDayRate + 0.15f * sinFreeRate) * 100f).coerceIn(0, 100)

    fun compute(
        ps: PrayerSettings,
        profile: UserProfile,
        marks: Map<Long, PrayerMark>,
        periods: List<Period>,
        log: Map<String, Int>,
        items: List<AmolItem>,
        rangeFromDay: Long,
        toDay: Long,
        now: Long
    ): DashStats {
        // Never count days before tracking began.
        val fromDay = maxOf(rangeFromDay, LocalDay.of(profile.startMillis, ps.timeZone)).coerceAtMost(toDay)
        val kindById = items.associate { it.id to it.kind }
        val days = (toDay - fromDay + 1).toInt().coerceAtLeast(1)
        val perPrayer = MutableList(days) { 0 }
        val perGood = MutableList(days) { 0 }
        val perSin = MutableList(days) { 0 }
        var expected = 0; var done = 0; var jamaat = 0; var missed = 0
        var kazaDone = 0; var unconf = 0; var exempt = 0
        val closedAllDone = MutableList(days) { true }
        val closedAny = MutableList(days) { false }

        for (i in 0 until days) {
            val d = fromDay + i
            PrayerTracking.viewsForDay(ps, d, marks, periods, profile, now).forEach { v ->
                when (v.state) {
                    SlotState.ALONE -> { expected++; done++; perPrayer[i]++; closedAny[i] = true }
                    SlotState.JAMAAT -> { expected++; done++; jamaat++; perPrayer[i]++; closedAny[i] = true }
                    SlotState.MISSED -> { expected++; missed++; closedAny[i] = true; closedAllDone[i] = false }
                    SlotState.KAZA_DONE -> { expected++; missed++; kazaDone++; closedAny[i] = true; closedAllDone[i] = false }
                    SlotState.PENDING -> { expected++; unconf++; closedAny[i] = true; closedAllDone[i] = false }
                    SlotState.EXEMPT -> exempt++
                    else -> {}
                }
            }
        }
        var goodTicks = 0; var goodDays = 0; var sinTotal = 0; var sinDays = 0
        for (i in 0 until days) {
            val d = fromDay + i
            var g = 0; var s = 0
            kindById.forEach { (id, kind) ->
                val n = log[AmolCodec.logKey(d, id)] ?: 0
                if (n > 0) if (kind == ItemKind.GOOD) g++ else s += n
            }
            perGood[i] = g; perSin[i] = s
            goodTicks += g; sinTotal += s
            if (g >= GOOD_DAY_MIN) goodDays++
            if (s > 0) sinDays++
        }
        var streak = 0
        var k = days - 1
        while (k >= 0) {
            if (!closedAny[k]) { k--; continue }
            if (closedAllDone[k]) { streak++; k-- } else break
        }
        val rate = if (expected == 0) 0f else done.toFloat() / expected
        return DashStats(
            fromDay, toDay, expected, done, jamaat, missed, kazaDone, unconf, exempt,
            goodTicks, goodDays, sinTotal, sinDays, days, perPrayer, perGood, perSin, streak,
            index(rate, goodDays.toFloat() / days, 1f - sinDays.toFloat() / days)
        )
    }
}
