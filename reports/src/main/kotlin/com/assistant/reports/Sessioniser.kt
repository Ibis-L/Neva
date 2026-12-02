package com.assistant.reports

import androidx.room.withTransaction
import com.assistant.core.data.db.ActivityDao
import com.assistant.core.data.db.ActivityEventEntity
import com.assistant.core.data.db.ActivitySessionEntity
import com.assistant.core.data.db.AssistantDatabase
import com.assistant.core.security.Redactor
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Merges raw FOREGROUND/BACKGROUND activity_events into compact activity_sessions.
 */
@Singleton
class Sessioniser @Inject constructor(
    private val db: AssistantDatabase,
    private val activityDao: ActivityDao,
) {
    suspend fun sessionisePending(): Int {
        val events = activityDao.getUnsessionisedEvents(limit = 500)
        if (events.isEmpty()) return 0

        val sessions = buildSessions(events)
        db.withTransaction {
            if (sessions.isNotEmpty()) {
                activityDao.upsertSessions(sessions)
            }
            activityDao.markSessionised(events.map { it.id })
        }
        return sessions.size
    }

    internal fun buildSessions(events: List<ActivityEventEntity>): List<ActivitySessionEntity> {
        val usageEvents = events.filter { it.kind == "FOREGROUND" || it.kind == "BACKGROUND" }
            .sortedBy { it.ts }
        if (usageEvents.isEmpty()) return emptyList()

        val result = mutableListOf<ActivitySessionEntity>()
        var openApp: String? = null
        var openStartTs: Long = 0L

        fun closeSession(endTs: Long) {
            val app = openApp ?: return
            val boundedEnd = endTs.coerceAtLeast(openStartTs + 1_000L)
            val id = Redactor.sha256Hex("sess|$app|$openStartTs").take(24)
            result.add(
                ActivitySessionEntity(
                    id = id,
                    startTs = openStartTs,
                    endTs = boundedEnd,
                    app = app,
                    category = classifyPackage(app),
                    title = app.substringAfterLast('.'),
                ),
            )
            openApp = null
            openStartTs = 0L
        }

        for (ev in usageEvents) {
            when (ev.kind) {
                "FOREGROUND" -> {
                    if (openApp != null && openApp != ev.app) {
                        closeSession(ev.ts)
                    }
                    if (openApp == null) {
                        openApp = ev.app
                        openStartTs = ev.ts
                    }
                }
                "BACKGROUND" -> {
                    if (openApp == ev.app) {
                        closeSession(ev.ts)
                    }
                }
            }
        }

        // Cap any still-open session at 15 minutes or last event timestamp
        openApp?.let {
            val lastTs = usageEvents.last().ts
            closeSession(minOf(lastTs + 60_000L, openStartTs + MAX_ORPHAN_SESSION_MS))
        }
        return result
    }

    internal fun classifyPackage(pkg: String): String {
        val p = pkg.lowercase()
        return when {
            listOf("whatsapp", "telegram", "slack", "discord", "messaging", "dialer", "gmail", "mail")
                .any { it in p } -> "COMMUNICATION"
            listOf("chrome", "firefox", "browser", "brave", "edge")
                .any { it in p } -> "BROWSER"
            listOf("youtube", "spotify", "netflix", "instagram", "tiktok", "music", "video")
                .any { it in p } -> "MEDIA"
            listOf("docs", "sheets", "calendar", "notes", "keep", "notion", "obsidian", "assistant")
                .any { it in p } -> "PRODUCTIVITY"
            else -> "OTHER"
        }
    }

    companion object {
        private const val MAX_ORPHAN_SESSION_MS = 15 * 60 * 1000L
    }
}
