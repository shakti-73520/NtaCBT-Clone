package com.memoneet.qbank.ui.screens

import android.app.Activity
import android.content.pm.ActivityInfo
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
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDownward
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.ScreenRotation
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.memoneet.qbank.ui.components.AssetQuestionImage
import com.memoneet.qbank.ui.components.RichHtmlContent
import com.memoneet.qbank.ui.viewmodel.CbtQuestionState
import com.memoneet.qbank.ui.viewmodel.CbtQuestionStatus
import com.memoneet.qbank.ui.viewmodel.CbtSessionUiState
import com.memoneet.qbank.ui.viewmodel.CbtSessionViewModel
import kotlinx.coroutines.launch

private val NtaNavy = Color(0xFF012B55)
private val NtaPrimary = Color(0xFF337AB7)
private val NtaSuccess = Color(0xFF5CB85C)
private val NtaWarning = Color(0xFFF0AD4E)
private val NtaTimerBlue = Color(0xFF0098DA)
private val NtaTimerRed = Color(0xFFFF0000)

private val StatusNotVisited = Color(0xFFE2E8F0)
private val StatusNotAnswered = Color(0xFFE53935)
private val StatusAnswered = Color(0xFF43A047)
private val StatusMarked = Color(0xFF6A1B9A)
private val StatusAnsweredMarked = Color(0xFF5E35B1)

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun CbtExamScreen(
    uiState: CbtSessionUiState,
    viewModel: CbtSessionViewModel,
    onSubmitted: () -> Unit
) {
    val context = LocalContext.current
    val activity = context as? Activity

    // Default to Landscape, toggleable via header icon
    LaunchedEffect(uiState.isLandscape) {
        activity?.requestedOrientation = if (uiState.isLandscape) {
            ActivityInfo.SCREEN_ORIENTATION_SENSOR_LANDSCAPE
        } else {
            ActivityInfo.SCREEN_ORIENTATION_PORTRAIT
        }
    }

    LaunchedEffect(uiState.isSubmitted) {
        if (uiState.isSubmitted) {
            onSubmitted()
        }
    }

    DisposableEffect(Unit) {
        onDispose {
            activity?.requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_PORTRAIT
        }
    }

    val currentQ = uiState.questions.getOrNull(uiState.currentIndex) ?: return
    val currentResp = uiState.responses[currentQ.canonicalKey] ?: CbtQuestionState()
    val subjects = uiState.questions.map { it.subjectName }.distinct()
    val scrollState = rememberScrollState()
    val scope = rememberCoroutineScope()

    val hrs = uiState.remainingSeconds / 3600
    val mins = (uiState.remainingSeconds % 3600) / 60
    val secs = uiState.remainingSeconds % 60
    val timeText = "%02d:%02d:%02d".format(hrs, mins, secs)
    val isEnding = uiState.remainingSeconds < 600

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White)
    ) {
        // Thin NTA Header Row
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(NtaNavy)
                .padding(horizontal = 12.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = "NTA CBT",
                    color = Color.White,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.width(10.dp))
                Text(
                    text = "Q ${uiState.currentIndex + 1}/${uiState.questions.size} • ${currentQ.subjectName.uppercase()}",
                    color = Color(0xFFCBD5E1),
                    fontSize = 12.sp
                )
            }

            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Box(
                    modifier = Modifier
                        .background(if (isEnding) NtaTimerRed else NtaTimerBlue, RoundedCornerShape(20.dp))
                        .padding(horizontal = 10.dp, vertical = 2.dp)
                ) {
                    Text(
                        text = timeText,
                        color = Color.White,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold
                    )
                }

                IconButton(
                    onClick = viewModel::toggleOrientation,
                    modifier = Modifier.size(28.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.ScreenRotation,
                        contentDescription = "Toggle Portrait/Landscape",
                        tint = Color.White,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }

        // Subject Tabs (when multiple subjects)
        if (subjects.size > 1) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color(0xFFE9EFF5))
                    .padding(horizontal = 10.dp, vertical = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                subjects.forEach { subj ->
                    val active = subj == currentQ.subjectName
                    Surface(
                        modifier = Modifier.clickable { viewModel.switchSubject(subj) },
                        color = if (active) NtaPrimary else Color.White,
                        border = BorderStroke(1.dp, if (active) NtaPrimary else Color(0xFFB5C6D6))
                    ) {
                        Text(
                            text = subj.uppercase(),
                            color = if (active) Color.White else NtaNavy,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }
                }
            }
        }

        // Main Workspace: Question Panel + Collapsible Right Palette
        Row(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .padding(8.dp)
        ) {
            // Left Question Panel
            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .border(1.dp, Color(0xFFDDDDDD))
                    .padding(10.dp)
            ) {
                // Scrollable Question + Options + Up/Down Blue Arrows
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .verticalScroll(scrollState)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 6.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Question ${uiState.currentIndex + 1}:",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF333333)
                        )
                        Box(
                            modifier = Modifier
                                .size(24.dp)
                                .clip(CircleShape)
                                .background(NtaPrimary)
                                .clickable {
                                    scope.launch { scrollState.animateScrollTo(scrollState.maxValue) }
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Default.ArrowDownward, contentDescription = "Scroll Down", tint = Color.White, modifier = Modifier.size(15.dp))
                        }
                    }
                    HorizontalDivider(color = Color(0xFF333333))
                    Spacer(modifier = Modifier.height(8.dp))

                    val isNtaImageQuestion = currentQ.sourceId == "nta_mock_2019.db" && !currentQ.qImage.isNullOrBlank()
                    if (isNtaImageQuestion) {
                        AssetQuestionImage(
                            assetPath = currentQ.qImage!!,
                            contentDescription = "Question ${uiState.currentIndex + 1}"
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        // NTA 1) 2) 3) 4) Radio Row
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .border(1.dp, Color(0xFFE5E5E5))
                                .padding(vertical = 6.dp),
                            horizontalArrangement = Arrangement.SpaceEvenly
                        ) {
                            (1..4).forEach { opt ->
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.clickable { viewModel.selectOption(opt) }
                                ) {
                                    RadioButton(
                                        selected = currentResp.selectedOptionIndex == opt,
                                        onClick = { viewModel.selectOption(opt) }
                                    )
                                    Text("$opt )", fontSize = 14.sp, color = Color(0xFF333333))
                                }
                            }
                        }
                    } else {
                        RichHtmlContent(html = currentQ.questionHtml, fontSizePx = 15)
                        if (!currentQ.qImage.isNullOrBlank()) {
                            Spacer(modifier = Modifier.height(6.dp))
                            AssetQuestionImage(
                                assetPath = currentQ.qImage,
                                contentDescription = "Question Image"
                            )
                        }
                        Spacer(modifier = Modifier.height(10.dp))
                        // Tappable Option Cards (A, B, C, D)
                        val opts = listOf(
                            1 to currentQ.optionA,
                            2 to currentQ.optionB,
                            3 to currentQ.optionC,
                            4 to currentQ.optionD
                        )
                        val letters = listOf("A", "B", "C", "D")
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            opts.forEachIndexed { idx, (optNum, optHtml) ->
                                val selected = currentResp.selectedOptionIndex == optNum
                                Surface(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable { viewModel.selectOption(optNum) },
                                    shape = RoundedCornerShape(8.dp),
                                    color = if (selected) Color(0xFFE8F1FF) else Color(0xFFF8FAFC),
                                    border = BorderStroke(
                                        width = if (selected) 2.dp else 1.dp,
                                        color = if (selected) NtaPrimary else Color(0xFFCBD5E1)
                                    )
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(26.dp)
                                                .clip(CircleShape)
                                                .background(if (selected) NtaPrimary else Color(0xFFE2E8F0)),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Text(
                                                text = letters[idx],
                                                color = if (selected) Color.White else Color(0xFF334155),
                                                fontSize = 12.sp,
                                                fontWeight = FontWeight.Bold
                                            )
                                        }
                                        Spacer(modifier = Modifier.width(10.dp))
                                        Box(modifier = Modifier.weight(1f)) {
                                            RichHtmlContent(html = optHtml, fontSizePx = 14)
                                        }
                                    }
                                }
                            }
                        }
                    }

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 10.dp, bottom = 6.dp),
                        horizontalArrangement = Arrangement.End
                    ) {
                        Box(
                            modifier = Modifier
                                .size(24.dp)
                                .clip(CircleShape)
                                .background(NtaPrimary)
                                .clickable {
                                    scope.launch { scrollState.animateScrollTo(0) }
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Default.ArrowUpward, contentDescription = "Scroll Up", tint = Color.White, modifier = Modifier.size(15.dp))
                        }
                    }
                    HorizontalDivider(color = Color(0xFF333333))
                }

                Spacer(modifier = Modifier.height(6.dp))

                // NTA Action Buttons Row 1
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(5.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    NtaActionBtn("SAVE & NEXT", NtaSuccess, Color.White, viewModel::saveAndNext)
                    NtaActionBtn("CLEAR", Color.White, Color(0xFF333333), viewModel::clearResponse, bordered = true)
                    NtaActionBtn("SAVE & MARK FOR REVIEW", NtaWarning, Color.White, viewModel::saveAndMarkForReview)
                    NtaActionBtn("MARK FOR REVIEW & NEXT", NtaPrimary, Color.White, viewModel::markForReviewAndNext)
                }

                Spacer(modifier = Modifier.height(6.dp))

                // NTA Action Buttons Row 2
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        NtaActionBtn(
                            "<< BACK",
                            Color.White,
                            Color(0xFF333333),
                            onClick = { viewModel.goToQuestion(uiState.currentIndex - 1) },
                            bordered = true,
                            enabled = uiState.currentIndex > 0
                        )
                        NtaActionBtn(
                            "NEXT >>",
                            Color.White,
                            Color(0xFF333333),
                            onClick = { viewModel.goToQuestion(uiState.currentIndex + 1) },
                            bordered = true,
                            enabled = uiState.currentIndex < uiState.questions.lastIndex
                        )
                    }
                    NtaActionBtn("SUBMIT", NtaSuccess, Color.White, viewModel::openSummaryDialog)
                }
            }

            // Collapse/Expand Black Tab
            Box(
                modifier = Modifier
                    .align(Alignment.CenterVertically)
                    .width(20.dp)
                    .height(42.dp)
                    .background(Color.Black)
                    .clickable(onClick = viewModel::togglePalette),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = if (uiState.paletteCollapsed) "<" else ">",
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp
                )
            }

            // Right Question Palette
            if (!uiState.paletteCollapsed) {
                Column(
                    modifier = Modifier
                        .width(if (uiState.isLandscape) 290.dp else 180.dp)
                        .fillMaxHeight()
                        .padding(start = 8.dp)
                ) {
                    val counts = computeCounts(uiState)
                    // Legend Box
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(1.5.dp, Color(0xFF555555))
                            .padding(8.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            LegendItem("${counts.notVisited}", "Not Visited", StatusNotVisited, Color(0xFF303030))
                            LegendItem("${counts.notAnswered}", "Not Answered", StatusNotAnswered, Color.White)
                        }
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            LegendItem("${counts.answered}", "Answered", StatusAnswered, Color.White)
                            LegendItem("${counts.marked}", "Marked", StatusMarked, Color.White)
                        }
                        LegendItem("${counts.answeredMarked}", "Answered & Marked for Review", StatusAnsweredMarked, Color.White)
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    LazyVerticalGrid(
                        columns = GridCells.Adaptive(minSize = 38.dp),
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        itemsIndexed(uiState.questions) { idx, q ->
                            val st = uiState.responses[q.canonicalKey]?.status ?: CbtQuestionStatus.NOT_VISITED
                            val bg = when (st) {
                                CbtQuestionStatus.NOT_VISITED -> StatusNotVisited
                                CbtQuestionStatus.NOT_ANSWERED -> StatusNotAnswered
                                CbtQuestionStatus.ANSWERED -> StatusAnswered
                                CbtQuestionStatus.MARKED -> StatusMarked
                                CbtQuestionStatus.ANSWERED_MARKED -> StatusAnsweredMarked
                            }
                            val fg = if (st == CbtQuestionStatus.NOT_VISITED) Color(0xFF303030) else Color.White
                            val isActive = idx == uiState.currentIndex

                            Box(
                                modifier = Modifier
                                    .height(32.dp)
                                    .background(bg, RoundedCornerShape(3.dp))
                                    .then(
                                        if (isActive) Modifier.border(2.dp, NtaNavy, RoundedCornerShape(3.dp))
                                        else Modifier
                                    )
                                    .clickable { viewModel.goToQuestion(idx) },
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "%02d".format(idx + 1),
                                    color = fg,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    if (uiState.alertMessage != null) {
        AlertDialog(
            onDismissRequest = viewModel::dismissAlert,
            title = { Text("Alert") },
            text = { Text(uiState.alertMessage) },
            confirmButton = {
                TextButton(onClick = viewModel::dismissAlert) {
                    Text("OK")
                }
            }
        )
    }

    if (uiState.showSummaryDialog) {
        val counts = computeCounts(uiState)
        AlertDialog(
            onDismissRequest = viewModel::closeSummaryDialog,
            title = { Text("Exam Summary", fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("Total Questions: ${uiState.questions.size}")
                    Text("Answered: ${counts.answered}")
                    Text("Not Answered: ${counts.notAnswered}")
                    Text("Marked for Review: ${counts.marked}")
                    Text("Answered & Marked for Review: ${counts.answeredMarked}")
                    Text("Not Visited: ${counts.notVisited}")
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        "Are you sure you want to submit for final marking? No changes will be allowed after submission.",
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 13.sp
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = { viewModel.submitExam(auto = false) },
                    colors = ButtonDefaults.buttonColors(containerColor = NtaSuccess)
                ) {
                    Text("YES", color = Color.White)
                }
            },
            dismissButton = {
                OutlinedButton(onClick = viewModel::closeSummaryDialog) {
                    Text("NO")
                }
            }
        )
    }
}

@Composable
private fun NtaActionBtn(
    text: String,
    bg: Color,
    fg: Color,
    onClick: () -> Unit,
    bordered: Boolean = false,
    enabled: Boolean = true
) {
    Button(
        onClick = onClick,
        enabled = enabled,
        shape = RoundedCornerShape(0.dp),
        colors = ButtonDefaults.buttonColors(containerColor = bg, contentColor = fg),
        border = if (bordered) BorderStroke(1.dp, Color(0xFFCCCCCC)) else null,
        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
        modifier = Modifier.height(32.dp)
    ) {
        Text(text, fontSize = 11.sp, fontWeight = FontWeight.Bold)
    }
}

@Composable
private fun LegendItem(count: String, label: String, bg: Color, fg: Color) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            modifier = Modifier
                .size(width = 26.dp, height = 22.dp)
                .background(bg, RoundedCornerShape(3.dp)),
            contentAlignment = Alignment.Center
        ) {
            Text(count, color = fg, fontSize = 10.sp, fontWeight = FontWeight.Bold)
        }
        Spacer(modifier = Modifier.width(5.dp))
        Text(label, fontSize = 10.sp, color = Color(0xFF333333))
    }
}

private data class PaletteCounts(
    val notVisited: Int,
    val notAnswered: Int,
    val answered: Int,
    val marked: Int,
    val answeredMarked: Int
)

private fun computeCounts(uiState: CbtSessionUiState): PaletteCounts {
    var nv = 0; var na = 0; var a = 0; var m = 0; var am = 0
    for (q in uiState.questions) {
        when (uiState.responses[q.canonicalKey]?.status ?: CbtQuestionStatus.NOT_VISITED) {
            CbtQuestionStatus.NOT_VISITED -> nv++
            CbtQuestionStatus.NOT_ANSWERED -> na++
            CbtQuestionStatus.ANSWERED -> a++
            CbtQuestionStatus.MARKED -> m++
            CbtQuestionStatus.ANSWERED_MARKED -> am++
        }
    }
    return PaletteCounts(nv, na, a, m, am)
}
