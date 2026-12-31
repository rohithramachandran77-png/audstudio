package com.audstudio.app.audio

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Context
import android.content.Intent
import android.content.pm.ServiceInfo
import android.os.Build
import android.os.IBinder
import androidx.core.app.NotificationCompat
import com.audstudio.app.AudStudioApp
import com.audstudio.app.MainActivity
import com.audstudio.app.R
import com.audstudio.app.model.StudioPresets

/**
 * Foreground media playback service keeping the audstudio DSP engine and
 * System FX session attachments active when the screen is locked or user
 * switches to Spotify / YouTube Music.
 */
class AudStudioService : Service() {

    override fun onCreate() {
        super.onCreate()
        createChannel()
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        val app = applicationContext as AudStudioApp
        when (intent?.action) {
            ACTION_TOGGLE_BYPASS -> {
                val s = app.settingsFlow.value
                app.updateSettings(s.copy(masterEnabled = !s.masterEnabled))
            }
            ACTION_TOGGLE_PLAY -> {
                app.player.togglePlayPause()
            }
            ACTION_STOP -> {
                app.player.pause()
                app.systemFx.releaseAll()
                stopForeground(STOP_FOREGROUND_REMOVE)
                stopSelf()
                return START_NOT_STICKY
            }
        }

        val notif = buildNotification(app)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            startForeground(NOTIF_ID, notif, ServiceInfo.FOREGROUND_SERVICE_TYPE_MEDIA_PLAYBACK)
        } else {
            startForeground(NOTIF_ID, notif)
        }
        return START_STICKY
    }

    override fun onBind(intent: Intent?): IBinder? = null

    private fun createChannel() {
        val mgr = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        val ch = NotificationChannel(
            CHANNEL_ID,
            getString(R.string.notification_channel_name),
            NotificationManager.IMPORTANCE_LOW
        ).apply {
            description = getString(R.string.notification_channel_desc)
            setShowBadge(false)
        }
        mgr.createNotificationChannel(ch)
    }

    private fun buildNotification(app: AudStudioApp): Notification {
        val s = app.settingsFlow.value
        val modeName = StudioPresets.findMode(s.activeModeId)?.name ?: "Custom"
        val status = if (s.masterEnabled) "DSP ON · $modeName" else "BYPASSED (Flat)"

        val openIntent = PendingIntent.getActivity(
            this, 0,
            Intent(this, MainActivity::class.java),
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )
        val bypassIntent = PendingIntent.getService(
            this, 1,
            Intent(this, AudStudioService::class.java).setAction(ACTION_TOGGLE_BYPASS),
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )
        val stopIntent = PendingIntent.getService(
            this, 2,
            Intent(this, AudStudioService::class.java).setAction(ACTION_STOP),
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )

        return NotificationCompat.Builder(this, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_stat_audstudio)
            .setContentTitle("audstudio · $status")
            .setContentText(
                if (app.player.isPlaying) app.player.trackTitle
                else "System FX: ${app.systemFx.statusText} · ${app.systemFx.lastPackage}"
            )
            .setContentIntent(openIntent)
            .setOngoing(true)
            .setSilent(true)
            .setColor(0xFF050505.toInt())
            .addAction(0, if (s.masterEnabled) "Bypass" else "Enable", bypassIntent)
            .addAction(0, "Stop", stopIntent)
            .build()
    }

    companion object {
        const val CHANNEL_ID = "audstudio_engine"
        const val NOTIF_ID = 1042
        const val ACTION_START = "com.audstudio.app.START"
        const val ACTION_TOGGLE_BYPASS = "com.audstudio.app.TOGGLE_BYPASS"
        const val ACTION_TOGGLE_PLAY = "com.audstudio.app.TOGGLE_PLAY"
        const val ACTION_STOP = "com.audstudio.app.STOP"

        fun ensureStarted(context: Context) {
            val intent = Intent(context, AudStudioService::class.java).setAction(ACTION_START)
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                context.startForegroundService(intent)
            } else {
                context.startService(intent)
            }
        }
    }
}
