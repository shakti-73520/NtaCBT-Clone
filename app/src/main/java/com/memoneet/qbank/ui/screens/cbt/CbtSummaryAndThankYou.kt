package com.memoneet.qbank.ui.screens.cbt

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.memoneet.qbank.domain.model.CbtExamState
import com.memoneet.qbank.ui.viewmodel.CbtEngine

/**
 * 100% identical replica of web-simulator/src/components/SummaryView.tsx
 */
@Composable
fun CbtSummaryView(
    state: CbtExamState,
    onConfirmYes: () -> Unit,
    onConfirmNo: () -> Unit,
    modifier: Modifier = Modifier
) {
    val cfg = state.config ?: return
    val currentQ = CbtEngine.getCurrentQuestion(state)
    val overall = CbtEngine.computeSummaryCounts(state)
    val multiSubject = cfg.subjects.size > 1

    Column(modifier = modifier.fillMaxSize().background(Color.White)) {
        NtaSubjectTimerBar(
            subjects = cfg.subjects,
            activeSubject = currentQ?.subject ?: cfg.paperLabel,
            remainingSeconds = state.remainingSeconds
        )

        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 18.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "Exam Summary",
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                color = NtaColors.Text
            )
            Spacer(modifier = Modifier.height(14.dp))

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
            ) {
                Column {
                    // Header Row
                    Row(modifier = Modifier.background(Color(0xFFF9F9F9))) {
                        if (multiSubject) SummaryCell("Section", 110.dp, bold = true)
                        SummaryCell("No of Questions", 100.dp, bold = true)
                        SummaryCell("Answered", 86.dp, bold = true)
                        SummaryCell("Not Answered", 96.dp, bold = true)
                        SummaryCell("Marked for Review", 104.dp, bold = true)
                        SummaryCell("Answered & Marked for Review", 145.dp, bold = true)
                        SummaryCell("Not Visited", 90.dp, bold = true)
                    }

                    if (multiSubject) {
                        cfg.subjects.forEach { subj ->
                            val sc = CbtEngine.computeSummaryCounts(state, subj)
                            Row(modifier = Modifier.background(Color.White)) {
                                SummaryCell(subj.uppercase(), 110.dp, bold = true)
                                SummaryCell(sc.total.toString(), 100.dp)
                                SummaryCell(sc.answered.toString(), 86.dp)
                                SummaryCell(sc.notAnswered.toString(), 96.dp)
                                SummaryCell(sc.marked.toString(), 104.dp)
                                SummaryCell(sc.answeredMarked.toString(), 145.dp)
                                SummaryCell(sc.notVisited.toString(), 90.dp)
                            }
                        }
                    }

                    Row(modifier = Modifier.background(Color(0xFFF5F8FB))) {
                        if (multiSubject) SummaryCell("TOTAL", 110.dp, bold = true)
                        SummaryCell(overall.total.toString(), 100.dp, bold = true)
                        SummaryCell(overall.answered.toString(), 86.dp, bold = true)
                        SummaryCell(overall.notAnswered.toString(), 96.dp, bold = true)
                        SummaryCell(overall.marked.toString(), 104.dp, bold = true)
                        SummaryCell(overall.answeredMarked.toString(), 145.dp, bold = true)
                        SummaryCell(overall.notVisited.toString(), 90.dp, bold = true)
                    }
                }
            }

            Spacer(modifier = Modifier.height(22.dp))
            Text(
                text = "Are you sure you want to submit for final marking?\nNo changes will be allowed after submission.",
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                color = NtaColors.Text,
                textAlign = TextAlign.Center,
                lineHeight = 22.sp
            )
            Spacer(modifier = Modifier.height(14.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                NtaButton("YES", NtaButtonVariant.DEFAULT, onClick = onConfirmYes, large = true)
                NtaButton("NO", NtaButtonVariant.DEFAULT, onClick = onConfirmNo, large = true)
            }
        }
    }
}

@Composable
private fun SummaryCell(text: String, width: Dp, bold: Boolean = false) {
    Box(
        modifier = Modifier
            .width(width)
            .border(0.5.dp, Color(0xFFDDDDDD))
            .padding(horizontal = 8.dp, vertical = 10.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            fontSize = 12.sp,
            fontWeight = if (bold) FontWeight.Bold else FontWeight.Normal,
            color = NtaColors.Text,
            textAlign = TextAlign.Center
        )
    }
}

/**
 * 100% identical replica of web-simulator/src/components/ThankYouView.tsx
 */
@Composable
fun CbtThankYouView(
    state: CbtExamState,
    onViewResult: () -> Unit,
    modifier: Modifier = Modifier
) {
    val cfg = state.config ?: return
    val currentQ = CbtEngine.getCurrentQuestion(state)

    Column(modifier = modifier.fillMaxSize().background(Color.White)) {
        NtaSubjectTimerBar(
            subjects = cfg.subjects,
            activeSubject = currentQ?.subject ?: cfg.paperLabel,
            remainingSeconds = state.remainingSeconds
        )

        Box(
            modifier = Modifier.weight(1f).fillMaxWidth().padding(24.dp),
            contentAlignment = Alignment.Center
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                if (state.autoSubmitted) {
                    Text(
                        text = "Time Out — Your examination has been automatically submitted.",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = NtaColors.Danger,
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                }
                Text(
                    text = "Thank you, Submitted Successfully.",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = NtaColors.Text,
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(18.dp))
                NtaButton(
                    text = "VIEW RESULT",
                    variant = NtaButtonVariant.PRIMARY,
                    onClick = onViewResult,
                    large = true
                )
            }
        }
    }
}
