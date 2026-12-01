package com.assistant.core.data.db

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.RawQuery
import androidx.sqlite.db.SupportSQLiteQuery
import kotlinx.coroutines.flow.Flow

@Dao
interface TaskDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(task: TaskEntity)

    @Query("SELECT * FROM tasks WHERE id = :id")
    suspend fun getById(id: String): TaskEntity?

    @Query("SELECT * FROM tasks ORDER BY created_at DESC")
    fun observeAll(): Flow<List<TaskEntity>>

    @Query("SELECT * FROM tasks WHERE status IN ('PLANNING','RUNNING','AWAITING_APPROVAL')")
    suspend fun getOpenTasks(): List<TaskEntity>

    @Query("UPDATE tasks SET status = :status, updated_at = :updatedAt WHERE id = :id")
    suspend fun updateStatus(id: String, status: String, updatedAt: Long)

    @Query("UPDATE tasks SET replan_count = replan_count + 1, updated_at = :updatedAt WHERE id = :id")
    suspend fun incrementReplan(id: String, updatedAt: Long)

    @Query("UPDATE tasks SET status = 'CANCELLED', updated_at = :updatedAt WHERE status IN ('PLANNING','RUNNING','AWAITING_APPROVAL')")
    suspend fun cancelAllOpen(updatedAt: Long)
}

@Dao
interface StepDao {
    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertAll(steps: List<PlanStepEntity>)

    @Query("SELECT * FROM plan_steps WHERE task_id = :taskId ORDER BY order_index ASC")
    suspend fun getByTask(taskId: String): List<PlanStepEntity>

    @Query("SELECT * FROM plan_steps WHERE task_id = :taskId ORDER BY order_index ASC")
    fun observeByTask(taskId: String): Flow<List<PlanStepEntity>>

    @Query("SELECT * FROM plan_steps WHERE id = :stepId")
    suspend fun getById(stepId: String): PlanStepEntity?

    @Query(
        "UPDATE plan_steps SET status = 'RUNNING', attempt_count = attempt_count + 1, " +
            "intent_json = :intentJson, updated_at = :updatedAt WHERE id = :stepId",
    )
    suspend fun markRunning(stepId: String, intentJson: String, updatedAt: Long)

    @Query("UPDATE plan_steps SET status = 'VERIFYING', output_value_id = :outputValueId, updated_at = :updatedAt WHERE id = :stepId")
    suspend fun markVerifying(stepId: String, outputValueId: String?, updatedAt: Long)

    @Query("UPDATE plan_steps SET status = 'COMPLETED', evidence_json = :evidenceJson, updated_at = :updatedAt WHERE id = :stepId")
    suspend fun markCompleted(stepId: String, evidenceJson: String, updatedAt: Long)

    @Query("UPDATE plan_steps SET status = :status, error_code = :errorCode, updated_at = :updatedAt WHERE id = :stepId")
    suspend fun updateStatus(stepId: String, status: String, errorCode: String?, updatedAt: Long)

    @Query("UPDATE plan_steps SET status = 'CANCELLED', updated_at = :updatedAt WHERE status IN ('PENDING','RUNNING','AWAITING_APPROVAL','VERIFYING')")
    suspend fun cancelAllOpen(updatedAt: Long)

    @Query("SELECT * FROM plan_steps WHERE status IN ('PENDING','RUNNING','AWAITING_APPROVAL','VERIFYING')")
    suspend fun getNonTerminalSteps(): List<PlanStepEntity>
}

@Dao
interface ValueDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(value: StepValueEntity)

    @Query("SELECT * FROM step_values WHERE id = :id")
    suspend fun getById(id: String): StepValueEntity?

    @Query("SELECT * FROM step_values WHERE task_id = :taskId")
    suspend fun getByTask(taskId: String): List<StepValueEntity>

    @Query("DELETE FROM step_values WHERE expires_at IS NOT NULL AND expires_at < :nowMs")
    suspend fun purgeExpired(nowMs: Long)
}

