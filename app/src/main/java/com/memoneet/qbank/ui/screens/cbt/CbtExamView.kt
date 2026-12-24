package com.memoneet.qbank.ui.screens.cbt

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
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
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.RadioButton
import androidx.compose.material3.RadioButtonDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.memoneet.qbank.domain.model.CbtExamState
import com.memoneet.qbank.domain.model.CbtLanguage
import com.memoneet.qbank.domain.model.CbtQuestionStatus
import com.memoneet.qbank.ui.components.DifficultyBadgePill
import com.memoneet.qbank.ui.components.ExamYearPill
import com.memoneet.qbank.ui.components.FloatingMetaPill
import com.memoneet.qbank.ui.components.QuestionContentParser
import com.memoneet.qbank.ui.components.RichMathText
import com.memoneet.qbank.ui.components.StructuredQuestionBody
import com.memoneet.qbank.ui.components.ZoomableAssetImage
import com.memoneet.qbank.ui.components.rememberAssetBitmapSync
import com.memoneet.qbank.ui.viewmodel.CbtEngine
import kotlinx.coroutines.launch

/**
 * 100% identical NTA CBT Exam screen matching web-simulator/src/components/ExamView.tsx.
 * - Uses official Logo1.png..Logo5.png palette icons, up.png/down.png scroll arrows, and 3px dotted legend box.
 * - For NTA bundled image questions: exact image + 4-column radio option bar (1 )  2 )  3 )  4 )).
 * - For Rich DB questions (HTML/MathJax/LaTeX/formulas): full-width tappable option cards (no separate radio strip!).
 */
