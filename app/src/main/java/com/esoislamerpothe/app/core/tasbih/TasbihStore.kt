package com.esoislamerpothe.app.core.tasbih

import android.content.Context

class TasbihStore(context: Context) {
    private val prefs = context.applicationContext.getSharedPreferences("tasbih", Context.MODE_PRIVATE)

    fun load(): TasbihState = TasbihState(
        count = prefs.getInt("count", 0).coerceAtLeast(0),
        target = prefs.getInt("target", 33).let { if (it in TasbihLogic.TARGETS) it else 33 },
        rounds = prefs.getInt("rounds", 0).coerceAtLeast(0),
        todayTotal = prefs.getInt("today_total", 0).coerceAtLeast(0),
        day = prefs.getString("day", "") ?: ""
    )

    fun save(s: TasbihState) {
        prefs.edit()
            .putInt("count", s.count)
            .putInt("target", s.target)
            .putInt("rounds", s.rounds)
            .putInt("today_total", s.todayTotal)
            .putString("day", s.day)
            .apply()
    }
}
