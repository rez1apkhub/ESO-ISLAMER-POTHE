package com.esoislamerpothe.app.feature.qibla

import android.content.Context
import android.hardware.GeomagneticField
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.esoislamerpothe.app.core.common.BnFormat
import com.esoislamerpothe.app.core.prayer.PrayerSettingsStore
import com.esoislamerpothe.app.core.qibla.QiblaCalculator
import com.esoislamerpothe.app.ui.theme.MetallicGold

@Composable
fun QiblaScreen(modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val settings = remember { PrayerSettingsStore(context).load() }
    val qibla = remember(settings) { QiblaCalculator.bearingTo(settings.latitude, settings.longitude).toFloat() }
    val distanceKm = remember(settings) { QiblaCalculator.distanceKm(settings.latitude, settings.longitude) }

    var heading by remember { mutableFloatStateOf(0f) }
    var accuracy by remember { mutableIntStateOf(SensorManager.SENSOR_STATUS_ACCURACY_HIGH) }
    var hasSensor by remember { mutableStateOf(true) }
    var gotReading by remember { mutableStateOf(false) }

    DisposableEffect(settings) {
        val sm = context.getSystemService(Context.SENSOR_SERVICE) as SensorManager
        val sensor = sm.getDefaultSensor(Sensor.TYPE_ROTATION_VECTOR)
        if (sensor == null) {
            hasSensor = false
            onDispose { }
        } else {
            hasSensor = true
            // Convert magnetic heading to true heading using the local declination.
            val declination = GeomagneticField(
                settings.latitude.toFloat(),
                settings.longitude.toFloat(),
                0f,
                System.currentTimeMillis()
            ).declination
            val rotation = FloatArray(9)
            val orientation = FloatArray(3)
            val listener = object : SensorEventListener {
                override fun onSensorChanged(event: SensorEvent) {
                    SensorManager.getRotationMatrixFromVector(rotation, event.values)
                    SensorManager.getOrientation(rotation, orientation)
                    val azimuth = (Math.toDegrees(orientation[0].toDouble()).toFloat() + declination + 360f) % 360f
                    if (!gotReading) {
                        heading = azimuth
                        gotReading = true
                    } else {
                        // circular low-pass filter to steady the needle
                        val delta = ((azimuth - heading + 540f) % 360f) - 180f
                        heading = (heading + 0.15f * delta + 360f) % 360f
                    }
                }

                override fun onAccuracyChanged(sensor: Sensor?, accuracy1: Int) {
                    accuracy = accuracy1
                }
            }
            sm.registerListener(listener, sensor, SensorManager.SENSOR_DELAY_UI)
            onDispose { sm.unregisterListener(listener) }
        }
    }

    val diff = ((qibla - heading + 540f) % 360f) - 180f
    val aligned = gotReading && kotlin.math.abs(diff) <= 3f

    Column(
        modifier = modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            "কিবলা কম্পাস",
            style = MaterialTheme.typography.headlineSmall,
            color = MaterialTheme.colorScheme.primary
        )
        Text(
            "অবস্থান: " + settings.locationName,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        if (!hasSensor) {
            Text(
                "এই ডিভাইসে কম্পাস সেন্সর পাওয়া যায়নি, তাই লাইভ দিক দেখানো সম্ভব নয়। " +
                    "নিচের ডিগ্রি অনুযায়ী উত্তর থেকে ঘড়ির কাঁটার দিকে কিবলা নির্ণয় করুন।",
                color = MaterialTheme.colorScheme.error
            )
        }

        val ringColor = MaterialTheme.colorScheme.primary
        val needleColor = if (aligned) Color(0xFF2E9E5B) else MetallicGold
        val northColor = MaterialTheme.colorScheme.error

        Canvas(modifier = Modifier.size(280.dp)) {
            val c = Offset(size.width / 2, size.height / 2)
            val radius = size.minDimension / 2 - 8f
            drawCircle(color = ringColor, radius = radius, center = c, style = Stroke(width = 6f))
            drawCircle(color = ringColor.copy(alpha = 0.25f), radius = radius * 0.7f, center = c, style = Stroke(width = 2f))

            // North marker rotates with the device.
            rotate(degrees = -heading, pivot = c) {
                val n = Path().apply {
                    moveTo(c.x, c.y - radius)
                    lineTo(c.x - 12f, c.y - radius + 26f)
                    lineTo(c.x + 12f, c.y - radius + 26f)
                    close()
                }
                drawPath(n, northColor)
            }

            // Qibla needle.
            rotate(degrees = qibla - heading, pivot = c) {
                val needle = Path().apply {
                    moveTo(c.x, c.y - radius * 0.85f)
                    lineTo(c.x - 22f, c.y)
                    lineTo(c.x + 22f, c.y)
                    close()
                }
                drawPath(needle, needleColor)
                drawLine(
                    color = needleColor,
                    start = c,
                    end = Offset(c.x, c.y + radius * 0.45f),
                    strokeWidth = 6f
                )
            }
            drawCircle(color = ringColor, radius = 9f, center = c)
        }

        if (aligned) {
            Text(
                "আপনি কিবলার দিকে মুখ করে আছেন",
                style = MaterialTheme.typography.titleMedium,
                color = Color(0xFF2E9E5B)
            )
        }

        Text(
            "কিবলার দিক: " + BnFormat.decimal(qibla.toDouble()) + "° (সত্য উত্তর থেকে ঘড়ির কাঁটার দিকে)",
            style = MaterialTheme.typography.titleMedium
        )
        if (gotReading) {
            Text(
                "আপনার ফোনের দিক: " + BnFormat.decimal(heading.toDouble()) + "°",
                style = MaterialTheme.typography.bodyLarge
            )
        }
        Text(
            "কাবা শরিফ থেকে দূরত্ব: প্রায় " + BnFormat.decimal(distanceKm, 0) + " কিমি",
            style = MaterialTheme.typography.bodyMedium
        )
        Text(
            "লাল ত্রিভুজ উত্তর দিক নির্দেশ করে; সোনালি তীর কিবলার দিক নির্দেশ করে।",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        if (hasSensor && gotReading && accuracy < SensorManager.SENSOR_STATUS_ACCURACY_MEDIUM) {
            Text(
                "সতর্কতা: কম্পাসের নির্ভুলতা কম। ফোনটি ৮ আকৃতিতে কয়েকবার ঘুরিয়ে ক্যালিব্রেট করুন " +
                    "এবং চুম্বক বা ধাতব বস্তু থেকে দূরে থাকুন।",
                color = MaterialTheme.colorScheme.error,
                style = MaterialTheme.typography.bodyMedium
            )
        }
        Text(
            "ফোনটি সমতলভাবে (মাটির সমান্তরাল) ধরুন। সবচেয়ে নির্ভুল দিকের জন্য সংশ্লিষ্ট স্থানের মসজিদের মিহরাবের সাথেও মিলিয়ে নিন। " +
                "অবস্থান পরিবর্তন করতে নামাজের সময়সূচি পাতায় যান।",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}
