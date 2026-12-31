package com.audstudio.app.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Equalizer
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.LibraryMusic
import androidx.compose.material.icons.rounded.SettingsInputComponent
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.audstudio.app.AudStudioApp
import com.audstudio.app.audio.StreamingMediaListener
import com.audstudio.app.ui.screens.EqualizerScreen
import com.audstudio.app.ui.screens.LibraryScreen
import com.audstudio.app.ui.screens.ModesScreen
import com.audstudio.app.ui.screens.StudioScreen
import com.audstudio.app.ui.screens.SystemScreen
import com.audstudio.app.ui.theme.AudColors
import kotlinx.coroutines.delay

private enum class AudTab(val label: String, val icon: ImageVector) {
    STUDIO("STUDIO", Icons.Rounded.GraphicEq),
    LIBRARY("SONGS", Icons.Rounded.LibraryMusic),
    EQ("EQ", Icons.Rounded.Equalizer),
    MODES("MODES", Icons.Rounded.Tune),
    SYSTEM("SYSTEM", Icons.Rounded.SettingsInputComponent)
}

@Composable
fun MainScreen(
    app: AudStudioApp,
    hasAudioPermission: Boolean,
    onRequestAudioPermission: () -> Unit,
    onPickSong: () -> Unit
) {
    val context = LocalContext.current
    val settings by app.settingsFlow.collectAsState()
    val customPresets by app.customPresetsFlow.collectAsState()
    val librarySongs by app.libraryFlow.collectAsState()
    val currentSongId by app.currentSongIdFlow.collectAsState()
    val streamingInfo by app.streamingFlow.collectAsState()
    val tick by app.telemetryTick.collectAsState()

    var activeTab by remember { mutableIntStateOf(0) }
    var telemetry by remember { mutableStateOf(app.snapshotTelemetry()) }
    var sessions by remember { mutableStateOf(app.systemFx.getSessionsSnapshot()) }
    val lightTheme = com.audstudio.app.model.StudioPresets.findLightTheme(settings.activeLightThemeId)
    val accent = if (settings.lightingEnabled && settings.masterEnabled) {
        androidx.compose.ui.graphics.Color(lightTheme.accentHex)
    } else AudColors.PureWhite

    LaunchedEffect(Unit) {
        while (true) {
            telemetry = app.snapshotTelemetry()
            sessions = app.systemFx.getSessionsSnapshot()
            delay(if (telemetry.isPlaying) 36L else 420L)
        }
    }

    LaunchedEffect(tick) {
        telemetry = app.snapshotTelemetry()
        sessions = app.systemFx.getSessionsSnapshot()
    }

    Scaffold(
        containerColor = AudColors.VoidBlack,
        topBar = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(AudColors.VoidBlack)
                    .statusBarsPadding()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(28.dp)
                                .clip(RoundedCornerShape(7.dp))
                                .background(accent),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "A",
                                fontFamily = FontFamily.SansSerif,
                                fontWeight = FontWeight.Black,
                                fontSize = 16.sp,
                                color = AudColors.VoidBlack
                            )
                        }
                        Column {
                            Text(
                                text = "audstudio",
                                fontFamily = FontFamily.SansSerif,
                                fontWeight = FontWeight.Black,
                                fontSize = 19.sp,
                                letterSpacing = (-0.6).sp,
                                color = AudColors.PureWhite
                            )
                            Text(
                                text = if (settings.masterEnabled) "V2.0 ATMOS · ${app.activeModeLabel()}" else "BYPASSED · FLAT",
                                fontFamily = FontFamily.Monospace,
                                fontSize = 9.sp,
                                letterSpacing = 1.sp,
                                color = if (settings.masterEnabled) accent.copy(alpha = 0.85f) else AudColors.TextMuted
                            )
                        }
                    }

                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(20.dp))
                            .background(if (settings.masterEnabled) accent else AudColors.SurfaceElevated)
                            .border(
                                1.dp,
                                if (settings.masterEnabled) accent else AudColors.HairlineStrong,
                                RoundedCornerShape(20.dp)
                            )
                            .clickable {
                                app.updateSettings(settings.copy(masterEnabled = !settings.masterEnabled))
                            }
                            .padding(horizontal = 12.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(6.dp)
                                .clip(CircleShape)
                                .background(if (settings.masterEnabled) AudColors.VoidBlack else AudColors.TextMuted)
                        )
                        Text(
                            text = if (settings.masterEnabled) "A · ON" else "B · FLAT",
                            fontFamily = FontFamily.Monospace,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 0.8.sp,
                            color = if (settings.masterEnabled) AudColors.VoidBlack else AudColors.OffWhite
                        )
                    }
                }
                // Live glowing amplifier edge strip reacting to song tone
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 0.dp)
                        .background(
                            androidx.compose.ui.graphics.Brush.horizontalGradient(
                                if (settings.lightingEnabled && settings.masterEnabled) {
                                    listOf(
                                        androidx.compose.ui.graphics.Color(lightTheme.bassHex)
                                            .copy(alpha = 0.35f + telemetry.bassEnergy * 0.65f),
                                        androidx.compose.ui.graphics.Color(lightTheme.midHex)
                                            .copy(alpha = 0.35f + telemetry.midEnergy * 0.65f),
                                        androidx.compose.ui.graphics.Color(lightTheme.highHex)
                                            .copy(alpha = 0.35f + telemetry.highEnergy * 0.65f)
                                    )
                                } else listOf(AudColors.Hairline, AudColors.Hairline)
                            )
                        )
                        .padding(top = 2.dp)
                )
            }
        },
        bottomBar = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(AudColors.VoidBlack)
                    .navigationBarsPadding()
            ) {
                HorizontalDivider(color = AudColors.Hairline, thickness = 1.dp)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 6.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    AudTab.entries.forEachIndexed { idx, tab ->
                        val selected = activeTab == idx
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(10.dp))
                                .background(if (selected) accent else AudColors.VoidBlack)
                                .clickable { activeTab = idx }
                                .padding(vertical = 8.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(3.dp)
                        ) {
                            Icon(
                                imageVector = tab.icon,
                                contentDescription = tab.label,
                                tint = if (selected) AudColors.VoidBlack else AudColors.TextMuted,
                                modifier = Modifier.size(18.dp)
                            )
                            Text(
                                text = tab.label,
                                fontFamily = FontFamily.Monospace,
                                fontSize = 8.5.sp,
                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                letterSpacing = 0.6.sp,
                                color = if (selected) AudColors.VoidBlack else AudColors.TextMuted
                            )
                        }
                    }
                }
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(AudColors.VoidBlack)
                .padding(innerPadding)
        ) {
            when (activeTab) {
                0 -> StudioScreen(
                    settings = settings,
                    telemetry = telemetry,
                    onUpdateSettings = app::updateSettings,
                    onApplyMode = app::applyMode,
                    onPlayDemo = app::startDemoPlayback,
                    onTogglePlay = {
                        app.player.togglePlayPause()
                        app.notifyStateChanged()
                    },
                    onPickSong = onPickSong,
                    onSeek = { app.player.seekTo(it) },
                    onOpenSystemTab = { activeTab = 4 }
                )
                1 -> LibraryScreen(
                    songs = librarySongs,
                    currentSongId = currentSongId,
                    isPlaying = telemetry.isPlaying,
                    hasAudioPermission = hasAudioPermission,
                    streaming = streamingInfo,
                    onRequestAudioPermission = onRequestAudioPermission,
                    onRefreshLibrary = app::refreshLibrary,
                    onPlaySong = { song ->
                        app.playLocalSong(song)
                        activeTab = 0
                    },
                    onPickFile = onPickSong,
                    onEnableStreamingAccess = {
                        StreamingMediaListener.openNotificationListenerSettings(context)
                    },
                    onStreamPlayPause = { StreamingMediaListener.togglePlayPause() },
                    onStreamNext = { StreamingMediaListener.skipNext() },
                    onStreamPrev = { StreamingMediaListener.skipPrevious() },
                    onOpenStreamingApp = { pkg ->
                        StreamingMediaListener.openStreamingApp(context, pkg)
                    }
                )
                2 -> EqualizerScreen(
                    settings = settings,
                    customPresets = customPresets,
                    onEqBandChange = app::updateEqBand,
                    onUpdateSettings = app::updateSettings,
                    onResetFlat = app::resetEqFlat,
                    onSavePreset = app::saveCustomPreset,
                    onApplyPreset = app::applyCustomPreset,
                    onDeletePreset = app::deleteCustomPreset
                )
                3 -> ModesScreen(
                    settings = settings,
                    onApplyMode = app::applyMode,
                    onUpdateSettings = app::updateSettings
                )
                4 -> SystemScreen(
                    settings = settings,
                    telemetry = telemetry,
                    sessions = sessions,
                    onToggleSystemFx = app::toggleSystemFxService,
                    onUpdateSettings = app::updateSettings
                )
            }
        }
    }
}
