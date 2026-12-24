package com.memoneet.qbank

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.memoneet.qbank.ui.screens.CbtExamScreen
import com.memoneet.qbank.ui.screens.CbtHistoryScreen
import com.memoneet.qbank.ui.screens.CbtResultScreen
import com.memoneet.qbank.ui.screens.QuestionBankScreen
import com.memoneet.qbank.ui.screens.TestConfigScreen
import com.memoneet.qbank.ui.theme.MemoNeetTheme
import com.memoneet.qbank.ui.viewmodel.CbtSessionViewModel
import com.memoneet.qbank.ui.viewmodel.QuestionBankViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        WindowCompat.getInsetsController(window, window.decorView).apply {
            systemBarsBehavior = WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
            hide(WindowInsetsCompat.Type.statusBars())
        }
        setContent {
            MemoNeetTheme {
                val navController = rememberNavController()
                val vm: QuestionBankViewModel = viewModel()
                val cbtVm: CbtSessionViewModel = viewModel()
                val uiState by vm.uiState.collectAsState()
                val cbtState by cbtVm.uiState.collectAsState()

                NavHost(navController = navController, startDestination = "question_bank") {
                    composable("question_bank") {
                        QuestionBankScreen(
                            uiState = uiState,
                            viewModel = vm,
                            onApplySuccess = {
                                navController.navigate("test_config")
                            },
                            onOpenCbtHistory = {
                                navController.navigate("cbt_history")
                            }
                        )
                    }
                    composable("cbt_history") {
                        CbtHistoryScreen(
                            onBack = { navController.popBackStack() },
                            onOpenSession = { summary ->
                                cbtVm.loadSavedSessionForReview(summary) {
                                    navController.navigate("cbt_result")
                                }
                            }
                        )
                    }
                    composable("test_config") {
                        TestConfigScreen(
                            uiState = uiState,
                            viewModel = vm,
                            onEditFilters = {
                                navController.popBackStack()
                            },
                            onStartCbtTest = { count, hours, mins ->
                                cbtVm.startCbtSession(
                                    filter = uiState.filterState,
                                    requestedCount = count,
                                    durationHours = hours,
                                    durationMinutes = mins,
                                    onReady = {
                                        navController.navigate("cbt_exam")
                                    }
                                )
                            }
                        )
                    }
                    composable("cbt_exam") {
                        CbtExamScreen(
                            uiState = cbtState,
                            viewModel = cbtVm,
                            onSubmitted = {
                                navController.navigate("cbt_result") {
                                    popUpTo("cbt_exam") { inclusive = true }
                                }
                            }
                        )
                    }
                    composable("cbt_result") {
                        CbtResultScreen(
                            uiState = cbtState,
                            onDone = {
                                navController.popBackStack("question_bank", inclusive = false)
                            }
                        )
                    }
                }
            }
        }
    }
}
