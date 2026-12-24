package com.memoneet.qbank.ui.screens.cbt

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.content.pm.ActivityInfo
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.memoneet.qbank.domain.model.CbtPhase
import com.memoneet.qbank.ui.viewmodel.CbtViewModel

/**
 * Root host for the CBT experience.
 * - Opens in LANDSCAPE by default; user can toggle Landscape <-> Portrait anytime via the thin NTA header icon.
 * - Restores Portrait when leaving CBT back to Question Bank / Test Config.
 * - Renders the 100% identical NTA simulator for Login, Instructions, Exam, Summary, and Thank You.
 * - Transitions completely to the dedicated premium Result & Solutions suite after submit.
 */
@Composable
fun CbtHostScreen(
    viewModel: CbtViewModel,
    onExitToHome: () -> Unit
) {
    val state by viewModel.state.collectAsState()
    val context = LocalContext.current
    val activity = remember(context) { context.findActivity() }
    var showExitConfirm by remember { mutableStateOf(false) }

    // Apply requested orientation dynamically; default is LANDSCAPE when CBT launches
    LaunchedEffect(state.isLandscape) {
        activity?.requestedOrientation = if (state.isLandscape) {
            ActivityInfo.SCREEN_ORIENTATION_SENSOR_LANDSCAPE
        } else {
            ActivityInfo.SCREEN_ORIENTATION_PORTRAIT
        }
    }

    // Restore portrait when exiting CBT screen
    DisposableEffect(Unit) {
        onDispose {
            activity?.requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_PORTRAIT
        }
    }

    val handleExitRequest = {
        if (state.phase == CbtPhase.EXAM || state.phase == CbtPhase.SUMMARY) {
            showExitConfirm = true
        } else {
            onExitToHome()
        }
    }

    BackHandler {
        when (state.phase) {
            CbtPhase.SUMMARY -> viewModel.returnToExamFromSummary()
            CbtPhase.EXAM -> showExitConfirm = true
            CbtPhase.INSTRUCTIONS -> onExitToHome()
            CbtPhase.LOGIN, CbtPhase.THANK_YOU, CbtPhase.RESULT -> onExitToHome()
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(if (state.phase == CbtPhase.RESULT) ResultColors.HeaderStart else Color.White)
            .windowInsetsPadding(WindowInsets.safeDrawing)
    ) {
        when {
            state.isLoading -> {
                Box(modifier = Modifier.fillMaxSize().background(Color.White), contentAlignment = Alignment.Center) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        CircularProgressIndicator(color = NtaColors.Primary)
                        Text("Preparing CBT Examination...", color = NtaColors.Navy, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                    }
                }
            }

            state.loadError != null -> {
                Box(modifier = Modifier.fillMaxSize().background(Color.White).padding(24.dp), contentAlignment = Alignment.Center) {
                    Surface(
                        color = Color(0xFFFEF2F2),
                        shape = RoundedCornerShape(12.dp),
                        shadowElevation = 4.dp
                    ) {
                        Column(
                            modifier = Modifier.padding(20.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Text("Unable to start CBT", color = NtaColors.Danger, fontWeight = FontWeight.Bold, fontSize = 17.sp)
                            Text(state.loadError ?: "", color = NtaColors.Text, fontSize = 13.sp)
                            NtaButton("BACK", NtaButtonVariant.PRIMARY, onClick = onExitToHome, large = true)
                        }
                    }
                }
            }

            state.phase == CbtPhase.RESULT -> {
                // Dedicated completely transformed Premium Analysis & Solutions Suite
                CbtResultScreen(
                    state = state,
                    onToggleOrientation = viewModel::toggleOrientation,
                    onToggleBookmark = viewModel::toggleBookmark,
                    onRetakeTest = viewModel::retakeCurrentTest,
                    onBackHome = onExitToHome
                )
            }

            else -> {
                val cfg = state.config
                if (cfg != null) {
                    Column(modifier = Modifier.fillMaxSize().background(Color.White)) {
                        NtaBrandHeader(
                            isLandscape = state.isLandscape,
                            onToggleOrientation = viewModel::toggleOrientation,
                            onHomeClick = handleExitRequest
                        )

                        Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
                            when (state.phase) {
                                CbtPhase.LOGIN -> CbtLoginView(
                                    config = cfg,
                                    onLogin = viewModel::proceedFromLogin
                                )

                                CbtPhase.INSTRUCTIONS -> CbtInstructionsView(
                                    config = cfg,
                                    onProceed = viewModel::proceedFromInstructions
                                )

                                CbtPhase.EXAM -> CbtExamView(
                                    state = state,
                                    onSelectOption = viewModel::selectOption,
                                    onSaveAndNext = viewModel::saveAndNext,
                                    onSaveAndMark = viewModel::saveAndMarkForReview,
                                    onMarkAndNext = viewModel::markForReviewAndNext,
                                    onClear = viewModel::clearResponse,
                                    onPrev = viewModel::prevQuestion,
                                    onNext = viewModel::nextQuestion,
                                    onGoToQuestion = viewModel::goToQuestion,
                                    onSwitchSubject = viewModel::switchSubject,
                                    onTogglePalette = viewModel::togglePalette,
                                    onSubmitClick = viewModel::openSummary,
                                    onDismissModal = viewModel::dismissModal
                                )

                                CbtPhase.SUMMARY -> CbtSummaryView(
                                    state = state,
                                    onConfirmYes = viewModel::confirmSubmit,
                                    onConfirmNo = viewModel::returnToExamFromSummary
                                )

                                CbtPhase.THANK_YOU -> CbtThankYouView(
                                    state = state,
                                    onViewResult = viewModel::openResult
                                )

                                CbtPhase.RESULT -> Unit
                            }
                        }

                        if (state.phase != CbtPhase.EXAM) {
                            NtaFooter(compact = state.isLandscape)
                        }
                    }
                }
            }
        }
    }

    if (showExitConfirm) {
        AlertDialog(
            onDismissRequest = { showExitConfirm = false },
            title = { Text("Leave Examination?", fontWeight = FontWeight.Bold) },
            text = { Text("Your current exam attempt is still in progress. Do you want to submit first or exit to Question Bank?") },
            confirmButton = {
                TextButton(onClick = {
                    showExitConfirm = false
                    viewModel.openSummary()
                }) {
                    Text("Submit Exam", fontWeight = FontWeight.Bold, color = NtaColors.Success)
                }
            },
            dismissButton = {
                Row {
                    TextButton(onClick = { showExitConfirm = false }) {
                        Text("Cancel")
                    }
                    TextButton(onClick = {
                        showExitConfirm = false
                        onExitToHome()
                    }) {
                        Text("Exit", color = NtaColors.Danger, fontWeight = FontWeight.Bold)
                    }
                }
            }
        )
    }
}

private tailrec fun Context.findActivity(): Activity? = when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.findActivity()
    else -> null
}
