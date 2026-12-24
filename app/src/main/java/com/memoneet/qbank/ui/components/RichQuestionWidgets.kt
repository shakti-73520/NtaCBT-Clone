package com.memoneet.qbank.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun DifficultyBadgePill(difficulty: String) {
    val normalized = difficulty.trim().lowercase()
    val (bg, border, fg, label) = when {
        normalized.contains("easy") || normalized == "1" -> QuadColors(
            Color(0xFFECFDF5), Color(0xFF6EE7B7), Color(0xFF047857), "Easy"
        )
        normalized.contains("hard") || normalized.contains("tough") || normalized == "3" -> QuadColors(
            Color(0xFFFFF1F2), Color(0xFFFDA4AF), Color(0xFFBE123C), "Hard"
        )
        else -> QuadColors(
            Color(0xFFFFFBEB), Color(0xFFFCD34D), Color(0xFFB45309),
            if (difficulty.isBlank()) "Medium" else difficulty.replaceFirstChar { it.uppercase() }
        )
    }
    Surface(
        color = bg,
        border = BorderStroke(1.dp, border),
        shape = RoundedCornerShape(999.dp)
    ) {
        Text(
            text = label,
            color = fg,
            fontSize = 10.5.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(horizontal = 9.dp, vertical = 3.dp)
        )
    }
}

private data class QuadColors(
    val bg: Color,
    val border: Color,
    val fg: Color,
    val label: String
)

@Composable
fun ExamYearPill(yearTag: String) {
    Surface(
        color = Color(0xFFEEF2FF),
        border = BorderStroke(1.dp, Color(0xFFC7D2FE)),
        shape = RoundedCornerShape(999.dp)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Icon(
                imageVector = Icons.Default.CalendarToday,
                contentDescription = null,
                tint = Color(0xFF4338CA),
                modifier = Modifier.size(10.dp)
            )
            Text(
                text = yearTag,
                color = Color(0xFF3730A3),
                fontSize = 10.sp,
                fontWeight = FontWeight.ExtraBold
            )
        }
    }
}

@Composable
fun ReferenceBadgePill(referenceTag: String, modifier: Modifier = Modifier) {
    Surface(
        color = Color.White,
        border = BorderStroke(1.dp, Color(0xFF7DD3FC)),
        shape = RoundedCornerShape(999.dp),
        shadowElevation = 2.dp,
        modifier = modifier
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Icon(
                imageVector = Icons.AutoMirrored.Filled.MenuBook,
                contentDescription = null,
                tint = Color(0xFF0284C7),
                modifier = Modifier.size(13.dp)
            )
            Text(
                text = referenceTag,
                color = Color(0xFF0369A1),
                fontSize = 11.sp,
                fontWeight = FontWeight.SemiBold
            )
        }
    }
}

@Composable
fun FloatingMetaPill(
    text: String,
    bg: Color,
    border: Color,
    fg: Color
) {
    Surface(
        color = bg,
        border = BorderStroke(1.dp, border),
        shape = RoundedCornerShape(999.dp)
    ) {
        Text(
            text = text,
            color = fg,
            fontSize = 10.5.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(horizontal = 9.dp, vertical = 3.dp)
        )
    }
}

@Composable
fun StructuredQuestionBody(
    parsed: ParsedQuestionContent,
    fontSize: TextUnit = 15.sp,
    lineHeight: TextUnit = 22.sp,
    textColor: Color = Color(0xFF0F172A),
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        if (parsed.leadIn.isNotBlank()) {
            RichMathText(
                content = parsed.leadIn,
                fontSize = fontSize,
                lineHeight = lineHeight,
                color = textColor,
                modifier = Modifier.fillMaxWidth()
            )
        }

        if (parsed.callouts.isNotEmpty()) {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                parsed.callouts.forEach { block ->
                    val accent = if (block.isSecondary) Color(0xFF7C3AED) else Color(0xFF2563EB)
                    val bg = if (block.isSecondary) Color(0xFFF5F3FF) else Color(0xFFEFF6FF)
                    val border = if (block.isSecondary) Color(0xFFDDD6FE) else Color(0xFFBFDBFE)
                    Surface(
                        color = bg,
                        border = BorderStroke(1.dp, border),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .drawBehind {
                                    drawRect(
                                        color = accent,
                                        topLeft = Offset.Zero,
                                        size = Size(4.dp.toPx(), size.height)
                                    )
                                }
                                .padding(start = 14.dp, end = 12.dp, top = 10.dp, bottom = 10.dp)
                        ) {
                            Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
                                Box(
                                    modifier = Modifier
                                        .background(accent, RoundedCornerShape(6.dp))
                                        .padding(horizontal = 8.dp, vertical = 2.dp)
                                ) {
                                    Text(
                                        text = block.label,
                                        color = Color.White,
                                        fontSize = 10.5.sp,
                                        fontWeight = FontWeight.ExtraBold
                                    )
                                }
                                RichMathText(
                                    content = block.body,
                                    fontSize = (fontSize.value - 0.5f).sp,
                                    lineHeight = (lineHeight.value - 1f).sp,
                                    color = textColor
                                )
                            }
                        }
                    }
                }
            }
        }

        if (parsed.trailingText.isNotBlank()) {
            RichMathText(
                content = parsed.trailingText,
                fontSize = (fontSize.value - 0.5f).sp,
                lineHeight = (lineHeight.value - 1f).sp,
                color = Color(0xFF334155),
                fontWeight = FontWeight.Medium,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}
