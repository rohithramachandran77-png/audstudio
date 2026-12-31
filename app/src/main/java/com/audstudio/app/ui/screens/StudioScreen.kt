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
import com.audstudio.app.ui.components.AtmosHaloVisualizer
import com.audstudio.app.ui.components.HardwareToggle
import com.audstudio.app.ui.components.LightThemePill
import com.audstudio.app.ui.components.ModePill
import com.audstudio.app.ui.components.PrecisionSlider
import com.audstudio.app.ui.components.SectionLabel
import com.audstudio.app.ui.components.SpectrumAnalyzerCanvas
import com.audstudio.app.ui.components.StereoFieldRadar
import com.audstudio.app.ui.components.StudioCard
import com.audstudio.app.ui.components.ToneLightingStrip
import com.audstudio.app.ui.components.VuMeterBar
import com.audstudio.app.ui.components.accentColor
import com.audstudio.app.ui.components.bassColor
import com.audstudio.app.ui.components.highColor
import com.audstudio.app.ui.components.midColor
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
    val theme = StudioPresets.findLightTheme(settings.activeLightThemeId)
    val accent = if (settings.lightingEnabled) theme.accentColor() else AudColors.PureWhite

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(scroll)
            .padding(horizontal = 16.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Centerpiece 360° Atmos Amplifier Lighting Console
        StudioCard(
            highlighted = settings.masterEnabled,
            glowColor = if (settings.lightingEnabled && settings.masterEnabled) accent else null
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = if (settings.masterEnabled && settings.atmosSpatialEnabled) "3D ATMOS ACTIVE"
                        else if (settings.masterEnabled) "STEREO DSP ACTIVE"
                        else "A/B BYPASS · FLAT",
                        fontFamily = FontFamily.Monospace,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.3.sp,
                        color = if (settings.masterEnabled) accent else AudColors.TextMuted
                    )
                    Text(
                        text = "${telemetry.sampleRateHz / 1000} kHz · ${activeProfile.name}",
                        fontFamily = FontFamily.Monospace,
                        fontSize = 10.sp,
                        color = AudColors.TextMuted
                    )
                }
                HardwareToggle(
                    checked = settings.atmosSpatialEnabled,
                    onCheckedChange = { onUpdateSettings(settings.copy(atmosSpatialEnabled = it)) },
                    labelOn = "3D ON",
                    labelOff = "3D OFF",
                    activeColor = accent
                )
            }

            Spacer(modifier = Modifier.height(6.dp))

            // 360° Reactive Atmos Sound Halo
            Box(
                modifier = Modifier.fillMaxWidth(),
                contentAlignment = Alignment.Center
            ) {
                AtmosHaloVisualizer(
                    bassEnergy = telemetry.bassEnergy,
                    midEnergy = telemetry.midEnergy,
                    highEnergy = telemetry.highEnergy,
                    atmosPhase = telemetry.atmosPhase,
                    spectrum = telemetry.spectrum,
                    theme = theme,
                    atmosEnabled = settings.atmosSpatialEnabled,
                    masterEnabled = settings.masterEnabled,
                    isPlaying = telemetry.isPlaying,
                    modifier = Modifier.size(196.dp)
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Live Bass / Mid / Air LED Tone Strip
            ToneLightingStrip(
                bassEnergy = telemetry.bassEnergy,
                midEnergy = telemetry.midEnergy,
                highEnergy = telemetry.highEnergy,
                theme = theme,
                enabled = settings.masterEnabled && settings.lightingEnabled
            )

            Spacer(modifier = Modifier.height(10.dp))

            // Colorful Amplifier Light Theme Picker
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                StudioPresets.LIGHT_THEMES.forEach { lt ->
                    LightThemePill(
                        theme = lt,
                        selected = settings.activeLightThemeId == lt.id,
                        onClick = {
                            onUpdateSettings(settings.copy(activeLightThemeId = lt.id, lightingEnabled = true))
                        }
                    )
                }
            }
        }

        // Studio Sound Mode Pills
        SectionLabel(
            title = "Sound Mode · V2.0",
            trailing = activeMode?.shortLabel ?: "CUSTOM",
            trailingColor = accent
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
                    activeColor = accent,
                    onClick = { onApplyMode(mode) }
                )
            }
        }
        if (activeMode != null) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = activeMode.specTier,
                    fontFamily = FontFamily.Monospace,
                    fontSize = 9.sp,
                    fontWeight = FontWeight.Bold,
                    color = accent
                )
                Text(
                    text = activeMode.stageSpec,
                    fontFamily = FontFamily.Monospace,
                    fontSize = 9.sp,
                    color = AudColors.TextSecondary
                )
            }
            Text(activeMode.tagline, fontSize = 11.sp, color = AudColors.TextMuted)
        }

        // Colorful Reactive Amplifier Spectrum Analyzer
        StudioCard(glowColor = if (settings.lightingEnabled) theme.midColor() else null) {
            SectionLabel(
                title = "Live Tone Spectrum",
                trailing = "RMS ${String.format("%.1f", telemetry.rmsDb)} dB",
                trailingColor = accent
            )
            Spacer(modifier = Modifier.height(10.dp))
            SpectrumAnalyzerCanvas(
                bands = telemetry.spectrum,
                masterEnabled = settings.masterEnabled,
                isPlaying = telemetry.isPlaying,
                theme = theme,
                lightingEnabled = settings.lightingEnabled,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(92.dp)
            )
            Spacer(modifier = Modifier.height(6.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text("SUB · 31", fontFamily = FontFamily.Monospace, fontSize = 9.sp, color = theme.bassColor())
                Text("VOCAL · 1K", fontFamily = FontFamily.Monospace, fontSize = 9.sp, color = theme.midColor())
                Text("AIR · 16K", fontFamily = FontFamily.Monospace, fontSize = 9.sp, color = theme.highColor())
            }
            Spacer(modifier = Modifier.height(8.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                VuMeterBar(telemetry.peakLeft, "L", theme.bassColor(), theme.highColor(), Modifier.weight(1f))
                VuMeterBar(telemetry.peakRight, "R", theme.midColor(), theme.highColor(), Modifier.weight(1f))
            }
        }

        // Atmos & Sound Clarity Controls
        StudioCard {
            SectionLabel(
                title = "Atmos 3D & Clarity Engine",
                trailing = if (settings.masterEnabled) "CLEAN DSP" else "FLAT",
                trailingColor = accent
            )
            Spacer(modifier = Modifier.height(12.dp))

            PrecisionSlider(
                title = "Atmos Immersion",
                subtitle = "Hadamard FDN 360° spatial height & cinema surround depth",
                valueText = "${(settings.atmosImmersion * 100).roundToInt()}%",
                value = settings.atmosImmersion,
                accentColor = accent,
                onValueChange = {
                    onUpdateSettings(settings.copy(activeModeId = "custom", atmosImmersion = it))
                }
            )
            Spacer(modifier = Modifier.height(14.dp))

            PrecisionSlider(
                title = "Cinema Sub Bass",
                subtitle = "Deep warm punch without muddying vocals",
                valueText = "${(settings.bassPunch * 100).roundToInt()}%",
                value = settings.bassPunch,
                accentColor = theme.bassColor(),
                onValueChange = {
                    onUpdateSettings(settings.copy(activeModeId = "custom", bassPunch = it))
                }
            )
            Spacer(modifier = Modifier.height(14.dp))

            PrecisionSlider(
                title = "Reveal Detail",
                subtitle = "Clean band-limited lift for quiet guitars, strings & vocals",
                valueText = "${(settings.revealDetail * 100).roundToInt()}%",
                value = settings.revealDetail,
                accentColor = theme.midColor(),
                onValueChange = {
                    onUpdateSettings(settings.copy(activeModeId = "custom", revealDetail = it))
                }
            )
            Spacer(modifier = Modifier.height(14.dp))

            PrecisionSlider(
                title = "Silk Air Sparkle",
                subtitle = "Gentle harmonic sheen above 4.5 kHz (zero harshness)",
                valueText = "${(settings.harmonicExciter * 100).roundToInt()}%",
                value = settings.harmonicExciter,
                accentColor = theme.highColor(),
                onValueChange = {
                    onUpdateSettings(settings.copy(activeModeId = "custom", harmonicExciter = it))
                }
            )
        }

        // Surround Stage Radar Card
        StudioCard {
            SectionLabel(
                title = "Spatial Stage Radar",
                trailing = "WIDTH ${(settings.stereoWidth * 100).roundToInt()}%",
                trailingColor = accent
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
                    accentColor = accent,
                    modifier = Modifier.size(width = 112.dp, height = 84.dp)
                )
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = "BINAURAL + FDN HALL",
                        fontFamily = FontFamily.Monospace,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = AudColors.PureWhite
                    )
                    Text(
                        text = "Head-shadow crossfeed anchors vocals cleanly while wide hall ambience wraps around you.",
                        fontSize = 11.sp,
                        color = AudColors.TextMuted
                    )
                    Text(
                        text = "LIM ${String.format("%.1f", telemetry.gainReductionDb)} dB · SIDE ${(telemetry.sideEnergy * 100).toInt()}%",
                        fontFamily = FontFamily.Monospace,
                        fontSize = 9.sp,
                        color = AudColors.TextSecondary
                    )
                }
            }
            Spacer(modifier = Modifier.height(12.dp))
            PrecisionSlider(
                title = "Stereo Width",
                valueText = "${(settings.stereoWidth * 100).roundToInt()}%",
                value = settings.stereoWidth,
                valueRange = 0.6f..1.95f,
                accentColor = accent,
                onValueChange = {
                    onUpdateSettings(settings.copy(activeModeId = "custom", stereoWidth = it))
                }
            )
        }

        // Audition Player Deck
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
                        .background(accent)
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
                Text(telemetry.errorMessage, fontFamily = FontFamily.Monospace, fontSize = 10.sp, color = theme.bassColor())
            }
            Spacer(modifier = Modifier.height(12.dp))
            val dur = telemetry.durationMs.coerceAtLeast(1L).toFloat()
            PrecisionSlider(
                title = formatMs(telemetry.positionMs),
                valueText = formatMs(telemetry.durationMs),
                value = telemetry.positionMs.toFloat().coerceIn(0f, dur),
                valueRange = 0f..dur,
                accentColor = accent,
                onValueChange = { onSeek(it.toLong()) }
            )
            Spacer(modifier = Modifier.height(12.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(10.dp))
                        .background(accent)
                        .clickable { onPickSong() }
                        .padding(vertical = 11.dp),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Rounded.FolderOpen, null, tint = AudColors.VoidBlack, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("OPEN SONG", fontFamily = FontFamily.Monospace, fontSize = 11.sp, fontWeight = FontWeight.Bold, color = AudColors.VoidBlack)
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
                    Text("ATMOS DEMO", fontFamily = FontFamily.Monospace, fontSize = 11.sp, fontWeight = FontWeight.Bold, color = AudColors.PureWhite)
                }
            }
        }

        // System-Wide Status Strip
        StudioCard(modifier = Modifier.clickable { onOpenSystemTab() }, padding = 12.dp) {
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
                        color = accent
                    )
                    Text(
                        text = "${telemetry.lastSessionPackage} · ${telemetry.systemFxBackend}",
                        fontSize = 11.sp,
                        color = AudColors.TextMuted,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Text("SETUP →", fontFamily = FontFamily.Monospace, fontSize = 10.sp, color = AudColors.PureWhite)
            }
        }

        Spacer(modifier = Modifier.height(16.dp))
    }
}

private fun formatMs(ms: Long): String {
    val totalSec = (ms / 1000L).coerceAtLeast(0L)
    return String.format("%02d:%02d", totalSec / 60L, totalSec % 60L)
}
