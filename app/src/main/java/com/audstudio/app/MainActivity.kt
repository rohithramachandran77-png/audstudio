package com.audstudio.app

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Color
import android.net.Uri
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.core.content.ContextCompat
import com.audstudio.app.audio.StreamingMediaListener
import com.audstudio.app.ui.MainScreen
import com.audstudio.app.ui.theme.AudStudioTheme

class MainActivity : ComponentActivity() {

    private var hasAudioPermission by mutableStateOf(false)

    private val pickAudioLauncher = registerForActivityResult(
        ActivityResultContracts.OpenDocument()
    ) { uri: Uri? ->
        if (uri != null) {
            runCatching {
                contentResolver.takePersistableUriPermission(
                    uri, Intent.FLAG_GRANT_READ_URI_PERMISSION
                )
            }
            (application as AudStudioApp).playAudioUri(uri)
        }
    }

    private val audioPermLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        hasAudioPermission = granted
        if (granted) {
            (application as AudStudioApp).refreshLibrary()
        }
    }

    private val notifPermLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { /* optional */ }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(Color.parseColor("#050505")),
            navigationBarStyle = SystemBarStyle.dark(Color.parseColor("#050505"))
        )

        hasAudioPermission = checkAudioPermission()
        if (hasAudioPermission) {
            (application as AudStudioApp).refreshLibrary()
        }
        requestNotificationsIfNeeded()
        handleIncomingAudioIntent(intent)

        setContent {
            AudStudioTheme {
                MainScreen(
                    app = application as AudStudioApp,
                    hasAudioPermission = hasAudioPermission,
                    onRequestAudioPermission = {
                        audioPermLauncher.launch(requiredAudioPermission())
                    },
                    onPickSong = {
                        pickAudioLauncher.launch(arrayOf("audio/*"))
                    }
                )
            }
        }
    }

    override fun onResume() {
        super.onResume()
        hasAudioPermission = checkAudioPermission()
        if (hasAudioPermission) {
            (application as AudStudioApp).refreshLibrary()
        }
        StreamingMediaListener.updateAccessFlag(this)
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        handleIncomingAudioIntent(intent)
    }

    private fun handleIncomingAudioIntent(intent: Intent?) {
        if (intent?.action == Intent.ACTION_VIEW && intent.data != null) {
            (application as AudStudioApp).playAudioUri(intent.data!!)
        }
    }

    private fun requiredAudioPermission(): String =
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            Manifest.permission.READ_MEDIA_AUDIO
        } else {
            Manifest.permission.READ_EXTERNAL_STORAGE
        }

    private fun checkAudioPermission(): Boolean =
        ContextCompat.checkSelfPermission(this, requiredAudioPermission()) ==
            PackageManager.PERMISSION_GRANTED

    private fun requestNotificationsIfNeeded() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val granted = ContextCompat.checkSelfPermission(
                this, Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
            if (!granted) {
                notifPermLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
            }
        }
    }
}
