package com.memoneet.qbank.ui.screens.cbt

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.Cancel
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.RemoveCircleOutline
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material.icons.filled.TrendingUp
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.memoneet.qbank.domain.model.CbtGroupBreakdown
import com.memoneet.qbank.domain.model.CbtResultFilter
import com.memoneet.qbank.domain.model.CbtScoreCard
import com.memoneet.qbank.ui.viewmodel.CbtEngine

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ResultAnalysisTab(
    scoreCard: CbtScoreCard,
    useSubjectBreakdown: Boolean,
    onJumpToSolutions: (filter: CbtResultFilter, groupName: String?) -> Unit,
    onRetakeTest: () -> Unit,
    onBackHome: () -> Unit,
    modifier: Modifier = Modifier
) {
    val breakdown = if (useSubjectBreakdown) scoreCard.bySubject else scoreCard.byChapter
    val breakdownTitle = if (useSubjectBreakdown) "Subject-wise Performance" else "Chapter-wise Performance"

    val fastest = scoreCard.rows.filter { it.timeSpentSeconds > 0 }.minByOrNull { it.timeSpentSeconds }
    val slowest = scoreCard.rows.filter { it.timeSpentSeconds > 0 }.maxByOrNull { it.timeSpentSeconds }

    val performanceTier = when {
        scoreCard.scorePercent >= 90f -> "Outstanding • Top Ranker Pace"
        scoreCard.scorePercent >= 75f -> "Strong • Medical Seat Trajectory"
        scoreCard.scorePercent >= 55f -> "Good • Sharpen Weak Chapters"
        scoreCard.scorePercent >= 35f -> "Building • Review Mistakes First"
        else -> "Keep Going • Focus on Concepts"
    }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // 1. Hero Score Card with Canvas Circular Ring Gauge
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .shadow(10.dp, RoundedCornerShape(22.dp), ambientColor = Color(0xFF1E3A8A), spotColor = Color(0xFF1E3A8A))
                    .clip(RoundedCornerShape(22.dp))
                    .background(ResultColors.HeroGradient)
                    .padding(18.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    // Circular Score Ring
                    Box(
                        modifier = Modifier.size(116.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Canvas(modifier = Modifier.fillMaxSize()) {
                            val strokeW = 11.dp.toPx()
                            val inset = strokeW / 2f
                            drawArc(
                                color = Color.White.copy(alpha = 0.16f),
                                startAngle = 0f,
                                sweepAngle = 360f,
                                useCenter = false,
                                topLeft = Offset(inset, inset),
                                size = Size(size.width - strokeW, size.height - strokeW),
                                style = Stroke(width = strokeW, cap = StrokeCap.Round)
                            )
                            val sweep = (scoreCard.scorePercent / 100f) * 360f
                            drawArc(
                                brush = Brush.sweepGradient(
                                    listOf(Color(0xFF34D399), Color(0xFF38BDF8), Color(0xFF818CF8), Color(0xFF34D399))
                                ),
                                startAngle = -90f,
                                sweepAngle = sweep.coerceAtLeast(4f),
                                useCenter = false,
                                topLeft = Offset(inset, inset),
                                size = Size(size.width - strokeW, size.height - strokeW),
                                style = Stroke(width = strokeW, cap = StrokeCap.Round)
                            )
                        }
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = "${scoreCard.score}",
                                color = Color.White,
                                fontSize = 26.sp,
                                fontWeight = FontWeight.ExtraBold
                            )
                            Text(
                                text = "/ ${scoreCard.maxScore}",
                                color = Color.White.copy(alpha = 0.72f),
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Medium
                            )
                            Text(
                                text = "${scoreCard.scorePercent.toInt()}%",
                                color = Color(0xFF6EE7B7),
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }

                    // Stats Column
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Surface(
                            color = Color.White.copy(alpha = 0.14f),
                            shape = RoundedCornerShape(20.dp)
                        ) {
                            Text(
                                text = performanceTier,
                                color = Color(0xFFBFDBFE),
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                            )
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            HeroStatPill("Accuracy", "${"%.1f".format(scoreCard.accuracyPercent)}%", Color(0xFF34D399), Modifier.weight(1f))
                            HeroStatPill("Attempted", "${scoreCard.totalAttempted}/${scoreCard.totalQuestions}", Color(0xFF38BDF8), Modifier.weight(1f))
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            HeroStatPill(
                                "Time Taken",
                                CbtEngine.formatCompactDuration(scoreCard.timeTakenSeconds),
                                Color(0xFFFBBF24),
                                Modifier.weight(1f)
                            )
                            HeroStatPill(
                                "Avg / Q",
                                CbtEngine.formatCompactDuration(scoreCard.avgTimePerQuestion),
                                Color(0xFFC4B5FD),
                                Modifier.weight(1f)
                            )
                        }
                    }
                }
            }
        }

        // 2. 4 Tappable KPI Tiles (Correct / Wrong / Skipped / Marked)
        item {
            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
                maxItemsInEachRow = 4
            ) {
                KpiMetricCard(
                    title = "Correct",
                    count = scoreCard.totalCorrect,
                    subtitle = "+${scoreCard.totalCorrect * 4} marks",
                    accent = ResultColors.CorrectAccent,
                    bg = ResultColors.CorrectBg,
                    border = ResultColors.CorrectBorder,
                    icon = Icons.Default.CheckCircle,
                    onClick = { onJumpToSolutions(CbtResultFilter.CORRECT, null) },
                    modifier = Modifier.weight(1f)
                )
                KpiMetricCard(
                    title = "Wrong",
                    count = scoreCard.totalWrong,
                    subtitle = "-${scoreCard.totalWrong} marks",
                    accent = ResultColors.WrongAccent,
                    bg = ResultColors.WrongBg,
                    border = ResultColors.WrongBorder,
                    icon = Icons.Default.Cancel,
                    onClick = { onJumpToSolutions(CbtResultFilter.WRONG, null) },
                    modifier = Modifier.weight(1f)
                )
                KpiMetricCard(
                    title = "Skipped",
                    count = scoreCard.totalSkipped,
                    subtitle = "0 marks",
                    accent = ResultColors.SkippedAccent,
                    bg = ResultColors.SkippedBg,
                    border = ResultColors.SkippedBorder,
                    icon = Icons.Default.RemoveCircleOutline,
                    onClick = { onJumpToSolutions(CbtResultFilter.SKIPPED, null) },
                    modifier = Modifier.weight(1f)
                )
                KpiMetricCard(
                    title = "Marked",
                    count = scoreCard.totalMarkedOnly + scoreCard.totalAnsweredMarked,
                    subtitle = "${scoreCard.totalAnsweredMarked} evaluated",
                    accent = ResultColors.MarkedAccent,
                    bg = ResultColors.MarkedBg,
                    border = ResultColors.MarkedBorder,
                    icon = Icons.Default.Bookmark,
                    onClick = { onJumpToSolutions(CbtResultFilter.MARKED, null) },
                    modifier = Modifier.weight(1f)
                )
            }
        }

        // 3. Distribution Donut Chart + Time Insights Side-by-Side
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Surface(
                    color = ResultColors.SurfaceWhite,
                    shape = RoundedCornerShape(18.dp),
                    shadowElevation = 4.dp,
                    modifier = Modifier.weight(1f)
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            Icon(Icons.Default.TrendingUp, contentDescription = null, tint = Color(0xFF2563EB), modifier = Modifier.size(18.dp))
                            Text("Attempt Breakdown", fontWeight = FontWeight.Bold, fontSize = 14.sp, color = ResultColors.TextPrimary)
                        }
                        Spacer(modifier = Modifier.height(12.dp))
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                            Box(modifier = Modifier.size(92.dp), contentAlignment = Alignment.Center) {
                                Canvas(modifier = Modifier.fillMaxSize()) {
                                    val total = scoreCard.totalQuestions.coerceAtLeast(1).toFloat()
                                    val strokeW = 16.dp.toPx()
                                    val inset = strokeW / 2f
                                    val arcSize = Size(size.width - strokeW, size.height - strokeW)
                                    val segments = listOf(
                                        scoreCard.totalCorrect to ResultColors.CorrectAccent,
                                        scoreCard.totalWrong to ResultColors.WrongAccent,
                                        scoreCard.totalMarkedOnly to ResultColors.MarkedAccent,
                                        (scoreCard.totalSkipped - scoreCard.totalMarkedOnly).coerceAtLeast(0) to Color(0xFFCBD5E1)
                                    )
                                    var start = -90f
                                    segments.forEach { (count, color) ->
                                        if (count > 0) {
                                            val sweep = (count / total) * 360f
                                            drawArc(
                                                color = color,
                                                startAngle = start,
                                                sweepAngle = sweep,
                                                useCenter = false,
                                                topLeft = Offset(inset, inset),
                                                size = arcSize,
                                                style = Stroke(width = strokeW)
                                            )
                                            start += sweep
                                        }
                                    }
                                }
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Text("${scoreCard.totalQuestions}", fontWeight = FontWeight.ExtraBold, fontSize = 16.sp, color = ResultColors.TextPrimary)
                                    Text("Qs", fontSize = 10.sp, color = ResultColors.TextMuted)
                                }
                            }
                            Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
                                DonutLegend("Correct", scoreCard.totalCorrect, ResultColors.CorrectAccent)
                                DonutLegend("Wrong", scoreCard.totalWrong, ResultColors.WrongAccent)
                                DonutLegend("Marked", scoreCard.totalMarkedOnly, ResultColors.MarkedAccent)
                                DonutLegend("Skipped", (scoreCard.totalSkipped - scoreCard.totalMarkedOnly).coerceAtLeast(0), Color(0xFF94A3B8))
                            }
                        }
                    }
                }

                Surface(
                    color = ResultColors.SurfaceWhite,
                    shape = RoundedCornerShape(18.dp),
                    shadowElevation = 4.dp,
                    modifier = Modifier.weight(1f)
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            Icon(Icons.Default.Timer, contentDescription = null, tint = Color(0xFF7C3AED), modifier = Modifier.size(18.dp))
                            Text("Pacing & Time", fontWeight = FontWeight.Bold, fontSize = 14.sp, color = ResultColors.TextPrimary)
                        }
                        TimeInsightRow("Total Time", CbtEngine.formatCompactDuration(scoreCard.timeTakenSeconds))
                        TimeInsightRow("Allotted", CbtEngine.formatCompactDuration(scoreCard.allottedSeconds))
                        TimeInsightRow(
                            "Fastest",
                            fastest?.let { "Q${it.displayNo} • ${CbtEngine.formatCompactDuration(it.timeSpentSeconds)}" } ?: "—"
                        )
                        TimeInsightRow(
                            "Slowest",
                            slowest?.let { "Q${it.displayNo} • ${CbtEngine.formatCompactDuration(it.timeSpentSeconds)}" } ?: "—"
                        )
                    }
                }
            }
        }

        // 4. Subject / Chapter Breakdown Bars
        item {
            Surface(
                color = ResultColors.SurfaceWhite,
                shape = RoundedCornerShape(18.dp),
                shadowElevation = 4.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            Icon(Icons.Default.Speed, contentDescription = null, tint = Color(0xFF1D4ED8), modifier = Modifier.size(18.dp))
                            Text(breakdownTitle, fontWeight = FontWeight.Bold, fontSize = 15.sp, color = ResultColors.TextPrimary)
                        }
                        Text("Tap to inspect", fontSize = 11.sp, color = ResultColors.TextMuted)
                    }

                    breakdown.forEachIndexed { idx, item ->
                        if (idx > 0) HorizontalDivider(color = ResultColors.Divider)
                        BreakdownBarRow(
                            item = item,
                            onClick = { onJumpToSolutions(CbtResultFilter.ALL, item.name) }
                        )
                    }
                }
            }
        }

        // 5. Action Bar
        item {
            FlowRow(
                modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                if (scoreCard.totalWrong > 0) {
                    Button(
                        onClick = { onJumpToSolutions(CbtResultFilter.WRONG, null) },
                        colors = ButtonDefaults.buttonColors(containerColor = ResultColors.WrongAccent),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(Icons.Default.Cancel, contentDescription = null, modifier = Modifier.size(17.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Review ${scoreCard.totalWrong} Wrong", fontWeight = FontWeight.Bold, maxLines = 1)
                    }
                }
                Button(
                    onClick = { onJumpToSolutions(CbtResultFilter.ALL, null) },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1D4ED8)),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(Icons.Default.MenuBook, contentDescription = null, modifier = Modifier.size(17.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("All Solutions", fontWeight = FontWeight.Bold, maxLines = 1)
                }
                OutlinedButton(
                    onClick = onRetakeTest,
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, Color(0xFFCBD5E1))
                ) {
                    Icon(Icons.Default.Refresh, contentDescription = null, modifier = Modifier.size(17.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Retake", color = ResultColors.TextPrimary, fontWeight = FontWeight.SemiBold)
                }
                OutlinedButton(
                    onClick = onBackHome,
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, Color(0xFFCBD5E1))
                ) {
                    Text("Question Bank", color = ResultColors.TextPrimary, fontWeight = FontWeight.SemiBold)
                }
            }
        }
    }
}

