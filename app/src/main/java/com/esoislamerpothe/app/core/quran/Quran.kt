package com.esoislamerpothe.app.core.quran

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject

data class SurahInfo(
    val number: Int,
    val name: String,
    val meaning: String,
    val arabic: String,
    val revelation: String,
    val ayahCount: Int
) {
    val isMeccan: Boolean get() = revelation.equals("Mecca", ignoreCase = true)
}

data class Ayah(val number: Int, val arabic: String, val bengali: String)

/** Reads the bundled Quran text (Arabic Uthmani + Bengali) from assets/quran. Nothing is written by hand. */
/** One piece of a Mushaf page: a surah title, a bismillah line, or a run of ayahs. */
sealed class MushafItem {
    data class Title(val info: SurahInfo) : MushafItem()
    data class Bismillah(val arabic: String) : MushafItem()
    data class Ayat(val surah: Int, val ayahs: List<Ayah>) : MushafItem()
}

object QuranRepository {
    private var cachedIndex: List<SurahInfo>? = null
    private var pageRanges: List<IntArray>? = null
    private val surahCache = HashMap<Int, List<Ayah>>()

    const val PAGE_COUNT = 604

    private fun ranges(context: Context): List<IntArray> {
        pageRanges?.let { return it }
        val r = context.assets.open("quran/pages.txt").bufferedReader().readLines()
            .filter { it.isNotBlank() }
            .map { l -> l.trim().split(" ").map { it.toInt() }.toIntArray() }
        pageRanges = r
        return r
    }

    /** First Mushaf page on which the given surah begins. */
    fun surahStartPage(context: Context, surah: Int): Int {
        val r = ranges(context)
        for (i in r.indices) {
            val e = r[i]
            if (surah < e[0] || surah > e[2]) continue
            // the surah starts on this page if it is not a continuation from the previous page
            if (surah > e[0] || e[1] == 1) return i + 1
        }
        return 1
    }

    fun mushafPage(context: Context, page: Int): List<MushafItem> {
        val r = ranges(context)[(page - 1).coerceIn(0, PAGE_COUNT - 1)]
        val idx = index(context)
        val out = ArrayList<MushafItem>()
        for (sn in r[0]..r[2]) {
            val all = cachedSurah(context, sn)
            val from = if (sn == r[0]) r[1] else 1
            val to = if (sn == r[2]) r[3] else all.size
            if (from == 1) {
                out += MushafItem.Title(idx[sn - 1])
                if (sn != 1 && sn != 9) out += MushafItem.Bismillah(cachedSurah(context, 1)[0].arabic)
            }
            out += MushafItem.Ayat(sn, all.subList((from - 1).coerceAtLeast(0), to.coerceAtMost(all.size)))
        }
        return out
    }

    private fun cachedSurah(context: Context, n: Int): List<Ayah> =
        surahCache.getOrPut(n) { surah(context, n) }

    fun index(context: Context): List<SurahInfo> {
        cachedIndex?.let { return it }
        val text = context.assets.open("quran/index.json").bufferedReader(Charsets.UTF_8).use { it.readText() }
        val arr = JSONArray(text)
        val list = (0 until arr.length()).map { i ->
            val o: JSONObject = arr.getJSONObject(i)
            SurahInfo(
                number = o.getInt("n"),
                name = o.getString("name"),
                meaning = o.getString("en"),
                arabic = o.getString("ar"),
                revelation = o.getString("rev"),
                ayahCount = o.getInt("count")
            )
        }
        cachedIndex = list
        return list
    }

    /** quran.txt holds one JSON object per line; line N is surah N. */
    fun surah(context: Context, number: Int): List<Ayah> {
        val line = context.assets.open("quran/quran.txt").bufferedReader(Charsets.UTF_8).useLines { lines ->
            lines.drop(number - 1).first()
        }
        val o = JSONObject(line)
        val a = o.getJSONArray("a")
        val b = o.getJSONArray("b")
        return (0 until a.length()).map { i -> Ayah(i + 1, a.getString(i), b.optString(i, "")) }
    }
}

data class ReadPosition(val surah: Int, val ayah: Int)

class QuranStore(context: Context) {
    private val prefs = context.getSharedPreferences("quran_reader", Context.MODE_PRIVATE)

    fun lastRead(): ReadPosition? {
        val s = prefs.getInt("surah", 0)
        return if (s in 1..114) ReadPosition(s, prefs.getInt("ayah", 1).coerceAtLeast(1)) else null
    }

    fun saveLastRead(surah: Int, ayah: Int) {
        prefs.edit().putInt("surah", surah).putInt("ayah", ayah).apply()
    }

    var glow: Boolean
        get() = prefs.getBoolean("glow", false)
        set(v) { prefs.edit().putBoolean("glow", v).apply() }
    var glowColor: Int
        get() = prefs.getInt("glow_color", 0).coerceIn(0, 5)
        set(v) { prefs.edit().putInt("glow_color", v.coerceIn(0, 5)).apply() }
    var glowStrength: Int
        get() = prefs.getInt("glow_strength", 40).coerceIn(0, 100)
        set(v) { prefs.edit().putInt("glow_strength", v.coerceIn(0, 100)).apply() }
    fun bookmarks(): Set<String> = prefs.getStringSet("bookmarks", emptySet())?.toSet() ?: emptySet()
    fun toggleBookmark(surah: Int, ayah: Int): Set<String> {
        val set = bookmarks().toMutableSet()
        val key = "$surah:$ayah"
        if (!set.add(key)) set.remove(key)
        prefs.edit().putStringSet("bookmarks", set).apply()
        return set
    }

    var arabicSize: Int
        get() = prefs.getInt("arabic_size", 28).coerceIn(20, 44)
        set(v) { prefs.edit().putInt("arabic_size", v.coerceIn(20, 44)).apply() }

    var mushafMode: Boolean
        get() = prefs.getBoolean("mushaf_mode", false)
        set(v) { prefs.edit().putBoolean("mushaf_mode", v).apply() }

    var mushafPage: Int
        get() = prefs.getInt("mushaf_page", 1).coerceIn(1, 604)
        set(v) { prefs.edit().putInt("mushaf_page", v.coerceIn(1, 604)).apply() }

    var showTranslation: Boolean
        get() = prefs.getBoolean("show_translation", true)
        set(v) { prefs.edit().putBoolean("show_translation", v).apply() }
}
