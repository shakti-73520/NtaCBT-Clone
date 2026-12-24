package com.memoneet.qbank.domain.model

enum class SolvingMode(val label: String) {
    CBT("CBT"),
    STYLUS("Stylus")
}

data class SourceInfo(
    val sourceId: String,
    val fileName: String,
    val displayName: String,
    val subjectName: String,
    val questionCount: Int,
    val npcmCount: Int
)

data class SubjectItem(
    val id: String,          // e.g. "memoneet_biology.db"
    val sourceId: String,
    val name: String,
    val orderIndex: Int,
    val questionCount: Int
)

data class ChapterItem(
    val uid: String,         // globally unique: "$sourceId::$uid"
    val rawUid: String,
    val sourceId: String,
    val subjectName: String,
    val name: String,
    val orderIndex: Int,
    val section: String?,
    val questionCount: Int
)

data class TopicItem(
    val uid: String,         // "$sourceId::$uid"
    val rawUid: String,
    val chapterUid: String,  // "$sourceId::$chapter_uid"
    val sourceId: String,
    val name: String,
    val orderIndex: Int,
    val questionCount: Int
)

data class SubtopicItem(
    val uid: String,         // "$sourceId::$uid"
    val rawUid: String,
    val topicUid: String,    // "$sourceId::$topic_uid"
    val chapterUid: String,  // "$sourceId::$chapter_uid"
    val sourceId: String,
    val name: String,
    val orderIndex: Int,
    val questionIds: Set<String> // normalized "sourceId::uniqueId"
)

data class QuestionIdentity(
    val sourceId: String,
    val uniqueId: Long,
    val isNpcm: Boolean
) {
    val canonicalKey: String get() = "$sourceId::${if (isNpcm) "npcm" else "q"}::$uniqueId"
}

data class FilterState(
    val selectedSubjectIds: Set<String> = emptySet(),
    val selectedChapterUids: Set<String> = emptySet(),
    val selectedTopicUids: Set<String> = emptySet(),
    val selectedSubtopicUids: Set<String> = emptySet(),
    val selectedSections: Set<String> = emptySet(),
    val selectedQuestionTypes: Set<String> = emptySet(),
    val selectedDifficulties: Set<String> = emptySet(),
    val selectedSyllabusUpdates: Set<String> = emptySet(),
    val selectedNcertYears: Set<String> = emptySet(), // "2022", "2023"
    val selectedStatusFilters: Set<String> = emptySet(), // "Never Used (CBT)", "Never Used (Stylus)", "Attempted", "Correct", "Incorrect"
    val bookmarkedOnly: Boolean = false,
    val hasQuestionImageOnly: Boolean = false,
    val hasExplanationImageOnly: Boolean = false,
    val hasQuestionVideoOnly: Boolean = false,
    val hasExplanationVideoOnly: Boolean = false
)

data class FilterSnapshot(
    val filterState: FilterState,
    val totalMatchingQuestions: Int,
    val eligibleCbtUnused: Int,
    val eligibleStylusUnused: Int,
    val matchingBySubject: Map<String, Int>,
    val matchingByDifficulty: Map<String, Int>,
    val matchingByType: Map<String, Int>,
    val selectedSubjectNames: List<String>,
    val selectedChapterNames: List<String>,
    val selectedTopicNames: List<String>,
    val selectedSubtopicNames: List<String>
)

data class QuestionDetail(
    val canonicalKey: String,
    val sourceId: String,
    val subjectName: String,
    val chapterName: String,
    val uniqueId: Long,
    val isNpcm: Boolean,
    val questionHtml: String,
    val optionA: String,
    val optionB: String,
    val optionC: String,
    val optionD: String,
    val answerText: String,
    val explanationHtml: String,
    val difficulty: String,
    val quizType: String,
    val qImage: String?,
    val eImage: String?
)

data class TestConfiguration(
    val configId: String,
    val requestedCount: Int,
    val durationHours: Int,
    val durationMinutes: Int,
    val solvingMode: SolvingMode,
    val subjectDistribution: Map<String, Int> = emptyMap(),
    val createdAtMillis: Long = System.currentTimeMillis()
)
