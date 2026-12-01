package com.assistant.core.data.db

import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase

/**
 * Creates the FTS5 virtual table and mirroring triggers on database creation.
 * Also provides safe query tokenization to prevent FTS5 syntax injection.
 */
object FtsSetup {
    val callback = object : RoomDatabase.Callback() {
        override fun onCreate(db: SupportSQLiteDatabase) {
            super.onCreate(db)
            installFts5(db)
            // Partial index for open steps (Section 9)
            db.execSQL(
                "CREATE INDEX IF NOT EXISTS idx_steps_open ON plan_steps(status) " +
                    "WHERE status NOT IN ('COMPLETED','FAILED','CANCELLED')",
            )
        }
    }

    fun installFts5(db: SupportSQLiteDatabase) {
        db.execSQL(
            """
            CREATE VIRTUAL TABLE IF NOT EXISTS memories_fts USING fts5(
                content,
                tags,
                content='memories',
                content_rowid='id',
                tokenize='unicode61 remove_diacritics 2'
            )
            """.trimIndent(),
        )
        db.execSQL(
            """
            CREATE TRIGGER IF NOT EXISTS memories_ai AFTER INSERT ON memories BEGIN
                INSERT INTO memories_fts(rowid, content, tags) VALUES (new.id, new.content, new.tags);
            END
            """.trimIndent(),
        )
        db.execSQL(
            """
            CREATE TRIGGER IF NOT EXISTS memories_ad AFTER DELETE ON memories BEGIN
                INSERT INTO memories_fts(memories_fts, rowid, content, tags) VALUES ('delete', old.id, old.content, old.tags);
            END
            """.trimIndent(),
        )
        db.execSQL(
            """
            CREATE TRIGGER IF NOT EXISTS memories_au AFTER UPDATE ON memories BEGIN
                INSERT INTO memories_fts(memories_fts, rowid, content, tags) VALUES ('delete', old.id, old.content, old.tags);
                INSERT INTO memories_fts(rowid, content, tags) VALUES (new.id, new.content, new.tags);
            END
            """.trimIndent(),
        )
    }

    /**
     * Tokenizes raw user/model search input into quoted FTS5 terms joined with OR,
     * preventing FTS query-syntax injection.
     */
    fun sanitizeQuery(raw: String): String? {
        val tokens = raw
            .split(Regex("\\s+"))
            .map { it.replace(Regex("[^\\p{L}\\p{N}_-]"), "") }
            .filter { it.isNotBlank() }
            .distinct()
            .take(12)
        if (tokens.isEmpty()) return null
        return tokens.joinToString(" OR ") { "\"$it\"" }
    }
}
