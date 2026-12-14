package com.esoislamerpothe.app.core.notify

import android.content.Context

class NotifySettingsStore(context: Context) {
    private val prefs = context.applicationContext.getSharedPreferences("notify_settings", Context.MODE_PRIVATE)

    fun load(): NotifySettings {
        val raw = prefs.getString("per_prayer", null)
        val parts = raw?.split(",")?.map { it.trim() == "1" } ?: emptyList()
        return NotifySettings(
            enabled = prefs.getBoolean("enabled", false),
            perPrayer = List(5) { i -> parts.getOrNull(i) ?: true },
            remindBefore = prefs.getInt("remind_before", 0).coerceIn(0, 60),
            kazaReminders = prefs.getBoolean("kaza_reminders", true)
        )
    }

    fun save(s: NotifySettings) {
        prefs.edit()
            .putBoolean("enabled", s.enabled)
            .putString("per_prayer", s.perPrayer.joinToString(",") { if (it) "1" else "0" })
            .putInt("remind_before", s.remindBefore)
            .putBoolean("kaza_reminders", s.kazaReminders)
            .apply()
    }
}
