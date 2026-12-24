package com.memoneet.qbank.ui.screens.cbt

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material.icons.filled.Cancel
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.RemoveCircleOutline
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.memoneet.qbank.domain.model.CbtQuestionResult
import com.memoneet.qbank.domain.model.CbtQuestionStatus
import com.memoneet.qbank.domain.model.CbtResultStatus
import com.memoneet.qbank.ui.components.DifficultyBadgePill
import com.memoneet.qbank.ui.components.ExamYearPill
import com.memoneet.qbank.ui.components.QuestionContentParser
import com.memoneet.qbank.ui.components.ReferenceBadgePill
import com.memoneet.qbank.ui.components.RichMathText
import com.memoneet.qbank.ui.components.StructuredQuestionBody
import com.memoneet.qbank.ui.components.ZoomableAssetImage
import com.memoneet.qbank.ui.viewmodel.CbtEngine

data class CardColorScheme(
    val cardBg: Color,
    val cardBorder: Color,
    val accent: Color,
    val badgeBg: Color,
    val statusLabel: String
)

fun cardSchemeFor(row: CbtQuestionResult): CardColorScheme {
    return when {
        row.resultStatus == CbtResultStatus.CORRECT -> CardColorScheme(
            cardBg = ResultColors.CorrectBg,
            cardBorder = ResultColors.CorrectBorder,
            accent = ResultColors.CorrectAccent,
            badgeBg = ResultColors.CorrectBadge,
            statusLabel = "Correct"
        )
        row.resultStatus == CbtResultStatus.WRONG -> CardColorScheme(
            cardBg = ResultColors.WrongBg,
            cardBorder = ResultColors.WrongBorder,
            accent = ResultColors.WrongAccent,
            badgeBg = ResultColors.WrongBadge,
            statusLabel = "Wrong"
        )
        row.paletteStatus == CbtQuestionStatus.MARKED -> CardColorScheme(
            cardBg = ResultColors.MarkedBg,
            cardBorder = ResultColors.MarkedBorder,
            accent = ResultColors.MarkedAccent,
            badgeBg = ResultColors.MarkedBadge,
            statusLabel = "Marked for Review"
        )
        row.paletteStatus == CbtQuestionStatus.NOT_VISITED -> CardColorScheme(
            cardBg = ResultColors.NotVisitedBg,
            cardBorder = ResultColors.NotVisitedBorder,
            accent = ResultColors.NotVisitedAccent,
            badgeBg = ResultColors.NotVisitedBadge,
            statusLabel = "Not Visited"
        )
        else -> CardColorScheme(
            cardBg = ResultColors.SkippedBg,
            cardBorder = ResultColors.SkippedBorder,
            accent = ResultColors.SkippedAccent,
            badgeBg = ResultColors.SkippedBadge,
            statusLabel = "Skipped"
        )
    }
}

