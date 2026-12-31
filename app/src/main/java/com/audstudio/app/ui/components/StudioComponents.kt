package com.audstudio.app.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.audstudio.app.model.LightTheme
import com.audstudio.app.ui.theme.AudColors
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

fun LightTheme.bassColor(): Color = Color(bassHex)
fun LightTheme.midColor(): Color = Color(midHex)
fun LightTheme.highColor(): Color = Color(highHex)
fun LightTheme.accentColor(): Color = Color(accentHex)

@Composable
fun StudioCard(
    modifier: Modifier = Modifier,
    highlighted: Boolean = false,
    glowColor: Color? = null,
    padding: Dp = 14.dp,
    content: @Composable ColumnScope.() -> Unit
) {
    val borderColor = when {
        glowColor != null && highlighted -> glowColor.copy(alpha = 0.72f)
        highlighted -> AudColors.PureWhite.copy(alpha = 0.7f)
        glowColor != null -> glowColor.copy(alpha = 0.25f)
        else -> AudColors.Hairline
    }
    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(if (highlighted) AudColors.SurfaceElevated else AudColors.SurfaceCard)
            .border(width = 1.dp, color = borderColor, shape = RoundedCornerShape(14.dp))
            .padding(padding),
        content = content
    )
}

@Composable
fun SectionLabel(
    title: String,
    trailing: String? = null,
    trailingColor: Color = AudColors.PureWhite,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = title.uppercase(),
            fontFamily = FontFamily.Monospace,
            fontSize = 10.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 1.4.sp,
            color = AudColors.TextSecondary
        )
        if (trailing != null) {
            Text(
                text = trailing,
                fontFamily = FontFamily.Monospace,
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
                color = trailingColor
            )
        }
    }
}

@Composable
fun HardwareToggle(
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    labelOn: String = "ON",
    labelOff: String = "OFF",
    activeColor: Color = AudColors.PureWhite
) {
    Row(
        modifier = Modifier
            .clip(RoundedCornerShape(20.dp))
            .background(if (checked) activeColor else AudColors.SurfaceElevated)
            .border(
                1.dp,
                if (checked) activeColor else AudColors.HairlineStrong,
                RoundedCornerShape(20.dp)
            )
            .clickable { onCheckedChange(!checked) }
            .padding(horizontal = 12.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Box(
            modifier = Modifier
                .size(6.dp)
                .clip(CircleShape)
                .background(if (checked) AudColors.VoidBlack else AudColors.TextMuted)
        )
        Text(
            text = if (checked) labelOn else labelOff,
            fontFamily = FontFamily.Monospace,
            fontSize = 10.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 0.8.sp,
            color = if (checked) AudColors.VoidBlack else AudColors.TextSecondary
        )
    }
}

@Composable
fun ModePill(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    activeColor: Color = AudColors.PureWhite,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(10.dp))
            .background(if (selected) activeColor else AudColors.SurfaceCard)
            .border(
                width = 1.dp,
                color = if (selected) activeColor else AudColors.Hairline,
                shape = RoundedCornerShape(10.dp)
            )
            .clickable { onClick() }
            .padding(horizontal = 14.dp, vertical = 10.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            fontFamily = FontFamily.Monospace,
            fontSize = 11.sp,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
            letterSpacing = 0.9.sp,
            color = if (selected) AudColors.VoidBlack else AudColors.OffWhite
        )
    }
}

@Composable
fun LightThemePill(
    theme: LightTheme,
    selected: Boolean,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .clip(RoundedCornerShape(20.dp))
            .background(if (selected) AudColors.SurfaceElevated else AudColors.SurfaceCard)
            .border(
                width = if (selected) 1.5.dp else 1.dp,
                color = if (selected) theme.accentColor() else AudColors.Hairline,
                shape = RoundedCornerShape(20.dp)
            )
            .clickable { onClick() }
            .padding(horizontal = 10.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(5.dp)
    ) {
        Box(
            modifier = Modifier
                .size(10.dp)
                .clip(CircleShape)
                .background(
                    Brush.linearGradient(
                        listOf(theme.bassColor(), theme.midColor(), theme.highColor())
                    )
                )
        )
        Text(
            text = theme.name,
            fontFamily = FontFamily.Monospace,
            fontSize = 9.sp,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
            color = if (selected) AudColors.PureWhite else AudColors.TextSecondary
        )
    }
}

