package com.memoneet.qbank.data.local

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper
import com.memoneet.qbank.domain.model.SolvingMode
import com.memoneet.qbank.domain.model.TestConfiguration

class AppStateDatabase(context: Context) :
    SQLiteOpenHelper(context, "memoneet_app_state.db", null, 1) {

    override fun onCreate(db: SQLiteDatabase) {
        db.execSQL("""
            CREATE TABLE IF NOT EXISTS sources (
                source_id TEXT PRIMARY KEY NOT NULL,
                file_name TEXT NOT NULL,
                display_name TEXT NOT NULL,
                subject_name TEXT NOT NULL,
                question_count INTEGER NOT NULL DEFAULT 0,
                npcm_count INTEGER NOT NULL DEFAULT 0,
                imported_at INTEGER NOT NULL
            );
        """)

        // Independent mode-specific state: mode is 'CBT' or 'STYLUS'
        db.execSQL("""
            CREATE TABLE IF NOT EXISTS mode_question_state (
                mode TEXT NOT NULL,
                canonical_key TEXT NOT NULL,
                source_id TEXT NOT NULL,
                unique_id INTEGER NOT NULL,
                status TEXT NOT NULL DEFAULT 'UNATTEMPTED', -- UNATTEMPTED, CORRECT, INCORRECT
                consumed_in_test INTEGER NOT NULL DEFAULT 0,  -- 1 = consumed (zero-repeat pool)
                last_attempted_at INTEGER,
                PRIMARY KEY (mode, canonical_key)
            );
        """)
        db.execSQL("CREATE INDEX IF NOT EXISTS idx_mqs_mode_consumed ON mode_question_state(mode, consumed_in_test);")

        db.execSQL("""
            CREATE TABLE IF NOT EXISTS bookmarks (
                canonical_key TEXT PRIMARY KEY NOT NULL,
                source_id TEXT NOT NULL,
                unique_id INTEGER NOT NULL,
                created_at INTEGER NOT NULL
            );
        """)

        db.execSQL("""
            CREATE TABLE IF NOT EXISTS test_configurations (
                config_id TEXT PRIMARY KEY NOT NULL,
                requested_count INTEGER NOT NULL,
                duration_hours INTEGER NOT NULL,
                duration_minutes INTEGER NOT NULL,
                solving_mode TEXT NOT NULL,
                filter_json TEXT NOT NULL,
                distribution_json TEXT NOT NULL,
                created_at INTEGER NOT NULL
            );
        """)

        db.execSQL("""
            CREATE TABLE IF NOT EXISTS test_sessions (
                session_id TEXT PRIMARY KEY NOT NULL,
                config_id TEXT NOT NULL,
                solving_mode TEXT NOT NULL,
                status TEXT NOT NULL,
                started_at INTEGER NOT NULL,
                completed_at INTEGER
            );
        """)

        db.execSQL("""
            CREATE TABLE IF NOT EXISTS test_question_reservations (
                session_id TEXT NOT NULL,
                solving_mode TEXT NOT NULL,
                canonical_key TEXT NOT NULL,
                question_order INTEGER NOT NULL,
                PRIMARY KEY (session_id, canonical_key)
            );
        """)

        db.execSQL("""
            CREATE TABLE IF NOT EXISTS test_responses (
                session_id TEXT NOT NULL,
                canonical_key TEXT NOT NULL,
                selected_answer TEXT,
                is_correct INTEGER,
                time_spent_ms INTEGER NOT NULL DEFAULT 0,
                PRIMARY KEY (session_id, canonical_key)
            );
        """)

        db.execSQL("""
            CREATE TABLE IF NOT EXISTS import_batches (
                batch_id TEXT PRIMARY KEY NOT NULL,
                source_id TEXT NOT NULL,
                file_name TEXT NOT NULL,
                inserted_count INTEGER NOT NULL,
                updated_count INTEGER NOT NULL,
                skipped_count INTEGER NOT NULL,
                status TEXT NOT NULL,
                imported_at INTEGER NOT NULL
            );
        """)
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        // Future migrations
    }

    fun registerSource(
        sourceId: String,
        fileName: String,
        displayName: String,
        subjectName: String,
        questionCount: Int,
        npcmCount: Int
    ) {
        val cv = ContentValues().apply {
            put("source_id", sourceId)
            put("file_name", fileName)
            put("display_name", displayName)
            put("subject_name", subjectName)
            put("question_count", questionCount)
            put("npcm_count", npcmCount)
            put("imported_at", System.currentTimeMillis())
        }
        writableDatabase.insertWithOnConflict("sources", null, cv, SQLiteDatabase.CONFLICT_REPLACE)
    }

    fun getConsumedKeys(mode: SolvingMode): Set<String> {
        val result = HashSet<String>()
        readableDatabase.rawQuery(
            "SELECT canonical_key FROM mode_question_state WHERE mode = ? AND consumed_in_test = 1",
            arrayOf(mode.name)
        ).use { c ->
            while (c.moveToNext()) {
                result.add(c.getString(0))
            }
        }
        return result
    }

    fun getAttemptedKeys(mode: SolvingMode): Set<String> {
        val result = HashSet<String>()
        readableDatabase.rawQuery(
            "SELECT canonical_key FROM mode_question_state WHERE mode = ? AND status != 'UNATTEMPTED'",
            arrayOf(mode.name)
        ).use { c ->
            while (c.moveToNext()) {
                result.add(c.getString(0))
            }
        }
        return result
    }

    fun getStatusKeys(mode: SolvingMode, status: String): Set<String> {
        val result = HashSet<String>()
        readableDatabase.rawQuery(
            "SELECT canonical_key FROM mode_question_state WHERE mode = ? AND status = ?",
            arrayOf(mode.name, status)
        ).use { c ->
            while (c.moveToNext()) {
                result.add(c.getString(0))
            }
        }
        return result
    }

    fun getBookmarkedKeys(): Set<String> {
        val result = HashSet<String>()
        readableDatabase.rawQuery("SELECT canonical_key FROM bookmarks", null).use { c ->
            while (c.moveToNext()) {
                result.add(c.getString(0))
            }
        }
        return result
    }

    fun saveTestConfiguration(config: TestConfiguration, filterSummaryJson: String, distJson: String) {
        val cv = ContentValues().apply {
            put("config_id", config.configId)
            put("requested_count", config.requestedCount)
            put("duration_hours", config.durationHours)
            put("duration_minutes", config.durationMinutes)
            put("solving_mode", config.solvingMode.name)
            put("filter_json", filterSummaryJson)
            put("distribution_json", distJson)
            put("created_at", config.createdAtMillis)
        }
        writableDatabase.insertWithOnConflict(
            "test_configurations",
            null,
            cv,
            SQLiteDatabase.CONFLICT_REPLACE
        )
    }

    fun toggleBookmark(canonicalKey: String, sourceId: String, uniqueId: Long): Boolean {
        val db = writableDatabase
        val exists = db.rawQuery(
            "SELECT 1 FROM bookmarks WHERE canonical_key = ?",
            arrayOf(canonicalKey)
        ).use { it.moveToFirst() }
        return if (exists) {
            db.delete("bookmarks", "canonical_key = ?", arrayOf(canonicalKey))
            false
        } else {
            val cv = ContentValues().apply {
                put("canonical_key", canonicalKey)
                put("source_id", sourceId)
                put("unique_id", uniqueId)
                put("created_at", System.currentTimeMillis())
            }
            db.insertWithOnConflict("bookmarks", null, cv, SQLiteDatabase.CONFLICT_REPLACE)
            true
        }
    }

    fun recordTestCompletion(
        sessionId: String,
        configId: String,
        solvingMode: SolvingMode,
        startedAtMillis: Long,
        results: List<Triple<String, Pair<String, Long>, Triple<String?, Boolean?, Int>>>
    ) {
        // results: (canonicalKey, (sourceId, uniqueId), (selectedOptStr, isCorrectOrNull, timeMs))
        val db = writableDatabase
        val now = System.currentTimeMillis()
        db.beginTransaction()
        try {
            val sessCv = ContentValues().apply {
                put("session_id", sessionId)
                put("config_id", configId)
                put("solving_mode", solvingMode.name)
                put("status", "COMPLETED")
                put("started_at", startedAtMillis)
                put("completed_at", now)
            }
            db.insertWithOnConflict("test_sessions", null, sessCv, SQLiteDatabase.CONFLICT_REPLACE)

            results.forEachIndexed { idx, (canonicalKey, srcUid, respData) ->
                val (sourceId, uniqueId) = srcUid
                val (selectedStr, isCorrect, timeMs) = respData

                val resCv = ContentValues().apply {
                    put("session_id", sessionId)
                    put("solving_mode", solvingMode.name)
                    put("canonical_key", canonicalKey)
                    put("question_order", idx + 1)
                }
                db.insertWithOnConflict("test_question_reservations", null, resCv, SQLiteDatabase.CONFLICT_REPLACE)

                val trCv = ContentValues().apply {
                    put("session_id", sessionId)
                    put("canonical_key", canonicalKey)
                    put("selected_answer", selectedStr)
                    if (isCorrect != null) put("is_correct", if (isCorrect) 1 else 0) else putNull("is_correct")
                    put("time_spent_ms", timeMs)
                }
                db.insertWithOnConflict("test_responses", null, trCv, SQLiteDatabase.CONFLICT_REPLACE)

                val statusStr = when (isCorrect) {
                    true -> "CORRECT"
                    false -> "INCORRECT"
                    null -> "UNATTEMPTED"
                }
                val mqsCv = ContentValues().apply {
                    put("mode", solvingMode.name)
                    put("canonical_key", canonicalKey)
                    put("source_id", sourceId)
                    put("unique_id", uniqueId)
                    put("status", statusStr)
                    put("consumed_in_test", 1)
                    put("last_attempted_at", now)
                }
                db.insertWithOnConflict("mode_question_state", null, mqsCv, SQLiteDatabase.CONFLICT_REPLACE)
            }
            db.setTransactionSuccessful()
        } finally {
            db.endTransaction()
        }
    }
}
