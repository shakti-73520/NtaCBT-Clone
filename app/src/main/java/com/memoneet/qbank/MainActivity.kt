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
import com.memoneet.qbank.ui.screens.QuestionBankScreen
import com.memoneet.qbank.ui.screens.TestConfigScreen
import com.memoneet.qbank.ui.screens.cbt.CbtHostScreen
import com.memoneet.qbank.ui.theme.MemoNeetTheme
import com.memoneet.qbank.ui.viewmodel.CbtViewModel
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
                val cbtVm: CbtViewModel = viewModel()
                val uiState by vm.uiState.collectAsState()

                NavHost(navController = navController, startDestination = "question_bank") {
                    composable("question_bank") {
                        QuestionBankScreen(
                            uiState = uiState,
                            viewModel = vm,
                            onApplySuccess = {
                                navController.navigate("test_config")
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
                            onStartTest = {
                                val snap = uiState.frozenSnapshot ?: uiState.snapshot
                                val catalog = uiState.catalog
                                if (snap != null && catalog != null) {
                                    val totalMinutes = (uiState.durationHours * 60 + uiState.durationMinutes).coerceAtLeast(1)
                                    cbtVm.launchFilteredTest(
                                        filter = snap.filterState,
                                        catalog = catalog,
                                        requestedCount = uiState.requestedCount,
                                        durationMinutes = totalMinutes,
                                        solvingMode = uiState.solvingMode
                                    )
                                    navController.navigate("cbt_exam")
                                }
                            },
                            onLaunchNtaMock = {
                                cbtVm.launchNtaFullMock(durationMinutes = 180)
                                navController.navigate("cbt_exam")
                            }
                        )
                    }
                    composable("cbt_exam") {
                        CbtHostScreen(
                            viewModel = cbtVm,
                            onExitToHome = {
                                navController.popBackStack("question_bank", inclusive = false)
                            }
                        )
                    }
                }
            }
        }
    }
}
