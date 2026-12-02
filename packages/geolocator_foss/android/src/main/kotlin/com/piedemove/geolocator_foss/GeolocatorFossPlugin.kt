package com.piedemove.geolocator_foss

import android.Manifest
import android.app.Activity
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.provider.Settings
import io.flutter.embedding.engine.plugins.FlutterPlugin
import io.flutter.embedding.engine.plugins.activity.ActivityAware
import io.flutter.embedding.engine.plugins.activity.ActivityPluginBinding
import io.flutter.plugin.common.EventChannel
import io.flutter.plugin.common.MethodCall
import io.flutter.plugin.common.MethodChannel
import io.flutter.plugin.common.PluginRegistry

/**
 * Dart side: lib/src/geolocator.dart. Channel names and error codes must match.
 * Everything runs on the main thread.
 */
class GeolocatorFossPlugin :
    FlutterPlugin,
    ActivityAware,
    MethodChannel.MethodCallHandler,
    PluginRegistry.RequestPermissionsResultListener {

    private var context: Context? = null
    private var activity: Activity? = null
    private var activityBinding: ActivityPluginBinding? = null
    private var methods: MethodChannel? = null
    private var events: EventChannel? = null
    private var streamer: LocationStreamer? = null
    private var pendingPermission: MethodChannel.Result? = null

    override fun onAttachedToEngine(binding: FlutterPlugin.FlutterPluginBinding) {
        val ctx = binding.applicationContext
        context = ctx
        methods = MethodChannel(binding.binaryMessenger, "piedemove/geolocator_foss/methods")
            .also { it.setMethodCallHandler(this) }
        streamer = LocationStreamer(ctx)
        events = EventChannel(binding.binaryMessenger, "piedemove/geolocator_foss/updates")
            .also { it.setStreamHandler(streamer) }
    }

    override fun onDetachedFromEngine(binding: FlutterPlugin.FlutterPluginBinding) {
        methods?.setMethodCallHandler(null)
        events?.setStreamHandler(null)
        streamer?.shutdown()
        methods = null
        events = null
        streamer = null
        context = null
    }

    override fun onAttachedToActivity(binding: ActivityPluginBinding) {
        activity = binding.activity
        activityBinding = binding
        binding.addRequestPermissionsResultListener(this)
    }

    override fun onDetachedFromActivityForConfigChanges() = onDetachedFromActivity()

    override fun onReattachedToActivityForConfigChanges(binding: ActivityPluginBinding) =
        onAttachedToActivity(binding)

    override fun onDetachedFromActivity() {
        activityBinding?.removeRequestPermissionsResultListener(this)
        activityBinding = null
        activity = null
    }

    override fun onMethodCall(call: MethodCall, result: MethodChannel.Result) {
        val ctx = context
        if (ctx == null) {
            result.error("NO_CONTEXT", "The plugin is not attached to an engine.", null)
            return
        }
        when (call.method) {
            "isLocationServiceEnabled" -> result.success(Locations.isEnabled(ctx))
            "checkPermission" -> result.success(permissionName(ctx))
            "requestPermission" -> requestPermission(ctx, result)
            "getLastKnownPosition" -> {
                if (!Locations.hasPermission(ctx)) {
                    result.error("PERMISSION_DENIED", "Location permission is not granted.", null)
                } else {
                    result.success(Locations.lastKnown(ctx)?.let { Locations.toMap(it) })
                }
            }
            "openLocationSettings" -> result.success(
                launch(ctx, Intent(Settings.ACTION_LOCATION_SOURCE_SETTINGS)),
            )
            "openAppSettings" -> result.success(
                launch(
                    ctx,
                    Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS)
                        .setData(Uri.fromParts("package", ctx.packageName, null)),
                ),
            )
            "updateForegroundNotification" -> result.success(
                LocationForegroundService.update(
                    ctx,
                    call.argument<String>("title"),
                    call.argument<String>("text"),
                ),
            )
            else -> result.notImplemented()
        }
    }

    private fun launch(ctx: Context, intent: Intent): Boolean = try {
        ctx.startActivity(intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
        true
    } catch (e: Exception) {
        false
    }

    /** `always` only with background location; `denied` until the user was asked. */
    private fun permissionName(ctx: Context): String {
        if (!Locations.hasPermission(ctx)) return "denied"
        return if (Build.VERSION.SDK_INT >= 29 &&
            ctx.checkSelfPermission(Manifest.permission.ACCESS_BACKGROUND_LOCATION) ==
            PackageManager.PERMISSION_GRANTED
        ) {
            "always"
        } else {
            "whileInUse"
        }
    }

    private fun requestPermission(ctx: Context, result: MethodChannel.Result) {
        if (Locations.hasPermission(ctx)) {
            result.success(permissionName(ctx))
            return
        }
        if (pendingPermission != null) {
            result.error(
                "PERMISSION_REQUEST_IN_PROGRESS",
                "A permission request is already showing.",
                null,
            )
            return
        }
        val act = activity
        if (act == null) {
            result.error("ACTIVITY_MISSING", "No foreground activity to ask from.", null)
            return
        }
        if (!manifestDeclaresLocation(ctx)) {
            result.error(
                "PERMISSION_DEFINITIONS_NOT_FOUND",
                "ACCESS_FINE_LOCATION or ACCESS_COARSE_LOCATION is missing from the manifest.",
                null,
            )
            return
        }
        pendingPermission = result
        act.requestPermissions(
            arrayOf(
                Manifest.permission.ACCESS_FINE_LOCATION,
                Manifest.permission.ACCESS_COARSE_LOCATION,
            ),
            REQUEST_CODE,
        )
    }

    @Suppress("DEPRECATION")
    private fun manifestDeclaresLocation(ctx: Context): Boolean = try {
        val info = ctx.packageManager.getPackageInfo(ctx.packageName, PackageManager.GET_PERMISSIONS)
        val wanted = info.requestedPermissions?.toSet().orEmpty()
        Manifest.permission.ACCESS_FINE_LOCATION in wanted ||
            Manifest.permission.ACCESS_COARSE_LOCATION in wanted
    } catch (e: Exception) {
        true // cannot tell: let the system decide
    }

    override fun onRequestPermissionsResult(
        requestCode: Int,
        permissions: Array<out String>,
        grantResults: IntArray,
    ): Boolean {
        if (requestCode != REQUEST_CODE) return false
        val result = pendingPermission ?: return true
        pendingPermission = null
        val ctx = context
        val act = activity
        when {
            ctx != null && Locations.hasPermission(ctx) -> result.success(permissionName(ctx))
            // Refused and the system will not ask again (or never showed the
            // dialog): the only way back is the app settings page.
            act != null &&
                !act.shouldShowRequestPermissionRationale(Manifest.permission.ACCESS_FINE_LOCATION) &&
                !act.shouldShowRequestPermissionRationale(Manifest.permission.ACCESS_COARSE_LOCATION) ->
                result.success("deniedForever")
            else -> result.success("denied")
        }
        return true
    }

    private companion object {
        const val REQUEST_CODE = 0x6E01
    }
}
