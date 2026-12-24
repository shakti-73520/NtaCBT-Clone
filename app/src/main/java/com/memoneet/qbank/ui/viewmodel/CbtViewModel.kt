package com.memoneet.qbank.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.memoneet.qbank.MemoNeetApp
import com.memoneet.qbank.data.local.CatalogIndex
import com.memoneet.qbank.domain.model.CbtExamConfig
import com.memoneet.qbank.domain.model.CbtExamState
import com.memoneet.qbank.domain.model.CbtLanguage
import com.memoneet.qbank.domain.model.CbtModalMessage
import com.memoneet.qbank.domain.model.CbtPhase
import com.memoneet.qbank.domain.model.CbtQuestionStatus
import com.memoneet.qbank.domain.model.FilterState
import com.memoneet.qbank.domain.model.SolvingMode
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.util.UUID

class CbtViewModel(application: Application) : AndroidViewModel(application) {
    private val app = application as MemoNeetApp
    private val sourceManager = app.sourceManager
    private val appStateDb = app.appStateDb

    private val _state = MutableStateFlow(CbtExamState())
    val state: StateFlow<CbtExamState> = _state.asStateFlow()

    private var timerJob: Job? = null
    private var startedAtMillis: Long = System.currentTimeMillis()
    private var activeConfigId: String = ""
    private var lastLaunchedFilter: FilterState? = null
    private var lastLaunchedCatalog: CatalogIndex? = null
    private var lastLaunchedCount: Int = 0
    private var lastLaunchedDurationMin: Int = 180
    private var lastLaunchedMode: SolvingMode = SolvingMode.CBT
    private var lastLaunchedIsNta: Boolean = false

    fun launchFilteredTest(
        filter: FilterState,
        catalog: CatalogIndex,
        requestedCount: Int,
        durationMinutes: Int,
        solvingMode: SolvingMode
    ) {
        lastLaunchedFilter = filter
        lastLaunchedCatalog = catalog
        lastLaunchedCount = requestedCount
        lastLaunchedDurationMin = durationMinutes.coerceAtLeast(1)
        lastLaunchedMode = solvingMode
        lastLaunchedIsNta = false
        stopTimer()
        _state.value = CbtExamState(isLoading = true, isLandscape = true)

        viewModelScope.launch {
            try {
                val questions = sourceManager.loadQuestionsForTest(
                    filter = filter,
                    catalog = catalog,
                    solvingMode = solvingMode,
                    requestedCount = requestedCount
                )
                if (questions.isEmpty()) {
                    _state.value = CbtExamState(
                        isLoading = false,
                        isLandscape = true,
                        loadError = "No questions matched the selected test configuration."
                    )
                    return@launch
                }
                val subjects = questions.map { it.subject }.distinct()
                val allNta = questions.all { it.isNtaImageQuestion }
                val configId = UUID.randomUUID().toString()
                activeConfigId = configId
                val cfg = CbtExamConfig(
                    sessionId = UUID.randomUUID().toString(),
                    title = if (allNta) "NEET (UG) — Official NTA Mock 2019" else "NEET Practice CBT Test",
                    paperLabel = if (subjects.size == 1) subjects.first().uppercase() else "NEET CBT (${questions.size} Q)",
                    durationMinutes = durationMinutes.coerceAtLeast(1),
                    subjects = subjects,
                    solvingMode = solvingMode,
                    isNtaMock = allNta
                )
                val bookmarks = withContext(Dispatchers.IO) { appStateDb.getBookmarkedKeys() }
                startedAtMillis = System.currentTimeMillis()
                _state.value = CbtEngine.createInitialState(
                    config = cfg,
                    questions = questions,
                    candidateName = "[Your Name]",
                    language = CbtLanguage.ENGLISH,
                    bookmarkedKeys = bookmarks
                )
            } catch (e: Exception) {
                _state.value = CbtExamState(
                    isLoading = false,
                    isLandscape = true,
                    loadError = e.message ?: "Failed to prepare CBT exam."
                )
            }
        }
    }

