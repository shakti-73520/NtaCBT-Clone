package com.memoneet.qbank.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Computer
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.FilterAlt
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.memoneet.qbank.domain.model.SolvingMode
import com.memoneet.qbank.ui.theme.MemoColors
import com.memoneet.qbank.ui.viewmodel.QuestionBankUiState
import com.memoneet.qbank.ui.viewmodel.QuestionBankViewModel

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun TestConfigScreen(
    uiState: QuestionBankUiState,
    viewModel: QuestionBankViewModel,
    onEditFilters: () -> Unit
) {
    val snap = uiState.frozenSnapshot ?: uiState.snapshot ?: return
    val filter = snap.filterState
    val availableUnused = when (uiState.solvingMode) {
        SolvingMode.CBT -> snap.eligibleCbtUnused
        SolvingMode.STYLUS -> snap.eligibleStylusUnused
    }
    val isCountValid = uiState.requestedCount in 1..availableUnused

    Scaffold(
        containerColor = MemoColors.LavenderBg,
        topBar = {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(MemoColors.LavenderBg)
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onEditFilters) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = MemoColors.TextPrimary)
                }
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .background(
                            Brush.linearGradient(listOf(MemoColors.PrimaryBlueLight, MemoColors.PrimaryBlueDark)),
                            RoundedCornerShape(12.dp)
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Default.MenuBook, contentDescription = null, tint = Color.White, modifier = Modifier.size(22.dp))
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column {
                    Text("MemoNeet", color = MemoColors.TextPrimary, fontSize = 20.sp, fontWeight = FontWeight.ExtraBold)
                    Text("Test Configuration", color = MemoColors.TextSecondary, fontSize = 12.sp)
                }
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 20.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .shadow(8.dp, RoundedCornerShape(18.dp), ambientColor = MemoColors.ShadowTint, spotColor = MemoColors.ShadowTint),
                shape = RoundedCornerShape(18.dp),
                color = MemoColors.CardWhite
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier.size(32.dp).background(MemoColors.TintBlue, CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Default.FilterAlt, contentDescription = null, tint = MemoColors.PrimaryBlue, modifier = Modifier.size(18.dp))
                            }
                            Spacer(modifier = Modifier.width(10.dp))
                            Text("Selected Filters Summary", color = MemoColors.TextPrimary, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                        }
                        Surface(
                            modifier = Modifier.clickable(onClick = onEditFilters),
                            shape = RoundedCornerShape(20.dp),
                            color = MemoColors.PillBg
                        ) {
                            Row(modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp), verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.Edit, contentDescription = null, tint = MemoColors.PrimaryBlue, modifier = Modifier.size(14.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Edit Filters", fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = MemoColors.PrimaryBlue)
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        SummaryBadge("Subjects", snap.selectedSubjectNames.ifEmpty { listOf("All") }.joinToString(", "))
                        SummaryBadge("Chapters", if (snap.selectedChapterNames.isEmpty()) "All" else "${snap.selectedChapterNames.size} selected")
                        SummaryBadge("Topics", if (snap.selectedTopicNames.isEmpty()) "All" else "${snap.selectedTopicNames.size} selected")
                        SummaryBadge("Subtopics", if (snap.selectedSubtopicNames.isEmpty()) "All" else "${snap.selectedSubtopicNames.size} selected")
                        SummaryBadge("Section", filter.selectedSections.ifEmpty { setOf("Any") }.joinToString(", "))
                        SummaryBadge("Difficulty", filter.selectedDifficulties.ifEmpty { setOf("Any") }.joinToString(", "))
                        SummaryBadge("Question Type", filter.selectedQuestionTypes.ifEmpty { setOf("Any") }.joinToString(", "))
                        SummaryBadge("Status", filter.selectedStatusFilters.ifEmpty { setOf("Any") }.joinToString(", "))
                        SummaryBadge("Syllabus", filter.selectedSyllabusUpdates.ifEmpty { setOf("Any") }.joinToString(", "))
                        SummaryBadge("NCERT Year", filter.selectedNcertYears.ifEmpty { setOf("Any") }.joinToString(", "))
                        SummaryBadge("Bookmarks", if (filter.bookmarkedOnly) "Bookmarked Only" else "Any")
                    }
                }
            }

            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .shadow(8.dp, RoundedCornerShape(18.dp), ambientColor = MemoColors.ShadowTint, spotColor = MemoColors.ShadowTint),
                shape = RoundedCornerShape(18.dp),
                color = MemoColors.CardWhite
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 14.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text("Total Matching Questions", color = MemoColors.TextSecondary, fontSize = 12.sp)
                        Text("%,d".format(snap.totalMatchingQuestions), color = MemoColors.PrimaryBlue, fontSize = 22.sp, fontWeight = FontWeight.ExtraBold)
                    }
                    Column(horizontalAlignment = Alignment.End) {
                        Text("Available Unused (${uiState.solvingMode.label})", color = MemoColors.TextSecondary, fontSize = 12.sp)
                        Text("%,d".format(availableUnused), color = MemoColors.AccentGreen, fontSize = 22.sp, fontWeight = FontWeight.ExtraBold)
                    }
                }
            }

            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .shadow(8.dp, RoundedCornerShape(18.dp), ambientColor = MemoColors.ShadowTint, spotColor = MemoColors.ShadowTint),
                shape = RoundedCornerShape(18.dp),
                color = MemoColors.CardWhite
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier.size(32.dp).background(MemoColors.TintBlue, CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Default.Settings, contentDescription = null, tint = MemoColors.PrimaryBlue, modifier = Modifier.size(18.dp))
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                        Text("Test Configuration", color = MemoColors.TextPrimary, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Number of Questions", color = MemoColors.TextPrimary, fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
                            Text("Max available: $availableUnused", color = MemoColors.TextSecondary, fontSize = 12.sp)
                        }
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            OutlinedButton(
                                onClick = { viewModel.setRequestedCount((uiState.requestedCount - 1).coerceAtLeast(1)) },
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Icon(Icons.Default.Remove, contentDescription = "Decrease")
                            }
                            OutlinedTextField(
                                value = if (uiState.requestedCount == 0) "" else uiState.requestedCount.toString(),
                                onValueChange = { txt ->
                                    val parsed = txt.filter { it.isDigit() }.toIntOrNull() ?: 0
                                    viewModel.setRequestedCount(parsed)
                                },
                                singleLine = true,
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                shape = RoundedCornerShape(12.dp),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = MemoColors.PrimaryBlue,
                                    unfocusedBorderColor = MemoColors.DividerLight,
                                    focusedTextColor = MemoColors.PrimaryBlue,
                                    unfocusedTextColor = MemoColors.PrimaryBlue
                                ),
                                modifier = Modifier.width(90.dp)
                            )
                            OutlinedButton(
                                onClick = { viewModel.setRequestedCount((uiState.requestedCount + 1).coerceAtMost(availableUnused)) },
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Icon(Icons.Default.Add, contentDescription = "Increase")
                            }
                        }
                    }

                    if (availableUnused > 1) {
                        Slider(
                            value = uiState.requestedCount.coerceIn(1, availableUnused).toFloat(),
                            onValueChange = { viewModel.setRequestedCount(it.toInt()) },
                            valueRange = 1f..availableUnused.toFloat(),
                            colors = SliderDefaults.colors(
                                thumbColor = MemoColors.PrimaryBlue,
                                activeTrackColor = MemoColors.PrimaryBlue
                            )
                        )
                    }

                    if (!isCountValid) {
                        Text(
                            text = "Requested count must be between 1 and $availableUnused available unused questions.",
                            color = MemoColors.ErrorRed,
                            fontSize = 12.sp
                        )
                    }

                    HorizontalDivider(color = MemoColors.DividerLight)

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Timer, contentDescription = null, tint = MemoColors.PrimaryBlue, modifier = Modifier.size(20.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Column {
                                Text("Countdown Timer", color = MemoColors.TextPrimary, fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
                                Text("Set test duration", color = MemoColors.TextSecondary, fontSize = 12.sp)
                            }
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedButton(shape = RoundedCornerShape(12.dp), onClick = {
                                val nextH = (uiState.durationHours + 1) % 6
                                viewModel.setDuration(nextH, uiState.durationMinutes)
                            }) {
                                Text("${uiState.durationHours} Hour(s)", color = MemoColors.TextPrimary, fontSize = 12.sp)
                            }
                            OutlinedButton(shape = RoundedCornerShape(12.dp), onClick = {
                                val nextM = (uiState.durationMinutes + 15) % 60
                                viewModel.setDuration(uiState.durationHours, nextM)
                            }) {
                                Text("${uiState.durationMinutes} Min(s)", color = MemoColors.TextPrimary, fontSize = 12.sp)
                            }
                        }
                    }

                    HorizontalDivider(color = MemoColors.DividerLight)

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Computer, contentDescription = null, tint = MemoColors.PrimaryBlue, modifier = Modifier.size(20.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Column {
                                Text("Solving Mode", color = MemoColors.TextPrimary, fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
                                Text("Independent zero-repeat pools", color = MemoColors.TextSecondary, fontSize = 12.sp)
                            }
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Button(
                                onClick = { viewModel.setSolvingMode(SolvingMode.CBT) },
                                shape = RoundedCornerShape(20.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = if (uiState.solvingMode == SolvingMode.CBT) MemoColors.PrimaryBlue else MemoColors.SoftTintBg
                                )
                            ) {
                                Text(
                                    "CBT",
                                    color = if (uiState.solvingMode == SolvingMode.CBT) Color.White else MemoColors.TextPrimary,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            Button(
                                onClick = { viewModel.setSolvingMode(SolvingMode.STYLUS) },
                                shape = RoundedCornerShape(20.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = if (uiState.solvingMode == SolvingMode.STYLUS) MemoColors.AccentPurple else MemoColors.SoftTintBg
                                )
                            ) {
                                Text(
                                    "Stylus",
                                    color = if (uiState.solvingMode == SolvingMode.STYLUS) Color.White else MemoColors.TextPrimary,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }
            }

            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .shadow(8.dp, RoundedCornerShape(18.dp), ambientColor = MemoColors.ShadowTint, spotColor = MemoColors.ShadowTint),
                shape = RoundedCornerShape(18.dp),
                color = MemoColors.CardWhite
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("Test Preview", color = MemoColors.TextPrimary, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "Requested: ${uiState.requestedCount} | Available: $availableUnused | " +
                            "Duration: ${uiState.durationHours}h ${uiState.durationMinutes}m | Mode: ${uiState.solvingMode.label}",
                        color = MemoColors.TextSecondary,
                        fontSize = 13.sp
                    )
                    if (uiState.savedConfirmation != null) {
                        Spacer(modifier = Modifier.height(8.dp))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.CheckCircle, contentDescription = null, tint = MemoColors.AccentGreen, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(uiState.savedConfirmation, color = MemoColors.AccentGreen, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                        }
                    }
                }
            }

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedButton(
                    onClick = onEditFilters,
                    modifier = Modifier
                        .weight(1f)
                        .height(52.dp),
                    shape = RoundedCornerShape(28.dp)
                ) {
                    Text("BACK", color = MemoColors.TextPrimary, fontWeight = FontWeight.Bold)
                }
                Box(
                    modifier = Modifier
                        .weight(2f)
                        .height(52.dp)
                        .shadow(
                            elevation = if (isCountValid) 10.dp else 0.dp,
                            shape = RoundedCornerShape(28.dp),
                            ambientColor = MemoColors.PrimaryBlue.copy(alpha = 0.4f)
                        )
                        .clip(RoundedCornerShape(28.dp))
                        .background(
                            if (isCountValid) {
                                Brush.horizontalGradient(listOf(MemoColors.PrimaryBlueLight, MemoColors.PrimaryBlueDark))
                            } else {
                                Brush.horizontalGradient(listOf(Color(0xFFCBD5E1), Color(0xFF94A3B8)))
                            }
                        )
                        .clickable(enabled = isCountValid, onClick = viewModel::saveTestConfiguration),
                    contentAlignment = Alignment.Center
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.PlayArrow, contentDescription = null, tint = Color.White)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Create Test", fontSize = 15.sp, fontWeight = FontWeight.Bold, color = Color.White)
                    }
                }
            }
        }
    }
}

@Composable
private fun SummaryBadge(title: String, value: String) {
    Column {
        Text(title, color = MemoColors.TextSecondary, fontSize = 11.sp)
        Text(value, color = MemoColors.TextPrimary, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
    }
}
