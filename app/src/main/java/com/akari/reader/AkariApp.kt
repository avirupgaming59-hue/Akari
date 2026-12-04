package com.akari.reader

import android.app.Application
import com.akari.reader.data.local.AkariDatabase
import com.akari.reader.data.preferences.AkariPreferences
import com.akari.reader.data.repository.AkariRepository

class AkariApp : Application() {
    lateinit var database: AkariDatabase
        private set
    lateinit var preferences: AkariPreferences
        private set
    lateinit var repository: AkariRepository
        private set

    override fun onCreate() {
        super.onCreate()
        database = AkariDatabase.getInstance(this)
        preferences = AkariPreferences(this)
        repository = AkariRepository(
            context = this,
            db = database,
            prefs = preferences,
        )
    }
}