    fun launchNtaFullMock(durationMinutes: Int = 180) {
        lastLaunchedIsNta = true
        lastLaunchedDurationMin = durationMinutes.coerceAtLeast(1)
        lastLaunchedMode = SolvingMode.CBT
        stopTimer()
        _state.value = CbtExamState(isLoading = true, isLandscape = true)

        viewModelScope.launch {
            try {
                val questions = sourceManager.loadNtaFullMockQuestions()
                if (questions.isEmpty()) {
                    _state.value = CbtExamState(
                        isLoading = false,
                        isLandscape = true,
                        loadError = "NTA Mock 2019 database not found in assets."
                    )
                    return@launch
                }
                val subjects = questions.map { it.subject }.distinct()
                activeConfigId = "nta_mock_2019"
                val cfg = CbtExamConfig(
                    sessionId = UUID.randomUUID().toString(),
                    title = "NEET (UG) — Official NTA Mock 2019",
                    paperLabel = "NEET (Physics, Chemistry, Botany, Zoology)",
                    durationMinutes = durationMinutes.coerceAtLeast(1),
                    subjects = subjects,
                    solvingMode = SolvingMode.CBT,
                    isNtaMock = true
                )
                val bookmarks = withContext(Dispatchers.IO) { appStateDb.getBookmarkedKeys() }
                startedAtMillis = System.currentTimeMillis()
                _state.value = CbtEngine.createInitialState(
                    config = cfg,
                    questions = questions,
                    candidateName = "[Your Name]",
                    language = CbtLanguage.ENGLISH,
                    bookmarkedKeys = bookmarks
                )
            } catch (e: Exception) {
                _state.value = CbtExamState(
                    isLoading = false,
                    isLandscape = true,
                    loadError = e.message ?: "Failed to load NTA Mock 2019."
                )
            }
        }
    }

    fun retakeCurrentTest() {
        val current = _state.value
        val cfg = current.config ?: return
        if (current.questions.isNotEmpty()) {
            stopTimer()
            val refreshedCfg = cfg.copy(sessionId = UUID.randomUUID().toString())
            startedAtMillis = System.currentTimeMillis()
            _state.value = CbtEngine.createInitialState(
                config = refreshedCfg,
                questions = current.questions,
                candidateName = current.candidateName,
                language = current.language,
                bookmarkedKeys = current.bookmarkedKeys
            )
        } else if (lastLaunchedIsNta) {
            launchNtaFullMock(lastLaunchedDurationMin)
        } else if (lastLaunchedFilter != null && lastLaunchedCatalog != null) {
            launchFilteredTest(
                lastLaunchedFilter!!,
                lastLaunchedCatalog!!,
                lastLaunchedCount,
                lastLaunchedDurationMin,
                lastLaunchedMode
            )
        }
    }

    fun proceedFromLogin() {
        _state.update { it.copy(phase = CbtPhase.INSTRUCTIONS) }
    }

    fun proceedFromInstructions() {
        startedAtMillis = System.currentTimeMillis()
        _state.update { it.copy(phase = CbtPhase.EXAM) }
        startTimer()
    }

    fun setLanguage(lang: CbtLanguage) {
        _state.update { it.copy(language = lang) }
    }

    fun toggleOrientation() {
        _state.update { it.copy(isLandscape = !it.isLandscape) }
    }

    fun selectOption(opt: Int) {
        _state.update { CbtEngine.selectOption(it, opt) }
    }

    fun saveAndNext() {
        _state.update { curr ->
            val (next, err) = CbtEngine.saveAndNext(curr)
            if (err != null) next.copy(modalMessage = CbtModalMessage("Alert", err)) else next
        }
    }

    fun saveAndMarkForReview() {
        _state.update { curr ->
            val (next, err) = CbtEngine.saveAndMarkForReview(curr)
            if (err != null) next.copy(modalMessage = CbtModalMessage("Alert", err)) else next
        }
    }

