package com.example

import android.app.Application
import com.example.data.MediaRepository
import com.example.data.local.NovaDatabase
import com.example.data.local.PreferencesRepository
import com.example.media.CastController
import com.example.media.MediaPlaybackController
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

class AppContainer(app: Application) {
    private val appScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    val database: NovaDatabase by lazy { NovaDatabase.getInstance(app) }
    val repository: MediaRepository by lazy { MediaRepository(app, database.novaDao()) }
    val preferences: PreferencesRepository by lazy { PreferencesRepository(app) }
    val castController: CastController by lazy { CastController(app) }
    val playbackController: MediaPlaybackController by lazy {
        MediaPlaybackController(app) { id, pos, dur ->
            appScope.launch {
                if (id.startsWith("local_") || id.startsWith("tree_") || id.startsWith("stream_")) {
                    repository.updatePlaybackProgress(id, pos, dur)
                }
            }
        }
    }

    init {
        appScope.launch {
            runCatching { repository.seedBuiltInPresets() }
        }
    }
}

class NovaPlayApp : Application() {
    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
    }

    override fun onTerminate() {
        if (::container.isInitialized) {
            container.castController.release()
            container.playbackController.release()
        }
        super.onTerminate()
    }
}
