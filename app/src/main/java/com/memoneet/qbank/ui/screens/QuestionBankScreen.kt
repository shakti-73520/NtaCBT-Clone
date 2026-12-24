package com.memoneet.qbank.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Assessment
import androidx.compose.material.icons.filled.AutoStories
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.Bookmarks
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Computer
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.FilterAlt
import androidx.compose.material.icons.filled.Folder
import androidx.compose.material.icons.filled.FormatListBulleted
import androidx.compose.material.icons.filled.Group
import androidx.compose.material.icons.filled.Help
import androidx.compose.material.icons.filled.HelpOutline
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Layers
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Shuffle
import androidx.compose.material.icons.filled.SignalCellularAlt
import androidx.compose.material.icons.filled.TrackChanges
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import kotlinx.coroutines.launch
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.memoneet.qbank.ui.components.CompactFilterRow
import com.memoneet.qbank.ui.components.DecorativeScreenBackground
import com.memoneet.qbank.ui.components.DropdownOption
import com.memoneet.qbank.ui.components.HierarchyDropdownField
import com.memoneet.qbank.ui.components.SparkleAccent
import com.memoneet.qbank.ui.theme.MemoColors
import com.memoneet.qbank.ui.viewmodel.QuestionBankUiState
import com.memoneet.qbank.ui.viewmodel.QuestionBankViewModel

