package com.audstudio.app.audio

import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.media.MediaMetadata
import android.media.session.MediaController
import android.media.session.MediaSessionManager
import android.media.session.PlaybackState
import android.provider.Settings
import android.service.notification.NotificationListenerService
import android.service.notification.StatusBarNotification
import com.audstudio.app.model.StreamingTrackInfo
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * Monitors active music streaming apps on the phone (Spotify, YouTube Music,
 * Apple Music, JioSaavn, Gaana, Wynk, Amazon Music, SoundCloud, Tidal, etc.)
 * via Android's NotificationListenerService + MediaSessionManager.
 *
 * Exposes live track metadata and Play / Pause / Next / Previous transport controls
 * inside audstudio so users can seamlessly manage songs across streaming apps
 * while audstudio's System FX pipeline enhances the audio.
 */
class StreamingMediaListener : NotificationListenerService() {

    private var sessionManager: MediaSessionManager? = null
    private var activeController: MediaController? = null

    private val sessionsListener = MediaSessionManager.OnActiveSessionsChangedListener { controllers ->
        pickBestController(controllers ?: emptyList())
    }

    private val controllerCallback = object : MediaController.Callback() {
        override fun onMetadataChanged(metadata: MediaMetadata?) {
            publishFromController(activeController)
        }

        override fun onPlaybackStateChanged(state: PlaybackState?) {
            publishFromController(activeController)
        }

        override fun onSessionDestroyed() {
            activeController = null
            refreshSessions()
        }
    }

    override fun onListenerConnected() {
        super.onListenerConnected()
        instance = this
        sessionManager = getSystemService(Context.MEDIA_SESSION_SERVICE) as? MediaSessionManager
        runCatching {
            val comp = ComponentName(this, StreamingMediaListener::class.java)
            sessionManager?.addOnActiveSessionsChangedListener(sessionsListener, comp)
        }
        refreshSessions()
    }

    override fun onNotificationPosted(sbn: StatusBarNotification?) {
        refreshSessions()
    }

    override fun onNotificationRemoved(sbn: StatusBarNotification?) {
        refreshSessions()
    }

    override fun onDestroy() {
        runCatching { activeController?.unregisterCallback(controllerCallback) }
        runCatching { sessionManager?.removeOnActiveSessionsChangedListener(sessionsListener) }
        activeController = null
        if (instance === this) instance = null
        super.onDestroy()
    }

    fun refreshSessions() {
        val mgr = sessionManager ?: (getSystemService(Context.MEDIA_SESSION_SERVICE) as? MediaSessionManager)
        val comp = ComponentName(this, StreamingMediaListener::class.java)
        val list = runCatching { mgr?.getActiveSessions(comp) }.getOrNull().orEmpty()
        pickBestController(list)
    }

    private fun pickBestController(list: List<MediaController>) {
        // Prefer currently playing external streaming apps (ignore audstudio itself)
        val external = list.filter { it.packageName != packageName }
        val chosen = external.firstOrNull {
            it.playbackState?.state == PlaybackState.STATE_PLAYING
        } ?: external.firstOrNull()

        if (chosen?.sessionToken != activeController?.sessionToken) {
            runCatching { activeController?.unregisterCallback(controllerCallback) }
            activeController = chosen
            runCatching { activeController?.registerCallback(controllerCallback) }
        }
        publishFromController(activeController)
    }

