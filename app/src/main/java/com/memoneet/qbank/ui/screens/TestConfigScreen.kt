package com.memoneet.qbank.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.memoneet.qbank.domain.model.SolvingMode
import com.memoneet.qbank.ui.theme.MemoColors
import com.memoneet.qbank.ui.viewmodel.QuestionBankUiState
import com.memoneet.qbank.ui.viewmodel.QuestionBankViewModel

@Composable
fun TestConfigScreen(
    uiState: QuestionBankUiState,
    viewModel: QuestionBankViewModel,
    onEditFilters: () -> Unit
) {
    val snap = uiState.frozenSnapshot ?: uiState.snapshot ?: return
    val availableUnused = when (uiState.solvingMode) {
        SolvingMode.CBT -> snap.eligibleCbtUnused
        SolvingMode.STYLUS -> snap.eligibleStylusUnused
    }
    val isCountValid = uiState.requestedCount in 1..availableUnused

    Scaffold(
        containerColor = MemoColors.DeepNavyBg,
        topBar = {
            Surface(color = MemoColors.DeepNavyBg) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(onClick = onEditFilters) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = MemoColors.TextPrimary)
                    }
                    Icon(Icons.Default.MenuBook, contentDescription = null, tint = MemoColors.PrimaryBlueLight, modifier = Modifier.size(26.dp))
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text("MemoNeet", color = MemoColors.TextPrimary, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                        Text("Test Configuration", color = MemoColors.TextSecondary, fontSize = 12.sp)
                    }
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
            // Selected Filters Summary
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(4.dp),
                color = MemoColors.SurfaceDark,
                border = BorderStroke(1.dp, MemoColors.GoldBorder.copy(alpha = 0.85f))
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.FilterAlt, contentDescription = null, tint = MemoColors.PrimaryBlueLight, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Selected Filters Summary", color = MemoColors.TextPrimary, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                        }
                        OutlinedButton(
                            onClick = onEditFilters,
                            shape = RoundedCornerShape(4.dp),
                            border = BorderStroke(1.dp, MemoColors.MutedBorder)
                        ) {
                            Icon(Icons.Default.Edit, contentDescription = null, modifier = Modifier.size(14.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Edit Filters", fontSize = 12.sp, color = MemoColors.TextPrimary)
                        }
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        SummaryBadge("Subjects", snap.selectedSubjectNames.ifEmpty { listOf("All") }.joinToString(", "))
                        SummaryBadge("Chapters", if (snap.selectedChapterNames.isEmpty()) "All" else "${snap.selectedChapterNames.size} selected")
                        SummaryBadge("Topics", if (snap.selectedTopicNames.isEmpty()) "All" else "${snap.selectedTopicNames.size} selected")
                        SummaryBadge("Subtopics", if (snap.selectedSubtopicNames.isEmpty()) "All" else "${snap.selectedSubtopicNames.size} selected")
                    }
                }
            }

            // Matching & Available Unused Counts
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(4.dp),
                color = MemoColors.SurfaceDark,
                border = BorderStroke(1.dp, MemoColors.GoldBorder)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text("Total Matching Questions", color = MemoColors.TextSecondary, fontSize = 12.sp)
                        Text("%,d".format(snap.totalMatchingQuestions), color = MemoColors.PrimaryBlueLight, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                    }
                    Column(horizontalAlignment = Alignment.End) {
                        Text("Available Unused (${uiState.solvingMode.label})", color = MemoColors.TextSecondary, fontSize = 12.sp)
                        Text("%,d".format(availableUnused), color = MemoColors.AccentGreen, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }

            // Test Configuration Card
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(4.dp),
                color = MemoColors.SurfaceDark,
                border = BorderStroke(1.dp, MemoColors.GoldBorder.copy(alpha = 0.85f))
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Settings, contentDescription = null, tint = MemoColors.PrimaryBlueLight, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Test Configuration", color = MemoColors.TextPrimary, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                    }

                    // Question Count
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
                                shape = RoundedCornerShape(4.dp)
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
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = MemoColors.GoldBorder,
                                    unfocusedBorderColor = MemoColors.MutedBorder,
                                    focusedTextColor = MemoColors.PrimaryBlueLight,
                                    unfocusedTextColor = MemoColors.PrimaryBlueLight
                                ),
                                modifier = Modifier.width(90.dp)
                            )
                            OutlinedButton(
                                onClick = { viewModel.setRequestedCount((uiState.requestedCount + 1).coerceAtMost(availableUnused)) },
                                shape = RoundedCornerShape(4.dp)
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

                    HorizontalDivider(color = MemoColors.MutedBorder)

                    // Countdown Timer
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Timer, contentDescription = null, tint = MemoColors.PrimaryBlueLight, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Column {
                                Text("Countdown Timer", color = MemoColors.TextPrimary, fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
                                Text("Set test duration", color = MemoColors.TextSecondary, fontSize = 12.sp)
                            }
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                            OutlinedButton(onClick = {
                                val nextH = (uiState.durationHours + 1) % 6
                                viewModel.setDuration(nextH, uiState.durationMinutes)
                            }) {
                                Text("${uiState.durationHours} Hour(s)", color = MemoColors.TextPrimary, fontSize = 12.sp)
                            }
                            OutlinedButton(onClick = {
                                val nextM = (uiState.durationMinutes + 15) % 60
                                viewModel.setDuration(uiState.durationHours, nextM)
                            }) {
                                Text("${uiState.durationMinutes} Min(s)", color = MemoColors.TextPrimary, fontSize = 12.sp)
                            }
                        }
                    }

                    HorizontalDivider(color = MemoColors.MutedBorder)

                    // Solving Mode
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Computer, contentDescription = null, tint = MemoColors.PrimaryBlueLight, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Column {
                                Text("Solving Mode", color = MemoColors.TextPrimary, fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
                                Text("Independent zero-repeat pools", color = MemoColors.TextSecondary, fontSize = 12.sp)
                            }
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Button(
                                onClick = { viewModel.setSolvingMode(SolvingMode.CBT) },
                                shape = RoundedCornerShape(4.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = if (uiState.solvingMode == SolvingMode.CBT) MemoColors.PrimaryBlue else MemoColors.SurfaceElevated
                                )
                            ) {
                                Text("CBT", color = Color.White, fontWeight = FontWeight.Bold)
                            }
                            Button(
                                onClick = { viewModel.setSolvingMode(SolvingMode.STYLUS) },
                                shape = RoundedCornerShape(4.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = if (uiState.solvingMode == SolvingMode.STYLUS) MemoColors.AccentPurple else MemoColors.SurfaceElevated
                                )
                            ) {
                                Text("Stylus", color = Color.White, fontWeight = FontWeight.Bold)
                            }
                        }
                    }

                    if (snap.matchingBySubject.isNotEmpty()) {
                        HorizontalDivider(color = MemoColors.MutedBorder)
                        Text("Subject-wise Matching Pool", color = MemoColors.TextPrimary, fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            snap.matchingBySubject.forEach { (subj, cnt) ->
                                Surface(
                                    shape = RoundedCornerShape(4.dp),
                                    color = MemoColors.SurfaceElevated,
                                    border = BorderStroke(1.dp, MemoColors.MutedBorder)
                                ) {
                                    Text(
                                        text = "$subj: $cnt",
                                        color = MemoColors.TextPrimary,
                                        fontSize = 12.sp,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Test Preview
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(4.dp),
                color = MemoColors.SurfaceDark,
                border = BorderStroke(1.dp, MemoColors.GoldBorder)
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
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
                        .height(50.dp),
                    shape = RoundedCornerShape(4.dp),
                    border = BorderStroke(1.dp, MemoColors.MutedBorder)
                ) {
                    Text("BACK", color = MemoColors.TextPrimary, fontWeight = FontWeight.Bold)
                }
                Button(
                    onClick = viewModel::saveTestConfiguration,
                    enabled = isCountValid,
                    modifier = Modifier
                        .weight(2f)
                        .height(50.dp),
                    shape = RoundedCornerShape(4.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = MemoColors.PrimaryBlue)
                ) {
                    Icon(Icons.Default.PlayArrow, contentDescription = null, tint = Color.White)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Create Test", fontSize = 15.sp, fontWeight = FontWeight.Bold, color = Color.White)
                }
            }

            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

@Composable
private fun SummaryBadge(title: String, value: String) {
    Column {
        Text(title, color = MemoColors.TextSecondary, fontSize = 11.sp)
        Text(value, color = MemoColors.TextPrimary, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
    }
}
