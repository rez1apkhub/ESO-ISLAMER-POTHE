package com.esoislamerpothe.app.core.notify

import android.Manifest
import android.app.AlarmManager
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.content.ContextCompat
import com.esoislamerpothe.app.MainActivity
import com.esoislamerpothe.app.R
import com.esoislamerpothe.app.core.amol.AmolStore
import com.esoislamerpothe.app.core.amol.PrayerTracking
import com.esoislamerpothe.app.core.common.BnFormat
import com.esoislamerpothe.app.core.prayer.PrayerSettingsStore

/** Schedules the next prayer notification with AlarmManager and posts notifications. */
object PrayerAlarms {
    private const val CHANNEL_ID = "prayer_times"
    private const val ALARM_REQUEST = 4001
    private const val EXTRA_PRAYER_TIME = "prayer_time"
    private const val EXTRA_INDEX = "prayer_index"
    private const val EXTRA_BEFORE = "minutes_before"

    fun ensureChannel(context: Context) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return
        val nm = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        val ch = NotificationChannel(CHANNEL_ID, "নামাজের সময়", NotificationManager.IMPORTANCE_HIGH)
        ch.description = "নামাজের ওয়াক্ত শুরু ও আগাম স্মরণ"
        nm.createNotificationChannel(ch)
    }

    fun hasNotificationPermission(context: Context): Boolean =
        Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU ||
            ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) ==
            PackageManager.PERMISSION_GRANTED

    fun canScheduleExact(context: Context): Boolean {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.S) return true
        val am = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        return am.canScheduleExactAlarms()
    }

    private fun pendingIntent(context: Context, alarm: PlannedAlarm?): PendingIntent {
        val i = Intent(context, PrayerAlarmReceiver::class.java)
        if (alarm != null) {
            i.putExtra(EXTRA_PRAYER_TIME, alarm.prayerTime)
            i.putExtra(EXTRA_INDEX, alarm.prayerIndex)
            i.putExtra(EXTRA_BEFORE, alarm.minutesBefore)
        }
        return PendingIntent.getBroadcast(
            context, ALARM_REQUEST, i,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
    }

    /** Cancels any pending alarm and schedules the next one (if notifications are enabled). */
    fun reschedule(context: Context) {
        val app = context.applicationContext
        val am = app.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val ps = PrayerSettingsStore(app).load()
        val ns = NotifySettingsStore(app).load()
        val plan = NotifyPlanner.next(ps, ns, System.currentTimeMillis())
        if (plan == null) {
            am.cancel(pendingIntent(app, null))
            return
        }
        val pi = pendingIntent(app, plan)
        try {
            if (canScheduleExact(app)) {
                am.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, plan.triggerAt, pi)
            } else {
                am.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, plan.triggerAt, pi)
            }
        } catch (e: SecurityException) {
            am.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, plan.triggerAt, pi)
        }
    }

    /** Posts one notification now. [minutesBefore] = 0 means the prayer time has started. */
    fun show(context: Context, name: String, prayerTime: Long, minutesBefore: Int) {
        if (!hasNotificationPermission(context)) return
        ensureChannel(context)
        val ps = PrayerSettingsStore(context).load()
        val timeText = BnFormat.time(prayerTime, ps.timeZone)
        val title = if (minutesBefore > 0) {
            name + " শুরু হতে " + BnFormat.number(minutesBefore) + " মিনিট বাকি"
        } else {
            name + " ওয়াক্ত শুরু হয়েছে"
        }
        val body = ps.locationName + " অনুযায়ী " + name + " — " + timeText
        val open = PendingIntent.getActivity(
            context, 0, Intent(context, MainActivity::class.java),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        val n = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_stat_prayer)
            .setContentTitle(title)
            .setContentText(body)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setCategory(NotificationCompat.CATEGORY_REMINDER)
            .setAutoCancel(true)
            .setContentIntent(open)
            .build()
        val nm = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        nm.notify((prayerTime / 60_000L).toInt() + minutesBefore, n)
    }

    /** Reminder about prayers still owed: kaza (missed) and waqts the user has not confirmed. */
    fun showKazaReminder(context: Context, now: Long) {
        if (!hasNotificationPermission(context)) return
        val store = AmolStore(context)
        val profile = store.profile() ?: return
        val ps = PrayerSettingsStore(context).load()
        val c = PrayerTracking.counts(ps, store.marks(), store.periods(), profile, now)
        if (c.kaza == 0 && c.unconfirmed == 0) return
        ensureChannel(context)
        val parts = mutableListOf<String>()
        if (c.kaza > 0) parts += "কাজা নামাজ বাকি: " + BnFormat.number(c.kaza) + "টি"
        if (c.unconfirmed > 0) parts += "নিশ্চিত করা বাকি: " + BnFormat.number(c.unconfirmed) + "টি ওয়াক্ত"
        val open = PendingIntent.getActivity(
            context, 1, Intent(context, MainActivity::class.java),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        val n = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_stat_prayer)
            .setContentTitle("আমল ট্র্যাকার: নামাজের হিসাব বাকি")
            .setContentText(parts.joinToString(" • ") + " — আদায় করে টিক দিন")
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setCategory(NotificationCompat.CATEGORY_REMINDER)
            .setAutoCancel(true)
            .setContentIntent(open)
            .build()
        val nm = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        nm.notify(7001, n)
    }

    fun handleAlarm(context: Context, intent: Intent) {
        val prayerTime = intent.getLongExtra(EXTRA_PRAYER_TIME, 0L)
        val index = intent.getIntExtra(EXTRA_INDEX, -1)
        val before = intent.getIntExtra(EXTRA_BEFORE, 0)
        if (prayerTime > 0L && index in 0..4) {
            val ns = NotifySettingsStore(context).load()
            if (ns.enabled && ns.perPrayer.getOrNull(index) == true) {
                show(context, NotifyPlanner.NAMES[index], prayerTime, before)
            }
            if (before == 0 && ns.enabled && ns.kazaReminders) {
                showKazaReminder(context, System.currentTimeMillis())
            }
        }
        reschedule(context)
    }
}

/** Fires when a scheduled prayer alarm goes off. */
class PrayerAlarmReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        PrayerAlarms.handleAlarm(context, intent)
    }
}

/** Re-creates the alarm after reboot, app update, or a clock/time-zone change. */
class PrayerBootReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        PrayerAlarms.reschedule(context)
    }
}
