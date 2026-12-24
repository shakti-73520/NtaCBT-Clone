package com.memoneet.qbank.ui.viewmodel

import com.memoneet.qbank.domain.model.CbtExamConfig
import com.memoneet.qbank.domain.model.CbtExamState
import com.memoneet.qbank.domain.model.CbtGroupBreakdown
import com.memoneet.qbank.domain.model.CbtLanguage
import com.memoneet.qbank.domain.model.CbtPhase
import com.memoneet.qbank.domain.model.CbtQuestion
import com.memoneet.qbank.domain.model.CbtQuestionResult
import com.memoneet.qbank.domain.model.CbtQuestionStatus
import com.memoneet.qbank.domain.model.CbtResponseState
import com.memoneet.qbank.domain.model.CbtResultStatus
import com.memoneet.qbank.domain.model.CbtScoreCard
import com.memoneet.qbank.domain.model.CbtSummaryCounts

/**
 * Pure Kotlin port of web-simulator/src/engine/examStateMachine.ts.
 * Preserves 100% identical NTA CBT state transitions, evaluation rules, and timer formatting.
 */
object CbtEngine {

    fun createInitialState(
        config: CbtExamConfig,
        questions: List<CbtQuestion>,
        candidateName: String = "[Your Name]",
        language: CbtLanguage = CbtLanguage.ENGLISH,
        bookmarkedKeys: Set<String> = emptySet()
    ): CbtExamState {
        val responses = LinkedHashMap<String, CbtResponseState>(questions.size)
        questions.forEachIndexed { idx, q ->
            responses[q.id] = CbtResponseState(
                // Exact NTA Begin.js behavior: Q1 starts as Not Answered (red), rest Not Visited (grey)
                status = if (idx == 0) CbtQuestionStatus.NOT_ANSWERED else CbtQuestionStatus.NOT_VISITED,
                selectedOption = null,
                timeSpentSeconds = 0
            )
        }
        return CbtExamState(
            phase = CbtPhase.LOGIN,
            config = config,
            candidateName = candidateName,
            language = language,
            questions = questions,
            currentIndex = 0,
            responses = responses,
            remainingSeconds = config.durationMinutes.coerceAtLeast(1) * 60,
            elapsedSeconds = 0,
            paletteCollapsed = false,
            submitted = false,
            autoSubmitted = false,
            isLandscape = true,
            bookmarkedKeys = bookmarkedKeys
        )
    }

    fun getCurrentQuestion(state: CbtExamState): CbtQuestion? =
        state.questions.getOrNull(state.currentIndex)

    fun getCurrentResponse(state: CbtExamState): CbtResponseState {
        val q = getCurrentQuestion(state) ?: return CbtResponseState()
        return state.responses[q.id] ?: CbtResponseState()
    }

    fun selectOption(state: CbtExamState, option: Int): CbtExamState {
        val q = getCurrentQuestion(state) ?: return state
        if (state.submitted) return state
        val prev = getCurrentResponse(state)
        return state.copy(
            responses = state.responses + (q.id to prev.copy(selectedOption = option))
        )
    }

    private fun advanceIndex(
        state: CbtExamState,
        nextIdx: Int,
        nextResponses: Map<String, CbtResponseState>
    ): CbtExamState {
        if (nextIdx !in state.questions.indices) {
            return state.copy(responses = nextResponses)
        }
        val targetQ = state.questions[nextIdx]
        val targetResp = nextResponses[targetQ.id] ?: CbtResponseState()
        val updatedTarget = if (targetResp.status == CbtQuestionStatus.NOT_VISITED) {
            targetResp.copy(status = CbtQuestionStatus.NOT_ANSWERED)
        } else {
            targetResp
        }
        return state.copy(
            currentIndex = nextIdx,
            responses = nextResponses + (targetQ.id to updatedTarget)
        )
    }

    fun saveAndNext(state: CbtExamState): Pair<CbtExamState, String?> {
        val q = getCurrentQuestion(state) ?: return state to null
        if (state.submitted) return state to null
        val resp = getCurrentResponse(state)
        if (resp.selectedOption == null) {
            return state to "Please choose an option"
        }
        val nextResponses = state.responses + (q.id to resp.copy(status = CbtQuestionStatus.ANSWERED))
        val nextIdx = if (state.currentIndex < state.questions.lastIndex) state.currentIndex + 1 else state.currentIndex
        return advanceIndex(state, nextIdx, nextResponses) to null
    }

    fun saveAndMarkForReview(state: CbtExamState): Pair<CbtExamState, String?> {
        val q = getCurrentQuestion(state) ?: return state to null
        if (state.submitted) return state to null
        val resp = getCurrentResponse(state)
        if (resp.selectedOption == null) {
            return state to "Please choose an option"
        }
        val nextResponses = state.responses + (q.id to resp.copy(status = CbtQuestionStatus.ANSWERED_MARKED))
        val nextIdx = if (state.currentIndex < state.questions.lastIndex) state.currentIndex + 1 else state.currentIndex
        return advanceIndex(state, nextIdx, nextResponses) to null
    }

