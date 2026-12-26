package com.phonetvos.launcher.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

object TvPalette {
    val Background = Color(0xFF050811)
    val Surface = Color(0xFF111827)
    val SurfaceElevated = Color(0xFF1B2437)
    val SurfaceGlass = Color(0xCC111827)
    val SurfaceBorder = Color(0x28FFFFFF)
    val FocusRing = Color(0xFFE2EEFF)
    val FocusGlow = Color(0xFF60A5FA)
    val Accent = Color(0xFF38BDF8)
    val AccentSoft = Color(0x3338BDF8)
    val Success = Color(0xFF34D399)
    val Warning = Color(0xFFFBBF24)
    val Danger = Color(0xFFF87171)
    val TextPrimary = Color(0xFFF8FAFC)
    val TextSecondary = Color(0xFFCBD5E1)
    val TextMuted = Color(0xFF94A3B8)
}

private val TvDarkColorScheme = darkColorScheme(
    primary = TvPalette.Accent,
    onPrimary = Color(0xFF04101D),
    secondary = TvPalette.FocusGlow,
    onSecondary = Color(0xFF04101D),
    background = TvPalette.Background,
    onBackground = TvPalette.TextPrimary,
    surface = TvPalette.Surface,
    onSurface = TvPalette.TextPrimary,
    surfaceVariant = TvPalette.SurfaceElevated,
    onSurfaceVariant = TvPalette.TextSecondary,
    error = TvPalette.Danger
)

private val TvTypography = Typography(
    displayLarge = TextStyle(
        fontSize = 44.sp,
        lineHeight = 50.sp,
        fontWeight = FontWeight.SemiBold,
        letterSpacing = (-1.0).sp,
        color = TvPalette.TextPrimary
    ),
    displayMedium = TextStyle(
        fontSize = 32.sp,
        lineHeight = 38.sp,
        fontWeight = FontWeight.SemiBold,
        letterSpacing = (-0.5).sp,
        color = TvPalette.TextPrimary
    ),
    headlineMedium = TextStyle(
        fontSize = 24.sp,
        lineHeight = 30.sp,
        fontWeight = FontWeight.SemiBold,
        color = TvPalette.TextPrimary
    ),
    titleLarge = TextStyle(
        fontSize = 20.sp,
        lineHeight = 26.sp,
        fontWeight = FontWeight.Medium,
        color = TvPalette.TextPrimary
    ),
    titleMedium = TextStyle(
        fontSize = 16.sp,
        lineHeight = 22.sp,
        fontWeight = FontWeight.Medium,
        color = TvPalette.TextPrimary
    ),
    bodyLarge = TextStyle(
        fontSize = 15.sp,
        lineHeight = 22.sp,
        fontWeight = FontWeight.Normal,
        color = TvPalette.TextSecondary
    ),
    bodyMedium = TextStyle(
        fontSize = 13.sp,
        lineHeight = 18.sp,
        fontWeight = FontWeight.Normal,
        color = TvPalette.TextMuted
    ),
    labelLarge = TextStyle(
        fontSize = 14.sp,
        lineHeight = 18.sp,
        fontWeight = FontWeight.SemiBold,
        letterSpacing = 0.2.sp,
        color = TvPalette.TextPrimary
    )
)

@Composable
fun PhoneTvTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = TvDarkColorScheme,
        typography = TvTypography,
        content = content
    )
}
