package com.audstudio.app.ui.screens

import android.os.Build
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.audstudio.app.BuildConfig
import com.audstudio.app.model.AudioSessionInfo
import com.audstudio.app.model.DspSettings
import com.audstudio.app.model.EngineTelemetry
import com.audstudio.app.ui.components.HardwareToggle
import com.audstudio.app.ui.components.SectionLabel
import com.audstudio.app.ui.components.StudioCard
import com.audstudio.app.ui.theme.AudColors

@Composable
fun SystemScreen(
    settings: DspSettings,
    telemetry: EngineTelemetry,
    sessions: List<AudioSessionInfo>,
    onToggleSystemFx: (Boolean) -> Unit,
    onUpdateSettings: (DspSettings) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // System-Wide Engine Control Card
        StudioCard(highlighted = settings.systemFxEnabled) {
            SectionLabel(
                title = "System-Wide Audio FX",
                trailing = telemetry.systemFxStatus
            )
            Spacer(modifier = Modifier.height(10.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Enhance External Players",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = AudColors.PureWhite
                    )
                    Text(
                        text = "Attaches DynamicsProcessing + Virtualizer to Spotify, YouTube Music & Apple Music.",
                        fontSize = 11.sp,
                        color = AudColors.TextMuted
                    )
                }
                HardwareToggle(
                    checked = settings.systemFxEnabled,
                    onCheckedChange = onToggleSystemFx
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Legacy Global Mix (Session 0)",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = AudColors.PureWhite
                    )
                    Text(
                        text = "Applies FX across output mix for apps that don't broadcast sessions.",
                        fontSize = 11.sp,
                        color = AudColors.TextMuted
                    )
                }
                HardwareToggle(
                    checked = settings.legacyGlobalMix,
                    onCheckedChange = {
                        onUpdateSettings(settings.copy(legacyGlobalMix = it))
                    },
                    labelOn = "GLOBAL",
                    labelOff = "SESSION"
                )
            }
        }

        // Diagnostics & Active Sessions
        StudioCard {
            SectionLabel(
                title = "Engine Diagnostics",
                trailing = "API ${Build.VERSION.SDK_INT}"
            )
            Spacer(modifier = Modifier.height(10.dp))
            DiagRow("Backend", telemetry.systemFxBackend)
            DiagRow("Device", "${Build.MANUFACTURER} ${Build.MODEL}")
            DiagRow("Android", "Android ${Build.VERSION.RELEASE}")
            DiagRow("Internal DSP", "32-bit Float Stereo · M/S + Exciter")
            DiagRow("Sample Rate", "${telemetry.sampleRateHz} Hz")
            DiagRow("Sessions Active", "${sessions.size}")
        }

        StudioCard {
            SectionLabel(
                title = "Attached Audio Sessions",
                trailing = "${sessions.size}"
            )
            Spacer(modifier = Modifier.height(8.dp))
            if (sessions.isEmpty()) {
                Text(
                    text = "No external audio session attached yet. Start playback in Spotify / YouTube Music, or use the built-in Studio Player in the Studio tab for full float DSP processing on every song.",
                    fontSize = 11.sp,
                    lineHeight = 16.sp,
                    color = AudColors.TextMuted
                )
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    sessions.forEach { s ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(10.dp))
                                .background(AudColors.SurfaceElevated)
                                .border(1.dp, AudColors.Hairline, RoundedCornerShape(10.dp))
                                .padding(horizontal = 12.dp, vertical = 10.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = s.packageName,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = AudColors.PureWhite
                                )
                                Text(
                                    text = "${s.engineBackend} · Session #${s.sessionId}",
                                    fontFamily = FontFamily.Monospace,
                                    fontSize = 10.sp,
                                    color = AudColors.TextMuted
                                )
                            }
                            Text(
                                text = "LINKED",
                                fontFamily = FontFamily.Monospace,
                                fontSize = 9.sp,
                                fontWeight = FontWeight.Bold,
                                color = AudColors.PureWhite
                            )
                        }
                    }
                }
            }
        }

        // Studio Research Guide: How audstudio reveals hidden instruments
        StudioCard {
            SectionLabel(title = "How To Get Best Results", trailing = "GUIDE")
            Spacer(modifier = Modifier.height(10.dp))
            GuideStep(
                "01",
                "Pick your earbud profile",
                "Go to EQ and choose Mid-Range Earbuds or AirPods / Open-Fit to cut mud around 125–250 Hz."
            )
            Spacer(modifier = Modifier.height(8.dp))
            GuideStep(
                "02",
                "A/B test with Hidden Detail",
                "Play the built-in Studio Reference Track (or your own FLAC/MP3) and toggle DSP ON / BYPASS to hear quiet plucks, bells & shakers jump forward."
            )
            Spacer(modifier = Modifier.height(8.dp))
            GuideStep(
                "03",
                "Best audio source tips",
                "Set Spotify/Apple Music to Very High / Lossless and turn off Dolby/Spatial presets in your phone settings so audstudio processes cleanly."
            )
            Spacer(modifier = Modifier.height(8.dp))
            GuideStep(
                "04",
                "Android 15+ note",
                "Some phones restrict Session 0 global effects. Use the built-in Studio Player (OPEN SONG) for guaranteed 100% custom M/S + Exciter + Early Reflections DSP."
            )
        }

        // About Footer
        StudioCard {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "audstudio",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Black,
                        letterSpacing = (-0.5).sp,
                        color = AudColors.PureWhite
                    )
                    Text(
                        text = "Monochrome Mastering & Spatial Earbud DSP",
                        fontSize = 11.sp,
                        color = AudColors.TextMuted
                    )
                }
                Text(
                    text = "v${BuildConfig.VERSION_NAME}",
                    fontFamily = FontFamily.Monospace,
                    fontSize = 11.sp,
                    color = AudColors.TextSecondary
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))
    }
}

@Composable
private fun DiagRow(label: String, value: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = label.uppercase(),
            fontFamily = FontFamily.Monospace,
            fontSize = 10.sp,
            color = AudColors.TextMuted
        )
        Text(
            text = value,
            fontFamily = FontFamily.Monospace,
            fontSize = 10.sp,
            fontWeight = FontWeight.Medium,
            color = AudColors.PureWhite
        )
    }
}

@Composable
private fun GuideStep(num: String, title: String, body: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalAlignment = Alignment.Top
    ) {
        Text(
            text = num,
            fontFamily = FontFamily.Monospace,
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            color = AudColors.PureWhite
        )
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                fontSize = 12.sp,
                fontWeight = FontWeight.SemiBold,
                color = AudColors.PureWhite
            )
            Text(
                text = body,
                fontSize = 11.sp,
                lineHeight = 15.sp,
                color = AudColors.TextMuted
            )
        }
    }
}
