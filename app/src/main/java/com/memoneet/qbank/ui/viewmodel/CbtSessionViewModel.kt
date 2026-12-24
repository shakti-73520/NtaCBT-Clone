package com.memoneet.qbank.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.memoneet.qbank.MemoNeetApp
import com.memoneet.qbank.domain.model.FilterState
import com.memoneet.qbank.domain.model.QuestionDetail
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.UUID

enum class CbtQuestionStatus {
    NOT_VISITED,
    NOT_ANSWERED,
    ANSWERED,
    MARKED,
    ANSWERED_MARKED
}

data class CbtQuestionState(
    val status: CbtQuestionStatus = CbtQuestionStatus.NOT_VISITED,
    val selectedOptionIndex: Int? = null // 1..4
)

data class CbtResultRow(
    val displayNumber: Int,
    val detail: QuestionDetail,
    val selectedOptionIndex: Int?,
    val correctOptionIndex: Int,
    val status: CbtQuestionStatus,
    val outcome: String, // "Correct", "Wrong", "Skipped"
    val marksAwarded: Int
)

data class CbtSessionUiState(
    val isLoading: Boolean = false,
    val sessionId: String = "",
    val questions: List<QuestionDetail> = emptyList(),
    val responses: Map<String, CbtQuestionState> = emptyMap(),
    val currentIndex: Int = 0,
    val remainingSeconds: Int = 0,
    val paletteCollapsed: Boolean = false,
    val showSummaryDialog: Boolean = false,
    val isSubmitted: Boolean = false,
    val autoSubmitted: Boolean = false,
    val isLandscape: Boolean = true,
    val alertMessage: String? = null,
    val resultRows: List<CbtResultRow> = emptyList(),
    val totalScore: Int = 0,
    val maxScore: Int = 0,
    val correctCount: Int = 0,
    val wrongCount: Int = 0,
    val skippedCount: Int = 0
)

class CbtSessionViewModel(application: Application) : AndroidViewModel(application) {
    private val app = application as MemoNeetApp
    private val sourceManager = app.sourceManager
    private val appStateDb = app.appStateDb

    private val _uiState = MutableStateFlow(CbtSessionUiState())
    val uiState: StateFlow<CbtSessionUiState> = _uiState.asStateFlow()

    private var timerJob: Job? = null

    fun startCbtSession(
        filter: FilterState,
        requestedCount: Int,
        durationHours: Int,
        durationMinutes: Int,
        onReady: () -> Unit
    ) {
        _uiState.update { it.copy(isLoading = true) }
        viewModelScope.launch {
            val catalog = sourceManager.initializeAndLoadCatalog()
            val questions = sourceManager.sampleCbtQuestions(filter, catalog, requestedCount)
            val initialResponses = LinkedHashMap<String, CbtQuestionState>()
            questions.forEachIndexed { idx, q ->
                initialResponses[q.canonicalKey] = CbtQuestionState(
                    status = if (idx == 0) CbtQuestionStatus.NOT_ANSWERED else CbtQuestionStatus.NOT_VISITED,
                    selectedOptionIndex = null
                )
            }
            val totalSecs = (durationHours * 3600) + (durationMinutes * 60)
            _uiState.value = CbtSessionUiState(
                isLoading = false,
                sessionId = UUID.randomUUID().toString(),
                questions = questions,
                responses = initialResponses,
                currentIndex = 0,
                remainingSeconds = totalSecs.coerceAtLeast(60),
                isLandscape = true
            )
            startTimer()
            onReady()
        }
    }

    private fun startTimer() {
        timerJob?.cancel()
        timerJob = viewModelScope.launch {
            while (true) {
                delay(1000L)
                val s = _uiState.value
                if (s.isSubmitted) break
                if (s.remainingSeconds <= 1) {
                    submitExam(auto = true)
                    break
                } else {
                    _uiState.update { it.copy(remainingSeconds = it.remainingSeconds - 1) }
                }
            }
        }
    }

    fun toggleOrientation() {
        _uiState.update { it.copy(isLandscape = !it.isLandscape) }
    }

    fun togglePalette() {
        _uiState.update { it.copy(paletteCollapsed = !it.paletteCollapsed) }
    }

    fun dismissAlert() {
        _uiState.update { it.copy(alertMessage = null) }
    }

    fun selectOption(optionIndex: Int) {
        val s = _uiState.value
        val q = s.questions.getOrNull(s.currentIndex) ?: return
        if (s.isSubmitted) return
        val prev = s.responses[q.canonicalKey] ?: CbtQuestionState()
        _uiState.update {
            it.copy(
                responses = it.responses + (q.canonicalKey to prev.copy(selectedOptionIndex = optionIndex))
            )
        }
    }

