package com.memoneet.qbank.ui.screens.cbt

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Analytics
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.FilterList
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.StayCurrentLandscape
import androidx.compose.material.icons.filled.StayCurrentPortrait
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.memoneet.qbank.domain.model.CbtExamState
import com.memoneet.qbank.domain.model.CbtQuestionStatus
import com.memoneet.qbank.domain.model.CbtResultFilter
import com.memoneet.qbank.domain.model.CbtResultSort
import com.memoneet.qbank.domain.model.CbtResultStatus
import com.memoneet.qbank.ui.viewmodel.CbtEngine
import kotlinx.coroutines.launch

/**
 * Completely dedicated, premium Post-Submit Analysis & Solutions Suite:
 * - Deep navy-indigo gradient header with Back, Title, Orientation Toggle, Quick-Jump Palette, and Filter Icon.
 * - Topmost two switchable full-width tabs: [Summary & Analysis] | [Solutions & Review].
 * - Smart dynamic context filter chips right below header: Subject chips if multi-subject, Chapter chips otherwise.
 * - Filter bottom sheet from header Filter icon: Wrong, Correct, Skipped, Marked for Review, Answered & Marked,
 *   Not Visited, Bookmarked + Sort options.
 */
@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun CbtResultScreen(
    state: CbtExamState,
    onToggleOrientation: () -> Unit,
    onToggleBookmark: (canonicalKey: String, sourceId: String, uniqueId: Long) -> Unit,
    onRetakeTest: () -> Unit,
    onBackHome: () -> Unit,
    modifier: Modifier = Modifier
) {
    val scoreCard = remember(state.questions, state.responses, state.elapsedSeconds) {
        CbtEngine.computeScoreCard(state)
    }

    var selectedTab by remember { mutableIntStateOf(0) } // 0 = Summary & Analysis, 1 = Solutions & Review
    var statusFilter by remember { mutableStateOf(CbtResultFilter.ALL) }
    var groupFilter by remember { mutableStateOf<String?>(null) }
    var sortOrder by remember { mutableStateOf(CbtResultSort.QUESTION_ORDER) }
    var showFilterSheet by remember { mutableStateOf(false) }
    var showJumpPalette by remember { mutableStateOf(false) }

    val solutionsListState = rememberLazyListState()
    val scope = rememberCoroutineScope()

    // Automatically show Subject chips when full-length or 2+ subjects; Chapter chips otherwise!
    val distinctSubjects = remember(scoreCard) { scoreCard.bySubject.map { it.name } }
    val distinctChapters = remember(scoreCard) { scoreCard.byChapter.map { it.name } }
    val useSubjectChips = distinctSubjects.size > 1
    val contextChips = remember(scoreCard, useSubjectChips) {
        if (useSubjectChips) scoreCard.bySubject else scoreCard.byChapter
    }

    val filteredRows = remember(scoreCard, statusFilter, groupFilter, sortOrder, state.bookmarkedKeys, useSubjectChips) {
        val base = scoreCard.rows.filter { row ->
            val groupOk = groupFilter == null || (if (useSubjectChips) row.subject == groupFilter else row.chapter == groupFilter)
            val statusOk = when (statusFilter) {
                CbtResultFilter.ALL -> true
                CbtResultFilter.CORRECT -> row.resultStatus == CbtResultStatus.CORRECT
                CbtResultFilter.WRONG -> row.resultStatus == CbtResultStatus.WRONG
                CbtResultFilter.SKIPPED -> row.resultStatus == CbtResultStatus.SKIPPED
                CbtResultFilter.MARKED -> row.paletteStatus == CbtQuestionStatus.MARKED || row.paletteStatus == CbtQuestionStatus.ANSWERED_MARKED
                CbtResultFilter.ANSWERED_MARKED -> row.paletteStatus == CbtQuestionStatus.ANSWERED_MARKED
                CbtResultFilter.NOT_VISITED -> row.paletteStatus == CbtQuestionStatus.NOT_VISITED
                CbtResultFilter.BOOKMARKED -> row.canonicalKey in state.bookmarkedKeys
            }
            groupOk && statusOk
        }
        when (sortOrder) {
            CbtResultSort.QUESTION_ORDER -> base.sortedBy { it.displayNo }
            CbtResultSort.WRONG_FIRST -> base.sortedWith(
                compareBy<com.memoneet.qbank.domain.model.CbtQuestionResult> {
                    when (it.resultStatus) {
                        CbtResultStatus.WRONG -> 0
                        CbtResultStatus.SKIPPED -> 1
                        CbtResultStatus.CORRECT -> 2
                    }
                }.thenBy { it.displayNo }
            )
            CbtResultSort.SKIPPED_FIRST -> base.sortedWith(
                compareBy<com.memoneet.qbank.domain.model.CbtQuestionResult> {
                    when (it.resultStatus) {
                        CbtResultStatus.SKIPPED -> 0
                        CbtResultStatus.WRONG -> 1
                        CbtResultStatus.CORRECT -> 2
                    }
                }.thenBy { it.displayNo }
            )
            CbtResultSort.TIME_DESC -> base.sortedByDescending { it.timeSpentSeconds }
        }
    }

    val activeFilterCount = (if (statusFilter != CbtResultFilter.ALL) 1 else 0) +
        (if (sortOrder != CbtResultSort.QUESTION_ORDER) 1 else 0)

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(ResultColors.BackdropGradient)
    ) {
        // 1. Deep Navy-Indigo Premium Top Header
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(ResultColors.HeaderGradient)
                .padding(horizontal = 6.dp, vertical = 6.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    IconButton(onClick = onBackHome) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back to Question Bank",
                            tint = Color.White,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = state.config?.title ?: "Test Results",
                            color = Color.White,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "Score ${scoreCard.score}/${scoreCard.maxScore}  •  ${"%.0f".format(scoreCard.accuracyPercent)}% accuracy  •  ${scoreCard.totalQuestions} Qs",
                            color = Color(0xFFBFDBFE),
                            fontSize = 11.sp,
                            maxLines = 1
                        )
                    }
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    if (selectedTab == 1) {
                        IconButton(onClick = { showJumpPalette = true }) {
                            Icon(
                                imageVector = Icons.Default.GridView,
                                contentDescription = "Jump to question",
                                tint = Color.White,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                    IconButton(onClick = onToggleOrientation) {
                        Icon(
                            imageVector = if (state.isLandscape) Icons.Default.StayCurrentPortrait else Icons.Default.StayCurrentLandscape,
                            contentDescription = "Toggle orientation",
                            tint = Color.White,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    Box {
                        IconButton(onClick = { showFilterSheet = true }) {
                            Icon(
                                imageVector = Icons.Default.FilterList,
                                contentDescription = "Filter solutions",
                                tint = Color.White,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                        if (activeFilterCount > 0) {
                            Box(
                                modifier = Modifier
                                    .align(Alignment.TopEnd)
                                    .padding(top = 8.dp, end = 8.dp)
                                    .size(9.dp)
                                    .background(Color(0xFFFBBF24), CircleShape)
                                    .border(1.dp, ResultColors.HeaderEnd, CircleShape)
                            )
                        }
                    }
                }
            }
        }

        // 2. Topmost Two Switchable Full-Width Tabs
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color.White)
                .padding(horizontal = 12.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            FullWidthTabPill(
                label = "Summary & Analysis",
                icon = Icons.Default.Analytics,
                selected = selectedTab == 0,
                onClick = { selectedTab = 0 },
                modifier = Modifier.weight(1f)
            )
            FullWidthTabPill(
                label = "Solutions (${filteredRows.size})",
                icon = Icons.Default.MenuBook,
                selected = selectedTab == 1,
                onClick = { selectedTab = 1 },
                modifier = Modifier.weight(1f)
            )
        }

        // 3. Dynamic Context Filter Chips Strip (Subjects for multi-subject tests, Chapters otherwise!)
        if (selectedTab == 1 || contextChips.size > 1) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color.White.copy(alpha = 0.86f))
                    .horizontalScroll(rememberScrollState())
                    .padding(horizontal = 12.dp, vertical = 7.dp),
                horizontalArrangement = Arrangement.spacedBy(7.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                ContextFilterChip(
                    label = if (useSubjectChips) "All Subjects (${scoreCard.totalQuestions})" else "All Chapters (${scoreCard.totalQuestions})",
                    selected = groupFilter == null,
                    accent = Color(0xFF1D4ED8),
                    onClick = {
                        groupFilter = null
                        scope.launch { solutionsListState.scrollToItem(0) }
                    }
                )
                contextChips.forEach { grp ->
                    ContextFilterChip(
                        label = "${grp.name} (${grp.total})",
                        selected = groupFilter == grp.name,
                        accent = Color(0xFF1D4ED8),
                        onClick = {
                            groupFilter = if (groupFilter == grp.name) null else grp.name
                            if (selectedTab == 0) selectedTab = 1
                            scope.launch { solutionsListState.scrollToItem(0) }
                        }
                    )
                }

                // Active status chip quick clear
                if (statusFilter != CbtResultFilter.ALL) {
                    Surface(
                        color = Color(0xFF0F172A),
                        shape = RoundedCornerShape(20.dp),
                        modifier = Modifier.clickable {
                            statusFilter = CbtResultFilter.ALL
                            scope.launch { solutionsListState.scrollToItem(0) }
                        }
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(statusFilter.label, color = Color.White, fontSize = 11.5.sp, fontWeight = FontWeight.Bold)
                            Icon(Icons.Default.Close, contentDescription = "Clear status filter", tint = Color.White, modifier = Modifier.size(13.dp))
                        }
                    }
                }
            }
            HorizontalDivider(color = ResultColors.Divider)
        }

        // 4. Tab Body
        Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
            if (selectedTab == 0) {
                ResultAnalysisTab(
                    scoreCard = scoreCard,
                    useSubjectBreakdown = useSubjectChips,
                    onJumpToSolutions = { filter, grp ->
                        statusFilter = filter
                        groupFilter = grp
                        selectedTab = 1
                        scope.launch { solutionsListState.scrollToItem(0) }
                    },
                    onRetakeTest = onRetakeTest,
                    onBackHome = onBackHome
                )
            } else {
                ResultSolutionsTab(
                    rows = filteredRows,
                    listState = solutionsListState,
                    bookmarkedKeys = state.bookmarkedKeys,
                    onToggleBookmark = onToggleBookmark,
                    onResetFilters = {
                        statusFilter = CbtResultFilter.ALL
                        groupFilter = null
                        sortOrder = CbtResultSort.QUESTION_ORDER
                    }
                )
            }
        }
    }

    // Filter & Sort Modal Bottom Sheet (triggered from header Filter icon)
    if (showFilterSheet) {
        ModalBottomSheet(
            onDismissRequest = { showFilterSheet = false },
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
            containerColor = Color.White
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
                    .padding(bottom = 26.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Filter & Sort Solutions", fontSize = 17.sp, fontWeight = FontWeight.ExtraBold, color = ResultColors.TextPrimary)
                    Text(
                        text = "Reset",
                        color = Color(0xFF1D4ED8),
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp,
                        modifier = Modifier.clickable {
                            statusFilter = CbtResultFilter.ALL
                            groupFilter = null
                            sortOrder = CbtResultSort.QUESTION_ORDER
                        }
                    )
                }

                Text("QUESTION STATUS", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = ResultColors.TextMuted)
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    val statusCounts = mapOf(
                        CbtResultFilter.ALL to scoreCard.totalQuestions,
                        CbtResultFilter.CORRECT to scoreCard.totalCorrect,
                        CbtResultFilter.WRONG to scoreCard.totalWrong,
                        CbtResultFilter.SKIPPED to scoreCard.totalSkipped,
                        CbtResultFilter.MARKED to (scoreCard.totalMarkedOnly + scoreCard.totalAnsweredMarked),
                        CbtResultFilter.ANSWERED_MARKED to scoreCard.totalAnsweredMarked,
                        CbtResultFilter.NOT_VISITED to scoreCard.totalNotVisited,
                        CbtResultFilter.BOOKMARKED to scoreCard.rows.count { it.canonicalKey in state.bookmarkedKeys }
                    )
                    CbtResultFilter.entries.forEach { f ->
                        val chipColor = when (f) {
                            CbtResultFilter.CORRECT -> ResultColors.CorrectAccent
                            CbtResultFilter.WRONG -> ResultColors.WrongAccent
                            CbtResultFilter.SKIPPED -> ResultColors.SkippedAccent
                            CbtResultFilter.MARKED, CbtResultFilter.ANSWERED_MARKED -> ResultColors.MarkedAccent
                            CbtResultFilter.NOT_VISITED -> ResultColors.NotVisitedAccent
                            CbtResultFilter.BOOKMARKED -> Color(0xFFD97706)
                            CbtResultFilter.ALL -> Color(0xFF1D4ED8)
                        }
                        ContextFilterChip(
                            label = "${f.label} (${statusCounts[f] ?: 0})",
                            selected = statusFilter == f,
                            accent = chipColor,
                            onClick = {
                                statusFilter = f
                                selectedTab = 1
                                showFilterSheet = false
                                scope.launch { solutionsListState.scrollToItem(0) }
                            }
                        )
                    }
                }

                HorizontalDivider(color = ResultColors.Divider)
                Text("SORT ORDER", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = ResultColors.TextMuted)
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    CbtResultSort.entries.forEach { s ->
                        ContextFilterChip(
                            label = s.label,
                            selected = sortOrder == s,
                            accent = Color(0xFF0F172A),
                            onClick = {
                                sortOrder = s
                                selectedTab = 1
                                showFilterSheet = false
                                scope.launch { solutionsListState.scrollToItem(0) }
                            }
                        )
                    }
                }
            }
        }
    }

    // Quick-Jump Color-Coded Question Grid Modal
    if (showJumpPalette) {
        Dialog(onDismissRequest = { showJumpPalette = false }) {
            Surface(
                color = Color.White,
                shape = RoundedCornerShape(20.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Jump to Question (${filteredRows.size})", fontWeight = FontWeight.Bold, fontSize = 15.sp, color = ResultColors.TextPrimary)
                        IconButton(onClick = { showJumpPalette = false }) {
                            Icon(Icons.Default.Close, contentDescription = "Close palette", tint = ResultColors.TextMuted, modifier = Modifier.size(20.dp))
                        }
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Box(modifier = Modifier.height(260.dp).fillMaxWidth().verticalScroll(rememberScrollState())) {
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            filteredRows.forEachIndexed { idx, r ->
                                val sc = cardSchemeFor(r)
                                Surface(
                                    color = sc.badgeBg,
                                    border = BorderStroke(1.dp, sc.accent),
                                    shape = RoundedCornerShape(8.dp),
                                    modifier = Modifier
                                        .size(width = 44.dp, height = 34.dp)
                                        .clickable {
                                            showJumpPalette = false
                                            scope.launch { solutionsListState.scrollToItem(idx) }
                                        }
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Text(
                                            text = "${r.displayNo}",
                                            color = sc.accent,
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.Bold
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
}

@Composable
private fun FullWidthTabPill(
    label: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        color = if (selected) Color(0xFF1D4ED8) else Color(0xFFF1F5F9),
        shape = RoundedCornerShape(12.dp),
        modifier = modifier
            .height(42.dp)
            .clickable(onClick = onClick)
    ) {
        Row(
            modifier = Modifier.fillMaxSize().padding(horizontal = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = if (selected) Color.White else ResultColors.TextSecondary,
                modifier = Modifier.size(17.dp)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = label,
                color = if (selected) Color.White else ResultColors.TextSecondary,
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun ContextFilterChip(
    label: String,
    selected: Boolean,
    accent: Color,
    onClick: () -> Unit
) {
    Surface(
        color = if (selected) accent else Color.White,
        border = BorderStroke(1.dp, if (selected) accent else Color(0xFFCBD5E1)),
        shape = RoundedCornerShape(20.dp),
        modifier = Modifier.clickable(onClick = onClick)
    ) {
        Text(
            text = label,
            color = if (selected) Color.White else ResultColors.TextSecondary,
            fontSize = 11.5.sp,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.SemiBold,
            maxLines = 1,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
        )
    }
}
