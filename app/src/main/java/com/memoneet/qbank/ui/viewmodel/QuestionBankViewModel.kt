package com.memoneet.qbank.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.memoneet.qbank.MemoNeetApp
import com.memoneet.qbank.data.local.CatalogIndex
import com.memoneet.qbank.domain.model.FilterSnapshot
import com.memoneet.qbank.domain.model.FilterState
import com.memoneet.qbank.domain.model.SolvingMode
import com.memoneet.qbank.domain.model.TestConfiguration
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import org.json.JSONObject
import java.util.UUID

data class QuestionBankUiState(
    val isLoading: Boolean = true,
    val errorMessage: String? = null,
    val catalog: CatalogIndex? = null,
    val filterState: FilterState = FilterState(),
    val snapshot: FilterSnapshot? = null,
    val frozenSnapshot: FilterSnapshot? = null,
    val requestedCount: Int = 50,
    val durationHours: Int = 1,
    val durationMinutes: Int = 0,
    val solvingMode: SolvingMode = SolvingMode.CBT,
    val savedConfirmation: String? = null
)

class QuestionBankViewModel(application: Application) : AndroidViewModel(application) {
    private val app = application as MemoNeetApp
    private val sourceManager = app.sourceManager
    private val prefsStore = app.prefsStore
    private val appStateDb = app.appStateDb