    private fun publishFromController(ctrl: MediaController?) {
        val hasAccess = isAccessGranted(this)
        if (ctrl == null) {
            _streamingFlow.value = StreamingTrackInfo(hasListenerAccess = hasAccess)
            return
        }
        val meta = ctrl.metadata
        val pb = ctrl.playbackState
        val pkg = ctrl.packageName.orEmpty()
        val appLabel = friendlyAppName(pkg)
        val title = meta?.getString(MediaMetadata.METADATA_KEY_TITLE)
            ?: meta?.getString(MediaMetadata.METADATA_KEY_DISPLAY_TITLE)
            ?: ""
        val artist = meta?.getString(MediaMetadata.METADATA_KEY_ARTIST)
            ?: meta?.getString(MediaMetadata.METADATA_KEY_ALBUM_ARTIST)
            ?: meta?.getString(MediaMetadata.METADATA_KEY_DISPLAY_SUBTITLE)
            ?: ""
        val album = meta?.getString(MediaMetadata.METADATA_KEY_ALBUM).orEmpty()
        val duration = meta?.getLong(MediaMetadata.METADATA_KEY_DURATION) ?: 0L
        val pos = pb?.position ?: 0L
        val playing = pb?.state == PlaybackState.STATE_PLAYING

        _streamingFlow.value = StreamingTrackInfo(
            packageName = pkg,
            appLabel = appLabel,
            title = title,
            artist = artist,
            album = album,
            isPlaying = playing,
            durationMs = duration.coerceAtLeast(0L),
            positionMs = pos.coerceAtLeast(0L),
            hasListenerAccess = hasAccess
        )
    }

    fun sendPlayPause() {
        val ctrl = activeController ?: return
        val playing = ctrl.playbackState?.state == PlaybackState.STATE_PLAYING
        if (playing) ctrl.transportControls.pause() else ctrl.transportControls.play()
    }

    fun sendNext() {
        activeController?.transportControls?.skipToNext()
    }

    fun sendPrevious() {
        activeController?.transportControls?.skipToPrevious()
    }

    companion object {
        @Volatile private var instance: StreamingMediaListener? = null

        private val _streamingFlow = MutableStateFlow(StreamingTrackInfo())
        val streamingFlow: StateFlow<StreamingTrackInfo> = _streamingFlow.asStateFlow()

        fun isAccessGranted(context: Context): Boolean {
            val flat = Settings.Secure.getString(
                context.contentResolver,
                "enabled_notification_listeners"
            ) ?: return false
            val myPkg = context.packageName
            return flat.split(":").any { it.contains(myPkg) }
        }

        fun updateAccessFlag(context: Context) {
            val granted = isAccessGranted(context)
            _streamingFlow.value = _streamingFlow.value.copy(hasListenerAccess = granted)
            if (granted) instance?.refreshSessions()
        }

        fun openNotificationListenerSettings(context: Context) {
            val intent = Intent(Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            runCatching { context.startActivity(intent) }
        }

        fun openStreamingApp(context: Context, packageName: String) {
            if (packageName.isBlank()) return
            val launch = context.packageManager.getLaunchIntentForPackage(packageName) ?: return
            launch.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            runCatching { context.startActivity(launch) }
        }

        fun togglePlayPause() = instance?.sendPlayPause()
        fun skipNext() = instance?.sendNext()
        fun skipPrevious() = instance?.sendPrevious()
        fun refresh() = instance?.refreshSessions()

        private fun friendlyAppName(pkg: String): String = when {
            pkg.contains("spotify") -> "Spotify"
            pkg.contains("youtube.music") -> "YouTube Music"
            pkg.contains("youtube") -> "YouTube"
            pkg.contains("apple.android.music") -> "Apple Music"
            pkg.contains("jio.media.jiobeats") || pkg.contains("saavn") -> "JioSaavn"
            pkg.contains("gaana") -> "Gaana"
            pkg.contains("wynk") || pkg.contains("bsbportal") -> "Wynk Music"
            pkg.contains("amazon.mp3") -> "Amazon Music"
            pkg.contains("soundcloud") -> "SoundCloud"
            pkg.contains("tidal") -> "TIDAL"
            pkg.contains("deezer") -> "Deezer"
            pkg.contains("samsung.android.app.music") -> "Samsung Music"
            pkg.contains("poweramp") -> "Poweramp"
            pkg.contains("vlc") -> "VLC"
            pkg.isBlank() -> "Streaming App"
            else -> pkg.substringAfterLast('.').replaceFirstChar { it.uppercase() }
        }
    }
}