    fun markForReviewAndNext(state: CbtExamState): CbtExamState {
        val q = getCurrentQuestion(state) ?: return state
        if (state.submitted) return state
        val resp = getCurrentResponse(state)
        val nextResponses = state.responses + (q.id to resp.copy(status = CbtQuestionStatus.MARKED))
        val nextIdx = if (state.currentIndex < state.questions.lastIndex) state.currentIndex + 1 else state.currentIndex
        return advanceIndex(state, nextIdx, nextResponses)
    }

    fun clearResponse(state: CbtExamState): CbtExamState {
        val q = getCurrentQuestion(state) ?: return state
        if (state.submitted) return state
        val prev = getCurrentResponse(state)
        return state.copy(
            responses = state.responses + (
                q.id to prev.copy(
                    status = CbtQuestionStatus.NOT_ANSWERED,
                    selectedOption = null
                )
                )
        )
    }

    fun goToQuestion(state: CbtExamState, targetIndex: Int): CbtExamState {
        if (targetIndex !in state.questions.indices || state.submitted) return state
        val currQ = getCurrentQuestion(state)
        val nextResponses = state.responses.toMutableMap()
        if (currQ != null) {
            val currResp = nextResponses[currQ.id]
            if (currResp != null &&
                currResp.status != CbtQuestionStatus.ANSWERED &&
                currResp.status != CbtQuestionStatus.ANSWERED_MARKED &&
                currResp.status != CbtQuestionStatus.MARKED
            ) {
                nextResponses[currQ.id] = currResp.copy(status = CbtQuestionStatus.NOT_ANSWERED)
            }
        }
        return advanceIndex(state, targetIndex, nextResponses)
    }

    fun nextQuestion(state: CbtExamState): CbtExamState {
        if (state.currentIndex >= state.questions.lastIndex) return state
        return goToQuestion(state, state.currentIndex + 1)
    }

    fun prevQuestion(state: CbtExamState): CbtExamState {
        if (state.currentIndex <= 0) return state
        return goToQuestion(state, state.currentIndex - 1)
    }

    fun switchSubject(state: CbtExamState, subject: String): CbtExamState {
        val firstIdx = state.questions.indexOfFirst { it.subject.equals(subject, ignoreCase = true) }
        if (firstIdx == -1) return state
        return goToQuestion(state, firstIdx)
    }

    fun tickTimer(state: CbtExamState): CbtExamState {
        if (state.phase != CbtPhase.EXAM || state.submitted) return state
        val currQ = getCurrentQuestion(state)
        val updatedResponses = if (currQ != null) {
            val currResp = state.responses[currQ.id] ?: CbtResponseState()
            state.responses + (currQ.id to currResp.copy(timeSpentSeconds = currResp.timeSpentSeconds + 1))
        } else {
            state.responses
        }

        if (state.remainingSeconds <= 1) {
            return state.copy(
                responses = updatedResponses,
                remainingSeconds = 0,
                elapsedSeconds = state.elapsedSeconds + 1,
                submitted = true,
                autoSubmitted = true,
                phase = CbtPhase.THANK_YOU
            )
        }
        return state.copy(
            responses = updatedResponses,
            remainingSeconds = state.remainingSeconds - 1,
            elapsedSeconds = state.elapsedSeconds + 1
        )
    }

    fun computeSummaryCounts(
        state: CbtExamState,
        subjectFilter: String? = null
    ): CbtSummaryCounts {
        var total = 0
        var answered = 0
        var notAnswered = 0
        var marked = 0
        var answeredMarked = 0
        var notVisited = 0

        for (q in state.questions) {
            if (subjectFilter != null && !q.subject.equals(subjectFilter, ignoreCase = true)) continue
            total++
            when (state.responses[q.id]?.status ?: CbtQuestionStatus.NOT_VISITED) {
                CbtQuestionStatus.ANSWERED -> answered++
                CbtQuestionStatus.ANSWERED_MARKED -> answeredMarked++
                CbtQuestionStatus.MARKED -> marked++
                CbtQuestionStatus.NOT_ANSWERED -> notAnswered++
                CbtQuestionStatus.NOT_VISITED -> notVisited++
            }
        }
        return CbtSummaryCounts(total, answered, notAnswered, marked, answeredMarked, notVisited)
    }