@Composable
fun CbtExamView(
    state: CbtExamState,
    onSelectOption: (Int) -> Unit,
    onSaveAndNext: () -> Unit,
    onSaveAndMark: () -> Unit,
    onMarkAndNext: () -> Unit,
    onClear: () -> Unit,
    onPrev: () -> Unit,
    onNext: () -> Unit,
    onGoToQuestion: (Int) -> Unit,
    onSwitchSubject: (String) -> Unit,
    onTogglePalette: () -> Unit,
    onSubmitClick: () -> Unit,
    onDismissModal: () -> Unit,
    modifier: Modifier = Modifier
) {
    val currentQ = CbtEngine.getCurrentQuestion(state) ?: return
    val currentResp = CbtEngine.getCurrentResponse(state)
    val cfg = state.config ?: return

    val activeSubject = currentQ.subject
    val multiSubject = cfg.subjects.size > 1
    val counts = CbtEngine.computeSummaryCounts(state, if (multiSubject) activeSubject else null)

    val paletteItems = state.questions
        .mapIndexed { idx, q -> idx to q }
        .filter { (_, q) -> !multiSubject || q.subject.equals(activeSubject, ignoreCase = true) }

    val logo1 = rememberAssetBitmapSync("nta-assets/QuizIcons/Logo1.png")
    val logo2 = rememberAssetBitmapSync("nta-assets/QuizIcons/Logo2.png")
    val logo3 = rememberAssetBitmapSync("nta-assets/QuizIcons/Logo3.png")
    val logo4 = rememberAssetBitmapSync("nta-assets/QuizIcons/Logo4.png")
    val logo5 = rememberAssetBitmapSync("nta-assets/QuizIcons/Logo5.png")
    val downIcon = rememberAssetBitmapSync("nta-assets/QuizIcons/down.png")
    val upIcon = rememberAssetBitmapSync("nta-assets/QuizIcons/up.png")

    val qScrollState = rememberScrollState()
    val scope = rememberCoroutineScope()

    // Reset question scroll to top when moving to another question
    LaunchedEffect(currentQ.id) {
        qScrollState.scrollTo(0)
    }

    Column(modifier = modifier.fillMaxSize().background(Color.White)) {
        // Slim unified subject chip row with live countdown timer pinned at the right end
        NtaSubjectTimerBar(
            subjects = cfg.subjects,
            activeSubject = activeSubject,
            remainingSeconds = state.remainingSeconds,
            onSwitchSubject = if (multiSubject) onSwitchSubject else null
        )

        // Main Workspace: side-by-side in landscape/wide, stacked in narrow portrait
        BoxWithConstraints(modifier = Modifier.weight(1f).fillMaxWidth()) {
            val useSideBySide = maxWidth >= 600.dp

            if (useSideBySide) {
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 8.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.Top
                ) {
                    // Left Question Panel
                    QuestionPanel(
                        currentQ = currentQ,
                        selectedOption = currentResp.selectedOption,
                        language = state.language,
                        qScrollState = qScrollState,
                        downIcon = downIcon,
                        upIcon = upIcon,
                        canGoPrev = state.currentIndex > 0,
                        canGoNext = state.currentIndex < state.questions.lastIndex,
                        onScrollBottom = {
                            scope.launch { qScrollState.animateScrollTo(qScrollState.maxValue) }
                        },
                        onScrollTop = {
                            scope.launch { qScrollState.animateScrollTo(0) }
                        },
                        onSelectOption = onSelectOption,
                        onSaveAndNext = onSaveAndNext,
                        onClear = onClear,
                        onSaveAndMark = onSaveAndMark,
                        onMarkAndNext = onMarkAndNext,
                        onPrev = onPrev,
                        onNext = onNext,
                        onSubmitClick = onSubmitClick,
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                    )

                    // Exact black collapse/expand vertical tab
                    Box(
                        modifier = Modifier
                            .padding(top = 60.dp)
                            .background(Color.Black)
                            .clickable(onClick = onTogglePalette)
                            .padding(horizontal = 5.dp, vertical = 14.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = if (state.paletteCollapsed) "<" else ">",
                            color = Color.White,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    // Right Palette Sidebar
                    if (!state.paletteCollapsed) {
                        PaletteSidebar(
                            counts = counts,
                            paletteItems = paletteItems,
                            responses = state.responses,
                            currentIndex = state.currentIndex,
                            logo1 = logo1,
                            logo2 = logo2,
                            logo3 = logo3,
                            logo4 = logo4,
                            logo5 = logo5,
                            onGoToQuestion = onGoToQuestion,
                            modifier = Modifier
                                .width(270.dp)
                                .fillMaxHeight()
                                .padding(start = 6.dp)
                        )
                    }
                }
            } else {
                // Portrait phone layout: Question Panel above, collapsible Palette below
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 8.dp, vertical = 6.dp)
                ) {
                    QuestionPanel(
                        currentQ = currentQ,
                        selectedOption = currentResp.selectedOption,
                        language = state.language,
                        qScrollState = qScrollState,
                        downIcon = downIcon,
                        upIcon = upIcon,
                        canGoPrev = state.currentIndex > 0,
                        canGoNext = state.currentIndex < state.questions.lastIndex,
                        onScrollBottom = {
                            scope.launch { qScrollState.animateScrollTo(qScrollState.maxValue) }
                        },
                        onScrollTop = {
                            scope.launch { qScrollState.animateScrollTo(0) }
                        },
                        onSelectOption = onSelectOption,
                        onSaveAndNext = onSaveAndNext,
                        onClear = onClear,
                        onSaveAndMark = onSaveAndMark,
                        onMarkAndNext = onMarkAndNext,
                        onPrev = onPrev,
                        onNext = onNext,
                        onSubmitClick = onSubmitClick,
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(if (state.paletteCollapsed) 1f else 0.62f)
                    )

                    Spacer(modifier = Modifier.height(4.dp))
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(Color.Black)
                            .clickable(onClick = onTogglePalette)
                            .padding(vertical = 4.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = if (state.paletteCollapsed) "▲ SHOW QUESTION PALETTE" else "▼ HIDE QUESTION PALETTE",
                            color = Color.White,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    if (!state.paletteCollapsed) {
                        PaletteSidebar(
                            counts = counts,
                            paletteItems = paletteItems,
                            responses = state.responses,
                            currentIndex = state.currentIndex,
                            logo1 = logo1,
                            logo2 = logo2,
                            logo3 = logo3,
                            logo4 = logo4,
                            logo5 = logo5,
                            onGoToQuestion = onGoToQuestion,
                            modifier = Modifier
                                .fillMaxWidth()
                                .weight(0.38f)
                                .padding(top = 6.dp)
                        )
                    }
                }
            }
        }
    }

    state.modalMessage?.let { msg ->
        NtaModalDialog(message = msg, onDismiss = onDismissModal)
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun QuestionPanel(
    currentQ: com.memoneet.qbank.domain.model.CbtQuestion,
    selectedOption: Int?,
    language: CbtLanguage,
    qScrollState: androidx.compose.foundation.ScrollState,
    downIcon: ImageBitmap?,
    upIcon: ImageBitmap?,
    canGoPrev: Boolean,
    canGoNext: Boolean,
    onScrollBottom: () -> Unit,
    onScrollTop: () -> Unit,
    onSelectOption: (Int) -> Unit,
    onSaveAndNext: () -> Unit,
    onClear: () -> Unit,
    onSaveAndMark: () -> Unit,
    onMarkAndNext: () -> Unit,
    onPrev: () -> Unit,
    onNext: () -> Unit,
    onSubmitClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        color = Color.White,
        border = BorderStroke(1.dp, Color(0xFFDDDDDD)),
        shape = RoundedCornerShape(0.dp),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 10.dp, vertical = 6.dp)
        ) {
            // Scrollable Question Content Area
            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .verticalScroll(qScrollState)
            ) {
                // Title Bar with Question N: and Down Arrow
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 6.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = "Question ${currentQ.displayNumber}:",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            color = NtaColors.Text
                        )
                        if (!currentQ.isNtaImageQuestion) {
                            Surface(
                                color = Color(0xFFEFF6FF),
                                shape = RoundedCornerShape(4.dp),
                                border = BorderStroke(1.dp, Color(0xFFBFDBFE))
                            ) {
                                Text(
                                    text = "+${currentQ.correctMarks} / ${currentQ.incorrectMarks}",
                                    color = NtaColors.Navy,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                )
                            }
                        }
                    }
                    if (downIcon != null) {
                        Image(
                            bitmap = downIcon,
                            contentDescription = "Scroll to bottom",
                            modifier = Modifier
                                .size(22.dp)
                                .clickable(onClick = onScrollBottom)
                        )
                    }
                }
                HorizontalDivider(color = NtaColors.BorderDark, thickness = 1.dp)
                Spacer(modifier = Modifier.height(6.dp))

                if (currentQ.isNtaImageQuestion && !currentQ.questionImage.isNullOrBlank()) {
                    // 100% identical NTA image-based question + 4-column radio strip
                    val imgPath = if (language == CbtLanguage.HINDI && !currentQ.hindiImage.isNullOrBlank()) {
                        currentQ.hindiImage
                    } else {
                        currentQ.questionImage
                    }
                    ZoomableAssetImage(
                        assetPath = imgPath,
                        contentDescription = currentQ.questionText,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    HorizontalDivider(color = Color(0xFFE5E5E5))
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp),
                        horizontalArrangement = Arrangement.SpaceEvenly,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        (1..4).forEach { opt ->
                            Row(
                                modifier = Modifier
                                    .clickable { onSelectOption(opt) }
                                    .padding(horizontal = 8.dp, vertical = 2.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                RadioButton(
                                    selected = selectedOption == opt,
                                    onClick = { onSelectOption(opt) },
                                    colors = RadioButtonDefaults.colors(
                                        selectedColor = NtaColors.Primary,
                                        unselectedColor = Color(0xFF666666)
                                    ),
                                    modifier = Modifier.size(32.dp)
                                )
                                Text(
                                    text = "$opt )",
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Medium,
                                    color = NtaColors.Text
                                )
                            }
                        }
                    }
                } else {
                    // Rich MemoNeet DB Question: Fluffy, modern, elevated floating canvas & option cards
                    val parsedQ = remember(currentQ.id, currentQ.questionText) {
                        QuestionContentParser.parseQuestion(currentQ.questionText)
                    }
                    val floatingBackdrop = remember {
                        Brush.verticalGradient(
                            colors = listOf(
                                Color(0xFFEEF2FF),
                                Color(0xFFF8FAFC),
                                Color(0xFFEFF6FF)
                            )
                        )
                    }
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(floatingBackdrop, RoundedCornerShape(18.dp))
                            .padding(horizontal = 10.dp, vertical = 10.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        // Floating Metadata Pills (Subject, Difficulty, Year, Marks)
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            FloatingMetaPill(
                                text = currentQ.subject,
                                bg = Color.White,
                                border = Color(0xFFCBD5E1),
                                fg = Color(0xFF1E3A8A)
                            )
                            DifficultyBadgePill(currentQ.difficulty)
                            parsedQ.yearTag?.let { year ->
                                ExamYearPill(year)
                            }
                            if (currentQ.chapter.isNotBlank() && !currentQ.chapter.equals(currentQ.subject, ignoreCase = true)) {
                                FloatingMetaPill(
                                    text = currentQ.chapter,
                                    bg = Color(0xFFF1F5F9),
                                    border = Color(0xFFE2E8F0),
                                    fg = Color(0xFF475569)
                                )
                            }
                        }

                        // Floating Pure-White Elevated Question Card
                        Surface(
                            color = Color.White,
                            shape = RoundedCornerShape(20.dp),
                            border = BorderStroke(1.dp, Color(0xFFE2E8F0)),
                            modifier = Modifier
                                .fillMaxWidth()
                                .shadow(
                                    elevation = 8.dp,
                                    shape = RoundedCornerShape(20.dp),
                                    ambientColor = Color(0xFF3B82F6).copy(alpha = 0.16f),
                                    spotColor = Color(0xFF1E3A8A).copy(alpha = 0.14f)
                                )
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 16.dp, vertical = 14.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                StructuredQuestionBody(
                                    parsed = parsedQ,
                                    fontSize = 15.5.sp,
                                    lineHeight = 23.sp,
                                    textColor = Color(0xFF0F172A)
                                )
                                if (!currentQ.questionImage.isNullOrBlank()) {
                                    Surface(
                                        color = Color(0xFFF8FAFC),
                                        shape = RoundedCornerShape(14.dp),
                                        border = BorderStroke(1.dp, Color(0xFFE2E8F0)),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        ZoomableAssetImage(
                                            assetPath = currentQ.questionImage,
                                            contentDescription = "Question diagram",
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(6.dp)
                                        )
                                    }
                                }
                            }
                        }

                        // Fluffy Floating Self-Tappable Option Cards (no separate radio strip!)
                        Column(verticalArrangement = Arrangement.spacedBy(9.dp)) {
                            currentQ.options.forEachIndexed { idx, optText ->
                                val optNum = idx + 1
                                val isSelected = selectedOption == optNum
                                val optLetter = ('A' + idx).toString()
                                val cardShape = RoundedCornerShape(16.dp)
                                val cardBg = if (isSelected) Color(0xFFEFF6FF) else Color.White
                                val cardBorder = if (isSelected) Color(0xFF2563EB) else Color(0xFFE2E8F0)
                                val shadowElevation = if (isSelected) 7.dp else 3.dp
                                val shadowTint = if (isSelected) {
                                    Color(0xFF2563EB).copy(alpha = 0.28f)
                                } else {
                                    Color(0xFF64748B).copy(alpha = 0.14f)
                                }

                                Surface(
                                    color = cardBg,
                                    border = BorderStroke(
                                        width = if (isSelected) 2.dp else 1.dp,
                                        color = cardBorder
                                    ),
                                    shape = cardShape,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .shadow(
                                            elevation = shadowElevation,
                                            shape = cardShape,
                                            ambientColor = shadowTint,
                                            spotColor = shadowTint
                                        )
                                        .clickable { onSelectOption(optNum) }
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(horizontal = 14.dp, vertical = 12.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(32.dp)
                                                .background(
                                                    color = if (isSelected) Color(0xFF2563EB) else Color(0xFFF1F5F9),
                                                    shape = CircleShape
                                                )
                                                .border(
                                                    width = if (isSelected) 0.dp else 1.dp,
                                                    color = if (isSelected) Color.Transparent else Color(0xFFCBD5E1),
                                                    shape = CircleShape
                                                ),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            if (isSelected) {
                                                Icon(
                                                    imageVector = Icons.Default.Check,
                                                    contentDescription = "Selected option $optLetter",
                                                    tint = Color.White,
                                                    modifier = Modifier.size(18.dp)
                                                )
                                            } else {
                                                Text(
                                                    text = optLetter,
                                                    color = Color(0xFF334155),
                                                    fontSize = 13.sp,
                                                    fontWeight = FontWeight.ExtraBold
                                                )
                                            }
                                        }
                                        Box(modifier = Modifier.weight(1f)) {
                                            RichMathText(
                                                content = optText,
                                                fontSize = 14.5.sp,
                                                lineHeight = 20.5.sp,
                                                color = if (isSelected) Color(0xFF1E3A8A) else Color(0xFF1E293B),
                                                fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal
                                            )
                                            // Transparent click catcher so taps inside math WebView select this option!
                                            Box(
                                                modifier = Modifier
                                                    .matchParentSize()
                                                    .clickable { onSelectOption(optNum) }
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                }

                // Bottom Up-Arrow bar matching web-simulator
                HorizontalDivider(color = NtaColors.BorderDark, thickness = 1.dp)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 6.dp, bottom = 4.dp),
                    horizontalArrangement = Arrangement.End
                ) {
                    if (upIcon != null) {
                        Image(
                            bitmap = upIcon,
                            contentDescription = "Scroll to top",
                            modifier = Modifier
                                .size(22.dp)
                                .clickable(onClick = onScrollTop)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(4.dp))

            // Exact Action Row 1
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(5.dp),
                verticalArrangement = Arrangement.spacedBy(5.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                NtaButton("SAVE & NEXT", NtaButtonVariant.SUCCESS, onClick = onSaveAndNext)
                NtaButton("CLEAR", NtaButtonVariant.DEFAULT, onClick = onClear)
                NtaButton("SAVE & MARK FOR REVIEW", NtaButtonVariant.WARNING, onClick = onSaveAndMark)
                NtaButton("MARK FOR REVIEW & NEXT", NtaButtonVariant.PRIMARY, onClick = onMarkAndNext)
            }

            Spacer(modifier = Modifier.height(5.dp))
            HorizontalDivider(color = Color(0xFFDDDDDD))
            Spacer(modifier = Modifier.height(5.dp))

            // Exact Action Row 2
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    NtaButton("<< BACK", NtaButtonVariant.DEFAULT, onClick = onPrev, enabled = canGoPrev)
                    NtaButton("NEXT >>", NtaButtonVariant.DEFAULT, onClick = onNext, enabled = canGoNext)
                }
                NtaButton("SUBMIT", NtaButtonVariant.SUCCESS, onClick = onSubmitClick)
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun PaletteSidebar(
    counts: com.memoneet.qbank.domain.model.CbtSummaryCounts,
    paletteItems: List<Pair<Int, com.memoneet.qbank.domain.model.CbtQuestion>>,
    responses: Map<String, com.memoneet.qbank.domain.model.CbtResponseState>,
    currentIndex: Int,
    logo1: ImageBitmap?,
    logo2: ImageBitmap?,
    logo3: ImageBitmap?,
    logo4: ImageBitmap?,
    logo5: ImageBitmap?,
    onGoToQuestion: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier) {
        // Exact 3px dotted border status legend box
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color.White)
                .drawBehind {
                    drawRoundRect(
                        color = Color(0xFF555555),
                        style = Stroke(
                            width = 2.dp.toPx(),
                            pathEffect = PathEffect.dashPathEffect(floatArrayOf(6f, 6f), 0f)
                        ),
                        cornerRadius = CornerRadius(0f, 0f)
                    )
                }
                .padding(horizontal = 8.dp, vertical = 7.dp)
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    PaletteLegendItem(logo1, counts.notVisited, "Not Visited", darkText = true, modifier = Modifier.weight(1f))
                    PaletteLegendItem(logo2, counts.notAnswered, "Not Answered", darkText = false, modifier = Modifier.weight(1f))
                }
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    PaletteLegendItem(logo3, counts.answered, "Answered", darkText = false, modifier = Modifier.weight(1f))
                    PaletteLegendItem(logo4, counts.marked, "Marked for Review", darkText = false, modifier = Modifier.weight(1f))
                }
                PaletteLegendItem(
                    logo5,
                    counts.answeredMarked,
                    "Answered & Marked for Review (will be considered for evaluation)",
                    darkText = false,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }

        Spacer(modifier = Modifier.height(6.dp))

        // Scrollable Question Grid Palette using exact Logo1..Logo5 PNG buttons
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(vertical = 2.dp)
        ) {
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(4.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                paletteItems.forEach { (globalIdx, q) ->
                    val status = responses[q.id]?.status ?: CbtQuestionStatus.NOT_VISITED
                    val isActive = globalIdx == currentIndex
                    val (bgIcon, textColor) = when (status) {
                        CbtQuestionStatus.NOT_VISITED -> logo1 to Color(0xFF303030)
                        CbtQuestionStatus.NOT_ANSWERED -> logo2 to Color.White
                        CbtQuestionStatus.ANSWERED -> logo3 to Color.White
                        CbtQuestionStatus.MARKED -> logo4 to Color.White
                        CbtQuestionStatus.ANSWERED_MARKED -> logo5 to Color.White
                    }
                    Box(
                        modifier = Modifier
                            .size(width = 38.dp, height = 31.dp)
                            .clickable { onGoToQuestion(globalIdx) },
                        contentAlignment = Alignment.Center
                    ) {
                        if (bgIcon != null) {
                            Image(
                                bitmap = bgIcon,
                                contentDescription = "Q${q.displayNumber} (${status.name})",
                                contentScale = ContentScale.FillBounds,
                                modifier = Modifier.fillMaxSize()
                            )
                        }
                        Text(
                            text = "%02d".format(q.displayNumber),
                            color = textColor,
                            fontSize = 11.5.sp,
                            fontWeight = if (isActive) FontWeight.ExtraBold else FontWeight.SemiBold,
                            textDecoration = if (isActive) TextDecoration.Underline else TextDecoration.None
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun PaletteLegendItem(
    icon: ImageBitmap?,
    count: Int,
    label: String,
    darkText: Boolean,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(5.dp)
    ) {
        Box(
            modifier = Modifier.size(width = 30.dp, height = 24.dp),
            contentAlignment = Alignment.Center
        ) {
            if (icon != null) {
                Image(
                    bitmap = icon,
                    contentDescription = null,
                    contentScale = ContentScale.FillBounds,
                    modifier = Modifier.fillMaxSize()
                )
            }
            Text(
                text = count.toString(),
                color = if (darkText) Color(0xFF303030) else Color.White,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold
            )
        }
        Text(
            text = label,
            fontSize = 10.sp,
            color = NtaColors.Text,
            lineHeight = 12.sp
        )
    }
}