    private val _uiState = MutableStateFlow(QuestionBankUiState())
    val uiState: StateFlow<QuestionBankUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            try {
                val catalog = sourceManager.initializeAndLoadCatalog()
                val savedFilter = prefsStore.loadFilterState()
                val snapshot = sourceManager.evaluateFilters(savedFilter, catalog)
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        catalog = catalog,
                        filterState = savedFilter,
                        snapshot = snapshot
                    )
                }
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        errorMessage = e.message ?: "Failed to load question databases"
                    )
                }
            }
        }
    }

    private fun updateFilter(transform: (FilterState, CatalogIndex) -> FilterState) {
        val catalog = _uiState.value.catalog ?: return
        val nextFilter = sanitizeHierarchy(transform(_uiState.value.filterState, catalog), catalog)
        _uiState.update { it.copy(filterState = nextFilter, savedConfirmation = null) }
        viewModelScope.launch {
            prefsStore.saveFilterState(nextFilter)
            val snap = sourceManager.evaluateFilters(nextFilter, catalog)
            _uiState.update { it.copy(snapshot = snap) }
        }
    }

    private fun sanitizeHierarchy(state: FilterState, catalog: CatalogIndex): FilterState {
        val activeSubjects = if (state.selectedSubjectIds.isEmpty()) {
            catalog.subjects.map { it.id }.toSet()
        } else {
            state.selectedSubjectIds
        }

        val validChapterUids = catalog.chapters
            .filter {
                it.sourceId in activeSubjects &&
                    (state.selectedSections.isEmpty() || (it.section != null && it.section in state.selectedSections))
            }
            .map { it.uid }
            .toSet()

        val prunedChapters = state.selectedChapterUids.intersect(validChapterUids)

        val effectiveChaptersForTopics = if (prunedChapters.isEmpty()) validChapterUids else prunedChapters
        val validTopicUids = catalog.topics
            .filter { it.chapterUid in effectiveChaptersForTopics }
            .map { it.uid }
            .toSet()

        val prunedTopics = state.selectedTopicUids.intersect(validTopicUids)

        val effectiveTopicsForSubtopics = if (prunedTopics.isEmpty()) validTopicUids else prunedTopics
        val validSubtopicUids = catalog.subtopics
            .filter { it.topicUid in effectiveTopicsForSubtopics }
            .map { it.uid }
            .toSet()

        val prunedSubtopics = state.selectedSubtopicUids.intersect(validSubtopicUids)

        return state.copy(
            selectedChapterUids = prunedChapters,
            selectedTopicUids = prunedTopics,
            selectedSubtopicUids = prunedSubtopics
        )
    }

    fun toggleSubject(id: String) = updateFilter { s, _ ->
        val next = s.selectedSubjectIds.toMutableSet().apply { if (!add(id)) remove(id) }
        s.copy(selectedSubjectIds = next)
    }

    fun selectAllSubjects() = updateFilter { s, c ->
        s.copy(selectedSubjectIds = c.subjects.map { it.id }.toSet())
    }

    fun clearSubjects() = updateFilter { s, _ -> s.copy(selectedSubjectIds = emptySet()) }

    fun toggleChapter(uid: String) = updateFilter { s, _ ->
        val next = s.selectedChapterUids.toMutableSet().apply { if (!add(uid)) remove(uid) }
        s.copy(selectedChapterUids = next)
    }

    fun selectAllChapters(visibleUids: List<String>) = updateFilter { s, _ ->
        s.copy(selectedChapterUids = visibleUids.toSet())
    }

    fun clearChapters() = updateFilter { s, _ -> s.copy(selectedChapterUids = emptySet()) }

    fun toggleTopic(uid: String) = updateFilter { s, _ ->
        val next = s.selectedTopicUids.toMutableSet().apply { if (!add(uid)) remove(uid) }
        s.copy(selectedTopicUids = next)
    }

    fun selectAllTopics(visibleUids: List<String>) = updateFilter { s, _ ->
        s.copy(selectedTopicUids = visibleUids.toSet())
    }

    fun clearTopics() = updateFilter { s, _ -> s.copy(selectedTopicUids = emptySet()) }

    fun toggleSubtopic(uid: String) = updateFilter { s, _ ->
        val next = s.selectedSubtopicUids.toMutableSet().apply { if (!add(uid)) remove(uid) }
        s.copy(selectedSubtopicUids = next)
    }

    fun selectAllSubtopics(visibleUids: List<String>) = updateFilter { s, _ ->
        s.copy(selectedSubtopicUids = visibleUids.toSet())
    }

    fun clearSubtopics() = updateFilter { s, _ -> s.copy(selectedSubtopicUids = emptySet()) }

    fun toggleSection(sec: String) = updateFilter { s, _ ->
        val next = s.selectedSections.toMutableSet().apply { if (!add(sec)) remove(sec) }
        s.copy(selectedSections = next)
    }

    fun selectAllSections(all: List<String>) = updateFilter { s, _ ->
        s.copy(selectedSections = all.toSet())
    }

    fun clearSections() = updateFilter { s, _ -> s.copy(selectedSections = emptySet()) }

    fun toggleQuestionType(t: String) = updateFilter { s, _ ->
        val next = s.selectedQuestionTypes.toMutableSet().apply { if (!add(t)) remove(t) }
        s.copy(selectedQuestionTypes = next)
    }

    fun selectAllQuestionTypes(all: List<String>) = updateFilter { s, _ ->
        s.copy(selectedQuestionTypes = all.toSet())
    }

    fun clearQuestionTypes() = updateFilter { s, _ -> s.copy(selectedQuestionTypes = emptySet()) }

    fun toggleDifficulty(d: String) = updateFilter { s, _ ->
        val next = s.selectedDifficulties.toMutableSet().apply { if (!add(d)) remove(d) }
        s.copy(selectedDifficulties = next)
    }

    fun selectAllDifficulties(all: List<String>) = updateFilter { s, _ ->
        s.copy(selectedDifficulties = all.toSet())
    }

    fun clearDifficulties() = updateFilter { s, _ -> s.copy(selectedDifficulties = emptySet()) }

    fun toggleSyllabus(syl: String) = updateFilter { s, _ ->
        val next = s.selectedSyllabusUpdates.toMutableSet().apply { if (!add(syl)) remove(syl) }
        s.copy(selectedSyllabusUpdates = next)
    }

    fun selectAllSyllabus(all: List<String>) = updateFilter { s, _ ->
        s.copy(selectedSyllabusUpdates = all.toSet())
    }

    fun clearSyllabus() = updateFilter { s, _ -> s.copy(selectedSyllabusUpdates = emptySet()) }

    fun toggleNcertYear(yr: String) = updateFilter { s, _ ->
        val next = s.selectedNcertYears.toMutableSet().apply { if (!add(yr)) remove(yr) }
        s.copy(selectedNcertYears = next)
    }

    fun clearNcertYears() = updateFilter { s, _ -> s.copy(selectedNcertYears = emptySet()) }

    fun toggleStatusFilter(st: String) = updateFilter { s, _ ->
        val next = s.selectedStatusFilters.toMutableSet().apply { if (!add(st)) remove(st) }
        s.copy(selectedStatusFilters = next)
    }

    fun clearStatusFilters() = updateFilter { s, _ -> s.copy(selectedStatusFilters = emptySet()) }

    fun toggleBookmarkedOnly() = updateFilter { s, _ ->
        s.copy(bookmarkedOnly = !s.bookmarkedOnly)
    }

    fun randomizeFilters() = updateFilter { _, catalog ->
        if (catalog.subjects.isEmpty()) return@updateFilter FilterState()
        val randomSubj = catalog.subjects.shuffled().take((1..minOf(2, catalog.subjects.size)).random())
        val subjIds = randomSubj.map { it.id }.toSet()
        val eligibleChapters = catalog.chapters.filter { it.sourceId in subjIds }
        val chapIds = eligibleChapters.shuffled().take((1..minOf(3, eligibleChapters.size)).random())
            .map { it.uid }.toSet()
        FilterState(
            selectedSubjectIds = subjIds,
            selectedChapterUids = chapIds
        )
    }

    fun resetAllFilters() = updateFilter { _, _ -> FilterState() }

    fun freezeFiltersForConfig(): Boolean {
        val snap = _uiState.value.snapshot ?: return false
        if (snap.totalMatchingQuestions <= 0) return false
        val available = availableForMode(_uiState.value.solvingMode, snap)
        val initialReq = minOf(100, maxOf(1, available))
        _uiState.update {
            it.copy(
                frozenSnapshot = snap,
                requestedCount = initialReq,
                savedConfirmation = null
            )
        }
        return true
    }

    fun setRequestedCount(count: Int) {
        _uiState.update { it.copy(requestedCount = count.coerceAtLeast(0), savedConfirmation = null) }
    }

    fun setDuration(hours: Int, minutes: Int) {
        _uiState.update {
            it.copy(
                durationHours = hours.coerceIn(0, 12),
                durationMinutes = minutes.coerceIn(0, 59),
                savedConfirmation = null
            )
        }
    }

    fun setSolvingMode(mode: SolvingMode) {
        val snap = _uiState.value.frozenSnapshot ?: _uiState.value.snapshot
        val avail = if (snap != null) availableForMode(mode, snap) else 0
        _uiState.update {
            it.copy(
                solvingMode = mode,
                requestedCount = if (avail > 0) minOf(it.requestedCount, avail).coerceAtLeast(1) else 0,
                savedConfirmation = null
            )
        }
    }

    fun saveTestConfiguration() {
        val state = _uiState.value
        val snap = state.frozenSnapshot ?: return
        val avail = availableForMode(state.solvingMode, snap)
        if (state.requestedCount < 1 || state.requestedCount > avail) return

        val config = TestConfiguration(
            configId = UUID.randomUUID().toString(),
            requestedCount = state.requestedCount,
            durationHours = state.durationHours,
            durationMinutes = state.durationMinutes,
            solvingMode = state.solvingMode,
            subjectDistribution = snap.matchingBySubject
        )

        viewModelScope.launch {
            val filterJson = JSONObject().apply {
                put("subjects", snap.selectedSubjectNames.joinToString(", "))
                put("chaptersCount", snap.selectedChapterNames.size)
                put("topicsCount", snap.selectedTopicNames.size)
                put("totalMatching", snap.totalMatchingQuestions)
            }.toString()
            val distJson = JSONObject(snap.matchingBySubject).toString()

            appStateDb.saveTestConfiguration(config, filterJson, distJson)
            prefsStore.saveTestConfigPrefs(
                state.requestedCount,
                state.durationHours,
                state.durationMinutes,
                state.solvingMode
            )
            _uiState.update {
                it.copy(
                    savedConfirmation = "Configuration saved (${config.requestedCount} Qs, " +
                        "${config.durationHours}h ${config.durationMinutes}m, ${config.solvingMode.label} Mode). " +
                        "Ready for Phase 2."
                )
            }
        }
    }

    private fun availableForMode(mode: SolvingMode, snap: FilterSnapshot): Int {
        return when (mode) {
            SolvingMode.CBT -> snap.eligibleCbtUnused
            SolvingMode.STYLUS -> snap.eligibleStylusUnused
        }
    }
}
