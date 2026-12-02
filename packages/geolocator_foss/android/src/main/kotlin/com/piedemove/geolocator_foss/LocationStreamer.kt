package com.piedemove.geolocator_foss

import android.content.Context
import android.location.Location
import android.location.LocationListener
import android.location.LocationManager
import android.os.Bundle
import android.os.Looper
import io.flutter.plugin.common.EventChannel

/**
 * The position stream. One listener on one provider at a time: the best
 * enabled one for the wanted accuracy, switched when providers come and go.
 * With a foreground config it also starts [LocationForegroundService], which
 * keeps the process (and so this listener) alive with the screen off.
 */
internal class LocationStreamer(private val ctx: Context) : EventChannel.StreamHandler {
    private var sink: EventChannel.EventSink? = null
    private var providers: List<String> = emptyList()
    private var current: String? = null
    private var minTimeMs = 5000L
    private var minDistanceM = 0f
    private var foreground = false

    private val listener = object : LocationListener {
        override fun onLocationChanged(location: Location) {
            sink?.success(Locations.toMap(location))
        }

        override fun onProviderEnabled(provider: String) {
            reselect()
        }

        override fun onProviderDisabled(provider: String) {
            reselect()
        }

        // Abstract before API 30: without it old devices crash on a status change.
        @Suppress("OVERRIDE_DEPRECATION", "DEPRECATION")
        override fun onStatusChanged(provider: String?, status: Int, extras: Bundle?) {}
    }

    @Suppress("UNCHECKED_CAST")
    override fun onListen(arguments: Any?, events: EventChannel.EventSink?) {
        if (events == null) return
        val args = arguments as? Map<String, Any?> ?: emptyMap()
        sink = events
        if (!Locations.hasPermission(ctx)) {
            fail("PERMISSION_DENIED", "Location permission is not granted.")
            return
        }
        providers = Locations.providersFor(args["accuracy"] as? String)
        minDistanceM = ((args["distanceFilter"] as? Number)?.toFloat() ?: 0f).coerceAtLeast(0f)
        // geolocator's default when no interval is given.
        minTimeMs = ((args["intervalMs"] as? Number)?.toLong() ?: 0L).takeIf { it > 0 } ?: 5000L
        if (!reselect()) return
        val fg = args["foreground"] as? Map<String, Any?>
        if (fg != null) {
            foreground = LocationForegroundService.start(ctx, fg)
        }
    }

    override fun onCancel(arguments: Any?) {
        stopUpdates()
        sink = null
    }

    /** Detached from the engine: nothing may call back into Dart any more. */
    fun shutdown() {
        stopUpdates()
        sink = null
    }

    /**
     * Listen on the best enabled provider; move there when it changes. False
     * (and the stream ended with an error) when location is off altogether.
     */
    @Suppress("MissingPermission")
    private fun reselect(): Boolean {
        if (sink == null) return false
        val lm: LocationManager = Locations.manager(ctx)
        val wanted = providers.firstOrNull { lm.isProviderEnabled(it) }
        if (wanted == null || !Locations.isEnabled(ctx)) {
            fail("LOCATION_SERVICES_DISABLED", "Location services are disabled.")
            return false
        }
        if (wanted == current) return true
        try {
            lm.removeUpdates(listener)
            lm.requestLocationUpdates(wanted, minTimeMs, minDistanceM, listener, Looper.getMainLooper())
            current = wanted
        } catch (e: SecurityException) {
            fail("PERMISSION_DENIED", e.message)
            return false
        } catch (e: Exception) {
            fail("LOCATION_ERROR", e.message)
            return false
        }
        return true
    }

    /** Error, then end of stream, as geolocator's stream does. */
    private fun fail(code: String, message: String?) {
        val s = sink
        stopUpdates()
        sink = null
        s?.error(code, message, null)
        s?.endOfStream()
    }

    private fun stopUpdates() {
        try {
            Locations.manager(ctx).removeUpdates(listener)
        } catch (e: Exception) {
            // already gone
        }
        current = null
        if (foreground) {
            LocationForegroundService.stop(ctx)
            foreground = false
        }
    }
}
