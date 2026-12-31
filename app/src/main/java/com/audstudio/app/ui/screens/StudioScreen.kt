package com.audstudio.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.FolderOpen
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.audstudio.app.model.DspSettings
import com.audstudio.app.model.EngineTelemetry
import com.audstudio.app.model.StudioMode
import com.audstudio.app.model.StudioPresets
import com.audstudio.app.ui.components.HardwareToggle
import com.audstudio.app.ui.components.ModePill
import com.audstudio.app.ui.components.PrecisionSlider
import com.audstudio.app.ui.components.SectionLabel
import com.audstudio.app.ui.components.SpectrumAnalyzerCanvas
import com.audstudio.app.ui.components.StereoFieldRadar
import com.audstudio.app.ui.components.StudioCard
import com.audstudio.app.ui.components.VuMeterBar
import com.audstudio.app.ui.theme.AudColors
import kotlin.math.roundToInt

@Composable
fun StudioScreen(
    settings: DspSettings,
    telemetry: EngineTelemetry,
    onUpdateSettings: (DspSettings) -> Unit,
    onApplyMode: (StudioMode) -> Unit,
    onPlayDemo: () -> Unit,
    onTogglePlay: () -> Unit,
    onPickSong: () -> Unit,
    onSeek: (Long) -> Unit,
    onOpenSystemTab: () -> Unit
) {
    val scroll = rememberScrollState()
    val activeMode = StudioPresets.findMode(settings.activeModeId)
    val activeProfile = StudioPresets.findProfile(settings.activeEarbudProfileId)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(scroll)
            .padding(horizontal = 16.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Real-time Spectrum & A/B Bypass Console Card
        StudioCard(highlighted = settings.masterEnabled) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = if (settings.masterEnabled) "ENGINE ACTIVE" else "A/B BYPASS · FLAT",
                        fontFamily = FontFamily.Monospace,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.4.sp,
                        color = if (settings.masterEnabled) AudColors.PureWhite else AudColors.TextMuted
                    )
                    Text(
                        text = "${telemetry.sampleRateHz / 1000} kHz · ${activeProfile.name}",
                        fontFamily = FontFamily.Monospace,
                        fontSize = 10.sp,
                        color = AudColors.TextMuted
                    )
                }
                HardwareToggle(
                    checked = settings.masterEnabled,
                    onCheckedChange = { onUpdateSettings(settings.copy(masterEnabled = it)) },
                    labelOn = "DSP ON",
                    labelOff = "BYPASS"
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            SpectrumAnalyzerCanvas(
                bands = telemetry.spectrum,
                masterEnabled = settings.masterEnabled,
                isPlaying = telemetry.isPlaying,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(104.dp)
            )

            Spacer(modifier = Modifier.height(8.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text("31 Hz", fontFamily = FontFamily.Monospace, fontSize = 9.sp, color = AudColors.TextMuted)
                Text("250 Hz", fontFamily = FontFamily.Monospace, fontSize = 9.sp, color = AudColors.TextMuted)
                Text("2 kHz", fontFamily = FontFamily.Monospace, fontSize = 9.sp, color = AudColors.TextMuted)
                Text("AIR · 16 kHz", fontFamily = FontFamily.Monospace, fontSize = 9.sp, color = AudColors.PureWhite)
            }

            Spacer(modifier = Modifier.height(10.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                VuMeterBar(telemetry.peakLeft, "L", Modifier.weight(1f))
                VuMeterBar(telemetry.peakRight, "R", Modifier.weight(1f))
            }
        }

        // Studio Mode Strip
        SectionLabel(
            title = "Studio Mode",
            trailing = activeMode?.shortLabel ?: "CUSTOM"
        )
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            StudioPresets.STUDIO_MODES.forEach { mode ->
                ModePill(
                    label = mode.shortLabel,
                    selected = settings.activeModeId == mode.id,
                    onClick = { onApplyMode(mode) }
                )
            }
        }
        if (activeMode != null) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = activeMode.specTier,
                    fontFamily = FontFamily.Monospace,
                    fontSize = 9.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.sp,
                    color = AudColors.PureWhite
                )
                Text(
                    text = activeMode.stageSpec,
                    fontFamily = FontFamily.Monospace,
                    fontSize = 9.sp,
                    color = AudColors.TextSecondary
                )
            }
            Text(
                text = activeMode.tagline,
                fontSize = 11.sp,
                color = AudColors.TextMuted
            )
        }

        // Signature Macro Controls: Reveal Hidden Instruments + Surround + Air
        StudioCard {
            SectionLabel(
                title = "Hidden Instrument Engine · V1.2",
                trailing = if (settings.masterEnabled) "LIVE" else "FLAT"
            )
            Spacer(modifier = Modifier.height(12.dp))

            PrecisionSlider(
                title = "Mode Intensity",
                subtitle = "Scales every active mode's EQ, micro-detail, air & surround power",
                valueText = "${(settings.masterIntensity * 100).roundToInt()}%",
                value = settings.masterIntensity,
                valueRange = 0.5f..1.5f,
                onValueChange = {
                    onUpdateSettings(settings.copy(masterIntensity = it))
                }
            )
            Spacer(modifier = Modifier.height(14.dp))

            PrecisionSlider(
                title = "Reveal Detail",
                subtitle = "Upward micro-detail lift for quiet plucks, pads & reverb tails",
                valueText = "${(settings.revealDetail * 100).roundToInt()}%",
                value = settings.revealDetail,
                onValueChange = {
                    onUpdateSettings(settings.copy(activeModeId = "custom", revealDetail = it))
                }
            )
            Spacer(modifier = Modifier.height(14.dp))

            PrecisionSlider(
                title = "Harmonic Air",
                subtitle = "Synthesizes studio sparkle & hi-hat overtones above 2.8 kHz",
                valueText = "${(settings.harmonicExciter * 100).roundToInt()}%",
                value = settings.harmonicExciter,
                onValueChange = {
                    onUpdateSettings(settings.copy(activeModeId = "custom", harmonicExciter = it))
                }
            )
            Spacer(modifier = Modifier.height(14.dp))

            PrecisionSlider(
                title = "Side Instrument Separation",
                subtitle = "Pulls out subtle panned backing layers from L−R side field",
                valueText = "${(settings.sideDetailBoost * 100).roundToInt()}%",
                value = settings.sideDetailBoost,
                onValueChange = {
                    onUpdateSettings(settings.copy(activeModeId = "custom", sideDetailBoost = it))
                }
            )
        }

        // Studio Surround Field Card with Live Radar
        StudioCard {
            SectionLabel(
                title = "Studio Surround Field",
                trailing = "WIDTH ${(settings.stereoWidth * 100).roundToInt()}%"
            )
            Spacer(modifier = Modifier.height(10.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                StereoFieldRadar(
                    stereoWidth = settings.stereoWidth,
                    sideEnergy = telemetry.sideEnergy,
                    correlation = telemetry.stereoCorrelation,
                    masterEnabled = settings.masterEnabled,
                    modifier = Modifier
                        .size(width = 112.dp, height = 84.dp)
                )
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "OUT-OF-HEAD STAGING",
                        fontFamily = FontFamily.Monospace,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.sp,
                        color = AudColors.PureWhite
                    )
                    Text(
                        text = "Mono-bass-safe M/S widening, nearfield crossfeed & 4-tap room reflections.",
                        fontSize = 11.sp,
                        color = AudColors.TextMuted
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        Text(
                            text = "RMS ${String.format("%.1f", telemetry.rmsDb)} dB",
                            fontFamily = FontFamily.Monospace,
                            fontSize = 9.sp,
                            color = AudColors.TextSecondary
                        )
                        Text(
                            text = "LIM ${String.format("%.1f", telemetry.gainReductionDb)} dB",
                            fontFamily = FontFamily.Monospace,
                            fontSize = 9.sp,
                            color = AudColors.TextSecondary
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))
            PrecisionSlider(
                title = "Stereo Width",
                valueText = "${(settings.stereoWidth * 100).roundToInt()}%",
                value = settings.stereoWidth,
                valueRange = 0.5f..2.2f,
                onValueChange = {
                    onUpdateSettings(settings.copy(activeModeId = "custom", stereoWidth = it))
                }
            )
            Spacer(modifier = Modifier.height(12.dp))
            PrecisionSlider(
                title = "Room Reflections",
                valueText = "${(settings.roomReflections * 100).roundToInt()}%",
                value = settings.roomReflections,
                onValueChange = {
                    onUpdateSettings(settings.copy(activeModeId = "custom", roomReflections = it))
                }
            )
        }

        // Built-In Studio Reference Player Deck
        StudioCard {
            SectionLabel(
                title = "Audition Player",
                trailing = if (telemetry.isDemoTrack) "DEMO TRACK" else "LOCAL FILE"
            )
            Spacer(modifier = Modifier.height(10.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .background(AudColors.PureWhite)
                        .clickable {
                            if (!telemetry.isPlaying && telemetry.positionMs == 0L && telemetry.isDemoTrack) {
                                onPlayDemo()
                            } else {
                                onTogglePlay()
                            }
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = if (telemetry.isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                        contentDescription = "Play or pause",
                        tint = AudColors.VoidBlack,
                        modifier = Modifier.size(26.dp)
                    )
                }

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = telemetry.trackTitle,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = AudColors.PureWhite,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = telemetry.trackSubtitle,
                        fontSize = 11.sp,
                        color = AudColors.TextMuted,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            if (telemetry.errorMessage != null) {
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = telemetry.errorMessage,
                    fontFamily = FontFamily.Monospace,
                    fontSize = 10.sp,
                    color = AudColors.PureWhite
                )
            }

            Spacer(modifier = Modifier.height(12.dp))
            val dur = telemetry.durationMs.coerceAtLeast(1L).toFloat()
            PrecisionSlider(
                title = formatMs(telemetry.positionMs),
                valueText = formatMs(telemetry.durationMs),
                value = telemetry.positionMs.toFloat().coerceIn(0f, dur),
                valueRange = 0f..dur,
                onValueChange = { onSeek(it.toLong()) }
            )

            Spacer(modifier = Modifier.height(12.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(10.dp))
                        .background(AudColors.PureWhite)
                        .clickable { onPickSong() }
                        .padding(vertical = 11.dp),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Rounded.FolderOpen, null, tint = AudColors.VoidBlack, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "OPEN SONG",
                        fontFamily = FontFamily.Monospace,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = AudColors.VoidBlack
                    )
                }
                Row(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(10.dp))
                        .background(AudColors.SurfaceElevated)
                        .border(1.dp, AudColors.HairlineStrong, RoundedCornerShape(10.dp))
                        .clickable { onPlayDemo() }
                        .padding(vertical = 11.dp),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Rounded.GraphicEq, null, tint = AudColors.PureWhite, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "STUDIO DEMO",
                        fontFamily = FontFamily.Monospace,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = AudColors.PureWhite
                    )
                }
            }
        }

        // System-Wide Status Strip
        StudioCard(
            modifier = Modifier.clickable { onOpenSystemTab() },
            padding = 12.dp
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "SYSTEM FX · ${telemetry.systemFxStatus}",
                        fontFamily = FontFamily.Monospace,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.sp,
                        color = AudColors.PureWhite
                    )
                    Text(
                        text = "${telemetry.lastSessionPackage} · ${telemetry.systemFxBackend}",
                        fontSize = 11.sp,
                        color = AudColors.TextMuted,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Text(
                    text = "CONFIGURE →",
                    fontFamily = FontFamily.Monospace,
                    fontSize = 10.sp,
                    color = AudColors.PureWhite
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))
    }
}

private fun formatMs(ms: Long): String {
    val totalSec = (ms / 1000L).coerceAtLeast(0L)
    val m = totalSec / 60L
    val s = totalSec % 60L
    return String.format("%02d:%02d", m, s)
}
