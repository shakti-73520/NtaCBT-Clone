package com.memoneet.qbank.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.unit.dp

@Composable
fun DecorativeScreenBackground(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier.fillMaxSize()) {
        val w = size.width
        val h = size.height

        // Top-right large pastel lavender-blue wave/blob
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(Color(0xFFDCE6FF), Color(0xFFEAEFFF), Color.Transparent),
                center = Offset(w * 0.88f, h * 0.04f),
                radius = w * 0.45f
            ),
            radius = w * 0.45f,
            center = Offset(w * 0.88f, h * 0.04f)
        )

        // Bottom-left overlapping pastel blue blobs
        drawCircle(
            color = Color(0xFFDCE8FF).copy(alpha = 0.75f),
            radius = w * 0.22f,
            center = Offset(w * 0.04f, h * 0.98f)
        )
        drawCircle(
            color = Color(0xFF7EB0FF).copy(alpha = 0.55f),
            radius = w * 0.045f,
            center = Offset(w * 0.09f, h * 0.94f)
        )

        // Bottom-right purple/lavender circular shapes
        drawCircle(
            color = Color(0xFFE4DCFF).copy(alpha = 0.75f),
            radius = w * 0.20f,
            center = Offset(w * 0.94f, h * 0.98f)
        )
        drawCircle(
            color = Color(0xFFC5B3FF).copy(alpha = 0.55f),
            radius = w * 0.12f,
            center = Offset(w * 0.96f, h * 0.99f)
        )
        drawCircle(
            color = Color(0xFFD0C4FA).copy(alpha = 0.65f),
            radius = w * 0.02f,
            center = Offset(w * 0.96f, h * 0.90f)
        )
    }
}

@Composable
fun SparkleAccent(
    flipHorizontal: Boolean = false,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier.size(28.dp)) {
        val dir = if (flipHorizontal) -1f else 1f
        val cx = if (flipHorizontal) size.width * 0.2f else size.width * 0.8f
        val cy = size.height * 0.5f
        val color = Color(0xFFF59E0B)

        val angles = listOf(-35f, 0f, 35f)
        for (deg in angles) {
            rotate(degrees = deg * dir, pivot = Offset(cx, cy)) {
                drawLine(
                    color = color,
                    start = Offset(cx - 12f * dir, cy),
                    end = Offset(cx - 26f * dir, cy),
                    strokeWidth = 4.5f,
                    cap = StrokeCap.Round
                )
            }
        }
    }
}

@Composable
fun HeaderClipboardIllustration(modifier: Modifier = Modifier) {
    Box(modifier = modifier.size(width = 110.dp, height = 64.dp)) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height

            // Soft shadow under clipboard
            drawOval(
                color = Color(0x223B5BDB),
                topLeft = Offset(w * 0.22f, h * 0.78f),
                size = Size(w * 0.50f, h * 0.18f)
            )

            // Tilted 3D blue clipboard
            rotate(degrees = -8f, pivot = Offset(w * 0.45f, h * 0.48f)) {
                // Clipboard body
                drawRoundRect(
                    brush = Brush.linearGradient(
                        listOf(Color(0xFF4C95FF), Color(0xFF2563EB))
                    ),
                    topLeft = Offset(w * 0.24f, h * 0.14f),
                    size = Size(w * 0.42f, h * 0.72f),
                    cornerRadius = CornerRadius(12f, 12f)
                )
                // Inner white paper
                drawRoundRect(
                    color = Color.White,
                    topLeft = Offset(w * 0.28f, h * 0.22f),
                    size = Size(w * 0.34f, h * 0.56f),
                    cornerRadius = CornerRadius(8f, 8f)
                )
                // Top clip
                drawRoundRect(
                    color = Color(0xFF1D4ED8),
                    topLeft = Offset(w * 0.38f, h * 0.08f),
                    size = Size(w * 0.14f, h * 0.12f),
                    cornerRadius = CornerRadius(6f, 6f)
                )
                // Checklist lines
                drawLine(
                    color = Color(0xFF93C5FD),
                    start = Offset(w * 0.42f, h * 0.38f),
                    end = Offset(w * 0.57f, h * 0.38f),
                    strokeWidth = 4f,
                    cap = StrokeCap.Round
                )
                drawLine(
                    color = Color(0xFF93C5FD),
                    start = Offset(w * 0.42f, h * 0.56f),
                    end = Offset(w * 0.57f, h * 0.56f),
                    strokeWidth = 4f,
                    cap = StrokeCap.Round
                )
                // Checkmarks
                val checkPath1 = Path().apply {
                    moveTo(w * 0.32f, h * 0.38f)
                    lineTo(w * 0.35f, h * 0.42f)
                    lineTo(w * 0.39f, h * 0.34f)
                }
                drawPath(checkPath1, color = Color(0xFF2563EB), style = Stroke(width = 3.5f, cap = StrokeCap.Round))
            }

            // Floating blue '+' shape on the right
            rotate(degrees = 18f, pivot = Offset(w * 0.80f, h * 0.36f)) {
                drawRoundRect(
                    color = Color(0xFF60A5FA),
                    topLeft = Offset(w * 0.77f, h * 0.22f),
                    size = Size(w * 0.06f, h * 0.28f),
                    cornerRadius = CornerRadius(6f, 6f)
                )
                drawRoundRect(
                    color = Color(0xFF60A5FA),
                    topLeft = Offset(w * 0.70f, h * 0.32f),
                    size = Size(w * 0.20f, h * 0.08f),
                    cornerRadius = CornerRadius(6f, 6f)
                )
            }
        }
    }
}
