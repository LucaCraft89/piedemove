package com.piedemove.geolocator_foss

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Context
import android.content.Intent
import android.content.pm.ServiceInfo
import android.graphics.Color
import android.os.Build
import android.os.IBinder
import android.os.PowerManager

/**
 * Holds the "location" foreground service and its notification, so Android
 * keeps the app alive (and delivering fixes) with the screen off. The
 * location listener itself lives in [LocationStreamer].
 *
 * The notification id and channel id are geolocator_android's, on purpose:
 * the app rewrites this notification (title, progress, buttons) under that id.
 */
class LocationForegroundService : Service() {
    private var wakeLock: PowerManager.WakeLock? = null

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        if (intent?.action == ACTION_UPDATE) {
            val c = config
            if (c != null) {
                intent.getStringExtra("title")?.let { c.title = it }
                intent.getStringExtra("text")?.let { c.text = it }
                (getSystemService(NOTIFICATION_SERVICE) as NotificationManager)
                    .notify(NOTIFICATION_ID, build(c))
            }
            return START_NOT_STICKY
        }
        val c = config ?: Config.from(intent).also { config = it }
        ensureChannel(c)
        // Already showing (the app rewrote it): keep that one, do not reset it
        // to the plain start-up text on a stream restart.
        val shown = activeNotification()
        val notification = shown ?: build(c)
        try {
            if (Build.VERSION.SDK_INT >= 29) {
                startForeground(
                    NOTIFICATION_ID,
                    notification,
                    ServiceInfo.FOREGROUND_SERVICE_TYPE_LOCATION,
                )
            } else {
                startForeground(NOTIFICATION_ID, notification)
            }
        } catch (e: Exception) {
            // Not allowed to run as a foreground service right now (started
            // from the background, notification policy...): the stream still
            // works while the app is on screen.
            stopSelf()
            return START_NOT_STICKY
        }
        if (c.wakeLock && wakeLock == null) {
            val pm = getSystemService(POWER_SERVICE) as PowerManager
            wakeLock = pm.newWakeLock(PowerManager.PARTIAL_WAKE_LOCK, "geolocator_foss:location")
                .also { it.setReferenceCounted(false); it.acquire() }
        }
        return START_NOT_STICKY
    }

    override fun onDestroy() {
        wakeLock?.let { if (it.isHeld) it.release() }
        wakeLock = null
        config = null
        stopForegroundCompat()
        super.onDestroy()
    }

    private fun stopForegroundCompat() {
        if (Build.VERSION.SDK_INT >= 24) {
            stopForeground(STOP_FOREGROUND_REMOVE)
        } else {
            @Suppress("DEPRECATION")
            stopForeground(true)
        }
    }

    private fun activeNotification(): Notification? = try {
        (getSystemService(NOTIFICATION_SERVICE) as NotificationManager)
            .activeNotifications
            .firstOrNull { it.id == NOTIFICATION_ID }
            ?.notification
    } catch (e: Exception) {
        null
    }

    private fun ensureChannel(c: Config) {
        if (Build.VERSION.SDK_INT < 26) return
        val nm = getSystemService(NOTIFICATION_SERVICE) as NotificationManager
        if (nm.getNotificationChannel(CHANNEL_ID) == null) {
            nm.createNotificationChannel(
                NotificationChannel(CHANNEL_ID, c.channelName, NotificationManager.IMPORTANCE_LOW),
            )
        }
    }

    private fun build(c: Config): Notification {
        val builder = if (Build.VERSION.SDK_INT >= 26) {
            Notification.Builder(this, CHANNEL_ID)
        } else {
            @Suppress("DEPRECATION")
            Notification.Builder(this)
        }
        val icon = if (c.iconName.isNotEmpty()) {
            resources.getIdentifier(c.iconName, c.iconType, packageName)
        } else {
            0
        }
        builder
            .setContentTitle(c.title)
            .setContentText(c.text)
            .setSmallIcon(if (icon != 0) icon else android.R.drawable.ic_menu_mylocation)
            .setOngoing(c.ongoing)
        c.color?.let { builder.setColor(it) }
        packageManager.getLaunchIntentForPackage(packageName)?.let {
            builder.setContentIntent(
                PendingIntent.getActivity(
                    this,
                    0,
                    it.addFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP),
                    PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT,
                ),
            )
        }
        return builder.build()
    }

    /** What the Dart ForegroundNotificationConfig said. */
    private class Config(
        var title: String,
        var text: String,
        val channelName: String,
        val iconName: String,
        val iconType: String,
        val wakeLock: Boolean,
        val ongoing: Boolean,
        val color: Int?,
    ) {
        companion object {
            fun from(i: Intent?) = Config(
                title = i?.getStringExtra("title") ?: "",
                text = i?.getStringExtra("text") ?: "",
                channelName = i?.getStringExtra("channelName") ?: "Background Location",
                iconName = i?.getStringExtra("iconName") ?: "",
                iconType = i?.getStringExtra("iconType") ?: "drawable",
                wakeLock = i?.getBooleanExtra("wakeLock", false) ?: false,
                ongoing = i?.getBooleanExtra("ongoing", false) ?: false,
                color = if (i?.hasExtra("color") == true) i.getIntExtra("color", Color.TRANSPARENT) else null,
            )
        }
    }

    companion object {
        const val NOTIFICATION_ID = 75415
        const val CHANNEL_ID = "geolocator_channel_01"
        private const val ACTION_UPDATE = "com.piedemove.geolocator_foss.UPDATE"

        @Volatile
        private var config: Config? = null

        /** True when the service was asked to start. It may still refuse (see above). */
        fun start(ctx: Context, fg: Map<String, Any?>): Boolean {
            val icon = fg["icon"] as? Map<*, *>
            val intent = Intent(ctx, LocationForegroundService::class.java)
                .putExtra("title", fg["title"] as? String ?: "")
                .putExtra("text", fg["text"] as? String ?: "")
                .putExtra("channelName", fg["channelName"] as? String ?: "Background Location")
                .putExtra("iconName", icon?.get("name") as? String ?: "")
                .putExtra("iconType", icon?.get("defType") as? String ?: "drawable")
                .putExtra("wakeLock", fg["wakeLock"] == true)
                .putExtra("ongoing", fg["ongoing"] == true)
            (fg["color"] as? Number)?.let { intent.putExtra("color", it.toInt()) }
            // A fresh stream brings fresh text.
            config = null
            return try {
                if (Build.VERSION.SDK_INT >= 26) {
                    ctx.startForegroundService(intent)
                } else {
                    ctx.startService(intent)
                }
                true
            } catch (e: Exception) {
                false
            }
        }

        fun stop(ctx: Context) {
            try {
                ctx.stopService(Intent(ctx, LocationForegroundService::class.java))
            } catch (e: Exception) {
                // not running
            }
        }

        /** Rewrite the running service's notification text. False when it is not running. */
        fun update(ctx: Context, title: String?, text: String?): Boolean {
            if (config == null) return false
            return try {
                ctx.startService(
                    Intent(ctx, LocationForegroundService::class.java)
                        .setAction(ACTION_UPDATE)
                        .putExtra("title", title)
                        .putExtra("text", text),
                )
                true
            } catch (e: Exception) {
                false
            }
        }
    }
}
