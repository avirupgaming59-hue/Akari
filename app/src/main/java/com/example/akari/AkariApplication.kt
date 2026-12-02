package com.example.akari

import android.app.Application
import com.example.akari.data.local.AkariDatabase
import com.example.akari.data.local.AppPreferences
import com.example.akari.data.remote.MangaDexClient
import com.example.akari.data.remote.UniversalRepositoryClient
import com.example.akari.data.repository.AkariRepository
import okhttp3.OkHttpClient
import java.util.concurrent.TimeUnit

class AkariApplication : Application() {
    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
    }
}

class AppContainer(application: Application) {
    val preferences = AppPreferences(application)
    val database = AkariDatabase.getInstance(application)
    val httpClient: OkHttpClient = OkHttpClient.Builder()
        .connectTimeout(15, TimeUnit.SECONDS)
        .readTimeout(25, TimeUnit.SECONDS)
        .build()
    val mangaDexClient = MangaDexClient(httpClient)
    val universalRepositoryClient = UniversalRepositoryClient(httpClient)
    val repository = AkariRepository(
        dao = database.dao(),
        preferences = preferences,
        mangaDexClient = mangaDexClient,
        universalRepoClient = universalRepositoryClient,
    )
}
