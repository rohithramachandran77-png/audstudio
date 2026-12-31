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
import androidx.compose.foundation.layout.fillMaxSize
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.audstudio.app.ui.theme.AudColors
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun StudioCard(
    modifier: Modifier = Modifier,
    highlighted: Boolean = false,
    padding: Dp = 14.dp,
    content: @Composable ColumnScope.() -> Unit
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(if (highlighted) AudColors.SurfaceElevated else AudColors.SurfaceCard)
            .border(
                width = 1.dp,
                color = if (highlighted) AudColors.PureWhite.copy(alpha = 0.7f) else AudColors.Hairline,
                shape = RoundedCornerShape(14.dp)
            )
            .padding(padding),
        content = content
    )
}

@Composable
fun SectionLabel(
    title: String,
    trailing: String? = null,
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
                color = AudColors.PureWhite
            )
        }
    }
}

@Composable
fun HardwareToggle(
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    labelOn: String = "ON",
    labelOff: String = "OFF"
) {
    Row(
        modifier = Modifier
            .clip(RoundedCornerShape(20.dp))
            .background(if (checked) AudColors.PureWhite else AudColors.SurfaceElevated)
            .border(1.dp, if (checked) AudColors.PureWhite else AudColors.HairlineStrong, RoundedCornerShape(20.dp))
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
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(10.dp))
            .background(if (selected) AudColors.PureWhite else AudColors.SurfaceCard)
            .border(
                width = 1.dp,
                color = if (selected) AudColors.PureWhite else AudColors.Hairline,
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
fun PrecisionSlider(
    title: String,
    subtitle: String? = null,
    valueText: String,
    value: Float,
    valueRange: ClosedFloatingPointRange<Float> = 0f..1f,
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
                color = AudColors.PureWhite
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
            val trackH = 3.dp.toPx()
            // Subtle hardware tick marks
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
            // Background track
            drawRoundRect(
                color = AudColors.HairlineStrong,
                topLeft = Offset(0f, cy - trackH / 2f),
                size = Size(size.width, trackH),
                cornerRadius = CornerRadius(trackH, trackH)
            )
            // Active white track
            val thumbX = fraction * size.width
            drawRoundRect(
                color = AudColors.PureWhite,
                topLeft = Offset(0f, cy - trackH / 2f),
                size = Size(thumbX, trackH),
                cornerRadius = CornerRadius(trackH, trackH)
            )
            // Crisp hardware thumb
            drawCircle(
                color = AudColors.VoidBlack,
                radius = 9.dp.toPx(),
                center = Offset(thumbX.coerceIn(9.dp.toPx(), size.width - 9.dp.toPx()), cy)
            )
            drawCircle(
                color = AudColors.PureWhite,
                radius = 7.dp.toPx(),
                center = Offset(thumbX.coerceIn(9.dp.toPx(), size.width - 9.dp.toPx()), cy)
            )
            drawCircle(
                color = AudColors.VoidBlack,
                radius = 2.dp.toPx(),
                center = Offset(thumbX.coerceIn(9.dp.toPx(), size.width - 9.dp.toPx()), cy)
            )
        }
    }
}

@Composable
fun SpectrumAnalyzerCanvas(
    bands: FloatArray,
    masterEnabled: Boolean,
    isPlaying: Boolean,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        val barCount = bands.size.coerceAtLeast(1)
        val gap = 3.dp.toPx()
        val totalGap = gap * (barCount - 1)
        val barW = ((size.width - totalGap) / barCount).coerceAtLeast(2f)

        // Horizontal reference grid
        for (i in 1..3) {
            val y = size.height * i / 4f
            drawLine(
                color = AudColors.Hairline.copy(alpha = 0.6f),
                start = Offset(0f, y),
                end = Offset(size.width, y),
                strokeWidth = 0.8.dp.toPx(),
                pathEffect = PathEffect.dashPathEffect(floatArrayOf(6f, 8f))
            )
        }

        for (i in 0 until barCount) {
            val raw = if (isPlaying) bands[i] else 0.05f + 0.03f * sin(i * 0.45).toFloat()
            val clamped = raw.coerceIn(0.03f, 1f)
            val h = clamped * size.height
            val x = i * (barW + gap)
            val y = size.height - h

            val color = when {
                !masterEnabled -> AudColors.TextMuted.copy(alpha = 0.55f)
                i >= 22 -> AudColors.PureWhite // Highlight high/air micro-detail region
                else -> AudColors.PureWhite.copy(alpha = 0.85f)
            }

            // Segmented crisp studio bar blocks
            drawRoundRect(
                color = color,
                topLeft = Offset(x, y),
                size = Size(barW, h),
                cornerRadius = CornerRadius(2.dp.toPx(), 2.dp.toPx())
            )
            // Peak cap line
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
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        val cx = size.width / 2f
        val cy = size.height * 0.86f
        val maxR = minOf(size.width / 2f, size.height * 0.82f) * 0.94f

        // Concentric studio arcs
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

        // L / C / R axis hairlines
        drawLine(AudColors.Hairline, Offset(cx, cy), Offset(cx, cy - maxR), 1.dp.toPx())
        drawLine(AudColors.Hairline, Offset(cx - maxR, cy), Offset(cx + maxR, cy), 1.dp.toPx())

        // Soundstage fan showing active stereo width + side reveal energy
        val halfSpreadDeg = if (masterEnabled) {
            (32f + (stereoWidth - 0.5f) * 34f + sideEnergy * 24f).coerceIn(20f, 86f)
        } else {
            34f
        }
        val radius = maxR * (if (masterEnabled) (0.72f + sideEnergy * 0.25f).coerceIn(0.45f, 0.98f) else 0.52f)
        val fanColor = if (masterEnabled) AudColors.PureWhite else AudColors.TextMuted

        val path = Path().apply {
            moveTo(cx, cy)
            val steps = 20
            for (i in 0..steps) {
                val deg = -90f - halfSpreadDeg + (halfSpreadDeg * 2f) * (i / steps.toFloat())
                val rad = deg * (PI / 180.0)
                val x = cx + cos(rad).toFloat() * radius
                val y = cy + sin(rad).toFloat() * radius
                lineTo(x, y)
            }
            close()
        }
        drawPath(path, color = fanColor.copy(alpha = 0.14f))
        drawPath(path, color = fanColor.copy(alpha = 0.85f), style = Stroke(width = 1.5.dp.toPx()))

        // Center dot (anchored vocal / kick)
        drawCircle(AudColors.PureWhite, radius = 3.dp.toPx(), center = Offset(cx, cy))

        // Side correlation dot floating inside the arc
        val corrOffset = (1f - correlation.coerceIn(-1f, 1f)) * 0.45f
        val dotY = cy - radius * (0.62f + corrOffset * 0.22f)
        drawCircle(AudColors.PureWhite, radius = 2.5.dp.toPx(), center = Offset(cx, dotY))
    }
}