@Composable
private fun HeroStatPill(label: String, value: String, accent: Color, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .background(Color.White.copy(alpha = 0.10f))
            .padding(horizontal = 10.dp, vertical = 7.dp)
    ) {
        Text(label, color = Color.White.copy(alpha = 0.72f), fontSize = 10.sp)
        Text(value, color = accent, fontSize = 14.sp, fontWeight = FontWeight.ExtraBold, maxLines = 1)
    }
}

@Composable
private fun KpiMetricCard(
    title: String,
    count: Int,
    subtitle: String,
    accent: Color,
    bg: Color,
    border: Color,
    icon: ImageVector,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        color = bg,
        border = BorderStroke(1.2.dp, border),
        shape = RoundedCornerShape(16.dp),
        modifier = modifier.clickable(onClick = onClick)
    ) {
        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(title, color = accent, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                Icon(icon, contentDescription = null, tint = accent, modifier = Modifier.size(18.dp))
            }
            Text(count.toString(), color = ResultColors.TextPrimary, fontSize = 24.sp, fontWeight = FontWeight.ExtraBold)
            Text(subtitle, color = accent.copy(alpha = 0.85f), fontSize = 11.sp, fontWeight = FontWeight.Medium)
        }
    }
}

@Composable
private fun DonutLegend(label: String, count: Int, color: Color) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        Box(modifier = Modifier.size(9.dp).background(color, CircleShape))
        Text("$label:", fontSize = 11.5.sp, color = ResultColors.TextSecondary)
        Text("$count", fontSize = 11.5.sp, fontWeight = FontWeight.Bold, color = ResultColors.TextPrimary)
    }
}

