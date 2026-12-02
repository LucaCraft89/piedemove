package com.piedemove.geolocator_foss

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.location.Location
import android.location.LocationManager
import android.os.Build

/** LocationManager helpers shared by the plugin and the stream. */
internal object Locations {
    fun manager(ctx: Context): LocationManager =
        ctx.getSystemService(Context.LOCATION_SERVICE) as LocationManager

    fun hasPermission(ctx: Context): Boolean =
        ctx.checkSelfPermission(Manifest.permission.ACCESS_FINE_LOCATION) ==
            PackageManager.PERMISSION_GRANTED ||
            ctx.checkSelfPermission(Manifest.permission.ACCESS_COARSE_LOCATION) ==
            PackageManager.PERMISSION_GRANTED

    /** The master location switch (API 28+), else any usable provider. */
    fun isEnabled(ctx: Context): Boolean {
        val lm = manager(ctx)
        return if (Build.VERSION.SDK_INT >= 28) {
            lm.isLocationEnabled
        } else {
            lm.isProviderEnabled(LocationManager.GPS_PROVIDER) ||
                lm.isProviderEnabled(LocationManager.NETWORK_PROVIDER)
        }
    }

    /**
     * Providers to try, best first, for an accuracy name from Dart's
     * LocationAccuracy. GPS and network only: the passive and fused providers
     * are left out (fused may be Play Services underneath).
     */
    fun providersFor(accuracy: String?): List<String> = when (accuracy) {
        "high", "best", "bestForNavigation" ->
            listOf(LocationManager.GPS_PROVIDER, LocationManager.NETWORK_PROVIDER)
        else -> listOf(LocationManager.NETWORK_PROVIDER, LocationManager.GPS_PROVIDER)
    }

    /** The newest remembered fix of any enabled provider (ties: more accurate). */
    @Suppress("MissingPermission")
    fun lastKnown(ctx: Context): Location? {
        val lm = manager(ctx)
        var best: Location? = null
        for (p in lm.getProviders(true)) {
            if (p != LocationManager.GPS_PROVIDER && p != LocationManager.NETWORK_PROVIDER &&
                p != LocationManager.PASSIVE_PROVIDER
            ) {
                continue
            }
            val l = try {
                lm.getLastKnownLocation(p)
            } catch (e: Exception) {
                null
            } ?: continue
            val b = best
            if (b == null || l.time > b.time ||
                (l.time == b.time && l.hasAccuracy() && (!b.hasAccuracy() || l.accuracy < b.accuracy))
            ) {
                best = l
            }
        }
        return best
    }

    /** The map lib/src/position.dart's Position.fromMap reads. */
    fun toMap(l: Location): Map<String, Any?> {
        val api26 = Build.VERSION.SDK_INT >= 26
        val mocked = if (Build.VERSION.SDK_INT >= 31) {
            l.isMock
        } else {
            @Suppress("DEPRECATION")
            l.isFromMockProvider
        }
        return mapOf(
            "latitude" to l.latitude,
            "longitude" to l.longitude,
            "timestamp" to l.time,
            "accuracy" to if (l.hasAccuracy()) l.accuracy.toDouble() else 0.0,
            "altitude" to if (l.hasAltitude()) l.altitude else 0.0,
            "altitude_accuracy" to
                if (api26 && l.hasVerticalAccuracy()) l.verticalAccuracyMeters.toDouble() else 0.0,
            "heading" to if (l.hasBearing()) l.bearing.toDouble() else 0.0,
            "heading_accuracy" to
                if (api26 && l.hasBearingAccuracy()) l.bearingAccuracyDegrees.toDouble() else 0.0,
            "speed" to if (l.hasSpeed()) l.speed.toDouble() else 0.0,
            "speed_accuracy" to
                if (api26 && l.hasSpeedAccuracy()) l.speedAccuracyMetersPerSecond.toDouble() else 0.0,
            "is_mocked" to mocked,
        )
    }
}
