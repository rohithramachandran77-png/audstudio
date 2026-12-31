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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.audstudio.app.model.CustomPreset
import com.audstudio.app.model.DspSettings
import com.audstudio.app.model.StudioPresets
import com.audstudio.app.ui.components.EqCurveCanvas
import com.audstudio.app.ui.components.HardwareToggle
import com.audstudio.app.ui.components.PrecisionSlider
import com.audstudio.app.ui.components.SectionLabel
import com.audstudio.app.ui.components.StudioCard
import com.audstudio.app.ui.components.VerticalEqFader
import com.audstudio.app.ui.theme.AudColors

@Composable
fun EqualizerScreen(
    settings: DspSettings,
    customPresets: List<CustomPreset>,
    onEqBandChange: (Int, Float) -> Unit,
    onUpdateSettings: (DspSettings) -> Unit,
    onResetFlat: () -> Unit,
    onSavePreset: (String) -> Unit,
    onApplyPreset: (CustomPreset) -> Unit,
    onDeletePreset: (String) -> Unit
) {
    val combined = StudioPresets.combinedEqDb(settings)
    val effPreDb = StudioPresets.effectivePreAmpDb(settings)
    var showSaveDialog by remember { mutableStateOf(false) }
    var presetName by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Frequency Response Curve Card
        StudioCard {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "10-BAND MASTERING EQ",
                        fontFamily = FontFamily.Monospace,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.2.sp,
                        color = AudColors.PureWhite
                    )
                    Text(
                        text = "Solid: active output · Dashed: user EQ",
                        fontSize = 10.sp,
                        color = AudColors.TextMuted
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(AudColors.SurfaceElevated)
                            .border(1.dp, AudColors.HairlineStrong, RoundedCornerShape(8.dp))
                            .clickable { onResetFlat() }
                            .padding(horizontal = 10.dp, vertical = 6.dp)
                    ) {
                        Text("FLAT", fontFamily = FontFamily.Monospace, fontSize = 10.sp, color = AudColors.OffWhite)
                    }
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(AudColors.PureWhite)
                            .clickable { showSaveDialog = true }
                            .padding(horizontal = 10.dp, vertical = 6.dp)
                    ) {
                        Text(
                            "SAVE",
                            fontFamily = FontFamily.Monospace,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = AudColors.VoidBlack
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))
            EqCurveCanvas(
                combinedBandsDb = combined,
                userBandsDb = settings.eqBandsDb,
                masterEnabled = settings.masterEnabled,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(126.dp)
            )
        }

        // 10-Band Vertical Hardware Faders
        StudioCard(padding = 10.dp) {
            SectionLabel(
                title = "Band Faders (±9 dB · Smooth Analog Q)",
                trailing = "DRAG VERTICALLY"
            )
            Spacer(modifier = Modifier.height(10.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                for (i in 0 until 10) {
                    VerticalEqFader(
                        freqLabel = StudioPresets.EQ_LABELS[i],
                        gainDb = settings.eqBandsDb.getOrElse(i) { 0f },
                        onGainChange = { onEqBandChange(i, it) },
                        modifier = Modifier.padding(horizontal = 2.dp)
                    )
                }
            }
        }

        // Pre-Amp & Auto-Headroom
        StudioCard {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Auto-Headroom Guard",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = AudColors.PureWhite
                    )
                    Text(
                        text = "Effective pre-amp: ${String.format("%+.1f dB", effPreDb)}",
                        fontFamily = FontFamily.Monospace,
                        fontSize = 10.sp,
                        color = AudColors.TextMuted
                    )
                }
                HardwareToggle(
                    checked = settings.autoHeadroom,
                    onCheckedChange = { onUpdateSettings(settings.copy(autoHeadroom = it)) },
                    labelOn = "AUTO",
                    labelOff = "MANUAL"
                )
            }
            Spacer(modifier = Modifier.height(12.dp))
            PrecisionSlider(
                title = "Input Pre-Amp",
                valueText = String.format("%+.1f dB", settings.preAmpDb),
                value = settings.preAmpDb,
                valueRange = -12f..6f,
                onValueChange = { onUpdateSettings(settings.copy(preAmpDb = it)) }
            )
        }

        // Earbud / AirPods Compensation Profile
        StudioCard {
            SectionLabel(
                title = "Earbud Compensation",
                trailing = "AUTOEQ CURVE"
            )
            Spacer(modifier = Modifier.height(10.dp))
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                StudioPresets.EARBUD_PROFILES.forEach { profile ->
                    val selected = settings.activeEarbudProfileId == profile.id
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .background(if (selected) AudColors.PureWhite else AudColors.SurfaceElevated)
                            .border(
                                1.dp,
                                if (selected) AudColors.PureWhite else AudColors.Hairline,
                                RoundedCornerShape(10.dp)
                            )
                            .clickable {
                                onUpdateSettings(settings.copy(activeEarbudProfileId = profile.id))
                            }
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = profile.name,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (selected) AudColors.VoidBlack else AudColors.PureWhite
                            )
                            Text(
                                text = profile.subtitle,
                                fontSize = 11.sp,
                                color = if (selected) AudColors.VoidBlack.copy(alpha = 0.7f) else AudColors.TextMuted
                            )
                        }
                        if (selected) {
                            Text(
                                text = "ACTIVE",
                                fontFamily = FontFamily.Monospace,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = AudColors.VoidBlack
                            )
                        }
                    }
                }
            }
        }

        // Saved Custom Presets
        if (customPresets.isNotEmpty()) {
            StudioCard {
                SectionLabel(
                    title = "Saved Custom Presets",
                    trailing = "${customPresets.size}"
                )
                Spacer(modifier = Modifier.height(8.dp))
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    customPresets.forEach { preset ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(10.dp))
                                .background(AudColors.SurfaceElevated)
                                .border(1.dp, AudColors.Hairline, RoundedCornerShape(10.dp))
                                .clickable { onApplyPreset(preset) }
                                .padding(horizontal = 12.dp, vertical = 10.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = preset.name,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = AudColors.PureWhite
                                )
                                Text(
                                    text = "Detail ${(preset.revealDetail * 100).toInt()}% · Width ${(preset.stereoWidth * 100).toInt()}%",
                                    fontFamily = FontFamily.Monospace,
                                    fontSize = 10.sp,
                                    color = AudColors.TextMuted
                                )
                            }
                            Icon(
                                imageVector = Icons.Rounded.DeleteOutline,
                                contentDescription = "Delete preset",
                                tint = AudColors.TextSecondary,
                                modifier = Modifier
                                    .size(20.dp)
                                    .clickable { onDeletePreset(preset.id) }
                            )
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))
    }

    if (showSaveDialog) {
        AlertDialog(
            onDismissRequest = { showSaveDialog = false },
            containerColor = AudColors.SurfaceElevated,
            title = {
                Text(
                    text = "SAVE CUSTOM PRESET",
                    fontFamily = FontFamily.Monospace,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = AudColors.PureWhite
                )
            },
            text = {
                OutlinedTextField(
                    value = presetName,
                    onValueChange = { presetName = it },
                    placeholder = { Text("e.g. My AirPods Studio", color = AudColors.TextMuted) },
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = AudColors.PureWhite,
                        unfocusedBorderColor = AudColors.HairlineStrong,
                        focusedTextColor = AudColors.PureWhite,
                        unfocusedTextColor = AudColors.PureWhite,
                        cursorColor = AudColors.PureWhite
                    )
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    onSavePreset(presetName)
                    presetName = ""
                    showSaveDialog = false
                }) {
                    Text("SAVE", color = AudColors.PureWhite, fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showSaveDialog = false }) {
                    Text("CANCEL", color = AudColors.TextMuted, fontFamily = FontFamily.Monospace)
                }
            }
        )
    }
}
