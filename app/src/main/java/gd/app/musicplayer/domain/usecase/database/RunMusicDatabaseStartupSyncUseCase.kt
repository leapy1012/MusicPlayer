package gd.app.musicplayer.domain.usecase.database

import gd.app.musicplayer.core.datastore.AppStartupPreferenceDataStore
import gd.app.musicplayer.core.mediastore.MediaStoreLibraryObserver
import gd.app.musicplayer.domain.repository.DatabaseStartupGateway
import android.util.Log
import gd.app.musicplayer.di.ApplicationScope
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import javax.inject.Inject
import javax.inject.Singleton

/** Schedules library indexing and one-time database setup outside the first draw. */
@Singleton
class RunMusicDatabaseStartupSyncUseCase @Inject constructor(
    private val appStartupPreferenceDataStore: AppStartupPreferenceDataStore,
    private val databaseStartupGateway: DatabaseStartupGateway,
    private val mediaStoreLibraryObserver: MediaStoreLibraryObserver,
    @param:ApplicationScope private val appScope: CoroutineScope,
) {

    private var startupJob: Job? = null
    @Volatile private var startupComplete = false

    @Synchronized
    fun schedule() {
        if (startupComplete || startupJob?.isActive == true) return
        startupJob = appScope.launch(Dispatchers.IO) {
            try {
                syncDatabase()
                startupComplete = true
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (failure: Exception) {
                Log.e("MusicStartup", "Could not complete database startup", failure)
            }
        }
    }

    private suspend fun syncDatabase() {
        // Original m.c().f(): schedule only — never await MediaStore → DB.
        mediaStoreLibraryObserver.scheduleSync()

        reseedEffectPresetsIfNeeded()

        if (appStartupPreferenceDataStore.isFirstStart()) {
            appStartupPreferenceDataStore.setFirstStart(false)
        }
    }

    private suspend fun reseedEffectPresetsIfNeeded() {
        val currentSchemaVersion =
            appStartupPreferenceDataStore.getEffectPresetSchemaVersion()

        if (currentSchemaVersion >= EFFECT_PRESET_SCHEMA_VERSION) {
            return
        }

        databaseStartupGateway.reseedEffectPresets()

        appStartupPreferenceDataStore.setEffectPresetSchemaVersion(
            EFFECT_PRESET_SCHEMA_VERSION
        )
    }

    private companion object {
        const val EFFECT_PRESET_SCHEMA_VERSION = 2
    }
}