@Composable
fun ResultSolutionsTab(
    rows: List<CbtQuestionResult>,
    listState: LazyListState,
    bookmarkedKeys: Set<String>,
    onToggleBookmark: (canonicalKey: String, sourceId: String, uniqueId: Long) -> Unit,
    onResetFilters: () -> Unit,
    modifier: Modifier = Modifier
) {
    if (rows.isEmpty()) {
        Box(
            modifier = modifier.fillMaxSize().padding(32.dp),
            contentAlignment = Alignment.Center
        ) {
            Surface(
                color = Color.White,
                shape = RoundedCornerShape(20.dp),
                shadowElevation = 4.dp
            ) {
                Column(
                    modifier = Modifier.padding(28.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.RemoveCircleOutline,
                        contentDescription = null,
                        tint = ResultColors.TextMuted,
                        modifier = Modifier.size(40.dp)
                    )
                    Text(
                        text = "No questions match these filters",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = ResultColors.TextPrimary
                    )
                    Text(
                        text = "Try switching status or subject/chapter chips above.",
                        fontSize = 13.sp,
                        color = ResultColors.TextMuted
                    )
                    Surface(
                        color = Color(0xFF1D4ED8),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.clickable(onClick = onResetFilters)
                    ) {
                        Text(
                            "Reset Filters",
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp,
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 9.dp)
                        )
                    }
                }
            }
        }
        return
    }

    Box(modifier = modifier.fillMaxSize()) {
        LazyColumn(
            state = listState,
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 12.dp, end = 16.dp, top = 10.dp, bottom = 84.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            items(
                items = rows,
                key = { it.questionId }
            ) { row ->
                SolutionQuestionCard(
                    row = row,
                    isBookmarked = row.canonicalKey in bookmarkedKeys,
                    onToggleBookmark = {
                        onToggleBookmark(row.canonicalKey, row.question.sourceId, row.question.uniqueId)
                    }
                )
            }
        }

        // Premium thick auto-hiding draggable scrollbar with live Q1–Q3 chip on the left of thumb
        FastRangeScrollbar(
            listState = listState,
            itemCount = rows.size,
            labelForIndex = { idx -> "Q${rows[idx].displayNo}" },
            accentColorForIndex = { idx -> cardSchemeFor(rows[idx]).accent },
            modifier = Modifier.align(Alignment.CenterEnd)
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun SolutionQuestionCard(
    row: CbtQuestionResult,
    isBookmarked: Boolean,
    onToggleBookmark: () -> Unit
) {
    val scheme = remember(row.resultStatus, row.paletteStatus) { cardSchemeFor(row) }
    val q = row.question
    val parsedQ = remember(q.id, q.questionText) {
        if (q.isNtaImageQuestion) null else QuestionContentParser.parseQuestion(q.questionText)
    }
    val parsedExp = remember(q.id, q.explanation) {
        QuestionContentParser.parseExplanation(q.explanation)
    }
    // Auto-expand explanation for wrong & skipped questions so learners immediately see takeaways
    var showSolution by remember(row.questionId) {
        mutableStateOf(row.resultStatus != CbtResultStatus.CORRECT)
    }
    val wasMarkedAndEvaluated = row.paletteStatus == CbtQuestionStatus.ANSWERED_MARKED

    val outerShape = RoundedCornerShape(22.dp)
    Surface(
        color = scheme.cardBg,
        shape = outerShape,
        border = BorderStroke(1.3.dp, scheme.cardBorder),
        modifier = Modifier
            .fillMaxWidth()
            .shadow(
                elevation = 8.dp,
                shape = outerShape,
                ambientColor = scheme.accent.copy(alpha = 0.24f),
                spotColor = scheme.accent.copy(alpha = 0.18f)
            )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .drawBehind {
                    drawRect(
                        color = scheme.accent,
                        topLeft = Offset.Zero,
                        size = Size(5.dp.toPx(), size.height)
                    )
                }
                .padding(start = 16.dp, end = 13.dp, top = 13.dp, bottom = 13.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // Header Row: Q-number pill, status badge, marks, time spent, bookmark
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(5.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Surface(color = scheme.accent, shape = RoundedCornerShape(999.dp)) {
                        Text(
                            text = "Q${row.displayNo}",
                            color = Color.White,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.ExtraBold,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp)
                        )
                    }
                    Surface(color = scheme.badgeBg, shape = RoundedCornerShape(999.dp)) {
                        Row(
                            modifier = Modifier.padding(horizontal = 9.dp, vertical = 3.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                imageVector = when (row.resultStatus) {
                                    CbtResultStatus.CORRECT -> Icons.Default.CheckCircle
                                    CbtResultStatus.WRONG -> Icons.Default.Cancel
                                    CbtResultStatus.SKIPPED -> Icons.Default.RemoveCircleOutline
                                },
                                contentDescription = null,
                                tint = scheme.accent,
                                modifier = Modifier.size(13.dp)
                            )
                            Text(
                                text = scheme.statusLabel,
                                color = scheme.accent,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                    if (!q.isNtaImageQuestion) {
                        DifficultyBadgePill(q.difficulty)
                        parsedQ?.yearTag?.let { year ->
                            ExamYearPill(year)
                        }
                    }
                    if (wasMarkedAndEvaluated) {
                        Surface(color = ResultColors.MarkedBadge, shape = RoundedCornerShape(999.dp)) {
                            Text(
                                text = "Marked",
                                color = ResultColors.MarkedAccent,
                                fontSize = 10.5.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                            )
                        }
                    }
                    Surface(
                        color = Color.White.copy(alpha = 0.92f),
                        shape = RoundedCornerShape(999.dp),
                        border = BorderStroke(1.dp, scheme.cardBorder)
                    ) {
                        Text(
                            text = if (row.marksAwarded > 0) "+${row.marksAwarded}" else "${row.marksAwarded}",
                            color = scheme.accent,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.ExtraBold,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                        )
                    }
                    if (row.timeSpentSeconds > 0) {
                        Surface(
                            color = Color.White.copy(alpha = 0.92f),
                            shape = RoundedCornerShape(999.dp),
                            border = BorderStroke(1.dp, Color(0xFFE2E8F0))
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(3.dp)
                            ) {
                                Icon(Icons.Default.Timer, contentDescription = null, tint = ResultColors.TextMuted, modifier = Modifier.size(11.dp))
                                Text(
                                    text = CbtEngine.formatCompactDuration(row.timeSpentSeconds),
                                    color = ResultColors.TextSecondary,
                                    fontSize = 10.5.sp,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        }
                    }
                }

                IconButton(onClick = onToggleBookmark) {
                    Icon(
                        imageVector = if (isBookmarked) Icons.Default.Bookmark else Icons.Default.BookmarkBorder,
                        contentDescription = if (isBookmarked) "Remove bookmark" else "Bookmark question",
                        tint = if (isBookmarked) Color(0xFFD97706) else ResultColors.TextMuted,
                        modifier = Modifier.size(21.dp)
                    )
                }
            }

            // Subtle Subject / Chapter metadata line
            Text(
                text = if (row.chapter.isNotBlank() && row.chapter != row.subject) {
                    "${row.subject}  •  ${row.chapter}"
                } else row.subject,
                fontSize = 11.sp,
                color = ResultColors.TextMuted,
                fontWeight = FontWeight.Medium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )

            // Elevated pure white inner question container for maximum contrast & legibility
            Surface(
                color = Color.White,
                shape = RoundedCornerShape(18.dp),
                border = BorderStroke(1.dp, Color(0xFFE2E8F0)),
                modifier = Modifier
                    .fillMaxWidth()
                    .shadow(
                        elevation = 4.dp,
                        shape = RoundedCornerShape(18.dp),
                        ambientColor = Color(0xFF0F172A).copy(alpha = 0.08f)
                    )
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    if (q.isNtaImageQuestion && !q.questionImage.isNullOrBlank()) {
                        ZoomableAssetImage(
                            assetPath = q.questionImage,
                            contentDescription = q.questionText,
                            modifier = Modifier.fillMaxWidth()
                        )
                    } else {
                        if (parsedQ != null) {
                            StructuredQuestionBody(
                                parsed = parsedQ,
                                fontSize = 14.5.sp,
                                lineHeight = 21.5.sp,
                                textColor = ResultColors.TextPrimary
                            )
                        } else {
                            RichMathText(
                                content = q.questionText,
                                fontSize = 14.5.sp,
                                lineHeight = 21.sp,
                                color = ResultColors.TextPrimary
                            )
                        }
                        if (!q.questionImage.isNullOrBlank()) {
                            Surface(
                                color = Color(0xFFF8FAFC),
                                shape = RoundedCornerShape(12.dp),
                                border = BorderStroke(1.dp, Color(0xFFE2E8F0)),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                ZoomableAssetImage(
                                    assetPath = q.questionImage,
                                    contentDescription = "Question diagram",
                                    modifier = Modifier.fillMaxWidth().padding(4.dp)
                                )
                            }
                        }
                    }

                    HorizontalDivider(color = Color(0xFFF1F5F9))

                    // Options Comparison (clearly distinguishes Your Answer vs Correct Answer)
                    if (q.isNtaImageQuestion) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            (1..4).forEach { optNum ->
                                val isCorrectOpt = optNum == row.correctOption
                                val isUserWrong = row.selectedOption == optNum && !isCorrectOpt
                                val isUserCorrect = row.selectedOption == optNum && isCorrectOpt
                                val optBg = when {
                                    isCorrectOpt -> ResultColors.CorrectBg
                                    isUserWrong -> ResultColors.WrongBg
                                    else -> Color(0xFFF8FAFC)
                                }
                                val optBorder = when {
                                    isCorrectOpt -> ResultColors.CorrectAccent
                                    isUserWrong -> ResultColors.WrongAccent
                                    else -> Color(0xFFE2E8F0)
                                }
                                val optFg = when {
                                    isCorrectOpt -> ResultColors.CorrectAccent
                                    isUserWrong -> ResultColors.WrongAccent
                                    else -> ResultColors.TextSecondary
                                }
                                Surface(
                                    color = optBg,
                                    border = BorderStroke(if (isCorrectOpt || isUserWrong) 1.6.dp else 1.dp, optBorder),
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Column(
                                        modifier = Modifier.padding(vertical = 8.dp, horizontal = 4.dp),
                                        horizontalAlignment = Alignment.CenterHorizontally
                                    ) {
                                        Text("Option $optNum", fontWeight = FontWeight.Bold, fontSize = 12.sp, color = optFg)
                                        if (isUserCorrect) {
                                            Text("✓ Your Ans", fontSize = 9.5.sp, fontWeight = FontWeight.Bold, color = ResultColors.CorrectAccent)
                                        } else if (isCorrectOpt) {
                                            Text("✓ Correct", fontSize = 9.5.sp, fontWeight = FontWeight.Bold, color = ResultColors.CorrectAccent)
                                        } else if (isUserWrong) {
                                            Text("✕ Your Ans", fontSize = 9.5.sp, fontWeight = FontWeight.Bold, color = ResultColors.WrongAccent)
                                        }
                                    }
                                }
                            }
                        }
                    } else {
                        Column(verticalArrangement = Arrangement.spacedBy(7.dp)) {
                            q.options.forEachIndexed { idx, optText ->
                                val optNum = idx + 1
                                val isCorrectOpt = optNum == row.correctOption
                                val isUserWrong = row.selectedOption == optNum && !isCorrectOpt
                                val isUserCorrect = row.selectedOption == optNum && isCorrectOpt
                                val optBg = when {
                                    isCorrectOpt -> ResultColors.CorrectBg
                                    isUserWrong -> ResultColors.WrongBg
                                    else -> Color(0xFFF8FAFC)
                                }
                                val optBorder = when {
                                    isCorrectOpt -> ResultColors.CorrectAccent
                                    isUserWrong -> ResultColors.WrongAccent
                                    else -> Color(0xFFE2E8F0)
                                }
                                val badgeColor = when {
                                    isCorrectOpt -> ResultColors.CorrectAccent
                                    isUserWrong -> ResultColors.WrongAccent
                                    else -> Color(0xFF94A3B8)
                                }

                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(13.dp))
                                        .background(optBg)
                                        .border(if (isCorrectOpt || isUserWrong) 1.6.dp else 1.dp, optBorder, RoundedCornerShape(13.dp))
                                        .padding(horizontal = 11.dp, vertical = 9.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(9.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(26.dp)
                                            .background(if (isCorrectOpt || isUserWrong) badgeColor else Color.White, CircleShape)
                                            .border(1.dp, badgeColor, CircleShape),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = ('A' + idx).toString(),
                                            color = if (isCorrectOpt || isUserWrong) Color.White else ResultColors.TextSecondary,
                                            fontSize = 11.5.sp,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                    RichMathText(
                                        content = optText,
                                        fontSize = 13.5.sp,
                                        lineHeight = 19.sp,
                                        color = ResultColors.TextPrimary,
                                        modifier = Modifier.weight(1f)
                                    )
                                    if (isUserCorrect) {
                                        TagPill("✓ Your Ans", ResultColors.CorrectAccent, ResultColors.CorrectBadge)
                                    } else if (isCorrectOpt) {
                                        TagPill("✓ Answer", ResultColors.CorrectAccent, ResultColors.CorrectBadge)
                                    } else if (isUserWrong) {
                                        TagPill("✕ Yours", ResultColors.WrongAccent, ResultColors.WrongBadge)
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Dedicated Fluffy Solution & Explanation Box (expand/collapse smoothly)
            Surface(
                color = ResultColors.SolutionBg,
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.dp, ResultColors.SolutionBorder),
                shadowElevation = 2.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { showSolution = !showSolution }
                            .padding(horizontal = 13.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(7.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Lightbulb,
                                contentDescription = null,
                                tint = ResultColors.SolutionAccent,
                                modifier = Modifier.size(17.dp)
                            )
                            Text(
                                text = "Solution & Explanation  •  Option ${row.correctOption}",
                                color = Color(0xFF0C4A6E),
                                fontSize = 12.5.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Icon(
                            imageVector = if (showSolution) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                            contentDescription = if (showSolution) "Collapse solution" else "Expand solution",
                            tint = ResultColors.SolutionAccent,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    AnimatedVisibility(
                        visible = showSolution,
                        enter = expandVertically(),
                        exit = shrinkVertically()
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(start = 13.dp, end = 13.dp, bottom = 13.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            HorizontalDivider(color = ResultColors.SolutionBorder)
                            parsedExp.referenceTag?.let { refTag ->
                                ReferenceBadgePill(referenceTag = refTag)
                            }
                            val rawExp = parsedExp.body.trim()
                            val isNtaSourceLinkOnly = q.isNtaImageQuestion &&
                                (rawExp.isBlank() ||
                                    rawExp.startsWith("https://nta.ac.in", ignoreCase = true) ||
                                    rawExp.contains("PaperID=", ignoreCase = true))
                            if (isNtaSourceLinkOnly) {
                                val paperBadge = Regex("""\(?(PaperID=\d+[^)]*)\)?""", RegexOption.IGNORE_CASE)
                                    .find(rawExp)?.groupValues?.get(1)?.trim()
                                    ?: "Official NTA Mock 2019"
                                Surface(
                                    color = Color.White,
                                    shape = RoundedCornerShape(12.dp),
                                    border = BorderStroke(1.dp, ResultColors.SolutionBorder),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Column(
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                        verticalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        Text(
                                            text = "Official Answer Key: Option ${row.correctOption}",
                                            fontSize = 13.5.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = ResultColors.CorrectAccent
                                        )
                                        Text(
                                            text = "Source: NTA Official Mock ($paperBadge)",
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            color = Color(0xFF0369A1)
                                        )
                                        Text(
                                            text = "Detailed step-by-step explanations are not included in the offline nta_mock_2019.db file — only the official question images and verified answer keys are bundled.",
                                            fontSize = 12.sp,
                                            lineHeight = 17.sp,
                                            color = ResultColors.TextSecondary
                                        )
                                    }
                                }
                            } else {
                                val explanationText = rawExp.ifBlank {
                                    "Official answer key: Option ${row.correctOption}."
                                }
                                RichMathText(
                                    content = explanationText,
                                    fontSize = 13.5.sp,
                                    lineHeight = 20.5.sp,
                                    color = Color(0xFF0F172A)
                                )
                            }
                            if (!q.explanationImage.isNullOrBlank()) {
                                Surface(
                                    color = Color.White,
                                    shape = RoundedCornerShape(12.dp),
                                    border = BorderStroke(1.dp, ResultColors.SolutionBorder),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    ZoomableAssetImage(
                                        assetPath = q.explanationImage,
                                        contentDescription = "Explanation diagram",
                                        modifier = Modifier.fillMaxWidth().padding(4.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun TagPill(text: String, fg: Color, bg: Color) {
    Surface(color = bg, shape = RoundedCornerShape(6.dp)) {
        Text(
            text = text,
            color = fg,
            fontSize = 10.sp,
            fontWeight = FontWeight.Bold,
            maxLines = 1,
            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
        )
    }
}