    fun computeScoreCard(state: CbtExamState): CbtScoreCard {
        var totalAttempted = 0
        var totalCorrect = 0
        var totalWrong = 0
        var totalSkipped = 0
        var totalMarkedOnly = 0
        var totalAnsweredMarked = 0
        var totalNotVisited = 0
        var score = 0
        var maxScore = 0

        val rows = state.questions.mapIndexed { idx, q ->
            maxScore += q.correctMarks
            val resp = state.responses[q.id] ?: CbtResponseState()
            when (resp.status) {
                CbtQuestionStatus.MARKED -> totalMarkedOnly++
                CbtQuestionStatus.ANSWERED_MARKED -> totalAnsweredMarked++
                CbtQuestionStatus.NOT_VISITED -> totalNotVisited++
                else -> Unit
            }

            val isEvaluated = (resp.status == CbtQuestionStatus.ANSWERED ||
                resp.status == CbtQuestionStatus.ANSWERED_MARKED) &&
                resp.selectedOption != null

            if (!isEvaluated || resp.selectedOption == null) {
                totalSkipped++
                CbtQuestionResult(
                    displayNo = idx + 1,
                    subject = q.subject,
                    chapter = q.chapter,
                    questionId = q.id,
                    canonicalKey = q.canonicalKey,
                    selectedOption = null,
                    correctOption = q.correctAnswer,
                    resultStatus = CbtResultStatus.SKIPPED,
                    paletteStatus = resp.status,
                    marksAwarded = 0,
                    timeSpentSeconds = resp.timeSpentSeconds,
                    question = q
                )
            } else {
                totalAttempted++
                if (resp.selectedOption == q.correctAnswer) {
                    totalCorrect++
                    score += q.correctMarks
                    CbtQuestionResult(
                        displayNo = idx + 1,
                        subject = q.subject,
                        chapter = q.chapter,
                        questionId = q.id,
                        canonicalKey = q.canonicalKey,
                        selectedOption = resp.selectedOption,
                        correctOption = q.correctAnswer,
                        resultStatus = CbtResultStatus.CORRECT,
                        paletteStatus = resp.status,
                        marksAwarded = q.correctMarks,
                        timeSpentSeconds = resp.timeSpentSeconds,
                        question = q
                    )
                } else {
                    totalWrong++
                    score += q.incorrectMarks
                    CbtQuestionResult(
                        displayNo = idx + 1,
                        subject = q.subject,
                        chapter = q.chapter,
                        questionId = q.id,
                        canonicalKey = q.canonicalKey,
                        selectedOption = resp.selectedOption,
                        correctOption = q.correctAnswer,
                        resultStatus = CbtResultStatus.WRONG,
                        paletteStatus = resp.status,
                        marksAwarded = q.incorrectMarks,
                        timeSpentSeconds = resp.timeSpentSeconds,
                        question = q
                    )
                }
            }
        }

        val bySubject = buildBreakdown(rows) { it.subject }
        val byChapter = buildBreakdown(rows) { it.chapter }
        val allottedSeconds = (state.config?.durationMinutes ?: 0) * 60

        return CbtScoreCard(
            totalQuestions = state.questions.size,
            totalAttempted = totalAttempted,
            totalCorrect = totalCorrect,
            totalWrong = totalWrong,
            totalSkipped = totalSkipped,
            totalMarkedOnly = totalMarkedOnly,
            totalAnsweredMarked = totalAnsweredMarked,
            totalNotVisited = totalNotVisited,
            score = score,
            maxScore = maxScore,
            timeTakenSeconds = state.elapsedSeconds.coerceAtLeast(0),
            allottedSeconds = allottedSeconds,
            rows = rows,
            bySubject = bySubject,
            byChapter = byChapter
        )
    }

    private fun buildBreakdown(
        rows: List<CbtQuestionResult>,
        keySelector: (CbtQuestionResult) -> String
    ): List<CbtGroupBreakdown> {
        val grouped = LinkedHashMap<String, MutableList<CbtQuestionResult>>()
        for (r in rows) {
            val k = keySelector(r).ifBlank { "General" }
            grouped.getOrPut(k) { mutableListOf() }.add(r)
        }
        return grouped.map { (name, items) ->
            CbtGroupBreakdown(
                name = name,
                total = items.size,
                correct = items.count { it.resultStatus == CbtResultStatus.CORRECT },
                wrong = items.count { it.resultStatus == CbtResultStatus.WRONG },
                skipped = items.count { it.resultStatus == CbtResultStatus.SKIPPED },
                marked = items.count {
                    it.paletteStatus == CbtQuestionStatus.MARKED ||
                        it.paletteStatus == CbtQuestionStatus.ANSWERED_MARKED
                },
                score = items.sumOf { it.marksAwarded },
                maxScore = items.sumOf { it.question.correctMarks },
                totalTimeSeconds = items.sumOf { it.timeSpentSeconds }
            )
        }
    }

    fun formatRemainingTime(totalSeconds: Int): Pair<String, Boolean> {
        val clamped = totalSeconds.coerceAtLeast(0)
        val hrs = clamped / 3600
        val mins = (clamped % 3600) / 60
        val secs = clamped % 60
        return "%02d:%02d:%02d".format(hrs, mins, secs) to (clamped < 600)
    }

    fun formatCompactDuration(totalSeconds: Int): String {
        val s = totalSeconds.coerceAtLeast(0)
        val h = s / 3600
        val m = (s % 3600) / 60
        val sec = s % 60
        return when {
            h > 0 -> "${h}h ${m}m"
            m > 0 -> "${m}m ${sec}s"
            else -> "${sec}s"
        }
    }
}