/**
 * Centerpiece 360° Atmos Sound Lighting Halo.
 * Reacts live to Bass (deep outer amplifier glow), Mid/Vocals (orbital 3D wave arcs),
 * and High/Air (shimmering outer spatial dots).
 */
@Composable
fun AtmosHaloVisualizer(
    bassEnergy: Float,
    midEnergy: Float,
    highEnergy: Float,
    atmosPhase: Float,
    spectrum: FloatArray,
    theme: LightTheme,
    atmosEnabled: Boolean,
    masterEnabled: Boolean,
    isPlaying: Boolean,
    modifier: Modifier = Modifier
) {
    val active = masterEnabled && atmosEnabled
    val bassC = theme.bassColor()
    val midC = theme.midColor()
    val highC = theme.highColor()

    Box(modifier = modifier, contentAlignment = Alignment.Center) {
        Canvas(modifier = Modifier.matchParentSize()) {
            val cx = size.width / 2f
            val cy = size.height / 2f
            val maxR = minOf(size.width, size.height) * 0.47f

            val liveBass = if (isPlaying) bassEnergy.coerceIn(0f, 1f) else 0.14f
            val liveMid = if (isPlaying) midEnergy.coerceIn(0f, 1f) else 0.12f
            val liveHigh = if (isPlaying) highEnergy.coerceIn(0f, 1f) else 0.10f
            val degOffset = (atmosPhase * 57.2958f)

            // 1. Ambient radial amplifier backlight glow driven by live bass + mid tone
            val glowAlpha = if (active) (0.14f + liveBass * 0.34f + liveMid * 0.16f).coerceIn(0.08f, 0.56f) else 0.05f
            val dynamicCoreColor = lerp(midC, bassC, liveBass.coerceIn(0f, 1f))
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        dynamicCoreColor.copy(alpha = glowAlpha),
                        highC.copy(alpha = glowAlpha * 0.45f),
                        Color.Transparent
                    ),
                    center = Offset(cx, cy),
                    radius = maxR * (0.85f + liveBass * 0.25f)
                ),
                radius = maxR * (0.85f + liveBass * 0.25f),
                center = Offset(cx, cy)
            )

            // 2. Subtle outer reference ring
            drawCircle(
                color = AudColors.Hairline,
                radius = maxR * 0.90f,
                center = Offset(cx, cy),
                style = Stroke(width = 1.dp.toPx())
            )

            // 3. 32 radial LED tone-reactive spectrum rays around the Atmos ring
            val innerR = maxR * (0.58f + liveBass * 0.06f)
            val rayCount = spectrum.size.coerceAtMost(32)
            for (i in 0 until rayCount) {
                val frac = i / rayCount.toFloat()
                val angle = (frac * 360f - 90f) * (PI / 180.0)
                val bar = if (isPlaying) spectrum[i].coerceIn(0.04f, 1f) else 0.08f + 0.04f * sin(i * 0.6).toFloat()
                val len = maxR * (0.04f + bar * 0.28f)
                val x1 = cx + cos(angle).toFloat() * innerR
                val y1 = cy + sin(angle).toFloat() * innerR
                val x2 = cx + cos(angle).toFloat() * (innerR + len)
                val y2 = cy + sin(angle).toFloat() * (innerR + len)

                val rayColor = when {
                    !active -> AudColors.TextMuted.copy(alpha = 0.4f)
                    frac < 0.33f -> lerp(bassC, midC, frac / 0.33f)
                    frac < 0.66f -> lerp(midC, highC, (frac - 0.33f) / 0.33f)
                    else -> lerp(highC, bassC, (frac - 0.66f) / 0.34f)
                }
                drawLine(
                    color = rayColor.copy(alpha = if (active) (0.55f + bar * 0.45f) else 0.35f),
                    start = Offset(x1, y1),
                    end = Offset(x2, y2),
                    strokeWidth = 2.6.dp.toPx(),
                    cap = StrokeCap.Round
                )
            }

            // 4. Dual rotating Atmos spatial orbit arcs (represent 3D height & surround motion)
            val arcR1 = maxR * (0.76f + liveMid * 0.08f)
            val arcR2 = maxR * (0.51f + liveBass * 0.05f)
            val arcStroke = (2.0f + liveMid * 1.6f).dp.toPx()

            drawArc(
                color = if (active) midC.copy(alpha = 0.6f + liveMid * 0.4f) else AudColors.HairlineStrong,
                startAngle = degOffset,
                sweepAngle = 110f + liveMid * 40f,
                useCenter = false,
                topLeft = Offset(cx - arcR1, cy - arcR1),
                size = Size(arcR1 * 2f, arcR1 * 2f),
                style = Stroke(width = arcStroke, cap = StrokeCap.Round)
            )
            drawArc(
                color = if (active) highC.copy(alpha = 0.55f + liveHigh * 0.45f) else AudColors.HairlineStrong,
                startAngle = degOffset + 180f,
                sweepAngle = 100f + liveHigh * 45f,
                useCenter = false,
                topLeft = Offset(cx - arcR1, cy - arcR1),
                size = Size(arcR1 * 2f, arcR1 * 2f),
                style = Stroke(width = arcStroke, cap = StrokeCap.Round)
            )

            // Inner bass pulse ring
            drawCircle(
                color = if (active) bassC.copy(alpha = 0.45f + liveBass * 0.55f) else AudColors.HairlineStrong,
                radius = arcR2,
                center = Offset(cx, cy),
                style = Stroke(width = (1.5f + liveBass * 2.2f).dp.toPx())
            )

            // 5. High-frequency spatial spark orbs orbiting the ring
            if (active && (liveHigh > 0.08f || !isPlaying)) {
                for (k in 0 until 4) {
                    val orbAngle = (degOffset * 1.8f + k * 90f) * (PI / 180.0)
                    val ox = cx + cos(orbAngle).toFloat() * (maxR * 0.90f)
                    val oy = cy + sin(orbAngle).toFloat() * (maxR * 0.90f)
                    drawCircle(
                        color = highC.copy(alpha = (0.35f + liveHigh * 0.65f).coerceIn(0f, 1f)),
                        radius = (2.5f + liveHigh * 3.0f).dp.toPx(),
                        center = Offset(ox, oy)
                    )
                }
            }
        }

        // Center amplifier badge
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = if (!masterEnabled) "BYPASS" else if (atmosEnabled) "ATMOS" else "STEREO",
                fontFamily = FontFamily.Monospace,
                fontSize = 11.sp,
                fontWeight = FontWeight.Black,
                letterSpacing = 1.6.sp,
                color = if (active) theme.accentColor() else AudColors.PureWhite
            )
            Text(
                text = if (isPlaying && active) "360° LIVE" else if (active) "3D READY" else "FLAT",
                fontFamily = FontFamily.Monospace,
                fontSize = 8.sp,
                letterSpacing = 1.sp,
                color = AudColors.TextSecondary
            )
        }
    }
}

