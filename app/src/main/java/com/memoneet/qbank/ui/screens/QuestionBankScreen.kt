package com.memoneet.qbank.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.FilterAlt
import androidx.compose.material.icons.filled.Folder
import androidx.compose.material.icons.filled.FormatListBulleted
import androidx.compose.material.icons.filled.HelpOutline
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Layers
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Shuffle
import androidx.compose.material.icons.filled.SignalCellularAlt
import androidx.compose.material.icons.filled.TrackChanges
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.memoneet.qbank.ui.components.CompactFilterRow
import com.memoneet.qbank.ui.components.DropdownOption
import com.memoneet.qbank.ui.components.HierarchyDropdownField
import com.memoneet.qbank.ui.theme.MemoColors
import com.memoneet.qbank.ui.viewmodel.QuestionBankUiState
import com.memoneet.qbank.ui.viewmodel.QuestionBankViewModel

@Composable
fun QuestionBankScreen(
    uiState: QuestionBankUiState,
    viewModel: QuestionBankViewModel,
    onApplySuccess: () -> Unit
) {
    Scaffold(
        containerColor = MemoColors.DeepNavyBg,
        topBar = {
            Surface(color = MemoColors.DeepNavyBg) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.MenuBook,
                        contentDescription = null,
                        tint = MemoColors.PrimaryBlueLight,
                        modifier = Modifier.size(30.dp)
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text(
                            text = buildAnnotatedString {
                                withStyle(SpanStyle(color = MemoColors.TextPrimary, fontWeight = FontWeight.Bold)) {
                                    append("Memo")
                                }
                                withStyle(SpanStyle(color = MemoColors.PrimaryBlueLight, fontWeight = FontWeight.Bold)) {
                                    append("Neet")
                                }
                            },
                            fontSize = 22.sp
                        )
                        Text(
                            text = "Question Bank",
                            color = MemoColors.TextSecondary,
                            fontSize = 12.sp
                        )
                    }
                }
            }
        }
    ) { innerPadding ->
        if (uiState.isLoading) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    CircularProgressIndicator(color = MemoColors.PrimaryBlueLight)
                    Spacer(modifier = Modifier.height(12.dp))
                    Text("Loading Question Databases...", color = MemoColors.TextSecondary)
                }
            }
            return@Scaffold
        }

        if (uiState.errorMessage != null) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .padding(24.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(uiState.errorMessage, color = MemoColors.ErrorRed, fontSize = 15.sp)
            }
            return@Scaffold
        }

        val catalog = uiState.catalog ?: return@Scaffold
        val filter = uiState.filterState
        val snap = uiState.snapshot

        val activeSubjects = remember(filter.selectedSubjectIds, catalog) {
            if (filter.selectedSubjectIds.isEmpty()) catalog.subjects.map { it.id }.toSet()
            else filter.selectedSubjectIds
        }

        val eligibleChapters = remember(catalog, activeSubjects, filter.selectedSections) {
            catalog.chapters.filter { ch ->
                ch.sourceId in activeSubjects &&
                    (filter.selectedSections.isEmpty() || (ch.section != null && ch.section in filter.selectedSections))
            }
        }

        val activeChapterUids = remember(filter.selectedChapterUids, eligibleChapters) {
            if (filter.selectedChapterUids.isEmpty()) eligibleChapters.map { it.uid }.toSet()
            else filter.selectedChapterUids
        }

        val eligibleTopics = remember(catalog, activeChapterUids) {
            catalog.topics.filter { it.chapterUid in activeChapterUids }
        }

        val activeTopicUids = remember(filter.selectedTopicUids, eligibleTopics) {
            if (filter.selectedTopicUids.isEmpty()) eligibleTopics.map { it.uid }.toSet()
            else filter.selectedTopicUids
        }

        val eligibleSubtopics = remember(catalog, activeTopicUids) {
            catalog.subtopics.filter { it.topicUid in activeTopicUids }
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 20.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            HierarchyDropdownField(
                title = "Subject",
                defaultLabel = "All Subjects",
                icon = Icons.Default.MenuBook,
                iconTint = MemoColors.PrimaryBlueLight,
                options = catalog.subjects.map { DropdownOption(it.id, it.name, it.questionCount) },
                selectedIds = filter.selectedSubjectIds,
                onToggleOption = viewModel::toggleSubject,
                onSelectAll = viewModel::selectAllSubjects,
                onClear = viewModel::clearSubjects
            )

            HierarchyDropdownField(
                title = "Chapter",
                defaultLabel = "All Chapters",
                icon = Icons.Default.Folder,
                iconTint = MemoColors.AccentAmber,
                options = eligibleChapters.map { DropdownOption(it.uid, it.name, it.questionCount) },
                selectedIds = filter.selectedChapterUids,
                onToggleOption = viewModel::toggleChapter,
                onSelectAll = { viewModel.selectAllChapters(eligibleChapters.map { it.uid }) },
                onClear = viewModel::clearChapters
            )

            HierarchyDropdownField(
                title = "Topics",
                defaultLabel = "All Topics",
                icon = Icons.Default.TrackChanges,
                iconTint = MemoColors.AccentPurple,
                options = eligibleTopics.map { DropdownOption(it.uid, it.name, it.questionCount) },
                selectedIds = filter.selectedTopicUids,
                onToggleOption = viewModel::toggleTopic,
                onSelectAll = { viewModel.selectAllTopics(eligibleTopics.map { it.uid }) },
                onClear = viewModel::clearTopics
            )

            HierarchyDropdownField(
                title = "Subtopics",
                defaultLabel = "All Subtopics",
                icon = Icons.Default.FormatListBulleted,
                iconTint = MemoColors.AccentGreen,
                options = eligibleSubtopics.map { DropdownOption(it.uid, it.name, it.questionIds.size) },
                selectedIds = filter.selectedSubtopicUids,
                onToggleOption = viewModel::toggleSubtopic,
                onSelectAll = { viewModel.selectAllSubtopics(eligibleSubtopics.map { it.uid }) },
                onClear = viewModel::clearSubtopics
            )

            // Secondary Filters Panel
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(4.dp),
                color = MemoColors.SurfaceDark,
                border = BorderStroke(1.dp, MemoColors.GoldBorder.copy(alpha = 0.85f))
            ) {
                Column {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.FilterAlt,
                                contentDescription = null,
                                tint = MemoColors.PrimaryBlueLight,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Filters",
                                color = MemoColors.TextPrimary,
                                fontSize = 15.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedButton(
                                onClick = viewModel::randomizeFilters,
                                shape = RoundedCornerShape(4.dp),
                                border = BorderStroke(1.dp, MemoColors.MutedBorder)
                            ) {
                                Icon(Icons.Default.Shuffle, contentDescription = null, modifier = Modifier.size(15.dp))
                                Spacer(modifier = Modifier.width(5.dp))
                                Text("Random", fontSize = 12.sp, color = MemoColors.TextPrimary)
                            }
                            OutlinedButton(
                                onClick = viewModel::resetAllFilters,
                                shape = RoundedCornerShape(4.dp),
                                border = BorderStroke(1.dp, MemoColors.MutedBorder)
                            ) {
                                Icon(Icons.Default.Refresh, contentDescription = null, modifier = Modifier.size(15.dp))
                                Spacer(modifier = Modifier.width(5.dp))
                                Text("Reset All", fontSize = 12.sp, color = MemoColors.TextPrimary)
                            }
                        }
                    }

                    HorizontalDivider(color = MemoColors.MutedBorder)

                    CompactFilterRow(
                        label = "Section",
                        icon = Icons.Default.Layers,
                        iconTint = MemoColors.PrimaryBlueLight,
                        options = catalog.sections.map { DropdownOption(it, it) },
                        selectedIds = filter.selectedSections,
                        onToggleOption = viewModel::toggleSection,
                        onSelectAll = { viewModel.selectAllSections(catalog.sections) },
                        onClear = viewModel::clearSections
                    )
                    HorizontalDivider(color = MemoColors.MutedBorder.copy(alpha = 0.5f))

                    CompactFilterRow(
                        label = "Difficulty",
                        icon = Icons.Default.SignalCellularAlt,
                        iconTint = MemoColors.AccentPurple,
                        options = catalog.difficulties.map { DropdownOption(it, it) },
                        selectedIds = filter.selectedDifficulties,
                        onToggleOption = viewModel::toggleDifficulty,
                        onSelectAll = { viewModel.selectAllDifficulties(catalog.difficulties) },
                        onClear = viewModel::clearDifficulties
                    )
                    HorizontalDivider(color = MemoColors.MutedBorder.copy(alpha = 0.5f))

                    CompactFilterRow(
                        label = "Question Type",
                        icon = Icons.Default.HelpOutline,
                        iconTint = MemoColors.PrimaryBlueLight,
                        options = catalog.questionTypes.map { DropdownOption(it, it) },
                        selectedIds = filter.selectedQuestionTypes,
                        onToggleOption = viewModel::toggleQuestionType,
                        onSelectAll = { viewModel.selectAllQuestionTypes(catalog.questionTypes) },
                        onClear = viewModel::clearQuestionTypes
                    )
                    HorizontalDivider(color = MemoColors.MutedBorder.copy(alpha = 0.5f))

                    val statusOptions = listOf(
                        DropdownOption("Never Used (CBT)", "Never Used (CBT)"),
                        DropdownOption("Never Used (Stylus)", "Never Used (Stylus)"),
                        DropdownOption("Attempted", "Attempted"),
                        DropdownOption("Correct", "Correct"),
                        DropdownOption("Incorrect", "Incorrect")
                    )
                    CompactFilterRow(
                        label = "Status",
                        icon = Icons.Default.CheckCircle,
                        iconTint = MemoColors.AccentGreen,
                        options = statusOptions,
                        selectedIds = filter.selectedStatusFilters,
                        onToggleOption = viewModel::toggleStatusFilter,
                        onSelectAll = {},
                        onClear = viewModel::clearStatusFilters
                    )
                    HorizontalDivider(color = MemoColors.MutedBorder.copy(alpha = 0.5f))

                    CompactFilterRow(
                        label = "Syllabus",
                        icon = Icons.Default.CalendarToday,
                        iconTint = MemoColors.AccentAmber,
                        options = catalog.syllabusUpdates.map { DropdownOption(it, it) },
                        selectedIds = filter.selectedSyllabusUpdates,
                        onToggleOption = viewModel::toggleSyllabus,
                        onSelectAll = { viewModel.selectAllSyllabus(catalog.syllabusUpdates) },
                        onClear = viewModel::clearSyllabus
                    )
                    HorizontalDivider(color = MemoColors.MutedBorder.copy(alpha = 0.5f))

                    val ncertOptions = listOf(
                        DropdownOption("2022", "NCERT 2022"),
                        DropdownOption("2023", "NCERT 2023")
                    )
                    CompactFilterRow(
                        label = "NCERT Year",
                        icon = Icons.Default.Description,
                        iconTint = MemoColors.PrimaryBlueLight,
                        options = ncertOptions,
                        selectedIds = filter.selectedNcertYears,
                        onToggleOption = viewModel::toggleNcertYear,
                        onSelectAll = {},
                        onClear = viewModel::clearNcertYears
                    )
                    HorizontalDivider(color = MemoColors.MutedBorder.copy(alpha = 0.5f))

                    CompactFilterRow(
                        label = "Bookmarks",
                        icon = Icons.Default.Bookmark,
                        iconTint = MemoColors.AccentPink,
                        options = listOf(DropdownOption("BOOKMARKED", "Bookmarked Only")),
                        selectedIds = if (filter.bookmarkedOnly) setOf("BOOKMARKED") else emptySet(),
                        onToggleOption = { viewModel.toggleBookmarkedOnly() },
                        onSelectAll = {},
                        onClear = { if (filter.bookmarkedOnly) viewModel.toggleBookmarkedOnly() }
                    )

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(MemoColors.SurfaceElevated)
                            .padding(horizontal = 14.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Default.Info, contentDescription = null, tint = MemoColors.PrimaryBlueLight, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Select options from above to get your desired question set.",
                            color = MemoColors.TextSecondary,
                            fontSize = 12.sp
                        )
                    }
                }
            }

            // Bottom Question Summary
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(4.dp),
                color = MemoColors.SurfaceDark,
                border = BorderStroke(1.dp, MemoColors.GoldBorder)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column {
                        Text("Total Questions", color = MemoColors.TextSecondary, fontSize = 12.sp)
                        Text(
                            text = "%,d".format(snap?.totalMatchingQuestions ?: 0),
                            color = MemoColors.PrimaryBlueLight,
                            fontSize = 22.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    SummaryCountCell("Selected Subjects", filter.selectedSubjectIds.size, MemoColors.AccentGreen)
                    SummaryCountCell("Selected Chapters", filter.selectedChapterUids.size, MemoColors.AccentPurple)
                    SummaryCountCell("Selected Topics", filter.selectedTopicUids.size, MemoColors.PrimaryBlueLight)
                }
            }

            Button(
                onClick = {
                    if (viewModel.freezeFiltersForConfig()) {
                        onApplySuccess()
                    }
                },
                enabled = (snap?.totalMatchingQuestions ?: 0) > 0,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp),
                shape = RoundedCornerShape(4.dp),
                colors = ButtonDefaults.buttonColors(containerColor = MemoColors.PrimaryBlue)
            ) {
                Icon(Icons.Default.PlayArrow, contentDescription = null, tint = Color.White)
                Spacer(modifier = Modifier.width(8.dp))
                Text("Apply Filters", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = Color.White)
                Spacer(modifier = Modifier.width(6.dp))
                Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null, tint = Color.White)
            }

            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

@Composable
private fun SummaryCountCell(label: String, count: Int, accent: Color) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(label, color = MemoColors.TextSecondary, fontSize = 11.sp)
        Text("$count", color = accent, fontSize = 18.sp, fontWeight = FontWeight.Bold)
    }
}
