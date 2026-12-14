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
object QuranRepository {
    private var cachedIndex: List<SurahInfo>? = null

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

    var arabicSize: Int
        get() = prefs.getInt("arabic_size", 28).coerceIn(20, 44)
        set(v) { prefs.edit().putInt("arabic_size", v.coerceIn(20, 44)).apply() }

    var showTranslation: Boolean
        get() = prefs.getBoolean("show_translation", true)
        set(v) { prefs.edit().putBoolean("show_translation", v).apply() }
}