@Composable
fun ToneLightingStrip(
    bassEnergy: Float,
    midEnergy: Float,
    highEnergy: Float,
    theme: LightTheme,
    enabled: Boolean,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        ToneLedMeter("SUB", bassEnergy, if (enabled) theme.bassColor() else AudColors.TextMuted, Modifier.weight(1f))
        ToneLedMeter("MID", midEnergy, if (enabled) theme.midColor() else AudColors.TextMuted, Modifier.weight(1f))
        ToneLedMeter("AIR", highEnergy, if (enabled) theme.highColor() else AudColors.TextMuted, Modifier.weight(1f))
    }
}

@Composable
private fun ToneLedMeter(label: String, level: Float, color: Color, modifier: Modifier = Modifier) {
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(label, fontFamily = FontFamily.Monospace, fontSize = 8.5.sp, color = AudColors.TextMuted)
            Text("${(level * 100).toInt()}%", fontFamily = FontFamily.Monospace, fontSize = 8.5.sp, color = color)
        }
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(5.dp)
                .clip(RoundedCornerShape(3.dp))
                .background(AudColors.Hairline)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxHeight()
                    .fillMaxWidth(level.coerceIn(0.03f, 1f))
                    .clip(RoundedCornerShape(3.dp))
                    .background(color)
            )
        }
    }
}

