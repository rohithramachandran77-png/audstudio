package com.audstudio.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import com.audstudio.app.model.DspSettings
import com.audstudio.app.model.StudioMode
import com.audstudio.app.model.StudioPresets
import com.audstudio.app.ui.components.PrecisionSlider
import com.audstudio.app.ui.components.SectionLabel
import com.audstudio.app.ui.components.StudioCard
import com.audstudio.app.ui.theme.AudColors
import kotlin.math.roundToInt

@Composable
fun ModesScreen(
    settings: DspSettings,
    onApplyMode: (StudioMode) -> Unit,
    onUpdateSettings: (DspSettings) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        SectionLabel(
            title = "Atmos & Studio Modes · V2.0",
            trailing = "${StudioPresets.STUDIO_MODES.size} CLEAN"
        )

        // 2-column grid of crisp studio mode cards with V2.0 specs
        val chunked = StudioPresets.STUDIO_MODES.chunked(2)
        chunked.forEach { rowModes ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                rowModes.forEach { mode ->
                    val selected = settings.activeModeId == mode.id
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(14.dp))
                            .background(if (selected) AudColors.PureWhite else AudColors.SurfaceCard)
                            .border(
                                1.dp,
                                if (selected) AudColors.PureWhite else AudColors.Hairline,
                                RoundedCornerShape(14.dp)
                            )
                            .clickable { onApplyMode(mode) }
                            .padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = mode.specTier,
                                fontFamily = FontFamily.Monospace,
                                fontSize = 8.sp,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 0.9.sp,
                                color = if (selected) AudColors.VoidBlack.copy(alpha = 0.72f) else AudColors.TextSecondary
                            )
                            if (selected) {
                                Text(
                                    text = "●",
                                    fontSize = 10.sp,
                                    color = AudColors.VoidBlack
                                )
                            }
                        }
                        Text(
                            text = mode.name,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (selected) AudColors.VoidBlack else AudColors.PureWhite
                        )
                        Text(
                            text = mode.tagline,
                            fontSize = 11.sp,
                            lineHeight = 14.sp,
                            color = if (selected) AudColors.VoidBlack.copy(alpha = 0.78f) else AudColors.TextMuted
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = mode.detailGainLabel,
                            fontFamily = FontFamily.Monospace,
                            fontSize = 8.5.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (selected) AudColors.VoidBlack.copy(alpha = 0.85f) else AudColors.PureWhite
                        )
                        Text(
                            text = mode.stageSpec,
                            fontFamily = FontFamily.Monospace,
                            fontSize = 8.sp,
                            color = if (selected) AudColors.VoidBlack.copy(alpha = 0.65f) else AudColors.TextMuted
                        )
                    }
                }
                if (rowModes.size == 1) Spacer(modifier = Modifier.weight(1f))
            }
        }

        // Deep Mastering DSP Rack
        StudioCard {
            SectionLabel(
                title = "Mastering Rack · V2.0 Atmos",
                trailing = "FINE TUNE"
            )
            Spacer(modifier = Modifier.height(14.dp))

            PrecisionSlider(
                title = "Atmos 3D Immersion",
                subtitle = "Hadamard FDN surround space & height virtualization",
                valueText = "${(settings.atmosImmersion * 100).roundToInt()}%",
                value = settings.atmosImmersion,
                onValueChange = {
                    onUpdateSettings(settings.copy(activeModeId = "custom", atmosImmersion = it))
                }
            )
            Spacer(modifier = Modifier.height(14.dp))

            PrecisionSlider(
                title = "Master Mode Intensity",
                subtitle = "Gentle musical multiplier across EQ, bass, air & surround",
                valueText = "${(settings.masterIntensity * 100).roundToInt()}%",
                value = settings.masterIntensity,
                valueRange = 0.5f..1.35f,
                onValueChange = {
                    onUpdateSettings(settings.copy(masterIntensity = it))
                }
            )
            Spacer(modifier = Modifier.height(14.dp))

            PrecisionSlider(
                title = "Transient Clarity",
                subtitle = "Sharpens acoustic string plucks, drum ghost hits & pick attacks",
                valueText = "${(settings.transientClarity * 100).roundToInt()}%",
                value = settings.transientClarity,
                onValueChange = {
                    onUpdateSettings(settings.copy(activeModeId = "custom", transientClarity = it))
                }
            )
            Spacer(modifier = Modifier.height(14.dp))

            PrecisionSlider(
                title = "Upward Micro-Detail",
                subtitle = "Parallel low-level lift brings buried instruments above mud",
                valueText = "${(settings.revealDetail * 100).roundToInt()}%",
                value = settings.revealDetail,
                onValueChange = {
                    onUpdateSettings(settings.copy(activeModeId = "custom", revealDetail = it))
                }
            )
            Spacer(modifier = Modifier.height(14.dp))

            PrecisionSlider(
                title = "Aural Harmonic Exciter",
                subtitle = "Generates upper overtones above 2.8 kHz for effortless air",
                valueText = "${(settings.harmonicExciter * 100).roundToInt()}%",
                value = settings.harmonicExciter,
                onValueChange = {
                    onUpdateSettings(settings.copy(activeModeId = "custom", harmonicExciter = it))
                }
            )
            Spacer(modifier = Modifier.height(14.dp))

            PrecisionSlider(
                title = "Sub-Bass Harmonic Punch",
                subtitle = "Synthesizes clean bass harmonics felt even on small earbuds",
                valueText = "${(settings.bassPunch * 100).roundToInt()}%",
                value = settings.bassPunch,
                onValueChange = {
                    onUpdateSettings(settings.copy(activeModeId = "custom", bassPunch = it))
                }
            )
        }

        StudioCard {
            SectionLabel(
                title = "Mastering Rack · Spatial & Safety",
                trailing = "3D FIELD"
            )
            Spacer(modifier = Modifier.height(14.dp))

            PrecisionSlider(
                title = "Mid / Side Width",
                subtitle = "Mono-bass-safe expansion outside your head (up to 220%)",
                valueText = "${(settings.stereoWidth * 100).roundToInt()}%",
                value = settings.stereoWidth,
                valueRange = 0.5f..2.2f,
                onValueChange = {
                    onUpdateSettings(settings.copy(activeModeId = "custom", stereoWidth = it))
                }
            )
            Spacer(modifier = Modifier.height(14.dp))

            PrecisionSlider(
                title = "Nearfield Crossfeed",
                subtitle = "Simulates listening to studio monitors instead of harsh L/R isolation",
                valueText = "${(settings.crossfeed * 100).roundToInt()}%",
                value = settings.crossfeed,
                onValueChange = {
                    onUpdateSettings(settings.copy(activeModeId = "custom", crossfeed = it))
                }
            )
            Spacer(modifier = Modifier.height(14.dp))

            PrecisionSlider(
                title = "Studio Room Reflections",
                subtitle = "4-tap decorrelated early reflections for natural room depth",
                valueText = "${(settings.roomReflections * 100).roundToInt()}%",
                value = settings.roomReflections,
                onValueChange = {
                    onUpdateSettings(settings.copy(activeModeId = "custom", roomReflections = it))
                }
            )
            Spacer(modifier = Modifier.height(14.dp))

            PrecisionSlider(
                title = "Soft Limiter Ceiling",
                subtitle = "Peak-safe analog tanh ceiling prevents digital distortion",
                valueText = String.format("%.1f dBFS", settings.limiterCeilingDb),
                value = settings.limiterCeilingDb,
                valueRange = -3.0f..0.0f,
                onValueChange = {
                    onUpdateSettings(settings.copy(limiterCeilingDb = it))
                }
            )
        }

        Spacer(modifier = Modifier.height(16.dp))
    }
}