    fun saveAndNext() {
        val s = _uiState.value
        val q = s.questions.getOrNull(s.currentIndex) ?: return
        val prev = s.responses[q.canonicalKey] ?: CbtQuestionState()
        if (prev.selectedOptionIndex == null) {
            _uiState.update { it.copy(alertMessage = "Please choose an option") }
            return
        }
        val updated = s.responses.toMutableMap()
        updated[q.canonicalKey] = prev.copy(status = CbtQuestionStatus.ANSWERED)
        advanceTo(s.currentIndex + 1, updated)
    }

    fun saveAndMarkForReview() {
        val s = _uiState.value
        val q = s.questions.getOrNull(s.currentIndex) ?: return
        val prev = s.responses[q.canonicalKey] ?: CbtQuestionState()
        if (prev.selectedOptionIndex == null) {
            _uiState.update { it.copy(alertMessage = "Please choose an option") }
            return
        }
        val updated = s.responses.toMutableMap()
        updated[q.canonicalKey] = prev.copy(status = CbtQuestionStatus.ANSWERED_MARKED)
        advanceTo(s.currentIndex + 1, updated)
    }

    fun markForReviewAndNext() {
        val s = _uiState.value
        val q = s.questions.getOrNull(s.currentIndex) ?: return
        val prev = s.responses[q.canonicalKey] ?: CbtQuestionState()
        val updated = s.responses.toMutableMap()
        updated[q.canonicalKey] = prev.copy(status = CbtQuestionStatus.MARKED)
        advanceTo(s.currentIndex + 1, updated)
    }

    fun clearResponse() {
        val s = _uiState.value
        val q = s.questions.getOrNull(s.currentIndex) ?: return
        val updated = s.responses.toMutableMap()
        updated[q.canonicalKey] = CbtQuestionState(
            status = CbtQuestionStatus.NOT_ANSWERED,
            selectedOptionIndex = null
        )
        _uiState.update { it.copy(responses = updated) }
    }

    fun goToQuestion(targetIndex: Int) {
        val s = _uiState.value
        if (targetIndex !in s.questions.indices) return
        val currQ = s.questions.getOrNull(s.currentIndex)
        val updated = s.responses.toMutableMap()
        if (currQ != null) {
            val currResp = updated[currQ.canonicalKey] ?: CbtQuestionState()
            if (currResp.status == CbtQuestionStatus.NOT_VISITED) {
                updated[currQ.canonicalKey] = currResp.copy(status = CbtQuestionStatus.NOT_ANSWERED)
            }
        }
        val targetQ = s.questions[targetIndex]
        val targetResp = updated[targetQ.canonicalKey] ?: CbtQuestionState()
        if (targetResp.status == CbtQuestionStatus.NOT_VISITED) {
            updated[targetQ.canonicalKey] = targetResp.copy(status = CbtQuestionStatus.NOT_ANSWERED)
        }
        _uiState.update { it.copy(currentIndex = targetIndex, responses = updated) }
    }

    fun switchSubject(subjectName: String) {
        val idx = _uiState.value.questions.indexOfFirst { it.subjectName == subjectName }
        if (idx >= 0) goToQuestion(idx)
    }

    private fun advanceTo(nextIdx: Int, updated: MutableMap<String, CbtQuestionState>) {
        val s = _uiState.value
        val clampedIdx = if (nextIdx < s.questions.size) nextIdx else s.currentIndex
        val targetQ = s.questions.getOrNull(clampedIdx)
        if (targetQ != null) {
            val targetResp = updated[targetQ.canonicalKey] ?: CbtQuestionState()
            if (targetResp.status == CbtQuestionStatus.NOT_VISITED) {
                updated[targetQ.canonicalKey] = targetResp.copy(status = CbtQuestionStatus.NOT_ANSWERED)
            }
        }
        _uiState.update { it.copy(currentIndex = clampedIdx, responses = updated) }
    }

    fun openSummaryDialog() {
        _uiState.update { it.copy(showSummaryDialog = true) }
    }

    fun closeSummaryDialog() {
        _uiState.update { it.copy(showSummaryDialog = false) }
    }

