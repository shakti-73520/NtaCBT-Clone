package com.memoneet.qbank.data.local

import android.content.Context
import android.database.sqlite.SQLiteDatabase
import com.memoneet.qbank.domain.model.ChapterItem
import com.memoneet.qbank.domain.model.FilterSnapshot
import com.memoneet.qbank.domain.model.FilterState
import com.memoneet.qbank.domain.model.QuestionDetail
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
            if (!outFile.exists() || outFile.length() == 0L) {
                context.assets.open("db/$fileName").use { input ->
                    outFile.outputStream().use { output ->
                        input.copyTo(output)
                    }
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

    suspend fun sampleCbtQuestions(
        filter: FilterState,
        catalog: CatalogIndex,
        requestedCount: Int
    ): List<QuestionDetail> = withContext(Dispatchers.IO) {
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

        val hasHierarchyNarrowing =
            filter.selectedChapterUids.isNotEmpty() ||
                filter.selectedTopicUids.isNotEmpty() ||
                filter.selectedSubtopicUids.isNotEmpty() ||
                filter.selectedSections.isNotEmpty()

        val uidToChapterName = HashMap<String, String>()
        val chapterNameByUid = catalog.chapters.associate { it.uid to it.name }
        val allowedSourceUidKeys: Set<String>? = if (hasHierarchyNarrowing) {
            val set = HashSet<String>()
            for (st in eligibleSubtopics) {
                if (st.uid in selectedSubtopicUids) {
                    val chName = chapterNameByUid[st.chapterUid] ?: "General"
                    for (qKey in st.questionIds) {
                        set.add(qKey)
                        uidToChapterName.putIfAbsent(qKey, chName)
                    }
                }
            }
            set
        } else {
            for (st in catalog.subtopics) {
                val chName = chapterNameByUid[st.chapterUid] ?: "General"
                for (qKey in st.questionIds) {
                    uidToChapterName.putIfAbsent(qKey, chName)
                }
            }
            null
        }

        val cbtConsumed = appStateDb.getConsumedKeys(SolvingMode.CBT)
        val bookmarkedKeys = if (filter.bookmarkedOnly) appStateDb.getBookmarkedKeys() else emptySet()

        val eligibleMeta = cachedQuestions.filter { q ->
            q.sourceId in activeSubjectIds &&
                q.canonicalKey !in cbtConsumed &&
                (allowedSourceUidKeys == null || "${q.sourceId}::${q.uniqueId}" in allowedSourceUidKeys) &&
                (filter.selectedDifficulties.isEmpty() || q.difficulty in filter.selectedDifficulties) &&
                (filter.selectedQuestionTypes.isEmpty() || q.quizType in filter.selectedQuestionTypes) &&
                (filter.selectedSyllabusUpdates.isEmpty() || q.syllabusUpdate in filter.selectedSyllabusUpdates) &&
                ("2022" !in filter.selectedNcertYears || q.hasNcert22) &&
                ("2023" !in filter.selectedNcertYears || q.hasNcert23) &&
                (!filter.bookmarkedOnly || q.canonicalKey in bookmarkedKeys) &&
                (!filter.hasQuestionImageOnly || q.hasQImage) &&
                (!filter.hasExplanationImageOnly || q.hasEImage) &&
                (!filter.hasQuestionVideoOnly || q.hasQVideo) &&
                (!filter.hasExplanationVideoOnly || q.hasEVideo)
        }

        val picked = eligibleMeta.shuffled().take(requestedCount)
        val bySource = picked.groupBy { it.sourceId }
        val details = mutableListOf<QuestionDetail>()

        for ((sourceId, metas) in bySource) {
            val db = openDbs[sourceId] ?: continue
            val qMetas = metas.filter { !it.isNpcm }
            val npcmMetas = metas.filter { it.isNpcm }

            if (qMetas.isNotEmpty()) {
                val ids = qMetas.joinToString(",") { it.uniqueId.toString() }
                val metaMap = qMetas.associateBy { it.uniqueId }
                db.rawQuery(
                    """
                    SELECT unique_id, question, option_a, option_b, option_c, option_d,
                           answer, explanation, q_image, e_image
                    FROM questions WHERE unique_id IN ($ids)
                    """.trimIndent(),
                    null
                ).use { c ->
                    while (c.moveToNext()) {
                        val uid = c.getLong(0)
                        val m = metaMap[uid] ?: continue
                        details += QuestionDetail(
                            canonicalKey = m.canonicalKey,
                            sourceId = sourceId,
                            subjectName = m.subjectName,
                            chapterName = uidToChapterName["$sourceId::$uid"] ?: m.subjectName,
                            uniqueId = uid,
                            isNpcm = false,
                            questionHtml = c.getString(1) ?: "",
                            optionA = c.getString(2) ?: "",
                            optionB = c.getString(3) ?: "",
                            optionC = c.getString(4) ?: "",
                            optionD = c.getString(5) ?: "",
                            answerText = c.getString(6) ?: "",
                            explanationHtml = c.getString(7) ?: "",
                            difficulty = m.difficulty,
                            quizType = m.quizType,
                            qImage = c.getString(8)?.trim()?.takeIf { it.isNotEmpty() },
                            eImage = c.getString(9)?.trim()?.takeIf { it.isNotEmpty() }
                        )
                    }
                }
            }

            if (npcmMetas.isNotEmpty()) {
                val ids = npcmMetas.joinToString(",") { it.uniqueId.toString() }
                val metaMap = npcmMetas.associateBy { it.uniqueId }
                db.rawQuery(
                    """
                    SELECT unique_id, question, option_a, option_b, option_c, option_d,
                           answer, explanation
                    FROM npcm WHERE unique_id IN ($ids)
                    """.trimIndent(),
                    null
                ).use { c ->
                    while (c.moveToNext()) {
                        val uid = c.getLong(0)
                        val m = metaMap[uid] ?: continue
                        details += QuestionDetail(
                            canonicalKey = m.canonicalKey,
                            sourceId = sourceId,
                            subjectName = m.subjectName,
                            chapterName = uidToChapterName["$sourceId::$uid"] ?: m.subjectName,
                            uniqueId = uid,
                            isNpcm = true,
                            questionHtml = c.getString(1) ?: "",
                            optionA = c.getString(2) ?: "",
                            optionB = c.getString(3) ?: "",
                            optionC = c.getString(4) ?: "",
                            optionD = c.getString(5) ?: "",
                            answerText = c.getString(6) ?: "",
                            explanationHtml = c.getString(7) ?: "",
                            difficulty = m.difficulty,
                            quizType = m.quizType,
                            qImage = null,
                            eImage = null
                        )
                    }
                }
            }
        }

        details.sortedBy { it.subjectName }
    }

    suspend fun loadQuestionsByCanonicalKeys(keys: List<String>): Map<String, QuestionDetail> = withContext(Dispatchers.IO) {
        val catalog = cachedIndex ?: initializeAndLoadCatalog()
        val chapterNameByUid = catalog.chapters.associate { it.uid to it.name }
        val uidToChapterName = HashMap<String, String>()
        for (st in catalog.subtopics) {
            val chName = chapterNameByUid[st.chapterUid] ?: "General"
            for (qKey in st.questionIds) {
                uidToChapterName.putIfAbsent(qKey, chName)
            }
        }

        val result = HashMap<String, QuestionDetail>()
        val bySource = keys.groupBy { it.substringBefore("::") }
        for ((sourceId, srcKeys) in bySource) {
            val db = openDbs[sourceId] ?: continue
            val qUids = srcKeys.filter { "::q::" in it }.mapNotNull { it.substringAfterLast("::").toLongOrNull() }
            if (qUids.isNotEmpty()) {
                val ids = qUids.joinToString(",")
                db.rawQuery(
                    "SELECT unique_id, question, option_a, option_b, option_c, option_d, answer, explanation, difficulty_level, quiz_type, q_image, e_image FROM questions WHERE unique_id IN ($ids)",
                    null
                ).use { c ->
                    while (c.moveToNext()) {
                        val uid = c.getLong(0)
                        val key = "$sourceId::q::$uid"
                        val subj = catalog.subjects.firstOrNull { it.id == sourceId }?.name ?: sourceId
                        result[key] = QuestionDetail(
                            canonicalKey = key,
                            sourceId = sourceId,
                            subjectName = subj,
                            chapterName = uidToChapterName["$sourceId::$uid"] ?: subj,
                            uniqueId = uid,
                            isNpcm = false,
                            questionHtml = c.getString(1) ?: "",
                            optionA = c.getString(2) ?: "",
                            optionB = c.getString(3) ?: "",
                            optionC = c.getString(4) ?: "",
                            optionD = c.getString(5) ?: "",
                            answerText = c.getString(6) ?: "",
                            explanationHtml = c.getString(7) ?: "",
                            difficulty = normalizeDifficulty(c.getString(8)),
                            quizType = normalizeQuizType(c.getString(9)),
                            qImage = c.getString(10)?.trim()?.takeIf { it.isNotEmpty() },
                            eImage = c.getString(11)?.trim()?.takeIf { it.isNotEmpty() }
                        )
                    }
                }
            }
        }
        result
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
}
