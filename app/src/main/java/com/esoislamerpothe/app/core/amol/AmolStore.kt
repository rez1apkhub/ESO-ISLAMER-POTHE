package com.esoislamerpothe.app.core.amol

import android.content.Context

/** All amol-tracker data, stored privately on the phone (SharedPreferences). Nothing is sent anywhere. */
class AmolStore(context: Context) {
    private val prefs = context.applicationContext.getSharedPreferences("amol_tracker", Context.MODE_PRIVATE)

    // ---- profile ----
    fun profile(): UserProfile? {
        val g = prefs.getString("gender", null) ?: return null
        val gender = runCatching { Gender.valueOf(g) }.getOrNull() ?: return null
        val start = prefs.getLong("start", 0L)
        if (start <= 0L) return null
        return UserProfile(gender, start)
    }

    fun setProfile(p: UserProfile) {
        prefs.edit().putString("gender", p.gender.name).putLong("start", p.startMillis).apply()
    }

    // ---- prayer marks ----
    fun marks(): Map<Long, PrayerMark> = AmolCodec.decodeMarks(prefs.getString("marks", ""))

    fun setMark(key: Long, mark: PrayerMark?) {
        val m = marks().toMutableMap()
        if (mark == null) m.remove(key) else m[key] = mark
        prefs.edit().putString("marks", AmolCodec.encodeMarks(m)).apply()
    }

    // ---- periods ----
    fun periods(): List<Period> = AmolCodec.decodePeriods(prefs.getString("periods", ""))

    fun savePeriods(l: List<Period>) {
        prefs.edit().putString("periods", AmolCodec.encodePeriods(l)).apply()
    }

    // ---- checklist ----
    fun customItems(): List<AmolItem> = AmolCodec.decodeItems(prefs.getString("custom_items", ""))

    fun addCustomItem(title: String, kind: ItemKind): AmolItem? {
        val t = AmolCodec.clean(title).take(60)
        if (t.isEmpty()) return null
        val unit = if (kind == ItemKind.SIN) ItemUnit.COUNT else ItemUnit.TICK
        val group = if (kind == ItemKind.SIN) AmolCatalog.G_MY_SIN else AmolCatalog.G_MY_GOOD
        val item = AmolItem("u" + System.currentTimeMillis(), t, group, kind, unit)
        val all = customItems() + item
        prefs.edit().putString("custom_items", AmolCodec.encodeItems(all)).apply()
        return item
    }

    fun log(): Map<String, Int> = AmolCodec.decodeLog(prefs.getString("log", ""))

    fun setLog(day: Long, id: String, count: Int) {
        val m = log().toMutableMap()
        val k = AmolCodec.logKey(day, id)
        if (count <= 0) m.remove(k) else m[k] = count
        prefs.edit().putString("log", AmolCodec.encodeLog(m)).apply()
    }

    // ---- roza ----
    fun nafl(): Map<Long, Char> = AmolCodec.decodeNafl(prefs.getString("nafl", ""))

    fun setNafl(day: Long, code: Char?) {
        val m = nafl().toMutableMap()
        if (code == null) m.remove(day) else m[day] = code
        prefs.edit().putString("nafl", AmolCodec.encodeNafl(m)).apply()
    }

    fun kazaRoza(): List<AmolCodec.KazaRoza> = AmolCodec.decodeKazaRoza(prefs.getString("kaza_roza", ""))

    fun saveKazaRoza(l: List<AmolCodec.KazaRoza>) {
        prefs.edit().putString("kaza_roza", AmolCodec.encodeKazaRoza(l)).apply()
    }
}
