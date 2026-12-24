package com.memoneet.qbank.data.local

import android.content.Context
import android.database.sqlite.SQLiteDatabase
import com.memoneet.qbank.domain.model.CbtQuestion
import com.memoneet.qbank.domain.model.ChapterItem
import com.memoneet.qbank.domain.model.FilterSnapshot
import com.memoneet.qbank.domain.model.FilterState
import com.memoneet.qbank.domain.model.SolvingMode
import com.memoneet.qbank.domain.model.SourceInfo
import com.memoneet.qbank.domain.model.SubjectItem
import com.memoneet.qbank.domain.model.SubtopicItem
import com.memoneet.qbank.domain.model.TopicItem
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import java.io.File

data class CatalogIndex(
    val sources: List<SourceInfo>,
    val subjects: List<SubjectItem>,
    val chapters: List<ChapterItem>,
    val topics: List<TopicItem>,
    val subtopics: List<SubtopicItem>,
    val sections: List<String>,
    val questionTypes: List<String>,
    val difficulties: List<String>,
    val syllabusUpdates: List<String>
)

private data class QuestionMetaRow(
    val canonicalKey: String,
    val sourceId: String,
    val subjectName: String,
    val uniqueId: Long,
    val isNpcm: Boolean,
    val quizType: String,
    val difficulty: String,
    val syllabusUpdate: String?,
    val hasNcert22: Boolean,
    val hasNcert23: Boolean,
    val hasQImage: Boolean,
    val hasEImage: Boolean,
    val hasQVideo: Boolean,
    val hasEVideo: Boolean
)

