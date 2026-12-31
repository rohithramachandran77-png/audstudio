package com.audstudio.app.audio

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.media.audiofx.AudioEffect
import com.audstudio.app.AudStudioApp

/**
 * Receives system broadcasts whenever external music apps (Spotify, YouTube Music,
 * Apple Music, etc.) open or close an audio session so audstudio can attach its
 * DynamicsProcessing / Virtualizer pipeline automatically.
 */
class AudioSessionReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val action = intent.action ?: return
        val sessionId = intent.getIntExtra(AudioEffect.EXTRA_AUDIO_SESSION, -1)
        val pkg = intent.getStringExtra(AudioEffect.EXTRA_PACKAGE_NAME) ?: "External App"
        if (sessionId < 0) return

        val app = context.applicationContext as? AudStudioApp ?: return
        when (action) {
            AudioEffect.ACTION_OPEN_AUDIO_EFFECT_CONTROL_SESSION -> {
                app.systemFx.attachSession(sessionId, pkg)
                app.notifyStateChanged()
            }
            AudioEffect.ACTION_CLOSE_AUDIO_EFFECT_CONTROL_SESSION -> {
                app.systemFx.detachSession(sessionId)
                app.notifyStateChanged()
            }
        }
    }
}