@Dao
interface ApprovalDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(approval: ApprovalEntity)

    @Query("SELECT * FROM approvals WHERE id = :id")
    suspend fun getById(id: String): ApprovalEntity?

    @Query("SELECT * FROM approvals WHERE step_id = :stepId AND state = 'PENDING' LIMIT 1")
    suspend fun getPendingForStep(stepId: String): ApprovalEntity?

    @Query("SELECT * FROM approvals WHERE step_id = :stepId AND args_hash = :argsHash AND state = 'APPROVED' LIMIT 1")
    suspend fun getApprovedForStep(stepId: String, argsHash: String): ApprovalEntity?

    @Query("SELECT * FROM approvals WHERE state = 'PENDING'")
    fun observePending(): Flow<List<ApprovalEntity>>

    @Query("UPDATE approvals SET state = :state WHERE id = :id")
    suspend fun updateState(id: String, state: String)

    @Query("UPDATE approvals SET state = 'DENIED' WHERE state = 'PENDING'")
    suspend fun denyAllPending()
}

@Dao
interface AuditDao {
    @Insert
    suspend fun insert(entry: AuditLogEntity): Long

    @Query("SELECT * FROM audit_logs ORDER BY seq DESC LIMIT 1")
    suspend fun getLastEntry(): AuditLogEntity?

    @Query("SELECT * FROM audit_logs ORDER BY seq ASC")
    suspend fun getAllAsc(): List<AuditLogEntity>

    @Query("SELECT * FROM audit_logs ORDER BY seq DESC LIMIT :limit")
    fun observeRecent(limit: Int = 200): Flow<List<AuditLogEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCheckpoint(checkpoint: AuditCheckpointEntity)

    @Query("SELECT * FROM audit_checkpoints ORDER BY seq ASC")
    suspend fun getCheckpointsAsc(): List<AuditCheckpointEntity>

    @Query("SELECT * FROM audit_checkpoints ORDER BY seq DESC LIMIT 1")
    suspend fun getLatestCheckpoint(): AuditCheckpointEntity?
}

@Dao
interface MemoryDao {
    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertIgnore(memory: MemoryEntity): Long

    @Query("SELECT * FROM memories WHERE idempotency_key = :key LIMIT 1")
    suspend fun getByIdempotencyKey(key: String): MemoryEntity?

    @RawQuery(observedEntities = [MemoryEntity::class])
    suspend fun searchFts(query: SupportSQLiteQuery): List<MemoryEntity>

    @Query("SELECT * FROM memories ORDER BY created_at DESC LIMIT :limit")
    suspend fun recent(limit: Int): List<MemoryEntity>
}

@Dao
interface ReminderDao {
    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertIgnore(reminder: ReminderEntity): Long

    @Query("SELECT * FROM reminders WHERE id = :id")
    suspend fun getById(id: String): ReminderEntity?

    @Query("SELECT * FROM reminders WHERE idempotency_key = :key LIMIT 1")
    suspend fun getByIdempotencyKey(key: String): ReminderEntity?

    @Query("UPDATE reminders SET status = :status WHERE id = :id")
    suspend fun updateStatus(id: String, status: String)

    @Query("SELECT * FROM reminders ORDER BY trigger_at ASC")
    fun observeAll(): Flow<List<ReminderEntity>>
}

@Dao
interface LlmUsageDao {
    @Insert
    suspend fun insert(usage: LlmUsageEntity)

    @Query("SELECT COALESCE(SUM(tokens_in + tokens_out), 0) FROM llm_usage WHERE task_id = :taskId")
    suspend fun taskTokens(taskId: String): Int

    @Query("SELECT COALESCE(SUM(cost_micros), 0) FROM llm_usage WHERE task_id = :taskId")
    suspend fun taskCostMicros(taskId: String): Long

    @Query("SELECT COALESCE(SUM(cost_micros), 0) FROM llm_usage WHERE ts >= :sinceMs")
    suspend fun totalCostSince(sinceMs: Long): Long
}
