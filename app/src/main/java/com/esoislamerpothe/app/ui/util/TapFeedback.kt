package com.esoislamerpothe.app.ui.util

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioManager
import android.media.SoundPool
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import com.esoislamerpothe.app.R

/**
 * Vibration and tick sound for the tasbih. Every tap gives a light buzz; a strong tap gives a long, deep one.
 * The tick sound plays only while the phone's ringer is in normal (sound) mode.
 */
class TapFeedback(context: Context) {
    private val app = context.applicationContext
    private val audio = app.getSystemService(Context.AUDIO_SERVICE) as AudioManager

    @Suppress("DEPRECATION")
    private val vibrator: Vibrator? =
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            (app.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as? VibratorManager)?.defaultVibrator
        } else {
            app.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
        }

    private var loaded = false
    private var soundId = 0
    private val pool: SoundPool = SoundPool.Builder()
        .setMaxStreams(1)
        .setAudioAttributes(
            AudioAttributes.Builder()
                .setUsage(AudioAttributes.USAGE_ASSISTANCE_SONIFICATION)
                .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                .build()
        )
        .build()
        .also { p ->
            p.setOnLoadCompleteListener { _, _, status -> loaded = status == 0 }
            soundId = p.load(app, R.raw.tasbih_tick, 1)
        }

    fun tap(strong: Boolean, sound: Boolean = true, vibration: Boolean = true) {
        if (vibration) buzz(if (strong) 160L else 22L, if (strong) 255 else 90)
        if (sound && audio.ringerMode == AudioManager.RINGER_MODE_NORMAL && loaded) {
            pool.play(soundId, 0.35f, 0.35f, 1, 0, if (strong) 0.85f else 1f)
        }
    }

    @Suppress("DEPRECATION")
    private fun buzz(ms: Long, amplitude: Int) {
        val v = vibrator ?: return
        if (!v.hasVibrator()) return
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                v.vibrate(VibrationEffect.createOneShot(ms, amplitude))
            } else {
                v.vibrate(ms)
            }
        } catch (e: SecurityException) {
            // No vibrate permission or vibration blocked by the system; nothing else to do.
        }
    }

    fun release() {
        pool.release()
    }
}
