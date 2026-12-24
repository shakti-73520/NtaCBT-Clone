package com.memoneet.qbank.ui.screens

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Brush
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Computer
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.FilterAlt
import androidx.compose.material.icons.filled.Layers
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material.icons.filled.Visibility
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
import com.memoneet.qbank.ui.components.DecorativeScreenBackground
import com.memoneet.qbank.ui.components.HeaderClipboardIllustration
import com.memoneet.qbank.ui.components.SparkleAccent
import com.memoneet.qbank.ui.theme.MemoColors
import com.memoneet.qbank.ui.viewmodel.QuestionBankUiState
import com.memoneet.qbank.ui.viewmodel.QuestionBankViewModel

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun TestConfigScreen(
    uiState: QuestionBankUiState,
    viewModel: QuestionBankViewModel,
    onEditFilters: () -> Unit,
    onStartTest: () -> Unit,
    onLaunchNtaMock: () -> Unit
) {
    val snap = uiState.frozenSnapshot ?: uiState.snapshot ?: return
    val filter = snap.filterState
    val availableUnused = when (uiState.solvingMode) {
        SolvingMode.CBT -> snap.eligibleCbtUnused
        SolvingMode.STYLUS -> snap.eligibleStylusUnused
    }
    val isCountValid = uiState.requestedCount in 1..availableUnused

    Box(modifier = Modifier.fillMaxSize().background(MemoColors.LavenderBg)) {
        DecorativeScreenBackground()
        Scaffold(
            containerColor = Color.Transparent,
            topBar = {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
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
                            Text("NeetDb", color = MemoColors.TextPrimary, fontSize = 20.sp, fontWeight = FontWeight.ExtraBold)
                            Text("Test Configuration", color = MemoColors.TextSecondary, fontSize = 12.sp)
                        }
                    }
                    HeaderClipboardIllustration()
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
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        FilterChipBadge("Subjects", snap.selectedSubjectNames.ifEmpty { listOf("All") }.joinToString(", "), MemoColors.PrimaryBlue)
                        FilterChipBadge("Chapters", if (snap.selectedChapterNames.isEmpty()) "All" else "${snap.selectedChapterNames.size} selected", MemoColors.AccentAmber)
                        FilterChipBadge("Topics", if (snap.selectedTopicNames.isEmpty()) "All" else "${snap.selectedTopicNames.size} selected", MemoColors.AccentPurple)
                        FilterChipBadge("Subtopics", if (snap.selectedSubtopicNames.isEmpty()) "All" else "${snap.selectedSubtopicNames.size} selected", MemoColors.AccentGreen)
                        FilterChipBadge("Section", filter.selectedSections.ifEmpty { setOf("Any") }.joinToString(", "), MemoColors.PrimaryBlue)
                        FilterChipBadge("Difficulty", filter.selectedDifficulties.ifEmpty { setOf("Any") }.joinToString(", "), MemoColors.AccentPurple)
                        FilterChipBadge("Type", filter.selectedQuestionTypes.ifEmpty { setOf("Any") }.joinToString(", "), MemoColors.PrimaryBlue)
                        FilterChipBadge("Status", filter.selectedStatusFilters.ifEmpty { setOf("Any") }.joinToString(", "), MemoColors.AccentGreen)
                        FilterChipBadge("Syllabus", filter.selectedSyllabusUpdates.ifEmpty { setOf("Any") }.joinToString(", "), MemoColors.AccentAmber)
                        FilterChipBadge("NCERT", filter.selectedNcertYears.ifEmpty { setOf("Any") }.joinToString(", "), MemoColors.PrimaryBlue)
                        FilterChipBadge("Bookmarks", if (filter.bookmarkedOnly) "Only" else "Any", MemoColors.AccentPink)
                    }
                }
            }

            // Matching & Available Unused Counts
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
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier.size(38.dp).background(MemoColors.TintBlue, CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Default.Layers, contentDescription = null, tint = MemoColors.PrimaryBlue, modifier = Modifier.size(20.dp))
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text("Total Matching Questions", color = MemoColors.TextSecondary, fontSize = 12.sp)
                            Text("%,d".format(snap.totalMatchingQuestions), color = MemoColors.PrimaryBlue, fontSize = 22.sp, fontWeight = FontWeight.ExtraBold)
                        }
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Column(horizontalAlignment = Alignment.End) {
                            Text("Available Unused (${uiState.solvingMode.label})", color = MemoColors.TextSecondary, fontSize = 12.sp)
                            Text("%,d".format(availableUnused), color = MemoColors.AccentGreen, fontSize = 22.sp, fontWeight = FontWeight.ExtraBold)
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                        Icon(Icons.Default.CheckCircle, contentDescription = null, tint = MemoColors.AccentGreen, modifier = Modifier.size(24.dp))
                    }
                }
            }

            // Test Configuration Card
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

                    // Number of Questions + Presets
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Number of Questions", color = MemoColors.TextPrimary, fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
                            Text("Max available: $availableUnused", color = MemoColors.TextSecondary, fontSize = 12.sp)
                        }
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            CircleStepperBtn(Icons.Default.Remove) {
                                viewModel.setRequestedCount((uiState.requestedCount - 1).coerceAtLeast(1))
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
                                modifier = Modifier.width(86.dp)
                            )
                            CircleStepperBtn(Icons.Default.Add) {
                                viewModel.setRequestedCount((uiState.requestedCount + 1).coerceAtMost(availableUnused))
                            }
                        }
                    }

                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf(25, 50, 100, 180).filter { it <= availableUnused }.forEach { preset ->
                            PresetPill("$preset Q", uiState.requestedCount == preset) {
                                viewModel.setRequestedCount(preset)
                            }
                        }
                        if (availableUnused > 0) {
                            PresetPill("Max ($availableUnused)", uiState.requestedCount == availableUnused) {
                                viewModel.setRequestedCount(availableUnused)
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

                    // Premium Countdown Timer Stepper + Presets
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Timer, contentDescription = null, tint = MemoColors.PrimaryBlue, modifier = Modifier.size(20.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Countdown Timer", color = MemoColors.TextPrimary, fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        TimerUnitBox(
                            label = "Hours",
                            value = uiState.durationHours,
                            onDec = { viewModel.setDuration((uiState.durationHours - 1).coerceAtLeast(0), uiState.durationMinutes) },
                            onInc = { viewModel.setDuration((uiState.durationHours + 1).coerceAtMost(12), uiState.durationMinutes) },
                            modifier = Modifier.weight(1f)
                        )
                        TimerUnitBox(
                            label = "Minutes",
                            value = uiState.durationMinutes,
                            onDec = { viewModel.setDuration(uiState.durationHours, (uiState.durationMinutes - 5).coerceAtLeast(0)) },
                            onInc = { viewModel.setDuration(uiState.durationHours, (uiState.durationMinutes + 5).coerceAtMost(59)) },
                            modifier = Modifier.weight(1f)
                        )
                    }

                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf(
                            Triple("30m", 0, 30),
                            Triple("1h", 1, 0),
                            Triple("1h 30m", 1, 30),
                            Triple("3h (NEET)", 3, 0),
                            Triple("3h 20m", 3, 20)
                        ).forEach { (lbl, h, m) ->
                            PresetPill(lbl, uiState.durationHours == h && uiState.durationMinutes == m) {
                                viewModel.setDuration(h, m)
                            }
                        }
                    }

                    HorizontalDivider(color = MemoColors.DividerLight)

                    // Premium Solving Mode Cards
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Computer, contentDescription = null, tint = MemoColors.PrimaryBlue, modifier = Modifier.size(20.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Solving Mode (Zero-Repeat Pools)", color = MemoColors.TextPrimary, fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
                    }

                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        ModeSelectCard(
                            title = "CBT Mode",
                            subtitle = "${snap.eligibleCbtUnused} unused",
                            icon = Icons.Default.Bolt,
                            selected = uiState.solvingMode == SolvingMode.CBT,
                            accent = MemoColors.PrimaryBlue,
                            tintBg = MemoColors.TintBlue,
                            onClick = { viewModel.setSolvingMode(SolvingMode.CBT) },
                            modifier = Modifier.weight(1f)
                        )
                        ModeSelectCard(
                            title = "Stylus Mode",
                            subtitle = "${snap.eligibleStylusUnused} unused",
                            icon = Icons.Default.Brush,
                            selected = uiState.solvingMode == SolvingMode.STYLUS,
                            accent = MemoColors.AccentPurple,
                            tintBg = MemoColors.TintPurple,
                            onClick = { viewModel.setSolvingMode(SolvingMode.STYLUS) },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }

            // Test Preview
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .shadow(8.dp, RoundedCornerShape(18.dp), ambientColor = MemoColors.ShadowTint, spotColor = MemoColors.ShadowTint),
                shape = RoundedCornerShape(18.dp),
                color = MemoColors.CardWhite
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Visibility, contentDescription = null, tint = MemoColors.PrimaryBlue, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Test Preview", color = MemoColors.TextPrimary, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                    }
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

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    modifier = Modifier
                        .weight(1f)
                        .height(52.dp)
                        .shadow(6.dp, RoundedCornerShape(28.dp), ambientColor = MemoColors.ShadowTint)
                        .clickable(onClick = onEditFilters),
                    shape = RoundedCornerShape(28.dp),
                    color = MemoColors.CardWhite
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text("BACK", color = MemoColors.TextPrimary, fontWeight = FontWeight.Bold)
                    }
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
                        .clickable(enabled = isCountValid) {
                            viewModel.saveTestConfiguration()
                            onStartTest()
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.PlayArrow, contentDescription = null, tint = Color.White)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Start CBT Test", fontSize = 15.sp, fontWeight = FontWeight.Bold, color = Color.White)
                    }
                }
                SparkleAccent(flipHorizontal = true)
            }

            // One-tap official NTA 2019 Mock Paper launcher (178 bundled image questions)
            OutlinedButton(
                onClick = onLaunchNtaMock,
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.dp, MemoColors.PrimaryBlue.copy(alpha = 0.45f)),
                modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp)
            ) {
                Icon(Icons.Default.Bolt, contentDescription = null, tint = MemoColors.PrimaryBlue, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    "Launch Official NTA Mock 2019 (178 Qs • Exact CBT)",
                    color = MemoColors.PrimaryBlue,
                    fontSize = 12.5.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
    }
}