@Composable
fun PrecisionSlider(
    title: String,
    subtitle: String? = null,
    valueText: String,
    value: Float,
    valueRange: ClosedFloatingPointRange<Float> = 0f..1f,
    accentColor: Color = AudColors.PureWhite,
    onValueChange: (Float) -> Unit,
    modifier: Modifier = Modifier
) {
    val fraction = ((value - valueRange.start) / (valueRange.endInclusive - valueRange.start))
        .coerceIn(0f, 1f)

    Column(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = AudColors.PureWhite
                )
                if (subtitle != null) {
                    Text(
                        text = subtitle,
                        fontSize = 11.sp,
                        color = AudColors.TextMuted
                    )
                }
            }
            Text(
                text = valueText,
                fontFamily = FontFamily.Monospace,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                color = accentColor
            )
        }
        Spacer(modifier = Modifier.height(8.dp))
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(26.dp)
                .pointerInput(valueRange) {
                    detectTapGestures { offset ->
                        val frac = (offset.x / size.width).coerceIn(0f, 1f)
                        onValueChange(valueRange.start + frac * (valueRange.endInclusive - valueRange.start))
                    }
                }
                .pointerInput(valueRange) {
                    detectDragGestures { change, _ ->
                        change.consume()
                        val frac = (change.position.x / size.width).coerceIn(0f, 1f)
                        onValueChange(valueRange.start + frac * (valueRange.endInclusive - valueRange.start))
                    }
                }
        ) {
            val cy = size.height / 2f
            val trackH = 3.5.dp.toPx()
            val ticks = 12
            for (i in 0..ticks) {
                val tx = (size.width / ticks) * i
                drawLine(
                    color = AudColors.Hairline,
                    start = Offset(tx, cy - 7.dp.toPx()),
                    end = Offset(tx, cy + 7.dp.toPx()),
                    strokeWidth = 1.dp.toPx()
                )
            }
            drawRoundRect(
                color = AudColors.HairlineStrong,
                topLeft = Offset(0f, cy - trackH / 2f),
                size = Size(size.width, trackH),
                cornerRadius = CornerRadius(trackH, trackH)
            )
            val thumbX = fraction * size.width
            drawRoundRect(
                color = accentColor,
                topLeft = Offset(0f, cy - trackH / 2f),
                size = Size(thumbX, trackH),
                cornerRadius = CornerRadius(trackH, trackH)
            )
            val cx = thumbX.coerceIn(9.dp.toPx(), size.width - 9.dp.toPx())
            drawCircle(color = accentColor.copy(alpha = 0.25f), radius = 12.dp.toPx(), center = Offset(cx, cy))
            drawCircle(color = AudColors.VoidBlack, radius = 8.5.dp.toPx(), center = Offset(cx, cy))
            drawCircle(color = accentColor, radius = 6.5.dp.toPx(), center = Offset(cx, cy))
            drawCircle(color = AudColors.VoidBlack, radius = 2.dp.toPx(), center = Offset(cx, cy))
        }
    }
}