    fun markForReviewAndNext() {
        _state.update { CbtEngine.markForReviewAndNext(it) }
    }

    fun clearResponse() {
        _state.update { CbtEngine.clearResponse(it) }
    }

    fun prevQuestion() {
        _state.update { CbtEngine.prevQuestion(it) }
    }

    fun nextQuestion() {
        _state.update { CbtEngine.nextQuestion(it) }
    }

    fun goToQuestion(idx: Int) {
        _state.update { CbtEngine.goToQuestion(it, idx) }
    }

    fun switchSubject(subject: String) {
        _state.update { CbtEngine.switchSubject(it, subject) }
    }

    fun togglePalette() {
        _state.update { it.copy(paletteCollapsed = !it.paletteCollapsed) }
    }

    fun dismissModal() {
        _state.update { it.copy(modalMessage = null) }
    }

    fun openSummary() {
        _state.update { it.copy(phase = CbtPhase.SUMMARY) }
    }

    fun returnToExamFromSummary() {
        _state.update { it.copy(phase = CbtPhase.EXAM) }
    }

    fun confirmSubmit() {
        stopTimer()
        _state.update { it.copy(phase = CbtPhase.THANK_YOU, submitted = true) }
        persistSessionResults()
    }

    fun openResult() {
        _state.update { it.copy(phase = CbtPhase.RESULT) }
    }

    fun toggleBookmark(canonicalKey: String, sourceId: String, uniqueId: Long) {
        viewModelScope.launch(Dispatchers.IO) {
            val isNowBookmarked = appStateDb.toggleBookmark(canonicalKey, sourceId, uniqueId)
            _state.update { s ->
                val updated = s.bookmarkedKeys.toMutableSet()
                if (isNowBookmarked) updated.add(canonicalKey) else updated.remove(canonicalKey)
                s.copy(bookmarkedKeys = updated)
            }
        }
    }

    private fun startTimer() {
        timerJob?.cancel()
        timerJob = viewModelScope.launch {
            while (isActive) {
                delay(1000L)
                var autoSubmittedNow = false
                _state.update { curr ->
                    val next = CbtEngine.tickTimer(curr)
                    if (!curr.submitted && next.submitted && next.autoSubmitted) {
                        autoSubmittedNow = true
                    }
                    next
                }
                if (autoSubmittedNow) {
                    persistSessionResults()
                    break
                }
                val ph = _state.value.phase
                if (ph != CbtPhase.EXAM) {
                    if (ph == CbtPhase.THANK_YOU || ph == CbtPhase.RESULT) break
                }
            }
        }
    }

    private fun stopTimer() {
        timerJob?.cancel()
        timerJob = null
    }

    private fun persistSessionResults() {
        val snapshot = _state.value
        val cfg = snapshot.config ?: return
        viewModelScope.launch(Dispatchers.IO) {
            val payload = snapshot.questions.map { q ->
                val r = snapshot.responses[q.id]
                val evaluated = r != null &&
                    (r.status == CbtQuestionStatus.ANSWERED || r.status == CbtQuestionStatus.ANSWERED_MARKED) &&
                    r.selectedOption != null
                val isCorrect: Boolean? = if (evaluated) r!!.selectedOption == q.correctAnswer else null
                val selectedStr: String? = if (evaluated) r!!.selectedOption.toString() else null
                val timeMs = (r?.timeSpentSeconds ?: 0) * 1000
                Triple(q.canonicalKey, q.sourceId to q.uniqueId, Triple(selectedStr, isCorrect, timeMs))
            }
            appStateDb.recordTestCompletion(
                sessionId = cfg.sessionId,
                configId = activeConfigId.ifBlank { cfg.sessionId },
                solvingMode = cfg.solvingMode,
                startedAtMillis = startedAtMillis,
                results = payload
            )
        }
    }

    override fun onCleared() {
        stopTimer()
        super.onCleared()
    }
}