@Composable
fun QuestionBankScreen(
    uiState: QuestionBankUiState,
    viewModel: QuestionBankViewModel,
    onApplySuccess: () -> Unit,
    onOpenCbtHistory: () -> Unit = {}
) {
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val showComingSoon: (String) -> Unit = { name ->
        scope.launch {
            snackbarHostState.currentSnackbarData?.dismiss()
            snackbarHostState.showSnackbar("$name — coming in next phase")
        }
    }

    Box(modifier = Modifier.fillMaxSize().background(MemoColors.LavenderBg)) {
        DecorativeScreenBackground()
        Scaffold(
            containerColor = Color.Transparent,
            snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(MemoColors.LavenderBg)
                    .padding(horizontal = 20.dp, vertical = 14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(46.dp)
                            .shadow(6.dp, RoundedCornerShape(14.dp), ambientColor = MemoColors.ShadowTint)
                            .background(
                                Brush.linearGradient(
                                    listOf(MemoColors.PrimaryBlueLight, MemoColors.PrimaryBlueDark)
                                ),
                                RoundedCornerShape(14.dp)
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.MenuBook,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(26.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text(
                            text = buildAnnotatedString {
                                withStyle(SpanStyle(color = MemoColors.TextPrimary, fontWeight = FontWeight.ExtraBold)) {
                                    append("Neet")
                                }
                                withStyle(SpanStyle(color = MemoColors.PrimaryBlue, fontWeight = FontWeight.ExtraBold)) {
                                    append("Db")
                                }
                            },
                            fontSize = 24.sp
                        )
                        Text(
                            text = "Question Bank",
                            color = MemoColors.TextSecondary,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                    HeaderQuickIcon(
                        icon = Icons.Default.AutoStories,
                        tint = MemoColors.AccentPink,
                        bg = MemoColors.TintPink,
                        desc = "Mistake Book",
                        onClick = { showComingSoon("Mistake Book") }
                    )
                    HeaderQuickIcon(
                        icon = Icons.Default.Computer,
                        tint = MemoColors.PrimaryBlue,
                        bg = MemoColors.TintBlue,
                        desc = "CBT Solved History",
                        onClick = onOpenCbtHistory
                    )
                    HeaderQuickIcon(
                        icon = Icons.Default.Edit,
                        tint = MemoColors.AccentPurple,
                        bg = MemoColors.TintPurple,
                        desc = "Stylus Solved History",
                        onClick = { showComingSoon("Stylus Solved History") }
                    )
                    HeaderQuickIcon(
                        icon = Icons.Default.Assessment,
                        tint = MemoColors.AccentGreen,
                        bg = MemoColors.TintGreen,
                        desc = "Total Summary",
                        onClick = { showComingSoon("Total Summary") }
                    )
                    HeaderQuickIcon(
                        icon = Icons.Default.Bookmarks,
                        tint = MemoColors.AccentAmber,
                        bg = MemoColors.TintAmber,
                        desc = "Bookmarks",
                        onClick = { showComingSoon("Bookmarks") }
                    )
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
                    CircularProgressIndicator(color = MemoColors.PrimaryBlue)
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
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            HierarchyDropdownField(
                title = "Subject",
                defaultLabel = "All Subjects",
                icon = Icons.Default.MenuBook,
                iconTint = MemoColors.PrimaryBlue,
                iconBg = MemoColors.TintBlue,
                options = catalog.subjects.map { DropdownOption(it.id, it.name, it.questionCount) },
                selectedIds = filter.selectedSubjectIds,
                onToggleOption = viewModel::toggleSubject,
                onSelectAll = viewModel::selectAllSubjects,
                onClear = viewModel::clearSubjects
            )

            val subjectFullName: (String) -> String = { sourceId ->
                catalog.subjects.firstOrNull { it.id == sourceId }?.name ?: sourceId
            }

            val smartChapterAbbrev: (String) -> String = { chapterUid ->
                val raw = catalog.chapters.firstOrNull { it.uid == chapterUid }?.name ?: chapterUid
                val cleaned = raw.replace(Regex("^\\d+\\.?\\s*"), "").trim()
                if (cleaned.length <= 18) cleaned
                else cleaned.split(" ").filter { it.length > 2 }.take(2).joinToString(" ").ifEmpty { cleaned.take(16) }
            }

            HierarchyDropdownField(
                title = "Chapter",
                defaultLabel = "All Chapters",
                icon = Icons.Default.Folder,
                iconTint = MemoColors.AccentAmber,
                iconBg = MemoColors.TintAmber,
                options = eligibleChapters.map {
                    DropdownOption(it.uid, it.name, it.questionCount, groupTag = subjectFullName(it.sourceId))
                },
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
                iconBg = MemoColors.TintPurple,
                options = eligibleTopics.map {
                    DropdownOption(it.uid, it.name, it.questionCount, groupTag = smartChapterAbbrev(it.chapterUid))
                },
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
                iconBg = MemoColors.TintGreen,
                options = eligibleSubtopics.map { DropdownOption(it.uid, it.name, it.questionIds.size) },
                selectedIds = filter.selectedSubtopicUids,
                onToggleOption = viewModel::toggleSubtopic,
                onSelectAll = { viewModel.selectAllSubtopics(eligibleSubtopics.map { it.uid }) },
                onClear = viewModel::clearSubtopics
            )

            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .shadow(
                        elevation = 8.dp,
                        shape = RoundedCornerShape(18.dp),
                        ambientColor = MemoColors.ShadowTint,
                        spotColor = MemoColors.ShadowTint
                    ),
                shape = RoundedCornerShape(18.dp),
                color = MemoColors.CardWhite
            ) {
                Column {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(34.dp)
                                    .background(MemoColors.TintBlue, CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.FilterAlt,
                                    contentDescription = null,
                                    tint = MemoColors.PrimaryBlue,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(10.dp))
                            Text(
                                text = "Filters",
                                color = MemoColors.TextPrimary,
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            PillActionChip(
                                label = "Random",
                                icon = Icons.Default.Shuffle,
                                onClick = viewModel::randomizeFilters
                            )
                            PillActionChip(
                                label = "Reset All",
                                icon = Icons.Default.Refresh,
                                onClick = viewModel::resetAllFilters
                            )
                        }
                    }

                    HorizontalDivider(color = MemoColors.DividerLight)

                    CompactFilterRow(
                        label = "Section",
                        icon = Icons.Default.Layers,
                        iconTint = MemoColors.PrimaryBlue,
                        options = catalog.sections.map { DropdownOption(it, it) },
                        selectedIds = filter.selectedSections,
                        onToggleOption = viewModel::toggleSection,
                        onSelectAll = { viewModel.selectAllSections(catalog.sections) },
                        onClear = viewModel::clearSections
                    )
                    HorizontalDivider(color = MemoColors.DividerLight)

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
                    HorizontalDivider(color = MemoColors.DividerLight)

                    CompactFilterRow(
                        label = "Question Type",
                        icon = Icons.Default.Help,
                        iconTint = MemoColors.PrimaryBlue,
                        options = catalog.questionTypes.map { DropdownOption(it, it) },
                        selectedIds = filter.selectedQuestionTypes,
                        onToggleOption = viewModel::toggleQuestionType,
                        onSelectAll = { viewModel.selectAllQuestionTypes(catalog.questionTypes) },
                        onClear = viewModel::clearQuestionTypes
                    )
                    HorizontalDivider(color = MemoColors.DividerLight)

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
                    HorizontalDivider(color = MemoColors.DividerLight)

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
                    HorizontalDivider(color = MemoColors.DividerLight)

                    val ncertOptions = listOf(
                        DropdownOption("2022", "NCERT 2022"),
                        DropdownOption("2023", "NCERT 2023")
                    )
                    CompactFilterRow(
                        label = "NCERT Year",
                        icon = Icons.Default.Description,
                        iconTint = MemoColors.PrimaryBlue,
                        options = ncertOptions,
                        selectedIds = filter.selectedNcertYears,
                        onToggleOption = viewModel::toggleNcertYear,
                        onSelectAll = {},
                        onClear = viewModel::clearNcertYears
                    )
                    HorizontalDivider(color = MemoColors.DividerLight)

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
                            .padding(horizontal = 14.dp, vertical = 10.dp)
                            .background(MemoColors.SoftTintBg, RoundedCornerShape(12.dp))
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            Icons.Default.Info,
                            contentDescription = null,
                            tint = MemoColors.PrimaryBlue,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Select options from above to get your desired question set.",
                            color = MemoColors.TextSecondary,
                            fontSize = 12.sp
                        )
                    }
                }
            }

            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .shadow(
                        elevation = 8.dp,
                        shape = RoundedCornerShape(18.dp),
                        ambientColor = MemoColors.ShadowTint,
                        spotColor = MemoColors.ShadowTint
                    ),
                shape = RoundedCornerShape(18.dp),
                color = MemoColors.CardWhite
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    SummaryStatItem(
                        icon = Icons.Default.HelpOutline,
                        iconTint = MemoColors.PrimaryBlue,
                        iconBg = MemoColors.TintBlue,
                        label = "Total Questions",
                        value = "%,d".format(snap?.totalMatchingQuestions ?: 0),
                        valueColor = MemoColors.PrimaryBlue
                    )
                    SummaryStatItem(
                        icon = Icons.Default.Group,
                        iconTint = MemoColors.AccentGreen,
                        iconBg = MemoColors.TintGreen,
                        label = "Selected Subjects",
                        value = "${filter.selectedSubjectIds.size}",
                        valueColor = MemoColors.AccentGreen
                    )
                    SummaryStatItem(
                        icon = Icons.Default.MenuBook,
                        iconTint = MemoColors.AccentPurple,
                        iconBg = MemoColors.TintPurple,
                        label = "Selected Chapters",
                        value = "${filter.selectedChapterUids.size}",
                        valueColor = MemoColors.AccentPurple
                    )
                    SummaryStatItem(
                        icon = Icons.Default.FormatListBulleted,
                        iconTint = MemoColors.AccentAmber,
                        iconBg = MemoColors.TintAmber,
                        label = "Selected Topics",
                        value = "${filter.selectedTopicUids.size}",
                        valueColor = MemoColors.PrimaryBlue
                    )
                }
            }

            val canApply = (snap?.totalMatchingQuestions ?: 0) > 0
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                SparkleAccent(flipHorizontal = false)
                Spacer(modifier = Modifier.width(6.dp))
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(54.dp)
                        .shadow(
                            elevation = if (canApply) 10.dp else 0.dp,
                            shape = RoundedCornerShape(28.dp),
                            ambientColor = MemoColors.PrimaryBlue.copy(alpha = 0.4f),
                            spotColor = MemoColors.PrimaryBlue.copy(alpha = 0.4f)
                        )
                        .clip(RoundedCornerShape(28.dp))
                        .background(
                            if (canApply) {
                                Brush.horizontalGradient(
                                    listOf(MemoColors.PrimaryBlueLight, MemoColors.PrimaryBlueDark)
                                )
                            } else {
                                Brush.horizontalGradient(
                                    listOf(Color(0xFFCBD5E1), Color(0xFF94A3B8))
                                )
                            }
                        )
                        .clickable(enabled = canApply) {
                            if (viewModel.freezeFiltersForConfig()) {
                                onApplySuccess()
                            }
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.PlayArrow, contentDescription = null, tint = Color.White)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Apply Filters",
                            color = Color.White,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null, tint = Color.White)
                    }
                }
                Spacer(modifier = Modifier.width(6.dp))
                SparkleAccent(flipHorizontal = true)
            }
        }
    }
    }
}

