package com.memoneet.qbank.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

object MemoColors {
    val LavenderBg = Color(0xFFF3F5FD)
    val CardWhite = Color(0xFFFFFFFF)
    val SoftTintBg = Color(0xFFEEF3FB)
    val PillBg = Color(0xFFEEF2FF)
    val DividerLight = Color(0xFFE8ECF7)
    val ShadowTint = Color(0x223B5BDB)

    val PrimaryBlue = Color(0xFF1D6FF2)
    val PrimaryBlueDark = Color(0xFF1356F0)
    val PrimaryBlueLight = Color(0xFF2B7FFF)

    val AccentGreen = Color(0xFF16A34A)
    val AccentPurple = Color(0xFF9333EA)
    val AccentAmber = Color(0xFFF59E0B)
    val AccentPink = Color(0xFFEC4899)

    val TintBlue = Color(0xFFE8F1FF)
    val TintAmber = Color(0xFFFFF4E0)
    val TintPurple = Color(0xFFF3E8FF)
    val TintGreen = Color(0xFFE6F9EE)
    val TintPink = Color(0xFFFCE7F3)

    val TextPrimary = Color(0xFF111827)
    val TextSecondary = Color(0xFF6B7280)
    val ErrorRed = Color(0xFFDC2626)
}

private val LightScheme = lightColorScheme(
    primary = MemoColors.PrimaryBlue,
    secondary = MemoColors.AccentPurple,
    tertiary = MemoColors.AccentGreen,
    background = MemoColors.LavenderBg,
    surface = MemoColors.CardWhite,
    surfaceVariant = MemoColors.SoftTintBg,
    onPrimary = Color.White,
    onBackground = MemoColors.TextPrimary,
    onSurface = MemoColors.TextPrimary,
    outline = MemoColors.DividerLight,
    error = MemoColors.ErrorRed
)

@Composable
fun MemoNeetTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = LightScheme,
        content = content
    )
}
