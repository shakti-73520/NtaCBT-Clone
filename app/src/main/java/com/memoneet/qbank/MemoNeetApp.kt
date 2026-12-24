package com.memoneet.qbank

import android.app.Application
import com.memoneet.qbank.data.local.AppStateDatabase
import com.memoneet.qbank.data.local.SourceDatabaseManager
import com.memoneet.qbank.data.preferences.FilterPreferencesStore

class MemoNeetApp : Application() {
    lateinit var appStateDb: AppStateDatabase
        private set

    lateinit var sourceManager: SourceDatabaseManager
        private set

    lateinit var prefsStore: FilterPreferencesStore
        private set

    override fun onCreate() {
        super.onCreate()
        appStateDb = AppStateDatabase(this)
        sourceManager = SourceDatabaseManager(this, appStateDb)
        prefsStore = FilterPreferencesStore(this)
    }
}
