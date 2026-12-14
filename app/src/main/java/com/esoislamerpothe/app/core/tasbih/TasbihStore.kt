package com.esoislamerpothe.app.core.tasbih

import android.content.Context
import com.esoislamerpothe.app.core.amol.AmolCodec

class TasbihStore(context: Context) {
    private val prefs = context.applicationContext.getSharedPreferences("tasbih", Context.MODE_PRIVATE)

    fun load(): TasbihState = TasbihState(
        count = prefs.getInt("count", 0).coerceAtLeast(0),
        target = prefs.getInt("target", 33).let { if (it in TasbihLogic.TARGETS) it else 33 },
        rounds = prefs.getInt("rounds", 0).coerceAtLeast(0),
        selected = prefs.getString("selected", DhikrCatalog.DEFAULT_KEY) ?: DhikrCatalog.DEFAULT_KEY
    )

    fun save(s: TasbihState) {
        prefs.edit()
            .putInt("count", s.count)
            .putInt("target", s.target)
            .putInt("rounds", s.rounds)
            .putString("selected", s.selected)
            .apply()
    }

    /** User-typed phrases; key of entry i is "c$i". */
    fun customs(): List<String> =
        (prefs.getString("customs", "") ?: "").split("\n").filter { it.isNotBlank() }

    /** Saves a phrase (max 80 characters, deduplicated) and returns its key. */
    fun addCustom(text: String): String? {
        val t = AmolCodec.clean(text).take(80)
        if (t.isEmpty()) return null
        val list = customs().toMutableList()
        var i = list.indexOf(t)
        if (i < 0) {
            list += t
            i = list.size - 1
            prefs.edit().putString("customs", list.joinToString("\n")).apply()
        }
        return "c$i"
    }

    fun log(): Map<String, Int> = AmolCodec.decodeLog(prefs.getString("log", ""))

    fun addTap(day: Long, key: String) {
        val m = log().toMutableMap()
        val k = AmolCodec.logKey(day, key)
        m[k] = (m[k] ?: 0) + 1
        prefs.edit().putString("log", AmolCodec.encodeLog(m)).apply()
    }
}