class SourceDatabaseManager(
    private val context: Context,
    private val appStateDb: AppStateDatabase
) {
    private val openDbs = LinkedHashMap<String, SQLiteDatabase>()
    private var cachedIndex: CatalogIndex? = null
    private var cachedQuestions: List<QuestionMetaRow> = emptyList()
    private var questionBySourceAndUid: Map<String, QuestionMetaRow> = emptyMap()

    suspend fun initializeAndLoadCatalog(): CatalogIndex = withContext(Dispatchers.IO) {
        cachedIndex?.let { return@withContext it }

        val dbDir = File(context.filesDir, "db").apply { mkdirs() }
        val assetFiles = context.assets.list("db")?.filter { it.endsWith(".db") }?.sorted()
            ?: emptyList()

        val sources = mutableListOf<SourceInfo>()
        val subjects = mutableListOf<SubjectItem>()
        val chapters = mutableListOf<ChapterItem>()
        val topics = mutableListOf<TopicItem>()
        val subtopics = mutableListOf<SubtopicItem>()
        val allMetaRows = mutableListOf<QuestionMetaRow>()
        val sectionsSet = linkedSetOf<String>()
        val typesSet = linkedSetOf<String>()
        val diffSet = linkedSetOf<String>()
        val syllabusSet = linkedSetOf<String>()

        for (fileName in assetFiles) {
            val outFile = File(dbDir, fileName)
            val expectedLen = try {
                context.assets.openFd("db/$fileName").use { it.length }
            } catch (_: Exception) {
                -1L
            }
            val needsCopy = !outFile.exists() ||
                outFile.length() == 0L ||
                (expectedLen > 0L && outFile.length() != expectedLen)
            if (needsCopy) {
                val tmpFile = File(dbDir, "$fileName.tmp")
                context.assets.open("db/$fileName").use { input ->
                    tmpFile.outputStream().use { output ->
                        input.copyTo(output, bufferSize = 64 * 1024)
                        output.flush()
                    }
                }
                if (outFile.exists()) outFile.delete()
                if (!tmpFile.renameTo(outFile)) {
                    tmpFile.copyTo(outFile, overwrite = true)
                    tmpFile.delete()
                }
            }

            val db = SQLiteDatabase.openDatabase(
                outFile.absolutePath,
                null,
                SQLiteDatabase.OPEN_READONLY
            )
            openDbs[fileName] = db

            val sourceId = fileName
            var subjectName = fileName.removePrefix("memoneet_").removeSuffix(".db")
                .replaceFirstChar { it.uppercase() }
            var subjectOrder = subjects.size + 1

            db.rawQuery("SELECT uid, name, \"index\" FROM subject ORDER BY \"index\" ASC LIMIT 1", null)
                .use { c ->
                    if (c.moveToFirst()) {
                        subjectName = c.getString(1)?.trim()?.takeIf { it.isNotEmpty() } ?: subjectName
                        subjectOrder = c.getInt(2)
                    }
                }

            val qCount = scalarInt(db, "SELECT COUNT(*) FROM questions")
            val npcmCount = if (tableExists(db, "npcm")) scalarInt(db, "SELECT COUNT(*) FROM npcm") else 0

            appStateDb.registerSource(
                sourceId = sourceId,
                fileName = fileName,
                displayName = subjectName,
                subjectName = subjectName,
                questionCount = qCount,
                npcmCount = npcmCount
            )

            sources += SourceInfo(
                sourceId = sourceId,
                fileName = fileName,
                displayName = subjectName,
                subjectName = subjectName,
                questionCount = qCount,
                npcmCount = npcmCount
            )

            subjects += SubjectItem(
                id = sourceId,
                sourceId = sourceId,
                name = subjectName,
                orderIndex = subjectOrder,
                questionCount = qCount + npcmCount
            )

            // Load subtopics first so we can compute accurate question counts per topic & chapter
            val chapterQIds = HashMap<String, MutableSet<Long>>()
            val topicQIds = HashMap<String, MutableSet<Long>>()

            db.rawQuery(
                "SELECT uid, topic_uid, chapter_uid, name, \"index\", uids, hidden_uids FROM subtopics ORDER BY \"index\" ASC",
                null
            ).use { c ->
                while (c.moveToNext()) {
                    val rawUid = c.getString(0) ?: continue
                    val rawTopicUid = c.getString(1) ?: ""
                    val rawChapUid = c.getString(2) ?: ""
                    val name = c.getString(3) ?: ""
                    val idx = c.getInt(4)
                    val uidsJson = c.getString(5)
                    val hiddenJson = c.getString(6)

                    val hiddenSet = parseUidJsonArray(hiddenJson)
                    val validUids = parseUidJsonArray(uidsJson).filter { it !in hiddenSet }
                    val prefixedIds = validUids.map { "$sourceId::$it" }.toSet()

                    val chapKey = "$sourceId::$rawChapUid"
                    val topicKey = "$sourceId::$rawTopicUid"
                    chapterQIds.getOrPut(chapKey) { HashSet() }.addAll(validUids)
                    topicQIds.getOrPut(topicKey) { HashSet() }.addAll(validUids)

                    subtopics += SubtopicItem(
                        uid = "$sourceId::$rawUid",
                        rawUid = rawUid,
                        topicUid = topicKey,
                        chapterUid = chapKey,
                        sourceId = sourceId,
                        name = name,
                        orderIndex = idx,
                        questionIds = prefixedIds
                    )
                }
            }

            db.rawQuery(
                "SELECT uid, name, \"index\", section FROM chapters WHERE is_hidden = 0 ORDER BY \"index\" ASC",
                null
            ).use { c ->
                while (c.moveToNext()) {
                    val rawUid = c.getString(0) ?: continue
                    val name = c.getString(1) ?: ""
                    val idx = c.getInt(2)
                    val section = c.getString(3)?.trim()?.takeIf { it.isNotEmpty() }
                    if (section != null) sectionsSet += section
                    val chapKey = "$sourceId::$rawUid"
                    chapters += ChapterItem(
                        uid = chapKey,
                        rawUid = rawUid,
                        sourceId = sourceId,
                        subjectName = subjectName,
                        name = name,
                        orderIndex = idx,
                        section = section,
                        questionCount = chapterQIds[chapKey]?.size ?: 0
                    )
                }
            }

            db.rawQuery(
                "SELECT uid, chapter_uid, name, \"index\" FROM topics ORDER BY \"index\" ASC",
                null
            ).use { c ->
                while (c.moveToNext()) {
                    val rawUid = c.getString(0) ?: continue
                    val rawChapUid = c.getString(1) ?: ""
                    val name = c.getString(2) ?: ""
                    val idx = c.getInt(3)
                    val topicKey = "$sourceId::$rawUid"
                    topics += TopicItem(
                        uid = topicKey,
                        rawUid = rawUid,
                        chapterUid = "$sourceId::$rawChapUid",
                        sourceId = sourceId,
                        name = name,
                        orderIndex = idx,
                        questionCount = topicQIds[topicKey]?.size ?: 0
                    )
                }
            }

            // Load lightweight question metadata (no heavy HTML/explanation strings in RAM)
            db.rawQuery(
                """
                SELECT unique_id, difficulty_level, quiz_type, syllabus_update,
                       ncert22_page, ncert23_page, q_image, e_image, q_video, e_video
                FROM questions
                """.trimIndent(),
                null
            ).use { c ->
                while (c.moveToNext()) {
                    val uid = c.getLong(0)
                    val diff = normalizeDifficulty(c.getString(1))
                    val qType = normalizeQuizType(c.getString(2))
                    val syl = c.getString(3)?.trim()?.takeIf { it.isNotEmpty() && it != "/" }
                    val n22 = !c.getString(4).isNullOrBlank()
                    val n23 = !c.getString(5).isNullOrBlank()
                    val qi = !c.getString(6).isNullOrBlank()
                    val ei = !c.getString(7).isNullOrBlank()
                    val qv = !c.getString(8).isNullOrBlank()
                    val ev = !c.getString(9).isNullOrBlank()

                    diffSet += diff
                    typesSet += qType
                    if (syl != null) syllabusSet += syl

                    allMetaRows += QuestionMetaRow(
                        canonicalKey = "$sourceId::q::$uid",
                        sourceId = sourceId,
                        subjectName = subjectName,
                        uniqueId = uid,
                        isNpcm = false,
                        quizType = qType,
                        difficulty = diff,
                        syllabusUpdate = syl,
                        hasNcert22 = n22,
                        hasNcert23 = n23,
                        hasQImage = qi,
                        hasEImage = ei,
                        hasQVideo = qv,
                        hasEVideo = ev
                    )
                }
            }

            if (npcmCount > 0) {
                db.rawQuery(
                    "SELECT unique_id, difficulty_level, quiz_type, syllabus_update FROM npcm",
                    null
                ).use { c ->
                    while (c.moveToNext()) {
                        val uid = c.getLong(0)
                        val diff = normalizeDifficulty(c.getString(1))
                        val qType = normalizeQuizType(c.getString(2))
                        val syl = c.getString(3)?.trim()?.takeIf { it.isNotEmpty() && it != "/" }

                        diffSet += diff
                        typesSet += qType
                        if (syl != null) syllabusSet += syl

                        allMetaRows += QuestionMetaRow(
                            canonicalKey = "$sourceId::npcm::$uid",
                            sourceId = sourceId,
                            subjectName = subjectName,
                            uniqueId = uid,
                            isNpcm = true,
                            quizType = qType,
                            difficulty = diff,
                            syllabusUpdate = syl,
                            hasNcert22 = false,
                            hasNcert23 = false,
                            hasQImage = false,
                            hasEImage = false,
                            hasQVideo = false,
                            hasEVideo = false
                        )
                    }
                }
            }
        }

        cachedQuestions = allMetaRows
        questionBySourceAndUid = allMetaRows.associateBy { "${it.sourceId}::${it.uniqueId}" }

        val idx = CatalogIndex(
            sources = sources,
            subjects = subjects.sortedBy { it.orderIndex },
            chapters = chapters.sortedBy { it.orderIndex },
            topics = topics.sortedBy { it.orderIndex },
            subtopics = subtopics.sortedBy { it.orderIndex },
            sections = sectionsSet.toList().sorted(),
            questionTypes = typesSet.toList().sorted(),
            difficulties = listOf("Easy", "Medium", "Hard").filter { it in diffSet } +
                diffSet.filter { it !in setOf("Easy", "Medium", "Hard") }.sorted(),
            syllabusUpdates = syllabusSet.toList().sorted()
        )
        cachedIndex = idx
        idx
    }

    suspend fun evaluateFilters(
        filter: FilterState,
        catalog: CatalogIndex
    ): FilterSnapshot = withContext(Dispatchers.IO) {
        val activeSubjectIds = if (filter.selectedSubjectIds.isEmpty()) {
            catalog.subjects.map { it.id }.toSet()
        } else {
            filter.selectedSubjectIds
        }

        // Determine eligible chapters (respecting subject & section)
        val eligibleChapters = catalog.chapters.filter { ch ->
            ch.sourceId in activeSubjectIds &&
                (filter.selectedSections.isEmpty() || (ch.section != null && ch.section in filter.selectedSections))
        }
        val selectedChapterUids = if (filter.selectedChapterUids.isEmpty()) {
            eligibleChapters.map { it.uid }.toSet()
        } else {
            filter.selectedChapterUids.intersect(eligibleChapters.map { it.uid }.toSet())
        }

        val eligibleTopics = catalog.topics.filter { it.chapterUid in selectedChapterUids }
        val selectedTopicUids = if (filter.selectedTopicUids.isEmpty()) {
            eligibleTopics.map { it.uid }.toSet()
        } else {
            filter.selectedTopicUids.intersect(eligibleTopics.map { it.uid }.toSet())
        }

        val eligibleSubtopics = catalog.subtopics.filter { it.topicUid in selectedTopicUids }
        val selectedSubtopicUids = if (filter.selectedSubtopicUids.isEmpty()) {
            eligibleSubtopics.map { it.uid }.toSet()
        } else {
            filter.selectedSubtopicUids.intersect(eligibleSubtopics.map { it.uid }.toSet())
        }

        val hasHierarchyNarrowing =
            filter.selectedChapterUids.isNotEmpty() ||
                filter.selectedTopicUids.isNotEmpty() ||
                filter.selectedSubtopicUids.isNotEmpty() ||
                filter.selectedSections.isNotEmpty()

        val allowedSourceUidKeys: Set<String>? = if (hasHierarchyNarrowing) {
            val set = HashSet<String>()
            for (st in eligibleSubtopics) {
                if (st.uid in selectedSubtopicUids) {
                    set.addAll(st.questionIds)
                }
            }
            set
        } else {
            null
        }

        val cbtConsumed = appStateDb.getConsumedKeys(SolvingMode.CBT)
        val stylusConsumed = appStateDb.getConsumedKeys(SolvingMode.STYLUS)
        val bookmarkedKeys = if (filter.bookmarkedOnly) appStateDb.getBookmarkedKeys() else emptySet()

        val cbtAttempted = if ("Attempted" in filter.selectedStatusFilters) appStateDb.getAttemptedKeys(SolvingMode.CBT) else emptySet()
        val cbtCorrect = if ("Correct" in filter.selectedStatusFilters) appStateDb.getStatusKeys(SolvingMode.CBT, "CORRECT") else emptySet()
        val cbtIncorrect = if ("Incorrect" in filter.selectedStatusFilters) appStateDb.getStatusKeys(SolvingMode.CBT, "INCORRECT") else emptySet()

        val matchedKeys = HashSet<String>()
        val bySubject = LinkedHashMap<String, Int>()
        val byDifficulty = LinkedHashMap<String, Int>()
        val byType = LinkedHashMap<String, Int>()
        var cbtUnusedCount = 0
        var stylusUnusedCount = 0

        for (q in cachedQuestions) {
            if (q.sourceId !in activeSubjectIds) continue
            if (allowedSourceUidKeys != null && "${q.sourceId}::${q.uniqueId}" !in allowedSourceUidKeys) continue
            if (filter.selectedDifficulties.isNotEmpty() && q.difficulty !in filter.selectedDifficulties) continue
            if (filter.selectedQuestionTypes.isNotEmpty() && q.quizType !in filter.selectedQuestionTypes) continue
            if (filter.selectedSyllabusUpdates.isNotEmpty() && q.syllabusUpdate !in filter.selectedSyllabusUpdates) continue
            if ("2022" in filter.selectedNcertYears && !q.hasNcert22) continue
            if ("2023" in filter.selectedNcertYears && !q.hasNcert23) continue
            if (filter.bookmarkedOnly && q.canonicalKey !in bookmarkedKeys) continue
            if (filter.hasQuestionImageOnly && !q.hasQImage) continue
            if (filter.hasExplanationImageOnly && !q.hasEImage) continue
            if (filter.hasQuestionVideoOnly && !q.hasQVideo) continue
            if (filter.hasExplanationVideoOnly && !q.hasEVideo) continue

            if (filter.selectedStatusFilters.isNotEmpty()) {
                var ok = true
                if ("Never Used (CBT)" in filter.selectedStatusFilters && q.canonicalKey in cbtConsumed) ok = false
                if ("Never Used (Stylus)" in filter.selectedStatusFilters && q.canonicalKey in stylusConsumed) ok = false
                if ("Attempted" in filter.selectedStatusFilters && q.canonicalKey !in cbtAttempted) ok = false
                if ("Correct" in filter.selectedStatusFilters && q.canonicalKey !in cbtCorrect) ok = false
                if ("Incorrect" in filter.selectedStatusFilters && q.canonicalKey !in cbtIncorrect) ok = false
                if (!ok) continue
            }

            if (matchedKeys.add(q.canonicalKey)) {
                bySubject[q.subjectName] = (bySubject[q.subjectName] ?: 0) + 1
                byDifficulty[q.difficulty] = (byDifficulty[q.difficulty] ?: 0) + 1
                byType[q.quizType] = (byType[q.quizType] ?: 0) + 1
                if (q.canonicalKey !in cbtConsumed) cbtUnusedCount++
                if (q.canonicalKey !in stylusConsumed) stylusUnusedCount++
            }
        }

        FilterSnapshot(
            filterState = filter,
            totalMatchingQuestions = matchedKeys.size,
            eligibleCbtUnused = cbtUnusedCount,
            eligibleStylusUnused = stylusUnusedCount,
            matchingBySubject = bySubject,
            matchingByDifficulty = byDifficulty,
            matchingByType = byType,
            selectedSubjectNames = catalog.subjects.filter { it.id in filter.selectedSubjectIds }.map { it.name },
            selectedChapterNames = catalog.chapters.filter { it.uid in filter.selectedChapterUids }.map { it.name },
            selectedTopicNames = catalog.topics.filter { it.uid in filter.selectedTopicUids }.map { it.name },
            selectedSubtopicNames = catalog.subtopics.filter { it.uid in filter.selectedSubtopicUids }.map { it.name }
        )
    }

    private fun parseUidJsonArray(json: String?): List<Long> {
        if (json.isNullOrBlank()) return emptyList()
        return try {
            val arr = JSONArray(json)
            buildList(arr.length()) {
                for (i in 0 until arr.length()) {
                    val v = arr.optLong(i, -1L)
                    if (v >= 0L) add(v)
                }
            }
        } catch (_: Exception) {
            emptyList()
        }
    }

    private fun normalizeQuizType(raw: String?): String {
        val norm = raw?.trim()?.lowercase()?.replace("\n", "") ?: "unknown"
        return when (norm) {
            "mcq", "multiple choice" -> "MCQ"
            "match" -> "Match"
            "fillup" -> "Fill-up"
            "order" -> "Order"
            "video" -> "Video"
            "flashcard" -> "Flashcard"
            "podcast" -> "Podcast"
            "notes" -> "Notes"
            "" -> "Unknown"
            else -> norm.replaceFirstChar { it.uppercase() }
        }
    }

    private fun normalizeDifficulty(raw: String?): String {
        return when (raw?.trim()) {
            "1" -> "Easy"
            "2" -> "Medium"
            "3" -> "Hard"
            null, "" -> "Unknown"
            else -> raw.trim()
        }
    }

    private fun scalarInt(db: SQLiteDatabase, sql: String): Int {
        db.rawQuery(sql, null).use { c ->
            return if (c.moveToFirst()) c.getInt(0) else 0
        }
    }

    private fun tableExists(db: SQLiteDatabase, name: String): Boolean {
        db.rawQuery(
            "SELECT 1 FROM sqlite_master WHERE type='table' AND name=?",
            arrayOf(name)
        ).use { c ->
            return c.moveToFirst()
        }
    }

    suspend fun loadNtaFullMockQuestions(): List<CbtQuestion> = withContext(Dispatchers.IO) {
        val catalog = initializeAndLoadCatalog()
        val ntaSource = catalog.sources.firstOrNull { it.fileName.contains("nta", ignoreCase = true) }
            ?: return@withContext emptyList()
        val db = openDbs[ntaSource.sourceId] ?: return@withContext emptyList()
        val raw = mutableListOf<CbtQuestion>()
        db.rawQuery(
            """
            SELECT unique_id, question, option_a, option_b, option_c, option_d,
                   answer, explanation, topic_name, difficulty_level, q_image, e_image
            FROM questions
            ORDER BY id ASC
            """.trimIndent(),
            null
        ).use { c ->
            var idx = 0
            while (c.moveToNext()) {
                idx++
                val uid = c.getLong(0)
                val qText = c.getString(1) ?: ""
                val optA = c.getString(2) ?: "Option 1"
                val optB = c.getString(3) ?: "Option 2"
                val optC = c.getString(4) ?: "Option 3"
                val optD = c.getString(5) ?: "Option 4"
                val ansRaw = c.getString(6) ?: "1"
                val exp = c.getString(7) ?: ""
                val topic = c.getString(8)?.trim()?.takeIf { it.isNotEmpty() } ?: "General"
                val diff = normalizeDifficulty(c.getString(9))
                val qImg = c.getString(10)?.trim()?.takeIf { it.isNotEmpty() }
                val eImg = c.getString(11)?.trim()?.takeIf { it.isNotEmpty() }
                val opts = listOf(optA, optB, optC, optD)
                raw += CbtQuestion(
                    id = "${ntaSource.sourceId}::q::$uid",
                    canonicalKey = "${ntaSource.sourceId}::q::$uid",
                    sourceId = ntaSource.sourceId,
                    uniqueId = uid,
                    isNpcm = false,
                    displayNumber = idx,
                    originalNumber = idx,
                    subject = canonicalSubjectOrderName(topic),
                    chapter = "NTA Mock 2019 - $topic",
                    topic = topic,
                    questionText = qText,
                    options = opts,
                    correctAnswer = parseCorrectOption(ansRaw, opts),
                    explanation = exp,
                    questionImage = qImg,
                    explanationImage = eImg,
                    isNtaImageQuestion = isNtaImageStyleQuestion(qText, opts, qImg),
                    difficulty = diff
                )
            }
        }
        orderQuestionsByNeetSubject(raw)
    }

    suspend fun loadQuestionsForTest(
        filter: FilterState,
        catalog: CatalogIndex,
        solvingMode: SolvingMode,
        requestedCount: Int
    ): List<CbtQuestion> = withContext(Dispatchers.IO) {
        val activeSubjectIds = if (filter.selectedSubjectIds.isEmpty()) {
            catalog.subjects.map { it.id }.toSet()
        } else {
            filter.selectedSubjectIds
        }

        val eligibleChapters = catalog.chapters.filter { ch ->
            ch.sourceId in activeSubjectIds &&
                (filter.selectedSections.isEmpty() || (ch.section != null && ch.section in filter.selectedSections))
        }
        val selectedChapterUids = if (filter.selectedChapterUids.isEmpty()) {
            eligibleChapters.map { it.uid }.toSet()
        } else {
            filter.selectedChapterUids.intersect(eligibleChapters.map { it.uid }.toSet())
        }

        val eligibleTopics = catalog.topics.filter { it.chapterUid in selectedChapterUids }
        val selectedTopicUids = if (filter.selectedTopicUids.isEmpty()) {
            eligibleTopics.map { it.uid }.toSet()
        } else {
            filter.selectedTopicUids.intersect(eligibleTopics.map { it.uid }.toSet())
        }

        val eligibleSubtopics = catalog.subtopics.filter { it.topicUid in selectedTopicUids }
        val selectedSubtopicUids = if (filter.selectedSubtopicUids.isEmpty()) {
            eligibleSubtopics.map { it.uid }.toSet()
        } else {
            filter.selectedSubtopicUids.intersect(eligibleSubtopics.map { it.uid }.toSet())
        }

        // Map "$sourceId::$uniqueId" -> chapter name
        val chapterByUid = catalog.chapters.associateBy({ it.uid }, { it.name })
        val chapterNameByQuestion = HashMap<String, String>()
        for (st in eligibleSubtopics) {
            val chName = chapterByUid[st.chapterUid]
            if (chName != null) {
                for (qid in st.questionIds) {
                    chapterNameByQuestion.putIfAbsent(qid, chName)
                }
            }
        }

        val hasHierarchyNarrowing =
            filter.selectedChapterUids.isNotEmpty() ||
                filter.selectedTopicUids.isNotEmpty() ||
                filter.selectedSubtopicUids.isNotEmpty() ||
                filter.selectedSections.isNotEmpty()

        val allowedSourceUidKeys: Set<String>? = if (hasHierarchyNarrowing) {
            HashSet<String>().apply {
                for (st in eligibleSubtopics) {
                    if (st.uid in selectedSubtopicUids) addAll(st.questionIds)
                }
            }
        } else null

        val consumed = appStateDb.getConsumedKeys(solvingMode)
        val cbtConsumed = if ("Never Used (CBT)" in filter.selectedStatusFilters) appStateDb.getConsumedKeys(SolvingMode.CBT) else emptySet()
        val stylusConsumed = if ("Never Used (Stylus)" in filter.selectedStatusFilters) appStateDb.getConsumedKeys(SolvingMode.STYLUS) else emptySet()
        val bookmarked = if (filter.bookmarkedOnly) appStateDb.getBookmarkedKeys() else emptySet()
        val cbtAttempted = if ("Attempted" in filter.selectedStatusFilters) appStateDb.getAttemptedKeys(SolvingMode.CBT) else emptySet()
        val cbtCorrect = if ("Correct" in filter.selectedStatusFilters) appStateDb.getStatusKeys(SolvingMode.CBT, "CORRECT") else emptySet()
        val cbtIncorrect = if ("Incorrect" in filter.selectedStatusFilters) appStateDb.getStatusKeys(SolvingMode.CBT, "INCORRECT") else emptySet()

        val explicitTypesRequested = filter.selectedQuestionTypes.isNotEmpty()
        val gradableTypes = setOf("MCQ")

        val candidatesUnused = mutableListOf<QuestionMetaRow>()
        val candidatesAll = mutableListOf<QuestionMetaRow>()
        for (q in cachedQuestions) {
            if (q.sourceId !in activeSubjectIds) continue
            if (allowedSourceUidKeys != null && "${q.sourceId}::${q.uniqueId}" !in allowedSourceUidKeys) continue
            if (filter.selectedDifficulties.isNotEmpty() && q.difficulty !in filter.selectedDifficulties) continue
            if (explicitTypesRequested) {
                if (q.quizType !in filter.selectedQuestionTypes) continue
            } else {
                // Default CBT exam strictly picks real gradable MCQs (skips video/flashcard/notes/podcast/crossword/fillup/match)
                if (q.isNpcm || q.quizType !in gradableTypes) continue
            }
            if (filter.selectedSyllabusUpdates.isNotEmpty() && q.syllabusUpdate !in filter.selectedSyllabusUpdates) continue
            if ("2022" in filter.selectedNcertYears && !q.hasNcert22) continue
            if ("2023" in filter.selectedNcertYears && !q.hasNcert23) continue
            if (filter.bookmarkedOnly && q.canonicalKey !in bookmarked) continue
            if (filter.hasQuestionImageOnly && !q.hasQImage) continue
            if (filter.hasExplanationImageOnly && !q.hasEImage) continue
            if (filter.hasQuestionVideoOnly && !q.hasQVideo) continue
            if (filter.hasExplanationVideoOnly && !q.hasEVideo) continue
            if (filter.selectedStatusFilters.isNotEmpty()) {
                var ok = true
                if ("Never Used (CBT)" in filter.selectedStatusFilters && q.canonicalKey in cbtConsumed) ok = false
                if ("Never Used (Stylus)" in filter.selectedStatusFilters && q.canonicalKey in stylusConsumed) ok = false
                if ("Attempted" in filter.selectedStatusFilters && q.canonicalKey !in cbtAttempted) ok = false
                if ("Correct" in filter.selectedStatusFilters && q.canonicalKey !in cbtCorrect) ok = false
                if ("Incorrect" in filter.selectedStatusFilters && q.canonicalKey !in cbtIncorrect) ok = false
                if (!ok) continue
            }
            candidatesAll += q
            if (q.canonicalKey !in consumed) candidatesUnused += q
        }

        val pool = if (candidatesUnused.isNotEmpty()) candidatesUnused else candidatesAll
        val isAllNtaPool = pool.all { it.sourceId.contains("nta", ignoreCase = true) }
        // Fetch slightly extra candidates so we can drop any ungradable "Not provided" / blank rows safely
        val fetchLimit = if (isAllNtaPool) requestedCount else (requestedCount * 1.25f).toInt().coerceAtLeast(requestedCount)
        val selectedMeta = if (isAllNtaPool) {
            pool.take(fetchLimit)
        } else {
            pool.shuffled().take(fetchLimit)
        }

        val loaded = mutableListOf<CbtQuestion>()
        val groupedBySourceAndTable = selectedMeta.groupBy { it.sourceId to it.isNpcm }
        for ((key, rows) in groupedBySourceAndTable) {
            val (sourceId, isNpcm) = key
            val db = openDbs[sourceId] ?: continue
            val tableName = if (isNpcm) "npcm" else "questions"
            val qImgCol = if (isNpcm) "NULL" else "q_image"
            val eImgCol = if (isNpcm) "NULL" else "e_image"
            val fallbackSubject = rows.firstOrNull()?.subjectName ?: "General"
            val uidChunks = rows.map { it.uniqueId }.chunked(400)

            for (chunk in uidChunks) {
                val placeholders = chunk.joinToString(",") { "?" }
                val args = chunk.map { it.toString() }.toTypedArray()
                db.rawQuery(
                    """
                    SELECT unique_id, question, option_a, option_b, option_c, option_d,
                           answer, explanation, topic_name, difficulty_level, $qImgCol, $eImgCol
                    FROM $tableName
                    WHERE unique_id IN ($placeholders)
                    """.trimIndent(),
                    args
                ).use { c ->
                    while (c.moveToNext()) {
                        val uid = c.getLong(0)
                        val qText = c.getString(1) ?: ""
                        val optA = c.getString(2) ?: ""
                        val optB = c.getString(3) ?: ""
                        val optC = c.getString(4) ?: ""
                        val optD = c.getString(5) ?: ""
                        val ansRaw = c.getString(6) ?: "1"
                        val exp = c.getString(7) ?: ""
                        val topic = c.getString(8)?.trim()?.takeIf { it.isNotEmpty() } ?: fallbackSubject
                        val diff = normalizeDifficulty(c.getString(9))
                        val qImg = c.getString(10)?.trim()?.takeIf { it.isNotEmpty() }
                        val eImg = c.getString(11)?.trim()?.takeIf { it.isNotEmpty() }
                        val opts = listOf(optA, optB, optC, optD).map { it.trim() }
                        val isNta = sourceId.contains("nta", ignoreCase = true)
                        if (!isNta) {
                            // Skip malformed/ungradable rows from DBs (e.g. "Not provided" or blank question/options)
                            val ansLower = ansRaw.trim().lowercase()
                            if (qText.isBlank() || ansLower.isEmpty() || ansLower == "not provided" || ansLower == "n/a") continue
                            if (opts.count { it.isNotBlank() } < 2) continue
                        }
                        val subjectName = if (isNta) canonicalSubjectOrderName(topic) else fallbackSubject
                        val chapName = chapterNameByQuestion["$sourceId::$uid"]
                            ?: if (isNta) "NTA Mock 2019 - $subjectName" else topic
                        val canonicalKey = "$sourceId::${if (isNpcm) "npcm" else "q"}::$uid"
                        loaded += CbtQuestion(
                            id = canonicalKey,
                            canonicalKey = canonicalKey,
                            sourceId = sourceId,
                            uniqueId = uid,
                            isNpcm = isNpcm,
                            displayNumber = 0,
                            originalNumber = 0,
                            subject = subjectName,
                            chapter = chapName,
                            topic = topic,
                            questionText = qText.trim(),
                            options = opts,
                            correctAnswer = parseCorrectOption(ansRaw, opts),
                            explanation = exp.replace(Regex("""\s*diagram\([a-zA-Z0-9_]+\)"""), "").trim(),
                            questionImage = qImg,
                            explanationImage = eImg,
                            isNtaImageQuestion = isNta && isNtaImageStyleQuestion(qText, opts, qImg),
                            difficulty = diff
                        )
                    }
                }
            }
        }
        orderQuestionsByNeetSubject(loaded.take(requestedCount))
    }

    private fun orderQuestionsByNeetSubject(list: List<CbtQuestion>): List<CbtQuestion> {
        val rank = mapOf(
            "Physics" to 0,
            "Chemistry" to 1,
            "Botany" to 2,
            "Zoology" to 3,
            "Biology" to 4
        )
        return list.sortedWith(
            compareBy<CbtQuestion> { rank[it.subject] ?: 10 }
                .thenBy { it.subject }
                .thenBy { it.uniqueId }
        ).mapIndexed { idx, q ->
            q.copy(displayNumber = idx + 1, originalNumber = idx + 1)
        }
    }

    private fun canonicalSubjectOrderName(raw: String): String {
        val l = raw.trim().lowercase()
        return when {
            l.contains("phys") -> "Physics"
            l.contains("chem") -> "Chemistry"
            l.contains("bot") -> "Botany"
            l.contains("zoo") -> "Zoology"
            l.contains("bio") -> "Biology"
            else -> raw.trim().ifBlank { "General" }
        }
    }

    private fun isNtaImageStyleQuestion(qText: String, opts: List<String>, qImg: String?): Boolean {
        if (qImg.isNullOrBlank()) return false
        val allGenericOpts = opts.all {
            val t = it.trim().lowercase()
            t.matches(Regex("^option\\s*[1-4a-d]$")) || t.matches(Regex("^[1-4a-d]$")) || t.isBlank()
        }
        return allGenericOpts || qText.contains("NTA Official Paper", ignoreCase = true)
    }

    private fun parseCorrectOption(raw: String, options: List<String>): Int {
        val trimmed = raw.trim()
        val areGenericOpts = options.all {
            val t = it.trim().lowercase()
            t.matches(Regex("^option\\s*[1-4a-d]$")) || t.isBlank()
        }

        // 1. For real MemoNeet options, ALWAYS check exact/normalized text match FIRST
        // (prevents numerical answers like "1", "2", "3", "4" from being misread as option indices!)
        if (!areGenericOpts) {
            val exactIdx = options.indexOfFirst { it.trim().equals(trimmed, ignoreCase = true) }
            if (exactIdx in 0..3) return exactIdx + 1

            val normAns = normalizeCompareText(trimmed)
            if (normAns.isNotEmpty()) {
                val normIdx = options.indexOfFirst { normalizeCompareText(it) == normAns }
                if (normIdx in 0..3) return normIdx + 1
            }
        }

        // 2. Check explicit index labels ("1".."4", "a".."d", "option 1..4", "option a..d")
        when (trimmed.lowercase()) {
            "1", "a", "option 1", "option a", "(1)", "(a)" -> return 1
            "2", "b", "option 2", "option b", "(2)", "(b)" -> return 2
            "3", "c", "option 3", "option c", "(3)", "(c)" -> return 3
            "4", "d", "option 4", "option d", "(4)", "(d)" -> return 4
        }

        // 3. Check suffix like "then mark (1)" or trailing "(2)"
        Regex("""mark\s*\(([1-4a-d])\)""", RegexOption.IGNORE_CASE).find(trimmed)?.let { m ->
            return letterOrDigitToIndex(m.groupValues[1])
        }

        // 4. Last-resort numeric or substring match
        trimmed.toIntOrNull()?.let { if (it in 1..4) return it }
        if (!areGenericOpts) {
            val normAns = normalizeCompareText(trimmed)
            val containsIdx = options.indexOfFirst {
                val o = normalizeCompareText(it)
                o.length >= 4 && normAns.length >= 4 && (o.contains(normAns) || normAns.contains(o))
            }
            if (containsIdx in 0..3) return containsIdx + 1
        }
        return 1
    }

    private fun normalizeCompareText(s: String): String {
        return s.lowercase()
            .replace("&", "and")
            .replace(Regex("""[.,;:!?'\"()\[\]{}]"""), " ")
            .replace(Regex("""\s+"""), " ")
            .trim()
    }

    private fun letterOrDigitToIndex(token: String): Int = when (token.lowercase()) {
        "1", "a" -> 1
        "2", "b" -> 2
        "3", "c" -> 3
        "4", "d" -> 4
        else -> 1
    }
}
