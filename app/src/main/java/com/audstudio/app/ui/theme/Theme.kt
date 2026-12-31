package com.audstudio.app.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

object AudColors {
    val VoidBlack = Color(0xFF050505)
    val SurfaceCard = Color(0xFF0F0F0F)
    val SurfaceElevated = Color(0xFF171717)
    val Hairline = Color(0xFF282828)
    val HairlineStrong = Color(0xFF4A4A4A)
    val PureWhite = Color(0xFFFFFFFF)
    val OffWhite = Color(0xFFE5E5E5)
    val TextSecondary = Color(0xFFA0A0A0)
    val TextMuted = Color(0xFF6B6B6B)
}

private val MonoColorScheme = darkColorScheme(
    primary = AudColors.PureWhite,
    onPrimary = AudColors.VoidBlack,
    secondary = AudColors.OffWhite,
    onSecondary = AudColors.VoidBlack,
    tertiary = AudColors.TextSecondary,
    background = AudColors.VoidBlack,
    onBackground = AudColors.PureWhite,
    surface = AudColors.SurfaceCard,
    onSurface = AudColors.PureWhite,
    surfaceVariant = AudColors.SurfaceElevated,
    onSurfaceVariant = AudColors.TextSecondary,
    outline = AudColors.Hairline,
    outlineVariant = AudColors.HairlineStrong,
    error = AudColors.PureWhite,
    onError = AudColors.VoidBlack
)

private val AudTypography = Typography(
    headlineLarge = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Black,
        fontSize = 28.sp,
        letterSpacing = (-0.8).sp,
        color = AudColors.PureWhite
    ),
    headlineMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Bold,
        fontSize = 20.sp,
        letterSpacing = (-0.4).sp,
        color = AudColors.PureWhite
    ),
    titleMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.SemiBold,
        fontSize = 14.sp,
        letterSpacing = 0.2.sp,
        color = AudColors.PureWhite
    ),
    labelMedium = TextStyle(
        fontFamily = FontFamily.Monospace,
        fontWeight = FontWeight.Medium,
        fontSize = 11.sp,
        letterSpacing = 1.0.sp,
        color = AudColors.TextSecondary
    ),
    labelSmall = TextStyle(
        fontFamily = FontFamily.Monospace,
        fontWeight = FontWeight.Medium,
        fontSize = 10.sp,
        letterSpacing = 0.8.sp,
        color = AudColors.TextMuted
    ),
    bodyMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Normal,
        fontSize = 13.sp,
        lineHeight = 18.sp,
        color = AudColors.TextSecondary
    )
)

@Composable
fun AudStudioTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = MonoColorScheme,
        typography = AudTypography,
        content = content
    )
}