@Composable
fun SpectrumAnalyzerCanvas(
    bands: FloatArray,
    masterEnabled: Boolean,
    isPlaying: Boolean,
    theme: LightTheme,
    lightingEnabled: Boolean = true,
    modifier: Modifier = Modifier
) {
    val bassC = theme.bassColor()
    val midC = theme.midColor()
    val highC = theme.highColor()

    Canvas(modifier = modifier) {
        val barCount = bands.size.coerceAtLeast(1)
        val gap = 3.dp.toPx()
        val totalGap = gap * (barCount - 1)
        val barW = ((size.width - totalGap) / barCount).coerceAtLeast(2f)

        for (i in 1..3) {
            val y = size.height * i / 4f
            drawLine(
                color = AudColors.Hairline.copy(alpha = 0.55f),
                start = Offset(0f, y),
                end = Offset(size.width, y),
                strokeWidth = 0.8.dp.toPx(),
                pathEffect = PathEffect.dashPathEffect(floatArrayOf(6f, 8f))
            )
        }

        for (i in 0 until barCount) {
            val raw = if (isPlaying) bands[i] else 0.06f + 0.04f * sin(i * 0.45).toFloat()
            val clamped = raw.coerceIn(0.03f, 1f)
            val h = clamped * size.height
            val x = i * (barW + gap)
            val y = size.height - h
            val frac = i / (barCount - 1).coerceAtLeast(1).toFloat()

            val barColor = when {
                !masterEnabled -> AudColors.TextMuted.copy(alpha = 0.5f)
                !lightingEnabled -> AudColors.PureWhite.copy(alpha = 0.85f)
                frac < 0.45f -> lerp(bassC, midC, frac / 0.45f)
                else -> lerp(midC, highC, (frac - 0.45f) / 0.55f)
            }

            // Soft amplifier glow behind loud bars
            if (isPlaying && masterEnabled && lightingEnabled && clamped > 0.35f) {
                drawRoundRect(
                    color = barColor.copy(alpha = 0.22f),
                    topLeft = Offset(x - 1.5.dp.toPx(), y - 2.dp.toPx()),
                    size = Size(barW + 3.dp.toPx(), h + 2.dp.toPx()),
                    cornerRadius = CornerRadius(3.dp.toPx(), 3.dp.toPx())
                )
            }

            drawRoundRect(
                color = barColor,
                topLeft = Offset(x, y),
                size = Size(barW, h),
                cornerRadius = CornerRadius(2.dp.toPx(), 2.dp.toPx())
            )
            if (isPlaying && masterEnabled && h > 4f) {
                drawRect(
                    color = AudColors.PureWhite,
                    topLeft = Offset(x, (y - 3.dp.toPx()).coerceAtLeast(0f)),
                    size = Size(barW, 1.5.dp.toPx())
                )
            }
        }
    }
}

