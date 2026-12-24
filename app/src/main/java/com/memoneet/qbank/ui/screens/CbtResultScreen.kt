package com.memoneet.qbank.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.FilterList
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.TabRowDefaults
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.memoneet.qbank.ui.components.AssetQuestionImage
import com.memoneet.qbank.ui.components.DecorativeScreenBackground
import com.memoneet.qbank.ui.components.RichHtmlContent
import com.memoneet.qbank.ui.theme.MemoColors
import com.memoneet.qbank.ui.viewmodel.CbtQuestionStatus
import com.memoneet.qbank.ui.viewmodel.CbtResultRow
import com.memoneet.qbank.ui.viewmodel.CbtSessionUiState
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

@Composable
fun CbtResultScreen(
    uiState: CbtSessionUiState,
    onDone: () -> Unit
) {
    var selectedTab by remember { mutableIntStateOf(0) }
    var outcomeFilter by remember { mutableStateOf("All") } // All, Correct, Wrong, Skipped, Marked
    var showFilterMenu by remember { mutableStateOf(false) }
    var selectedGroupChip by remember { mutableStateOf<String?>(null) }

    val distinctSubjects = remember(uiState.resultRows) {
        uiState.resultRows.map { it.detail.subjectName }.distinct()
    }
    val useSubjectChips = distinctSubjects.size > 1
    val groupChips = remember(uiState.resultRows, useSubjectChips) {
        if (useSubjectChips) distinctSubjects
        else uiState.resultRows.map { it.detail.chapterName }.distinct()
    }

    val filteredRows = remember(uiState.resultRows, outcomeFilter, selectedGroupChip, useSubjectChips) {
        uiState.resultRows.filter { row ->
            val matchesOutcome = when (outcomeFilter) {
                "Correct" -> row.outcome == "Correct"
                "Wrong" -> row.outcome == "Wrong"
                "Skipped" -> row.outcome == "Skipped"
                "Marked" -> row.status == CbtQuestionStatus.MARKED || row.status == CbtQuestionStatus.ANSWERED_MARKED
                else -> true
            }
            val matchesGroup = selectedGroupChip == null ||
                (if (useSubjectChips) row.detail.subjectName == selectedGroupChip else row.detail.chapterName == selectedGroupChip)
            matchesOutcome && matchesGroup
        }
    }

    Box(modifier = Modifier.fillMaxSize().background(MemoColors.LavenderBg)) {
        DecorativeScreenBackground()
        Scaffold(
            containerColor = Color.Transparent,
            topBar = {
                Column(modifier = Modifier.fillMaxWidth().background(MemoColors.CardWhite)) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            IconButton(onClick = onDone) {
                                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = MemoColors.TextPrimary)
                            }
                            Column {
                                Text("Test Analysis & Solutions", color = MemoColors.TextPrimary, fontSize = 18.sp, fontWeight = FontWeight.ExtraBold)
                                Text(
                                    text = if (uiState.autoSubmitted) "Auto-submitted on timer expiry" else "NeetDb CBT Result",
                                    color = MemoColors.TextSecondary,
                                    fontSize = 12.sp
                                )
                            }
                        }

                        if (selectedTab == 1) {
                            Box {
                                IconButton(onClick = { showFilterMenu = true }) {
                                    Icon(Icons.Default.FilterList, contentDescription = "Filter Questions", tint = MemoColors.PrimaryBlue)
                                }
                                DropdownMenu(
                                    expanded = showFilterMenu,
                                    onDismissRequest = { showFilterMenu = false }
                                ) {
                                    listOf("All", "Correct", "Wrong", "Skipped", "Marked").forEach { opt ->
                                        DropdownMenuItem(
                                            text = {
                                                Text(
                                                    text = opt,
                                                    fontWeight = if (outcomeFilter == opt) FontWeight.Bold else FontWeight.Normal,
                                                    color = if (outcomeFilter == opt) MemoColors.PrimaryBlue else MemoColors.TextPrimary
                                                )
                                            },
                                            onClick = {
                                                outcomeFilter = opt
                                                showFilterMenu = false
                                            }
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // 2 Full-Width Switchable Tabs
                    TabRow(
                        selectedTabIndex = selectedTab,
                        containerColor = MemoColors.CardWhite,
                        contentColor = MemoColors.PrimaryBlue,
                        indicator = { tabPositions ->
                            TabRowDefaults.SecondaryIndicator(
                                Modifier.tabIndicatorOffset(tabPositions[selectedTab]),
                                color = MemoColors.PrimaryBlue
                            )
                        }
                    ) {
                        Tab(
                            selected = selectedTab == 0,
                            onClick = { selectedTab = 0 },
                            text = { Text("Analysis & Summary", fontWeight = FontWeight.Bold) }
                        )
                        Tab(
                            selected = selectedTab == 1,
                            onClick = { selectedTab = 1 },
                            text = { Text("Questions & Solutions (${filteredRows.size})", fontWeight = FontWeight.Bold) }
                        )
                    }
                }
            }
        ) { innerPadding ->
            if (selectedTab == 0) {
                AnalysisSummaryTab(
                    uiState = uiState,
                    modifier = Modifier.padding(innerPadding)
                )
            } else {
                SolutionsTab(
                    rows = filteredRows,
                    groupChips = groupChips,
                    selectedGroupChip = selectedGroupChip,
                    onSelectGroupChip = { chip ->
                        selectedGroupChip = if (selectedGroupChip == chip) null else chip
                    },
                    modifier = Modifier.padding(innerPadding)
                )
            }
        }
    }
}

@Composable
private fun AnalysisSummaryTab(
    uiState: CbtSessionUiState,
    modifier: Modifier = Modifier
) {
    val attempted = uiState.correctCount + uiState.wrongCount
    val accuracy = if (attempted > 0) (uiState.correctCount * 100f) / attempted else 0f

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp)
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Score Card
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .shadow(10.dp, RoundedCornerShape(20.dp), ambientColor = MemoColors.ShadowTint),
            shape = RoundedCornerShape(20.dp),
            color = MemoColors.CardWhite
        ) {
            Column(modifier = Modifier.padding(18.dp)) {
                Text("Score Card", color = MemoColors.TextSecondary, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                Spacer(modifier = Modifier.height(6.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Bottom
                ) {
                    Text(
                        text = "${uiState.totalScore} / ${uiState.maxScore}",
                        color = MemoColors.PrimaryBlue,
                        fontSize = 32.sp,
                        fontWeight = FontWeight.ExtraBold
                    )
                    Surface(shape = RoundedCornerShape(20.dp), color = MemoColors.TintBlue) {
                        Text(
                            text = "Accuracy: %.1f%%".format(accuracy),
                            color = MemoColors.PrimaryBlue,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                        )
                    }
                }
                Spacer(modifier = Modifier.height(14.dp))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    StatPill("Correct", "${uiState.correctCount}", MemoColors.AccentGreen, MemoColors.TintGreen)
                    StatPill("Wrong", "${uiState.wrongCount}", MemoColors.ErrorRed, Color(0xFFFEE2E2))
                    StatPill("Skipped", "${uiState.skippedCount}", MemoColors.TextSecondary, MemoColors.SoftTintBg)
                }
            }
        }

        // Subject-wise Breakdown
        val bySubject = uiState.resultRows.groupBy { it.detail.subjectName }
        bySubject.forEach { (subj, rows) ->
            val corr = rows.count { it.outcome == "Correct" }
            val wrg = rows.count { it.outcome == "Wrong" }
            val skp = rows.count { it.outcome == "Skipped" }
            val subjScore = rows.sumOf { it.marksAwarded }

            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .shadow(6.dp, RoundedCornerShape(16.dp), ambientColor = MemoColors.ShadowTint),
                shape = RoundedCornerShape(16.dp),
                color = MemoColors.CardWhite
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(subj, color = MemoColors.TextPrimary, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                        Text("Score: $subjScore / ${rows.size * 4}", color = MemoColors.PrimaryBlue, fontWeight = FontWeight.Bold)
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "Total: ${rows.size}  •  Correct: $corr  •  Wrong: $wrg  •  Skipped: $skp",
                        color = MemoColors.TextSecondary,
                        fontSize = 13.sp
                    )
                }
            }
        }
    }
}

