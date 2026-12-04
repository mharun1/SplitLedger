package com.harun.splitledger

import android.app.Application
import android.util.Log
import androidx.hilt.work.HiltWorkerFactory
import androidx.work.Configuration
import com.harun.splitledger.data.local.prefs.UserPreferencesDataStore
import com.harun.splitledger.data.local.seed.DemoTripSeeder
import com.harun.splitledger.domain.repository.FxSyncScheduler
import dagger.hilt.android.HiltAndroidApp
import kotlinx.coroutines.CoroutineExceptionHandler
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltAndroidApp
class SplitLedgerApp : Application(), Configuration.Provider {

    @Inject
    lateinit var workerFactory: HiltWorkerFactory

    @Inject
    lateinit var demoTripSeeder: DemoTripSeeder

    @Inject
    lateinit var userPreferencesDataStore: UserPreferencesDataStore

    @Inject
    lateinit var fxSyncScheduler: dagger.Lazy<FxSyncScheduler>

    private val exceptionHandler = CoroutineExceptionHandler { _, throwable ->
        Log.e("SplitLedgerApp", "Startup initialization failed", throwable)
    }

    private val applicationScope = CoroutineScope(SupervisorJob() + Dispatchers.IO + exceptionHandler)

    override val workManagerConfiguration: Configuration
        get() = Configuration.Builder()
            .setWorkerFactory(workerFactory)
            .build()

    override fun onCreate() {
        super.onCreate()
        fxSyncScheduler.get().schedulePeriodicSync()
        applicationScope.launch {
            val prefs = userPreferencesDataStore.preferences.first()
            if (!prefs.hasSeededDemo) {
                demoTripSeeder.seedIfEmpty()
                userPreferencesDataStore.setHasSeededDemo(true)
            } else {
                demoTripSeeder.seedBundledFxRatesIfNeeded()
            }
        }
    }
}