@Composable
fun StereoFieldRadar(
    stereoWidth: Float,
    sideEnergy: Float,
    correlation: Float,
    masterEnabled: Boolean,
    accentColor: Color = AudColors.PureWhite,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        val cx = size.width / 2f
        val cy = size.height * 0.86f
        val maxR = minOf(size.width / 2f, size.height * 0.82f) * 0.94f

        listOf(0.35f, 0.68f, 1.0f).forEach { scale ->
            drawArc(
                color = AudColors.Hairline,
                startAngle = 180f,
                sweepAngle = 180f,
                useCenter = false,
                topLeft = Offset(cx - maxR * scale, cy - maxR * scale),
                size = Size(maxR * 2 * scale, maxR * 2 * scale),
                style = Stroke(width = 1.dp.toPx())
            )
        }

        drawLine(AudColors.Hairline, Offset(cx, cy), Offset(cx, cy - maxR), 1.dp.toPx())
        drawLine(AudColors.Hairline, Offset(cx - maxR, cy), Offset(cx + maxR, cy), 1.dp.toPx())

        val halfSpreadDeg = if (masterEnabled) {
            (34f + (stereoWidth - 0.5f) * 36f + sideEnergy * 24f).coerceIn(22f, 86f)
        } else 34f
        val radius = maxR * (if (masterEnabled) (0.74f + sideEnergy * 0.24f).coerceIn(0.45f, 0.98f) else 0.52f)
        val fanColor = if (masterEnabled) accentColor else AudColors.TextMuted

        val path = Path().apply {
            moveTo(cx, cy)
            val steps = 20
            for (i in 0..steps) {
                val deg = -90f - halfSpreadDeg + (halfSpreadDeg * 2f) * (i / steps.toFloat())
                val rad = deg * (PI / 180.0)
                lineTo(cx + cos(rad).toFloat() * radius, cy + sin(rad).toFloat() * radius)
            }
            close()
        }
        drawPath(path, color = fanColor.copy(alpha = 0.20f))
        drawPath(path, color = fanColor.copy(alpha = 0.90f), style = Stroke(width = 1.8.dp.toPx()))

        drawCircle(AudColors.PureWhite, radius = 3.dp.toPx(), center = Offset(cx, cy))
        val corrOffset = (1f - correlation.coerceIn(-1f, 1f)) * 0.45f
        val dotY = cy - radius * (0.62f + corrOffset * 0.22f)
        drawCircle(fanColor, radius = 3.dp.toPx(), center = Offset(cx, dotY))
    }
}

@Composable
fun EqCurveCanvas(
    combinedBandsDb: FloatArray,
    userBandsDb: List<Float>,
    masterEnabled: Boolean,
    accentColor: Color = AudColors.PureWhite,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        val padX = 12.dp.toPx()
        val padY = 12.dp.toPx()
        val w = size.width - padX * 2
        val h = size.height - padY * 2
        val midY = padY + h / 2f

        drawLine(AudColors.HairlineStrong, Offset(padX, midY), Offset(padX + w, midY), 1.dp.toPx())
        listOf(0.25f, 0.75f).forEach { frac ->
            val y = padY + h * frac
            drawLine(
                color = AudColors.Hairline,
                start = Offset(padX, y),
                end = Offset(padX + w, y),
                strokeWidth = 0.8.dp.toPx(),
                pathEffect = PathEffect.dashPathEffect(floatArrayOf(5f, 6f))
            )
        }

        fun pointFor(i: Int, db: Float): Offset {
            val x = padX + w * (i / 9f)
            val norm = (12f - db.coerceIn(-12f, 12f)) / 24f
            return Offset(x, padY + h * norm)
        }

        val userPath = Path()
        for (i in 0 until 10) {
            val p = pointFor(i, userBandsDb.getOrElse(i) { 0f })
            if (i == 0) userPath.moveTo(p.x, p.y)
            else {
                val prev = pointFor(i - 1, userBandsDb.getOrElse(i - 1) { 0f })
                val cx = (prev.x + p.x) / 2f
                userPath.cubicTo(cx, prev.y, cx, p.y, p.x, p.y)
            }
        }
        drawPath(
            path = userPath,
            color = AudColors.TextMuted.copy(alpha = 0.55f),
            style = Stroke(width = 1.dp.toPx(), pathEffect = PathEffect.dashPathEffect(floatArrayOf(4f, 4f)))
        )

        val combPath = Path()
        val fillPath = Path()
        for (i in 0 until 10) {
            val p = pointFor(i, combinedBandsDb.getOrElse(i) { 0f })
            if (i == 0) {
                combPath.moveTo(p.x, p.y)
                fillPath.moveTo(p.x, midY)
                fillPath.lineTo(p.x, p.y)
            } else {
                val prev = pointFor(i - 1, combinedBandsDb.getOrElse(i - 1) { 0f })
                val cx = (prev.x + p.x) / 2f
                combPath.cubicTo(cx, prev.y, cx, p.y, p.x, p.y)
                fillPath.cubicTo(cx, prev.y, cx, p.y, p.x, p.y)
            }
        }
        fillPath.lineTo(padX + w, midY)
        fillPath.close()

        val lineColor = if (masterEnabled) accentColor else AudColors.TextMuted
        drawPath(fillPath, color = lineColor.copy(alpha = 0.16f))
        drawPath(combPath, color = lineColor, style = Stroke(width = 2.2.dp.toPx(), cap = StrokeCap.Round))

        for (i in 0 until 10) {
            val p = pointFor(i, combinedBandsDb.getOrElse(i) { 0f })
            drawCircle(AudColors.VoidBlack, radius = 4.dp.toPx(), center = p)
            drawCircle(lineColor, radius = 2.5.dp.toPx(), center = p)
        }
    }
}

