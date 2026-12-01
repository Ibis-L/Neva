package com.assistant.core.model

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.StateFlow

/**
 * Forward-compatible interfaces from Blueprint Section 10.
 * Implemented in full in Parts 2–4; Part 1 uses basic Room FTS5 for MemoryStore.
 */
interface Sensor {
    val events: Flow<String>
    suspend fun start()
    suspend fun stop()
}

enum class EnergyState {
    DEEP_SLEEP,
    LIGHT_SLEEP,
    AWAKE,
    DREAMING,
}

enum class WorkClass {
    DIRECT_TASK,
    SCHEDULED_JOB,
    CONSOLIDATION,
}

interface EnergyGovernor {
    val state: StateFlow<EnergyState>
    fun allow(work: WorkClass): Boolean
}

data class MemoryEntry(
    val id: Long = 0,
    val content: String,
    val tags: String,
    val label: Label,
    val idempotencyKey: String,
    val createdAt: Long,
)

interface MemoryStore {
    suspend fun write(item: MemoryEntry): Long
    suspend fun recall(query: String, limit: Int = 10): List<MemoryEntry>
}
