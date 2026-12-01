package com.assistant.core.data.repo

import androidx.sqlite.db.SimpleSQLiteQuery
import com.assistant.core.data.db.FtsSetup
import com.assistant.core.data.db.MemoryDao
import com.assistant.core.data.db.MemoryEntity
import com.assistant.core.model.Label
import com.assistant.core.model.MemoryEntry
import com.assistant.core.model.MemoryStore
import com.assistant.core.model.Sensitivity
import com.assistant.core.model.Trust
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class RoomMemoryStore @Inject constructor(
    private val memoryDao: MemoryDao,
) : MemoryStore {
    private val json = Json { ignoreUnknownKeys = true }

    override suspend fun write(item: MemoryEntry): Long {
        val inserted = memoryDao.insertIgnore(
            MemoryEntity(
                content = item.content,
                tags = item.tags,
                sensitivity = item.label.sensitivity.name,
                trust = item.label.trust.name,
                sourcesJson = json.encodeToString(item.label.sources.toList()),
                idempotencyKey = item.idempotencyKey,
                createdAt = item.createdAt,
            ),
        )
        if (inserted != -1L) return inserted
        return memoryDao.getByIdempotencyKey(item.idempotencyKey)?.id ?: -1L
    }

    override suspend fun recall(query: String, limit: Int): List<MemoryEntry> {
        val ftsQuery = FtsSetup.sanitizeQuery(query)
        val rows = if (ftsQuery != null) {
            val sql = """
                SELECT m.* FROM memories m
                JOIN memories_fts f ON m.id = f.rowid
                WHERE memories_fts MATCH ?
                ORDER BY bm25(memories_fts) ASC
                LIMIT ?
            """.trimIndent()
            memoryDao.searchFts(SimpleSQLiteQuery(sql, arrayOf(ftsQuery, limit)))
        } else {
            memoryDao.recent(limit)
        }
        return rows.map { row ->
            val sources = runCatching { json.decodeFromString<List<String>>(row.sourcesJson).toSet() }
                .getOrDefault(emptySet())
            MemoryEntry(
                id = row.id,
                content = row.content,
                tags = row.tags,
                label = Label(
                    trust = Trust.valueOf(row.trust),
                    sensitivity = Sensitivity.valueOf(row.sensitivity),
                    sources = sources,
                ),
                idempotencyKey = row.idempotencyKey,
                createdAt = row.createdAt,
            )
        }
    }
}
