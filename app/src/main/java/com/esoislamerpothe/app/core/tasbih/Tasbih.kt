package com.esoislamerpothe.app.core.tasbih

/** A phrase to count. Preset phrases are listed in [DhikrCatalog]; the user can also type their own. */
data class Dhikr(val key: String, val arabic: String, val bangla: String, val meaning: String)

/**
 * Plain, widely known phrases only: no virtues, rewards or rulings are attached. Text is flagged
 * "scholar review pending" in docs/CONTENT_SOURCES.md. Quranic duas are taken from the verified
 * daily-content file at runtime (key prefix "q-"); user-typed phrases use the prefix "c".
 */
object DhikrCatalog {
    val presets: List<Dhikr> = listOf(
        Dhikr("p-subhanallah", "سُبْحَانَ اللَّهِ", "সুবহানাল্লাহ", "আল্লাহ পবিত্র"),
        Dhikr("p-alhamdulillah", "الْحَمْدُ لِلَّهِ", "আলহামদুলিল্লাহ", "সকল প্রশংসা আল্লাহর"),
        Dhikr("p-allahuakbar", "اللَّهُ أَكْبَرُ", "আল্লাহু আকবার", "আল্লাহ সর্বমহান"),
        Dhikr("p-tawhid", "لَا إِلَٰهَ إِلَّا اللَّهُ", "লা ইলাহা ইল্লাল্লাহ", "আল্লাহ ছাড়া কোনো উপাস্য নেই"),
        Dhikr("p-istighfar", "أَسْتَغْفِرُ اللَّهَ", "আস্তাগফিরুল্লাহ", "আমি আল্লাহর কাছে ক্ষমা চাই"),
        Dhikr("p-hawqala", "لَا حَوْلَ وَلَا قُوَّةَ إِلَّا بِاللَّهِ", "লা হাওলা ওয়া লা কুওয়াতা ইল্লা বিল্লাহ", "আল্লাহর সাহায্য ছাড়া কোনো উপায় ও শক্তি নেই"),
        Dhikr("p-subhan-bihamdihi", "سُبْحَانَ اللَّهِ وَبِحَمْدِهِ", "সুবহানাল্লাহি ওয়া বিহামদিহি", "আল্লাহ পবিত্র, সকল প্রশংসা তাঁরই"),
        Dhikr("p-durood", "اللَّهُمَّ صَلِّ عَلَىٰ مُحَمَّدٍ", "আল্লাহুম্মা সাল্লি ‘আলা মুহাম্মাদ", "হে আল্লাহ, মুহাম্মাদ ﷺ-এর ওপর রহমত বর্ষণ করুন")
    )

    const val DEFAULT_KEY = "p-subhanallah"
    fun preset(key: String): Dhikr? = presets.firstOrNull { it.key == key }
}

/** Counter state. [target] 0 means "no limit". [selected] is a [Dhikr] key. */
data class TasbihState(
    val count: Int = 0,
    val target: Int = 33,
    val rounds: Int = 0,
    val selected: String = DhikrCatalog.DEFAULT_KEY
)

/** Pure counter logic (no Android classes), so it can be unit-tested. */
object TasbihLogic {
    val TARGETS = listOf(33, 99, 100, 0)

    /** [strong] = a round was completed or the count is a multiple of 10 (deep vibration). */
    data class TapResult(val state: TasbihState, val roundCompleted: Boolean, val strong: Boolean)

    fun tap(s: TasbihState): TapResult {
        val count = s.count + 1
        return if (s.target > 0 && count >= s.target) {
            TapResult(s.copy(count = 0, rounds = s.rounds + 1), roundCompleted = true, strong = true)
        } else {
            TapResult(s.copy(count = count), roundCompleted = false, strong = count % 10 == 0)
        }
    }

    fun setTarget(s: TasbihState, target: Int): TasbihState = s.copy(target = target, count = 0)

    fun select(s: TasbihState, key: String): TasbihState =
        if (key == s.selected) s else s.copy(selected = key, count = 0)

    fun reset(s: TasbihState): TasbihState = s.copy(count = 0, rounds = 0)
}

/** Dashboard numbers computed from the log: map of "day|dhikrKey" -> taps (see AmolCodec.logKey). */
data class TasbihStats(
    val today: Int,
    val last7: List<Int>,           // oldest first, ends today
    val last30Total: Int,
    val lifetime: Int,
    val activeDaysStreak: Int,      // consecutive days (ending today, or yesterday) with at least one tap
    val byKey: List<Pair<String, Int>> // lifetime totals per phrase, largest first
)

object TasbihStatsCalc {
    fun compute(log: Map<String, Int>, today: Long): TasbihStats {
        val perDay = mutableMapOf<Long, Int>()
        val perKey = mutableMapOf<String, Int>()
        for ((k, n) in log) {
            val p = k.split("|")
            val d = p.getOrNull(0)?.toLongOrNull() ?: continue
            val key = p.getOrNull(1) ?: continue
            perDay[d] = (perDay[d] ?: 0) + n
            perKey[key] = (perKey[key] ?: 0) + n
        }
        val last7 = (6 downTo 0).map { perDay[today - it] ?: 0 }
        val last30 = (0 until 30).sumOf { perDay[today - it] ?: 0 }
        var streak = 0
        var d = if ((perDay[today] ?: 0) > 0) today else today - 1
        while ((perDay[d] ?: 0) > 0) { streak++; d-- }
        return TasbihStats(
            today = perDay[today] ?: 0,
            last7 = last7,
            last30Total = last30,
            lifetime = perDay.values.sum(),
            activeDaysStreak = streak,
            byKey = perKey.entries.sortedByDescending { it.value }.map { it.key to it.value }
        )
    }
}