@Composable
private fun TimeInsightRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(label, fontSize = 12.sp, color = ResultColors.TextMuted)
        Text(value, fontSize = 12.sp, fontWeight = FontWeight.Bold, color = ResultColors.TextPrimary)
    }
}

@Composable
private fun BreakdownBarRow(
    item: CbtGroupBreakdown,
    onClick: () -> Unit
) {
    val total = item.total.coerceAtLeast(1).toFloat()
    val cFrac = item.correct / total
    val wFrac = item.wrong / total
    val sFrac = item.skipped / total

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(vertical = 4.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(item.name, fontWeight = FontWeight.Bold, fontSize = 13.5.sp, color = ResultColors.TextPrimary, modifier = Modifier.weight(1f))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                Surface(color = Color(0xFFEFF6FF), shape = RoundedCornerShape(8.dp)) {
                    Text(
                        "${item.score}/${item.maxScore}",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF1D4ED8),
                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                    )
                }
                Text(
                    "${item.accuracyPercent.toInt()}% acc",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = ResultColors.TextMuted
                )
            }
        }

        // Stacked Horizontal Proportion Bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(9.dp)
                .clip(RoundedCornerShape(6.dp))
                .background(Color(0xFFE2E8F0))
        ) {
            if (cFrac > 0f) Box(modifier = Modifier.weight(cFrac).fillMaxSize().background(ResultColors.CorrectAccent))
            if (wFrac > 0f) Box(modifier = Modifier.weight(wFrac).fillMaxSize().background(ResultColors.WrongAccent))
            if (sFrac > 0f) Box(modifier = Modifier.weight(sFrac).fillMaxSize().background(Color(0xFFFBBF24)))
        }

        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Text("${item.correct} correct", fontSize = 11.sp, color = ResultColors.CorrectAccent, fontWeight = FontWeight.SemiBold)
            Text("${item.wrong} wrong", fontSize = 11.sp, color = ResultColors.WrongAccent, fontWeight = FontWeight.SemiBold)
            Text("${item.skipped} skipped", fontSize = 11.sp, color = ResultColors.SkippedAccent, fontWeight = FontWeight.SemiBold)
        }
    }
}
