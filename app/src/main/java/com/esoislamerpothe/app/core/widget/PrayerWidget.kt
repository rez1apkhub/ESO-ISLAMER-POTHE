package com.esoislamerpothe.app.core.widget

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.Context
import android.content.Intent
import android.widget.RemoteViews
import com.esoislamerpothe.app.MainActivity
import com.esoislamerpothe.app.R
import com.esoislamerpothe.app.core.prayer.PrayerSchedule
import com.esoislamerpothe.app.core.prayer.PrayerSettingsStore
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class PrayerWidget : AppWidgetProvider() {
    override fun onUpdate(context: Context, manager: AppWidgetManager, ids: IntArray) {
        val settings = PrayerSettingsStore(context).load()
        val next = PrayerSchedule.next(settings, System.currentTimeMillis())
        val format = SimpleDateFormat("hh:mm a", Locale("bn", "BD")).apply { timeZone = settings.timeZone }
        for (id in ids) {
            val views = RemoteViews(context.packageName, R.layout.widget_prayer)
            views.setTextViewText(R.id.widget_location, settings.locationName)
            views.setTextViewText(R.id.widget_next, next?.let { "পরবর্তী: ${it.name} • ${format.format(Date(it.time))}" } ?: "সময় পাওয়া যায়নি")
            views.setOnClickPendingIntent(R.id.widget_open, PendingIntent.getActivity(context, 0, Intent(context, MainActivity::class.java), PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT))
            val refresh = Intent(context, PrayerWidget::class.java).apply {
                action = AppWidgetManager.ACTION_APPWIDGET_UPDATE
                putExtra(AppWidgetManager.EXTRA_APPWIDGET_IDS, intArrayOf(id))
            }
            views.setOnClickPendingIntent(R.id.widget_refresh, PendingIntent.getBroadcast(context, id, refresh, PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT))
            manager.updateAppWidget(id, views)
        }
    }
}