@Composable
private fun FilterChipBadge(title: String, value: String, dotColor: Color) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = MemoColors.SoftTintBg
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(modifier = Modifier.size(7.dp).background(dotColor, CircleShape))
            Spacer(modifier = Modifier.width(6.dp))
            Text("$title: ", color = MemoColors.TextSecondary, fontSize = 11.sp)
            Text(value, color = MemoColors.TextPrimary, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
        }
    }
}

@Composable
private fun CircleStepperBtn(icon: androidx.compose.ui.graphics.vector.ImageVector, onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .size(38.dp)
            .clip(CircleShape)
            .background(MemoColors.PillBg)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Icon(icon, contentDescription = null, tint = MemoColors.PrimaryBlue, modifier = Modifier.size(18.dp))
    }
}

@Composable
private fun PresetPill(label: String, selected: Boolean, onClick: () -> Unit) {
    Surface(
        modifier = Modifier.clickable(onClick = onClick),
        shape = RoundedCornerShape(20.dp),
        color = if (selected) MemoColors.PrimaryBlue else MemoColors.SoftTintBg
    ) {
        Text(
            text = label,
            color = if (selected) Color.White else MemoColors.TextPrimary,
            fontSize = 12.sp,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
        )
    }
}

@Composable
private fun TimerUnitBox(
    label: String,
    value: Int,
    onDec: () -> Unit,
    onInc: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(14.dp),
        color = MemoColors.SoftTintBg
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            CircleStepperBtn(Icons.Default.Remove, onDec)
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text("%02d".format(value), color = MemoColors.PrimaryBlue, fontSize = 20.sp, fontWeight = FontWeight.ExtraBold)
                Text(label, color = MemoColors.TextSecondary, fontSize = 11.sp)
            }
            CircleStepperBtn(Icons.Default.Add, onInc)
        }
    }
}

@Composable
private fun ModeSelectCard(
    title: String,
    subtitle: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    selected: Boolean,
    accent: Color,
    tintBg: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier.clickable(onClick = onClick),
        shape = RoundedCornerShape(14.dp),
        color = if (selected) tintBg else MemoColors.SoftTintBg,
        border = BorderStroke(if (selected) 2.dp else 1.dp, if (selected) accent else MemoColors.DividerLight)
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(icon, contentDescription = null, tint = accent, modifier = Modifier.size(22.dp))
            Spacer(modifier = Modifier.width(10.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(title, color = if (selected) accent else MemoColors.TextPrimary, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                Text(subtitle, color = MemoColors.TextSecondary, fontSize = 12.sp)
            }
            if (selected) {
                Icon(Icons.Default.CheckCircle, contentDescription = null, tint = accent, modifier = Modifier.size(20.dp))
            }
        }
    }
}
