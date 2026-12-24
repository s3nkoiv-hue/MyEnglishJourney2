package com.myenglishjourney.app

import android.app.Application
import com.myenglishjourney.app.data.seed.DebugSeeder
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

class MEJApplication : Application() {

    private val applicationScope = CoroutineScope(SupervisorJob() + Dispatchers.Default)

    lateinit var container: MEJAppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        container = MEJAppContainer(this)

        // Debug-only test data; release builds start with a clean database.
        if (BuildConfig.DEBUG) {
            applicationScope.launch {
                DebugSeeder(container.database, container.userPreferencesStore).seedOnceIfNeeded()
            }
        }
    }
}