    fun submitExam(auto: Boolean = false) {
        timerJob?.cancel()
        val s = _uiState.value
        if (s.isSubmitted) return

        var score = 0
        var correct = 0
        var wrong = 0
        var skipped = 0
        val dbRecords = mutableListOf<Triple<String, String?, Boolean?>>()

        val rows = s.questions.mapIndexed { idx, q ->
            val resp = s.responses[q.canonicalKey] ?: CbtQuestionState()
            val correctIdx = resolveCorrectOptionIndex(q)
            val isEvaluated =
                (resp.status == CbtQuestionStatus.ANSWERED || resp.status == CbtQuestionStatus.ANSWERED_MARKED) &&
                    resp.selectedOptionIndex != null

            if (!isEvaluated || resp.selectedOptionIndex == null) {
                skipped++
                dbRecords += Triple(q.canonicalKey, null, null)
                CbtResultRow(
                    displayNumber = idx + 1,
                    detail = q,
                    selectedOptionIndex = null,
                    correctOptionIndex = correctIdx,
                    status = resp.status,
                    outcome = "Skipped",
                    marksAwarded = 0
                )
            } else if (resp.selectedOptionIndex == correctIdx) {
                correct++
                score += 4
                dbRecords += Triple(q.canonicalKey, resp.selectedOptionIndex.toString(), true)
                CbtResultRow(
                    displayNumber = idx + 1,
                    detail = q,
                    selectedOptionIndex = resp.selectedOptionIndex,
                    correctOptionIndex = correctIdx,
                    status = resp.status,
                    outcome = "Correct",
                    marksAwarded = 4
                )
            } else {
                wrong++
                score -= 1
                dbRecords += Triple(q.canonicalKey, resp.selectedOptionIndex.toString(), false)
                CbtResultRow(
                    displayNumber = idx + 1,
                    detail = q,
                    selectedOptionIndex = resp.selectedOptionIndex,
                    correctOptionIndex = correctIdx,
                    status = resp.status,
                    outcome = "Wrong",
                    marksAwarded = -1
                )
            }
        }

        viewModelScope.launch {
            appStateDb.recordCbtQuestionResults(s.sessionId, dbRecords)
            val title = s.questions.map { it.subjectName }.distinct().joinToString(", ").ifBlank { "CBT Mock" }
            appStateDb.saveCompletedCbtSession(
                sessionId = s.sessionId,
                title = title,
                totalQuestions = s.questions.size,
                score = score,
                maxScore = s.questions.size * 4,
                correctCount = correct,
                wrongCount = wrong,
                skippedCount = skipped
            )
        }

        _uiState.update {
            it.copy(
                isSubmitted = true,
                autoSubmitted = auto,
                showSummaryDialog = false,
                remainingSeconds = if (auto) 0 else it.remainingSeconds,
                resultRows = rows,
                totalScore = score,
                maxScore = s.questions.size * 4,
                correctCount = correct,
                wrongCount = wrong,
                skippedCount = skipped
            )
        }
    }

    fun loadSavedSessionForReview(
        summary: com.memoneet.qbank.data.local.AppStateDatabase.SavedCbtSessionSummary,
        onReady: () -> Unit
    ) {
        _uiState.update { it.copy(isLoading = true) }
        viewModelScope.launch {
            val savedResponses = appStateDb.getSessionResponses(summary.sessionId)
            val keys = savedResponses.map { it.first }
            val detailsMap = sourceManager.loadQuestionsByCanonicalKeys(keys)

            val rows = savedResponses.mapIndexedNotNull { idx, (key, selOpt, isCorr) ->
                val detail = detailsMap[key] ?: return@mapIndexedNotNull null
                val correctIdx = resolveCorrectOptionIndex(detail)
                val outcome = when (isCorr) {
                    1 -> "Correct"
                    0 -> "Wrong"
                    else -> "Skipped"
                }
                val marks = when (isCorr) {
                    1 -> 4
                    0 -> -1
                    else -> 0
                }
                CbtResultRow(
                    displayNumber = idx + 1,
                    detail = detail,
                    selectedOptionIndex = selOpt,
                    correctOptionIndex = correctIdx,
                    status = if (selOpt != null) CbtQuestionStatus.ANSWERED else CbtQuestionStatus.NOT_ANSWERED,
                    outcome = outcome,
                    marksAwarded = marks
                )
            }

            _uiState.value = CbtSessionUiState(
                isLoading = false,
                sessionId = summary.sessionId,
                isSubmitted = true,
                resultRows = rows,
                totalScore = summary.score,
                maxScore = summary.maxScore,
                correctCount = summary.correctCount,
                wrongCount = summary.wrongCount,
                skippedCount = summary.skippedCount
            )
            onReady()
        }
    }

    private fun resolveCorrectOptionIndex(q: QuestionDetail): Int {
        val ans = q.answerText.trim()
        ans.toIntOrNull()?.let { if (it in 1..4) return it }
        when (ans.uppercase()) {
            "A" -> return 1
            "B" -> return 2
            "C" -> return 3
            "D" -> return 4
        }
        val opts = listOf(q.optionA, q.optionB, q.optionC, q.optionD)
        val exactIdx = opts.indexOfFirst { it.trim().equals(ans, ignoreCase = true) }
        if (exactIdx >= 0) return exactIdx + 1
        return 1
    }

    override fun onCleared() {
        timerJob?.cancel()
        super.onCleared()
    }
}