@Composable
private fun StatPill(label: String, value: String, fg: Color, bg: Color) {
    Surface(shape = RoundedCornerShape(14.dp), color = bg) {
        Column(
            modifier = Modifier.padding(horizontal = 18.dp, vertical = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(value, color = fg, fontSize = 20.sp, fontWeight = FontWeight.ExtraBold)
            Text(label, color = fg, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
        }
    }
}

@Composable
private fun SolutionsTab(
    rows: List<CbtResultRow>,
    groupChips: List<String>,
    selectedGroupChip: String?,
    onSelectGroupChip: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val listState = rememberLazyListState()
    val scope = rememberCoroutineScope()
    var isDraggingBar by remember { mutableStateOf(false) }
    var showScrollOverlay by remember { mutableStateOf(false) }

    val isScrolling by remember { derivedStateOf { listState.isScrollInProgress } }

    LaunchedEffect(isScrolling, isDraggingBar) {
        if (isScrolling || isDraggingBar) {
            showScrollOverlay = true
        } else {
            delay(1200)
            showScrollOverlay = false
        }
    }

    val rangeLabel by remember(rows) {
        derivedStateOf {
            if (rows.isEmpty()) ""
            else {
                val visible = listState.layoutInfo.visibleItemsInfo
                val first = visible.firstOrNull()?.index ?: 0
                val last = visible.lastOrNull()?.index ?: first
                val q1 = rows.getOrNull(first)?.displayNumber ?: 1
                val q2 = rows.getOrNull(last)?.displayNumber ?: q1
                if (q1 == q2) "Q$q1" else "Q$q1 - Q$q2"
            }
        }
    }

    Column(modifier = modifier.fillMaxSize()) {
        if (groupChips.size > 1) {
            LazyRow(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(MemoColors.LavenderBg)
                    .padding(horizontal = 14.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(groupChips) { chip ->
                    val sel = selectedGroupChip == chip
                    Surface(
                        modifier = Modifier.clickable { onSelectGroupChip(chip) },
                        shape = RoundedCornerShape(20.dp),
                        color = if (sel) MemoColors.PrimaryBlue else MemoColors.CardWhite,
                        border = BorderStroke(1.dp, if (sel) MemoColors.PrimaryBlue else MemoColors.DividerLight)
                    ) {
                        Text(
                            text = chip,
                            color = if (sel) Color.White else MemoColors.TextPrimary,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                        )
                    }
                }
            }
        }

        BoxWithConstraints(modifier = Modifier.weight(1f).fillMaxWidth()) {
            val containerHeightPx = constraints.maxHeight.toFloat().coerceAtLeast(1f)

            LazyColumn(
                state = listState,
                modifier = Modifier.fillMaxSize().padding(horizontal = 14.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(rows, key = { it.detail.canonicalKey }) { row ->
                    SolutionQuestionCard(row)
                }
                item { Spacer(modifier = Modifier.height(16.dp)) }
            }

            // Thick Interactive Scrollbar + Floating Q1-Q3 Chip
            if (rows.size > 2) {
                val thumbHeightPx = (containerHeightPx * 0.16f).coerceIn(72f, 150f)
                val scrollableTrackPx = (containerHeightPx - thumbHeightPx).coerceAtLeast(1f)
                val progress = (listState.firstVisibleItemIndex.toFloat() / (rows.size - 1).coerceAtLeast(1)).coerceIn(0f, 1f)
                val thumbOffsetY = (progress * scrollableTrackPx).roundToInt()

                androidx.compose.animation.AnimatedVisibility(
                    visible = showScrollOverlay,
                    enter = fadeIn(),
                    exit = fadeOut(),
                    modifier = Modifier.align(Alignment.TopEnd)
                ) {
                    Row(
                        modifier = Modifier
                            .offset { IntOffset(0, thumbOffsetY) }
                            .padding(end = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        if (rangeLabel.isNotEmpty()) {
                            Surface(
                                shape = RoundedCornerShape(16.dp),
                                color = MemoColors.PrimaryBlue,
                                shadowElevation = 6.dp
                            ) {
                                Text(
                                    text = rangeLabel,
                                    color = Color.White,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(6.dp))
                        }

                        // Thick draggable scrollbar thumb
                        Box(
                            modifier = Modifier
                                .width(14.dp)
                                .height(64.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(
                                    Brush.verticalGradient(
                                        listOf(MemoColors.PrimaryBlueLight, MemoColors.PrimaryBlueDark)
                                    )
                                )
                                .pointerInput(rows.size) {
                                    detectVerticalDragGestures(
                                        onDragStart = { isDraggingBar = true },
                                        onDragEnd = { isDraggingBar = false },
                                        onDragCancel = { isDraggingBar = false },
                                        onVerticalDrag = { _, dragAmount ->
                                            val curIdx = listState.firstVisibleItemIndex
                                            val deltaItems = ((dragAmount / scrollableTrackPx) * rows.size).roundToInt()
                                            val target = (curIdx + deltaItems).coerceIn(0, rows.lastIndex)
                                            scope.launch { listState.scrollToItem(target) }
                                        }
                                    )
                                }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SolutionQuestionCard(row: CbtResultRow) {
    val q = row.detail
    val (cardBg, borderCol, badgeBg, badgeFg) = when (row.outcome) {
        "Correct" -> Quad(Color(0xFFF0FDF4), Color(0xFF22C55E), Color(0xFFDCFCE7), Color(0xFF15803D))
        "Wrong" -> Quad(Color(0xFFFEF2F2), Color(0xFFEF4444), Color(0xFFFEE2E2), Color(0xFFB91C1C))
        else -> Quad(Color(0xFFFFFFFF), Color(0xFFCBD5E1), Color(0xFFF1F5F9), Color(0xFF475569))
    }

    val isMarked = row.status == CbtQuestionStatus.MARKED || row.status == CbtQuestionStatus.ANSWERED_MARKED

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .shadow(6.dp, RoundedCornerShape(16.dp), ambientColor = MemoColors.ShadowTint),
        shape = RoundedCornerShape(16.dp),
        color = cardBg,
        border = BorderStroke(1.5.dp, borderCol)
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Q${row.displayNumber} • ${q.subjectName}",
                    color = MemoColors.TextPrimary,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold
                )
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                    if (isMarked) {
                        Surface(shape = RoundedCornerShape(12.dp), color = MemoColors.TintPurple) {
                            Text(
                                text = "Marked",
                                color = MemoColors.AccentPurple,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                            )
                        }
                    }
                    Surface(shape = RoundedCornerShape(12.dp), color = badgeBg) {
                        Text(
                            text = "${row.outcome} (${if (row.marksAwarded > 0) "+${row.marksAwarded}" else row.marksAwarded})",
                            color = badgeFg,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                        )
                    }
                }
            }

            if (q.sourceId == "nta_mock_2019.db" && !q.qImage.isNullOrBlank()) {
                AssetQuestionImage(assetPath = q.qImage, contentDescription = "Question ${row.displayNumber}")
                Text(
                    text = "Your Answer: ${row.selectedOptionIndex ?: "Skipped"}   |   Correct Answer: ${row.correctOptionIndex}",
                    color = MemoColors.TextPrimary,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold
                )
            } else {
                RichHtmlContent(html = q.questionHtml, fontSizePx = 14)
                val opts = listOf(1 to q.optionA, 2 to q.optionB, 3 to q.optionC, 4 to q.optionD)
                val letters = listOf("A", "B", "C", "D")
                opts.forEachIndexed { idx, (optNum, optHtml) ->
                    val isCorrect = optNum == row.correctOptionIndex
                    val isSelectedWrong = optNum == row.selectedOptionIndex && !isCorrect
                    val optBg = when {
                        isCorrect -> Color(0xFFDCFCE7)
                        isSelectedWrong -> Color(0xFFFEE2E2)
                        else -> Color.White
                    }
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = optBg,
                        border = BorderStroke(1.dp, if (isCorrect) Color(0xFF22C55E) else if (isSelectedWrong) Color(0xFFEF4444) else MemoColors.DividerLight)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(horizontal = 10.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("${letters[idx]}. ", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                            Box(modifier = Modifier.weight(1f)) {
                                RichHtmlContent(html = optHtml, fontSizePx = 13)
                            }
                            if (isCorrect) {
                                Icon(Icons.Default.CheckCircle, contentDescription = null, tint = Color(0xFF16A34A), modifier = Modifier.size(18.dp))
                            } else if (isSelectedWrong) {
                                Icon(Icons.Default.Close, contentDescription = null, tint = Color(0xFFDC2626), modifier = Modifier.size(18.dp))
                            }
                        }
                    }
                }
            }

            if (q.explanationHtml.isNotBlank()) {
                HorizontalDivider(color = MemoColors.DividerLight)
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Lightbulb, contentDescription = null, tint = MemoColors.AccentAmber, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Solution / Explanation", color = MemoColors.TextPrimary, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                }
                RichHtmlContent(html = q.explanationHtml, fontSizePx = 13)
            }
        }
    }
}

private data class Quad<A, B, C, D>(val first: A, val second: B, val third: C, val fourth: D)
