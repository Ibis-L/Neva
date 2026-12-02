package com.assistant.app.work

import android.content.Context
import androidx.hilt.work.HiltWorker
import androidx.work.Constraints
import androidx.work.CoroutineWorker
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.NetworkType
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import com.assistant.core.model.EnergyGovernor
import com.assistant.core.model.WorkClass
import com.assistant.reports.DailyReportBuilder
import com.assistant.reports.Sessioniser
import com.assistant.senses.UsageStatsCollector
import dagger.assisted.Assisted
import dagger.assisted.AssistedInject
import dagger.hilt.android.qualifiers.ApplicationContext
import java.util.concurrent.TimeUnit
import javax.inject.Inject
import javax.inject.Singleton

@HiltWorker
class SessioniseWorker @AssistedInject constructor(
    @Assisted context: Context,
    @Assisted params: WorkerParameters,
    private val governor: EnergyGovernor,
    private val usageStatsCollector: UsageStatsCollector,
    private val sessioniser: Sessioniser,
    private val reportBuilder: DailyReportBuilder,
) : CoroutineWorker(context, params) {

    override suspend fun doWork(): Result {
        if (!governor.allow(WorkClass.SCHEDULED_JOB)) return Result.success()
        usageStatsCollector.collectSinceLastSync()
        sessioniser.sessionisePending()
        reportBuilder.buildAndSave()
        return Result.success()
    }
}

@HiltWorker
class DreamingWorker @AssistedInject constructor(
    @Assisted context: Context,
    @Assisted params: WorkerParameters,
    private val governor: EnergyGovernor,
    private val usageStatsCollector: UsageStatsCollector,
    private val sessioniser: Sessioniser,
    private val reportBuilder: DailyReportBuilder,
) : CoroutineWorker(context, params) {

    override suspend fun doWork(): Result {
        if (!governor.allow(WorkClass.CONSOLIDATION)) return Result.success()
        usageStatsCollector.collectSinceLastSync()
        sessioniser.sessionisePending()
        reportBuilder.buildAndSave()
        reportBuilder.runDreamingRetentionCleanup()
        return Result.success()
    }
}

@Singleton
class GovernorWorkScheduler @Inject constructor(
    @ApplicationContext private val context: Context,
) {
    fun schedulePeriodicJobs() {
        val wm = WorkManager.getInstance(context)

        val sessioniseReq = PeriodicWorkRequestBuilder<SessioniseWorker>(2, TimeUnit.HOURS)
            .setConstraints(
                Constraints.Builder()
                    .setRequiresBatteryNotLow(true)
                    .build(),
            )
            .build()
        wm.enqueueUniquePeriodicWork("assistant_sessionise", ExistingPeriodicWorkPolicy.KEEP, sessioniseReq)

        val dreamingReq = PeriodicWorkRequestBuilder<DreamingWorker>(24, TimeUnit.HOURS)
            .setConstraints(
                Constraints.Builder()
                    .setRequiresCharging(true)
                    .setRequiresDeviceIdle(true)
                    .setRequiredNetworkType(NetworkType.UNMETERED)
                    .build(),
            )
            .build()
        wm.enqueueUniquePeriodicWork("assistant_dreaming", ExistingPeriodicWorkPolicy.KEEP, dreamingReq)
    }
}
