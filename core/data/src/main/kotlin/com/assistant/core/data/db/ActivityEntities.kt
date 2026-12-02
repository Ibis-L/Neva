package com.assistant.core.data.db

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "activity_events",
    indices = [Index(value = ["ts"]), Index(value = ["app", "ts"])],
)
data class ActivityEventEntity(
    @PrimaryKey val id: String,
    val ts: Long,
    val source: String,       // USAGE_STATS | NOTIFICATION | ASSISTANT
    val app: String,          // package name
    val kind: String,         // FOREGROUND | BACKGROUND | NOTIF_POSTED | NOTIF_REMOVED | ACTION
    val ref: String,          // compact summary or hash (never raw screenshots/secrets)
    val sensitivity: String,  // PUBLIC | PERSONAL | PRIVATE
    val sessionised: Boolean = false,
)

@Entity(
    tableName = "activity_sessions",
    indices = [Index(value = ["start_ts"]), Index(value = ["app", "start_ts"])],
)
data class ActivitySessionEntity(
    @PrimaryKey val id: String,
    @ColumnInfo(name = "start_ts") val startTs: Long,
    @ColumnInfo(name = "end_ts") val endTs: Long,
    val app: String,
    val category: String,     // COMMUNICATION | BROWSER | MEDIA | PRODUCTIVITY | OTHER
    val title: String,
    val place: String? = null,
    @ColumnInfo(name = "task_id") val taskId: String? = null,
)

@Entity(tableName = "activity_days")
data class ActivityDayEntity(
    @PrimaryKey val date: String, // YYYY-MM-DD
    val summary: String,
    @ColumnInfo(name = "screen_time_ms") val screenTimeMs: Long,
    @ColumnInfo(name = "top_apps_json") val topAppsJson: String,
    @ColumnInfo(name = "done_json") val doneJson: String,
    @ColumnInfo(name = "open_json") val openJson: String,
    @ColumnInfo(name = "updated_at") val updatedAt: Long,
)
