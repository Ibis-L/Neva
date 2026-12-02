package com.assistant.app

import android.app.Application
import androidx.hilt.work.HiltWorkerFactory
import androidx.work.Configuration
import com.assistant.app.work.GovernorWorkScheduler
import com.assistant.orchestrator.TaskRecoveryManager
import dagger.hilt.android.HiltAndroidApp
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltAndroidApp
class AssistantApplication : Application(), Configuration.Provider {

    @Inject lateinit var workerFactory: HiltWorkerFactory
    @Inject lateinit var recoveryManager: TaskRecoveryManager
    @Inject lateinit var governorWorkScheduler: GovernorWorkScheduler

    private val appScope = CoroutineScope(SupervisorJob() + Dispatchers.Default)

    override val workManagerConfiguration: Configuration
        get() = Configuration.Builder()
            .setWorkerFactory(workerFactory)
            .build()

    override fun onCreate() {
        super.onCreate()
        governorWorkScheduler.schedulePeriodicJobs()
        appScope.launch {
            runCatching { recoveryManager.recoverOnLaunch() }
        }
    }
}
