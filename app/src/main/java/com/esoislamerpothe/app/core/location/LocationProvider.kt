package com.esoislamerpothe.app.core.location

import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.content.pm.PackageManager
import android.location.Location
import android.location.LocationListener
import android.location.LocationManager
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import androidx.core.content.ContextCompat

/** Device location using only the platform LocationManager (no Google Play Services). */
object LocationProvider {

    private const val TIMEOUT_MS = 15_000L

    fun hasPermission(context: Context): Boolean =
        ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION) ==
            PackageManager.PERMISSION_GRANTED ||
            ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_COARSE_LOCATION) ==
            PackageManager.PERMISSION_GRANTED

    /**
     * Calls [onResult] exactly once on the main thread: a fresh fix if one arrives within
     * 15 seconds, otherwise the last known location, otherwise null.
     */
    @SuppressLint("MissingPermission")
    @Suppress("DEPRECATION")
    fun requestCurrent(context: Context, onResult: (Location?) -> Unit) {
        if (!hasPermission(context)) {
            onResult(null)
            return
        }
        val lm = context.getSystemService(Context.LOCATION_SERVICE) as LocationManager
        val providers = listOf(LocationManager.NETWORK_PROVIDER, LocationManager.GPS_PROVIDER)
            .filter { runCatching { lm.isProviderEnabled(it) }.getOrDefault(false) }
        if (providers.isEmpty()) {
            onResult(null)
            return
        }
        val last: Location? = providers
            .mapNotNull { runCatching { lm.getLastKnownLocation(it) }.getOrNull() }
            .maxByOrNull { it.time }

        val handler = Handler(Looper.getMainLooper())
        var finished = false
        val listeners = mutableListOf<LocationListener>()

        fun finish(fix: Location?) {
            if (finished) return
            finished = true
            handler.removeCallbacksAndMessages(null)
            listeners.forEach { runCatching { lm.removeUpdates(it) } }
            onResult(fix ?: last)
        }

        try {
            providers.forEach { provider ->
                val listener = object : LocationListener {
                    override fun onLocationChanged(location: Location) {
                        finish(location)
                    }

                    // Required on API < 30, where these are not default methods.
                    override fun onStatusChanged(provider: String?, status: Int, extras: Bundle?) {}
                    override fun onProviderEnabled(provider: String) {}
                    override fun onProviderDisabled(provider: String) {}
                }
                listeners += listener
                lm.requestSingleUpdate(provider, listener, Looper.getMainLooper())
            }
            handler.postDelayed({ finish(null) }, TIMEOUT_MS)
        } catch (e: SecurityException) {
            finish(null)
        } catch (e: IllegalArgumentException) {
            finish(null)
        }
    }
}
