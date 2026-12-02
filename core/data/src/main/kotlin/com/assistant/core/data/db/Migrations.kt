package com.assistant.core.data.db

import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

object Migrations {
    val MIGRATION_1_2 = object : Migration(1, 2) {
        override fun migrate(db: SupportSQLiteDatabase) {
            db.execSQL(
                """
                CREATE TABLE IF NOT EXISTS activity_events (
                    id TEXT NOT NULL PRIMARY KEY,
                    ts INTEGER NOT NULL,
                    source TEXT NOT NULL,
                    app TEXT NOT NULL,
                    kind TEXT NOT NULL,
                    ref TEXT NOT NULL,
                    sensitivity TEXT NOT NULL,
                    sessionised INTEGER NOT NULL DEFAULT 0
                )
                """.trimIndent(),
            )
            db.execSQL("CREATE INDEX IF NOT EXISTS index_activity_events_ts ON activity_events(ts)")
            db.execSQL("CREATE INDEX IF NOT EXISTS index_activity_events_app_ts ON activity_events(app, ts)")

            db.execSQL(
                """
                CREATE TABLE IF NOT EXISTS activity_sessions (
                    id TEXT NOT NULL PRIMARY KEY,
                    start_ts INTEGER NOT NULL,
                    end_ts INTEGER NOT NULL,
                    app TEXT NOT NULL,
                    category TEXT NOT NULL,
                    title TEXT NOT NULL,
                    place TEXT,
                    task_id TEXT
                )
                """.trimIndent(),
            )
            db.execSQL("CREATE INDEX IF NOT EXISTS index_activity_sessions_start_ts ON activity_sessions(start_ts)")
            db.execSQL("CREATE INDEX IF NOT EXISTS index_activity_sessions_app_start_ts ON activity_sessions(app, start_ts)")

            db.execSQL(
                """
                CREATE TABLE IF NOT EXISTS activity_days (
                    date TEXT NOT NULL PRIMARY KEY,
                    summary TEXT NOT NULL,
                    screen_time_ms INTEGER NOT NULL,
                    top_apps_json TEXT NOT NULL,
                    done_json TEXT NOT NULL,
                    open_json TEXT NOT NULL,
                    updated_at INTEGER NOT NULL
                )
                """.trimIndent(),
            )
        }
    }
}
