package com.memoneet.qbank.data.preferences

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.memoneet.qbank.domain.model.FilterState
import com.memoneet.qbank.domain.model.SolvingMode
import kotlinx.coroutines.flow.first

private val Context.dataStore by preferencesDataStore(name = "memoneet_qbank_prefs")

class FilterPreferencesStore(private val context: Context) {
    private object Keys {
        val SUBJECTS = stringSetPreferencesKey("subjects")
        val CHAPTERS = stringSetPreferencesKey("chapters")
        val TOPICS = stringSetPreferencesKey("topics")
        val SUBTOPICS = stringSetPreferencesKey("subtopics")
        val SECTIONS = stringSetPreferencesKey("sections")
        val Q_TYPES = stringSetPreferencesKey("q_types")
        val DIFFICULTIES = stringSetPreferencesKey("difficulties")
        val SYLLABUS = stringSetPreferencesKey("syllabus")
        val NCERT_YEARS = stringSetPreferencesKey("ncert_years")
        val STATUS_FILTERS = stringSetPreferencesKey("status_filters")
        val BOOKMARKED = booleanPreferencesKey("bookmarked")
        val HAS_Q_IMG = booleanPreferencesKey("has_q_img")
        val HAS_E_IMG = booleanPreferencesKey("has_e_img")
        val HAS_Q_VID = booleanPreferencesKey("has_q_vid")
        val HAS_E_VID = booleanPreferencesKey("has_e_vid")

        val REQ_COUNT = intPreferencesKey("req_count")
        val DUR_HOURS = intPreferencesKey("dur_hours")
        val DUR_MINS = intPreferencesKey("dur_mins")
        val SOLVING_MODE = stringPreferencesKey("solving_mode")
    }

    suspend fun saveFilterState(state: FilterState) {
        context.dataStore.edit { p ->
            p[Keys.SUBJECTS] = state.selectedSubjectIds
            p[Keys.CHAPTERS] = state.selectedChapterUids
            p[Keys.TOPICS] = state.selectedTopicUids
            p[Keys.SUBTOPICS] = state.selectedSubtopicUids
            p[Keys.SECTIONS] = state.selectedSections
            p[Keys.Q_TYPES] = state.selectedQuestionTypes
            p[Keys.DIFFICULTIES] = state.selectedDifficulties
            p[Keys.SYLLABUS] = state.selectedSyllabusUpdates
            p[Keys.NCERT_YEARS] = state.selectedNcertYears
            p[Keys.STATUS_FILTERS] = state.selectedStatusFilters
            p[Keys.BOOKMARKED] = state.bookmarkedOnly
            p[Keys.HAS_Q_IMG] = state.hasQuestionImageOnly
            p[Keys.HAS_E_IMG] = state.hasExplanationImageOnly
            p[Keys.HAS_Q_VID] = state.hasQuestionVideoOnly
            p[Keys.HAS_E_VID] = state.hasExplanationVideoOnly
        }
    }

    suspend fun loadFilterState(): FilterState {
        val p = context.dataStore.data.first()
        return FilterState(
            selectedSubjectIds = p[Keys.SUBJECTS] ?: emptySet(),
            selectedChapterUids = p[Keys.CHAPTERS] ?: emptySet(),
            selectedTopicUids = p[Keys.TOPICS] ?: emptySet(),
            selectedSubtopicUids = p[Keys.SUBTOPICS] ?: emptySet(),
            selectedSections = p[Keys.SECTIONS] ?: emptySet(),
            selectedQuestionTypes = p[Keys.Q_TYPES] ?: emptySet(),
            selectedDifficulties = p[Keys.DIFFICULTIES] ?: emptySet(),
            selectedSyllabusUpdates = p[Keys.SYLLABUS] ?: emptySet(),
            selectedNcertYears = p[Keys.NCERT_YEARS] ?: emptySet(),
            selectedStatusFilters = p[Keys.STATUS_FILTERS] ?: emptySet(),
            bookmarkedOnly = p[Keys.BOOKMARKED] ?: false,
            hasQuestionImageOnly = p[Keys.HAS_Q_IMG] ?: false,
            hasExplanationImageOnly = p[Keys.HAS_E_IMG] ?: false,
            hasQuestionVideoOnly = p[Keys.HAS_Q_VID] ?: false,
            hasExplanationVideoOnly = p[Keys.HAS_E_VID] ?: false
        )
    }

    suspend fun saveTestConfigPrefs(count: Int, hours: Int, mins: Int, mode: SolvingMode) {
        context.dataStore.edit { p ->
            p[Keys.REQ_COUNT] = count
            p[Keys.DUR_HOURS] = hours
            p[Keys.DUR_MINS] = mins
            p[Keys.SOLVING_MODE] = mode.name
        }
    }
}
