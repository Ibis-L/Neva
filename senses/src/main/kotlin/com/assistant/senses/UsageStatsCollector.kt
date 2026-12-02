package com.assistant.senses

import android.app.AppOpsManager
import android.app.usage.UsageEvents
import android.app.usage.UsageStatsManager
import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.Process
import android.provider.Settings
import com.assistant.core.data.db.ActivityDao
import com.assistant.core.data.db.ActivityEventEntity
import com.assistant.core.model.Sensitivity
import com.assistant.core.security.Redactor
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Batched UsageStatsManager collector.
 * Summarises app foreground/background transitions into compact ActivityEventEntity rows.
 */
@Singleton
class UsageStatsCollector @Inject constructor(
    @ApplicationContext private val context: Context,
    private val activityDao: ActivityDao,
    private val eventBus: SensorEventBus,
) {
    fun hasUsageAccess(): Boolean {
        val appOps = context.getSystemService(Context.APP_OPS_SERVICE) as AppOpsManager
        val mode = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            appOps.unsafeCheckOpNoThrow(AppOpsManager.OPSTR_GET_USAGE_STATS, Process.myUid(), context.packageName)
        } else {
            @Suppress("DEPRECATION")
            appOps.checkOpNoThrow(AppOpsManager.OPSTR_GET_USAGE_STATS, Process.myUid(), context.packageName)
        }
        return mode == AppOpsManager.MODE_ALLOWED
    }

    fun usageAccessSettingsIntent(): Intent = Intent(Settings.ACTION_USAGE_ACCESS_SETTINGS)

    suspend fun collectSinceLastSync(): Int = withContext(Dispatchers.IO) {
        if (!hasUsageAccess()) return@withContext 0

        val now = System.currentTimeMillis()
        val lastTs = activityDao.latestTimestampForSource(SOURCE_USAGE_STATS)
        val startMs = if (lastTs > 0L) lastTs + 1L else now - INITIAL_LOOKBACK_MS
        if (startMs >= now) return@withContext 0

        val usm = context.getSystemService(Context.USAGE_STATS_SERVICE) as UsageStatsManager
        val usageEvents = usm.queryEvents(startMs, now) ?: return@withContext 0
        val event = UsageEvents.Event()
        val collected = mutableListOf<ActivityEventEntity>()

        while (usageEvents.hasNextEvent()) {
            usageEvents.getNextEvent(event)
            val kind = when (event.eventType) {
                UsageEvents.Event.ACTIVITY_RESUMED -> "FOREGROUND"
                UsageEvents.Event.ACTIVITY_PAUSED -> "BACKGROUND"
                else -> null
            } ?: continue

            val pkg = event.packageName ?: continue
            val id = Redactor.sha256Hex("usage|${event.timeStamp}|$pkg|$kind").take(24)
            collected.add(
                ActivityEventEntity(
                    id = id,
                    ts = event.timeStamp,
                    source = SOURCE_USAGE_STATS,
                    app = pkg,
                    kind = kind,
                    ref = event.className?.substringAfterLast('.')?.take(48).orEmpty(),
                    sensitivity = Sensitivity.PERSONAL.name,
                ),
            )
        }

        if (collected.isNotEmpty()) {
            eventBus.emitBatch(collected)
        }
        collected.size
    }

    companion object {
        const val SOURCE_USAGE_STATS = "USAGE_STATS"
        private const val INITIAL_LOOKBACK_MS = 24L * 60 * 60 * 1000L
    }
}