@Composable
fun EqCurveCanvas(
    combinedBandsDb: FloatArray,
    userBandsDb: List<Float>,
    masterEnabled: Boolean,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        val padX = 12.dp.toPx()
        val padY = 12.dp.toPx()
        val w = size.width - padX * 2
        val h = size.height - padY * 2
        val midY = padY + h / 2f

        // 0 dB center line + ±6 dB dashed lines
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

        // Helper mapping
        fun pointFor(i: Int, db: Float): Offset {
            val x = padX + w * (i / 9f)
            val norm = (12f - db.coerceIn(-12f, 12f)) / 24f
            return Offset(x, padY + h * norm)
        }

        // Subtle user-only EQ dashed outline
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
            style = Stroke(
                width = 1.dp.toPx(),
                pathEffect = PathEffect.dashPathEffect(floatArrayOf(4f, 4f))
            )
        )

        // Combined EQ curve (mode + earbud correction)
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

        val lineColor = if (masterEnabled) AudColors.PureWhite else AudColors.TextMuted
        drawPath(fillPath, color = lineColor.copy(alpha = 0.12f))
        drawPath(combPath, color = lineColor, style = Stroke(width = 2.dp.toPx(), cap = StrokeCap.Round))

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
    onGainChange: (Float) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = String.format("%+.0f", gainDb),
            fontFamily = FontFamily.Monospace,
            fontSize = 9.sp,
            color = if (gainDb != 0f) AudColors.PureWhite else AudColors.TextMuted
        )
        Spacer(modifier = Modifier.height(6.dp))
        Canvas(
            modifier = Modifier
                .width(26.dp)
                .height(172.dp)
                .pointerInput(Unit) {
                    detectTapGestures { offset ->
                        val frac = 1f - (offset.y / size.height).coerceIn(0f, 1f)
                        onGainChange((frac * 24f - 12f).coerceIn(-12f, 12f))
                    }
                }
                .pointerInput(Unit) {
                    detectDragGestures { change, _ ->
                        change.consume()
                        val frac = 1f - (change.position.y / size.height).coerceIn(0f, 1f)
                        onGainChange((frac * 24f - 12f).coerceIn(-12f, 12f))
                    }
                }
        ) {
            val cx = size.width / 2f
            val midY = size.height / 2f
            val norm = (12f - gainDb.coerceIn(-12f, 12f)) / 24f
            val thumbY = norm * size.height

            // Track
            drawLine(
                color = AudColors.Hairline,
                start = Offset(cx, 0f),
                end = Offset(cx, size.height),
                strokeWidth = 3.dp.toPx(),
                cap = StrokeCap.Round
            )
            // Center tick
            drawLine(
                color = AudColors.HairlineStrong,
                start = Offset(cx - 7.dp.toPx(), midY),
                end = Offset(cx + 7.dp.toPx(), midY),
                strokeWidth = 1.dp.toPx()
            )
            // Active fill from 0 dB center to current thumb
            drawLine(
                color = AudColors.PureWhite,
                start = Offset(cx, midY),
                end = Offset(cx, thumbY),
                strokeWidth = 3.dp.toPx(),
                cap = StrokeCap.Round
            )
            // Crisp rectangular hardware cap
            drawRoundRect(
                color = AudColors.PureWhite,
                topLeft = Offset(cx - 8.dp.toPx(), thumbY.coerceIn(5.dp.toPx(), size.height - 5.dp.toPx()) - 4.dp.toPx()),
                size = Size(16.dp.toPx(), 8.dp.toPx()),
                cornerRadius = CornerRadius(2.dp.toPx(), 2.dp.toPx())
            )
            drawLine(
                color = AudColors.VoidBlack,
                start = Offset(cx - 5.dp.toPx(), thumbY.coerceIn(5.dp.toPx(), size.height - 5.dp.toPx())),
                end = Offset(cx + 5.dp.toPx(), thumbY.coerceIn(5.dp.toPx(), size.height - 5.dp.toPx())),
                strokeWidth = 1.dp.toPx()
            )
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
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text(
            text = label,
            fontFamily = FontFamily.Monospace,
            fontSize = 9.sp,
            color = AudColors.TextMuted
        )
        Box(
            modifier = Modifier
                .weight(1f)
                .height(4.dp)
                .clip(RoundedCornerShape(2.dp))
                .background(AudColors.Hairline)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxHeight()
                    .fillMaxWidth(level.coerceIn(0f, 1f))
                    .clip(RoundedCornerShape(2.dp))
                    .background(AudColors.PureWhite)
            )
        }
    }
}
