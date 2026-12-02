package com.assistant.reports

import com.assistant.core.data.db.ActivityDao
import com.assistant.core.data.db.ActivityDayEntity
import com.assistant.core.data.db.AuditDao
import com.assistant.core.data.db.ValueDao
import kotlinx.serialization.Serializable
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import java.time.LocalDate
import java.time.ZoneId
import javax.inject.Inject
import javax.inject.Singleton

@Serializable
data class AppDuration(
    val app: String,
    val category: String,
    val durationMs: Long,
)

data class DailyReport(
    val date: String,
    val totalScreenTimeMs: Long,
    val topApps: List<AppDuration>,
    val categoryBreakdownMs: Map<String, Long>,
    val assistantActionsCount: Int,
    val summary: String,
)

@Singleton
class DailyReportBuilder @Inject constructor(
    private val activityDao: ActivityDao,
    private val auditDao: AuditDao,
    private val valueDao: ValueDao,
) {
    private val json = Json { ignoreUnknownKeys = true }

    suspend fun buildAndSave(date: LocalDate = LocalDate.now()): DailyReport {
        val zone = ZoneId.systemDefault()
        val startMs = date.atStartOfDay(zone).toInstant().toEpochMilli()
        val endMs = date.plusDays(1).atStartOfDay(zone).toInstant().toEpochMilli() - 1L

        val sessions = activityDao.getSessionsBetween(startMs, endMs)
        val byApp = sessions.groupBy { it.app }.map { (app, list) ->
            AppDuration(
                app = app,
                category = list.first().category,
                durationMs = list.sumOf { (it.endTs - it.startTs).coerceAtLeast(0L) },
            )
        }.sortedByDescending { it.durationMs }

        val totalMs = byApp.sumOf { it.durationMs }
        val byCategory = byApp.groupBy { it.category }
            .mapValues { (_, list) -> list.sumOf { it.durationMs } }

        val recentAudits = auditDao.getAllAsc().count { it.ts in startMs..endMs && it.actionType == "RESULT" }

        val topStr = byApp.take(3).joinToString(", ") { "${it.app.substringAfterLast('.')} (${it.durationMs / 60_000}m)" }
        val summary = if (byApp.isEmpty()) {
            "No foreground activity recorded yet for $date. Assistant completed $recentAudits actions."
        } else {
            "Screen time: ${totalMs / 60_000}m. Top: $topStr. Assistant actions: $recentAudits."
        }

        activityDao.upsertDay(
            ActivityDayEntity(
                date = date.toString(),
                summary = summary,
                screenTimeMs = totalMs,
                topAppsJson = json.encodeToString(byApp.take(10)),
                doneJson = json.encodeToString(listOf("$recentAudits tool results")),
                openJson = "[]",
                updatedAt = System.currentTimeMillis(),
            ),
        )

        return DailyReport(
            date = date.toString(),
            totalScreenTimeMs = totalMs,
            topApps = byApp.take(10),
            categoryBreakdownMs = byCategory,
            assistantActionsCount = recentAudits,
            summary = summary,
        )
    }

    /**
     * Called during Dreaming (charging + screen off):
     * Prunes raw activity_events older than 30 days and expired external step_values.
     */
    suspend fun runDreamingRetentionCleanup(nowMs: Long = System.currentTimeMillis()) {
        val thirtyDaysAgo = nowMs - 30L * 24 * 60 * 60 * 1000L
        val oneYearAgo = nowMs - 365L * 24 * 60 * 60 * 1000L
        activityDao.pruneEventsBefore(thirtyDaysAgo)
        activityDao.pruneSessionsBefore(oneYearAgo)
        valueDao.purgeExpired(nowMs)
    }
}
