package com.memoneet.qbank.ui.screens.cbt

import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color

/**
 * Curated premium design tokens strictly for the dedicated post-submit
 * Analysis & Solutions experience (distinct from the authentic NTA exam UI).
 */
object ResultColors {
    val HeaderStart = Color(0xFF0A192F)
    val HeaderMid = Color(0xFF132D5E)
    val HeaderEnd = Color(0xFF1D4ED8)

    val BackdropTop = Color(0xFFEEF2FF)
    val BackdropMid = Color(0xFFF8FAFC)
    val BackdropBottom = Color(0xFFEFF6FF)

    val SurfaceWhite = Color(0xFFFFFFFF)
    val TextPrimary = Color(0xFF0F172A)
    val TextSecondary = Color(0xFF475569)
    val TextMuted = Color(0xFF64748B)
    val Divider = Color(0xFFE2E8F0)

    // Correct (Emerald)
    val CorrectAccent = Color(0xFF059669)
    val CorrectBg = Color(0xFFECFDF5)
    val CorrectBorder = Color(0xFF6EE7B7)
    val CorrectBadge = Color(0xFFD1FAE5)

    // Wrong (Crimson)
    val WrongAccent = Color(0xFFDC2626)
    val WrongBg = Color(0xFFFEF2F2)
    val WrongBorder = Color(0xFFFCA5A5)
    val WrongBadge = Color(0xFFFEE2E2)

    // Skipped / Not Answered (Amber)
    val SkippedAccent = Color(0xFFD97706)
    val SkippedBg = Color(0xFFFFFBEB)
    val SkippedBorder = Color(0xFFFCD34D)
    val SkippedBadge = Color(0xFFFEF3C7)

    // Marked for Review (Royal Violet)
    val MarkedAccent = Color(0xFF7C3AED)
    val MarkedBg = Color(0xFFF5F3FF)
    val MarkedBorder = Color(0xFFC4B5FD)
    val MarkedBadge = Color(0xFFEDE9FE)

    // Not Visited (Cool Slate)
    val NotVisitedAccent = Color(0xFF475569)
    val NotVisitedBg = Color(0xFFF1F5F9)
    val NotVisitedBorder = Color(0xFFCBD5E1)
    val NotVisitedBadge = Color(0xFFE2E8F0)

    // Solution Box
    val SolutionBg = Color(0xFFF0F9FF)
    val SolutionBorder = Color(0xFFBAE6FD)
    val SolutionAccent = Color(0xFF0284C7)

    val HeroGradient = Brush.linearGradient(
        colors = listOf(Color(0xFF0F172A), Color(0xFF1E3A8A), Color(0xFF2563EB))
    )
    val HeaderGradient = Brush.horizontalGradient(
        colors = listOf(HeaderStart, HeaderMid, HeaderEnd)
    )
    val BackdropGradient = Brush.verticalGradient(
        colors = listOf(BackdropTop, BackdropMid, BackdropBottom)
    )
}