@Composable
fun VerticalEqFader(
    freqLabel: String,
    gainDb: Float,
    accentColor: Color = AudColors.PureWhite,
    onGainChange: (Float) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier, horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = String.format("%+.0f", gainDb),
            fontFamily = FontFamily.Monospace,
            fontSize = 9.sp,
            color = if (gainDb != 0f) accentColor else AudColors.TextMuted
        )
        Spacer(modifier = Modifier.height(6.dp))
        Canvas(
            modifier = Modifier
                .width(26.dp)
                .height(172.dp)
                .pointerInput(Unit) {
                    detectTapGestures { offset ->
                        val frac = 1f - (offset.y / size.height).coerceIn(0f, 1f)
                        onGainChange((frac * 18f - 9f).coerceIn(-9f, 9f))
                    }
                }
                .pointerInput(Unit) {
                    detectDragGestures { change, _ ->
                        change.consume()
                        val frac = 1f - (change.position.y / size.height).coerceIn(0f, 1f)
                        onGainChange((frac * 18f - 9f).coerceIn(-9f, 9f))
                    }
                }
        ) {
            val cx = size.width / 2f
            val midY = size.height / 2f
            val norm = (9f - gainDb.coerceIn(-9f, 9f)) / 18f
            val thumbY = norm * size.height

            drawLine(AudColors.Hairline, Offset(cx, 0f), Offset(cx, size.height), 3.dp.toPx(), StrokeCap.Round)
            drawLine(AudColors.HairlineStrong, Offset(cx - 7.dp.toPx(), midY), Offset(cx + 7.dp.toPx(), midY), 1.dp.toPx())
            drawLine(accentColor, Offset(cx, midY), Offset(cx, thumbY), 3.dp.toPx(), StrokeCap.Round)
            val ty = thumbY.coerceIn(5.dp.toPx(), size.height - 5.dp.toPx())
            drawRoundRect(
                color = accentColor,
                topLeft = Offset(cx - 8.dp.toPx(), ty - 4.dp.toPx()),
                size = Size(16.dp.toPx(), 8.dp.toPx()),
                cornerRadius = CornerRadius(2.dp.toPx(), 2.dp.toPx())
            )
            drawLine(AudColors.VoidBlack, Offset(cx - 5.dp.toPx(), ty), Offset(cx + 5.dp.toPx(), ty), 1.dp.toPx())
        }
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = freqLabel,
            fontFamily = FontFamily.Monospace,
            fontSize = 9.sp,
            fontWeight = FontWeight.Bold,
            color = AudColors.TextSecondary
        )
    }
}

@Composable
fun VuMeterBar(
    level: Float,
    label: String,
    startColor: Color = AudColors.PureWhite,
    endColor: Color = AudColors.PureWhite,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text(label, fontFamily = FontFamily.Monospace, fontSize = 9.sp, color = AudColors.TextMuted)
        Box(
            modifier = Modifier
                .weight(1f)
                .height(5.dp)
                .clip(RoundedCornerShape(3.dp))
                .background(AudColors.Hairline)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxHeight()
                    .fillMaxWidth(level.coerceIn(0f, 1f))
                    .clip(RoundedCornerShape(3.dp))
                    .background(Brush.horizontalGradient(listOf(startColor, endColor)))
            )
        }
    }
}
