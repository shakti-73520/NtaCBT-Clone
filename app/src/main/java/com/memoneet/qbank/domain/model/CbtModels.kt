package com.memoneet.qbank.domain.model

enum class CbtPhase {
    LOGIN,
    INSTRUCTIONS,
    EXAM,
    SUMMARY,
    THANK_YOU,
    RESULT
}

enum class CbtQuestionStatus {
    NOT_VISITED,
    NOT_ANSWERED,
    ANSWERED,
    MARKED,
    ANSWERED_MARKED
}

enum class CbtLanguage(val label: String) {
    ENGLISH("English"),
    HINDI("Hindi")
}

enum class CbtResultStatus {
    CORRECT,
    WRONG,
    SKIPPED
}

enum class CbtResultFilter(val label: String) {
    ALL("All"),
    CORRECT("Correct"),
    WRONG("Wrong"),
    SKIPPED("Skipped"),
    MARKED("Marked for Review"),
    ANSWERED_MARKED("Answered & Marked"),
    NOT_VISITED("Not Visited"),
    BOOKMARKED("Bookmarked")
}

enum class CbtResultSort(val label: String) {
    QUESTION_ORDER("Question Order"),
    WRONG_FIRST("Wrong First"),
    SKIPPED_FIRST("Skipped First"),
    TIME_DESC("Most Time Spent")
}

data class CbtQuestion(
    val id: String,
    val canonicalKey: String,
    val sourceId: String,
    val uniqueId: Long,
    val isNpcm: Boolean,
    val displayNumber: Int,
    val originalNumber: Int,
    val subject: String,
    val chapter: String,
    val topic: String,
    val questionText: String,
    val options: List<String>,
    val correctAnswer: Int, // 1..4
    val explanation: String,
    val questionImage: String?,
    val hindiImage: String? = null,
    val explanationImage: String? = null,
    val isNtaImageQuestion: Boolean,
    val difficulty: String = "Medium",
    val correctMarks: Int = 4,
    val incorrectMarks: Int = -1
)

data class CbtResponseState(
    val status: CbtQuestionStatus = CbtQuestionStatus.NOT_VISITED,
    val selectedOption: Int? = null, // 1..4
    val timeSpentSeconds: Int = 0
)

data class CbtSummaryCounts(
    val total: Int = 0,
    val answered: Int = 0,
    val notAnswered: Int = 0,
    val marked: Int = 0,
    val answeredMarked: Int = 0,
    val notVisited: Int = 0
)

data class CbtExamConfig(
    val sessionId: String,
    val title: String,
    val paperLabel: String,
    val durationMinutes: Int,
    val subjects: List<String>,
    val solvingMode: SolvingMode = SolvingMode.CBT,
    val isNtaMock: Boolean = false
)

data class CbtQuestionResult(
    val displayNo: Int,
    val subject: String,
    val chapter: String,
    val questionId: String,
    val canonicalKey: String,
    val selectedOption: Int?,
    val correctOption: Int,
    val resultStatus: CbtResultStatus,
    val paletteStatus: CbtQuestionStatus,
    val marksAwarded: Int,
    val timeSpentSeconds: Int,
    val question: CbtQuestion
)

data class CbtGroupBreakdown(
    val name: String,
    val total: Int,
    val correct: Int,
    val wrong: Int,
    val skipped: Int,
    val marked: Int,
    val score: Int,
    val maxScore: Int,
    val totalTimeSeconds: Int
) {
    val attempted: Int get() = correct + wrong
    val accuracyPercent: Float get() = if (attempted == 0) 0f else (correct.toFloat() / attempted) * 100f
}

data class CbtScoreCard(
    val totalQuestions: Int,
    val totalAttempted: Int,
    val totalCorrect: Int,
    val totalWrong: Int,
    val totalSkipped: Int,
    val totalMarkedOnly: Int,
    val totalAnsweredMarked: Int,
    val totalNotVisited: Int,
    val score: Int,
    val maxScore: Int,
    val timeTakenSeconds: Int,
    val allottedSeconds: Int,
    val rows: List<CbtQuestionResult>,
    val bySubject: List<CbtGroupBreakdown>,
    val byChapter: List<CbtGroupBreakdown>
) {
    val accuracyPercent: Float get() = if (totalAttempted == 0) 0f else (totalCorrect.toFloat() / totalAttempted) * 100f
    val scorePercent: Float get() = if (maxScore <= 0) 0f else ((score.toFloat() / maxScore) * 100f).coerceIn(0f, 100f)
    val avgTimePerQuestion: Int get() = if (totalQuestions == 0) 0 else timeTakenSeconds / totalQuestions
}

data class CbtModalMessage(
    val title: String,
    val body: String
)

data class CbtExamState(
    val phase: CbtPhase = CbtPhase.LOGIN,
    val config: CbtExamConfig? = null,
    val candidateName: String = "[Your Name]",
    val language: CbtLanguage = CbtLanguage.ENGLISH,
    val questions: List<CbtQuestion> = emptyList(),
    val currentIndex: Int = 0,
    val responses: Map<String, CbtResponseState> = emptyMap(),
    val remainingSeconds: Int = 0,
    val elapsedSeconds: Int = 0,
    val paletteCollapsed: Boolean = false,
    val submitted: Boolean = false,
    val autoSubmitted: Boolean = false,
    val isLandscape: Boolean = true,
    val modalMessage: CbtModalMessage? = null,
    val bookmarkedKeys: Set<String> = emptySet(),
    val isLoading: Boolean = false,
    val loadError: String? = null
)