@Composable
private fun HeaderQuickIcon(
    icon: ImageVector,
    tint: Color,
    bg: Color,
    desc: String,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .size(40.dp)
            .shadow(4.dp, CircleShape, ambientColor = MemoColors.ShadowTint)
            .clip(CircleShape)
            .background(bg)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Icon(icon, contentDescription = desc, tint = tint, modifier = Modifier.size(20.dp))
    }
}

@Composable
private fun PillActionChip(
    label: String,
    icon: ImageVector,
    onClick: () -> Unit
) {
    Surface(
        modifier = Modifier.clickable(onClick = onClick),
        shape = RoundedCornerShape(20.dp),
        color = MemoColors.PillBg
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(icon, contentDescription = null, tint = MemoColors.PrimaryBlue, modifier = Modifier.size(15.dp))
            Spacer(modifier = Modifier.width(5.dp))
            Text(label, fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = MemoColors.TextPrimary)
        }
    }
}

@Composable
private fun SummaryStatItem(
    icon: ImageVector,
    iconTint: Color,
    iconBg: Color,
    label: String,
    value: String,
    valueColor: Color
) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            modifier = Modifier
                .size(32.dp)
                .background(iconBg, RoundedCornerShape(10.dp)),
            contentAlignment = Alignment.Center
        ) {
            Icon(icon, contentDescription = null, tint = iconTint, modifier = Modifier.size(18.dp))
        }
        Spacer(modifier = Modifier.width(7.dp))
        Column {
            Text(label, color = MemoColors.TextSecondary, fontSize = 11.sp)
            Text(value, color = valueColor, fontSize = 17.sp, fontWeight = FontWeight.ExtraBold)
        }
    }
}
