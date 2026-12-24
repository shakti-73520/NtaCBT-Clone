package com.memoneet.qbank.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

object MemoColors {
    val DeepNavyBg = Color(0xFF070E1A)
    val SurfaceDark = Color(0xFF0F1929)
    val SurfaceElevated = Color(0xFF152238)
    val SurfaceDropdown = Color(0xFF101C2E)
    val GoldBorder = Color(0xFFD4A024)
    val MutedBorder = Color(0xFF2B3D5B)
    val PrimaryBlue = Color(0xFF1D7AFC)
    val PrimaryBlueLight = Color(0xFF38BDF8)
    val AccentGreen = Color(0xFF22C55E)
    val AccentPurple = Color(0xFF9333EA)
    val AccentAmber = Color(0xFFF59E0B)
    val AccentPink = Color(0xFFEC4899)
    val TextPrimary = Color(0xFFF8FAFC)
    val TextSecondary = Color(0xFF94A3B8)
    val ErrorRed = Color(0xFFEF4444)
}

private val DarkScheme = darkColorScheme(
    primary = MemoColors.PrimaryBlue,
    secondary = MemoColors.AccentPurple,
    tertiary = MemoColors.AccentGreen,
    background = MemoColors.DeepNavyBg,
    surface = MemoColors.SurfaceDark,
    surfaceVariant = MemoColors.SurfaceElevated,
    onPrimary = Color.White,
    onBackground = MemoColors.TextPrimary,
    onSurface = MemoColors.TextPrimary,
    outline = MemoColors.MutedBorder,
    error = MemoColors.ErrorRed
)

@Composable
fun MemoNeetTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = DarkScheme,
        content = content
    )
}
