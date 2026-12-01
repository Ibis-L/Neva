package com.assistant.core.data.db

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(tableName = "tasks")
data class TaskEntity(
    @PrimaryKey val id: String,
    @ColumnInfo(name = "user_prompt") val userPrompt: String,
    val status: String,
    @ColumnInfo(name = "replan_count") val replanCount: Int = 0,
    @ColumnInfo(name = "budget_json") val budgetJson: String,
    @ColumnInfo(name = "created_at") val createdAt: Long,
    @ColumnInfo(name = "updated_at") val updatedAt: Long,
)

@Entity(
    tableName = "plan_steps",
    foreignKeys = [
        ForeignKey(
            entity = TaskEntity::class,
            parentColumns = ["id"],
            childColumns = ["task_id"],
            onDelete = ForeignKey.CASCADE,
        ),
    ],
    indices = [
        Index(value = ["task_id", "order_index"], name = "idx_steps_task"),
        Index(value = ["idempotency_key"], unique = true),
    ],
)
data class PlanStepEntity(
    @PrimaryKey val id: String,
    @ColumnInfo(name = "task_id") val taskId: String,
    @ColumnInfo(name = "order_index") val orderIndex: Int,
    val kind: String,
    @ColumnInfo(name = "tool_name") val toolName: String,
    @ColumnInfo(name = "args_template_json") val argsTemplateJson: String,
    @ColumnInfo(name = "args_template_hash") val argsTemplateHash: String,
    @ColumnInfo(name = "depends_on_json") val dependsOnJson: String,
    @ColumnInfo(name = "risk_tier") val riskTier: String,
    val status: String,
    @ColumnInfo(name = "idempotency_key") val idempotencyKey: String,
    @ColumnInfo(name = "intent_json") val intentJson: String? = null,
    @ColumnInfo(name = "evidence_json") val evidenceJson: String? = null,
    @ColumnInfo(name = "error_code") val errorCode: String? = null,
    @ColumnInfo(name = "attempt_count") val attemptCount: Int = 0,
    @ColumnInfo(name = "output_value_id") val outputValueId: String? = null,
    @ColumnInfo(name = "updated_at") val updatedAt: Long,
)

@Entity(
    tableName = "step_values",
    indices = [Index(value = ["task_id", "step_id"])],
)
data class StepValueEntity(
    @PrimaryKey val id: String,
    @ColumnInfo(name = "task_id") val taskId: String,
    @ColumnInfo(name = "step_id") val stepId: String,
    val type: String,
    val json: String?,
    @ColumnInfo(name = "blob_path") val blobPath: String? = null,
    val trust: String,
    val sensitivity: String,
    @ColumnInfo(name = "sources_json") val sourcesJson: String,
    @ColumnInfo(name = "expires_at") val expiresAt: Long? = null,
)

@Entity(
    tableName = "approvals",
    indices = [Index(value = ["step_id", "state"])],
)
data class ApprovalEntity(
    @PrimaryKey val id: String,
    @ColumnInfo(name = "step_id") val stepId: String,
    @ColumnInfo(name = "task_id") val taskId: String,
    @ColumnInfo(name = "args_hash") val argsHash: String,
    @ColumnInfo(name = "args_preview_json") val argsPreviewJson: String,
    val reason: String,
    @ColumnInfo(name = "requires_reauth") val requiresReauth: Boolean = false,
    @ColumnInfo(name = "expires_at") val expiresAt: Long,
    val state: String, // PENDING | APPROVED | DENIED | EXPIRED | USED
    val mac: ByteArray,
    @ColumnInfo(name = "notification_id") val notificationId: Int? = null,
)

@Entity(tableName = "audit_logs")
data class AuditLogEntity(
    @PrimaryKey(autoGenerate = true) val seq: Long = 0,
    val ts: Long,
    @ColumnInfo(name = "task_id") val taskId: String?,
    @ColumnInfo(name = "step_id") val stepId: String?,
    @ColumnInfo(name = "action_type") val actionType: String,
    @ColumnInfo(name = "tool_name") val toolName: String?,
    @ColumnInfo(name = "args_redacted_json") val argsRedactedJson: String?,
    @ColumnInfo(name = "result_summary") val resultSummary: String?,
    @ColumnInfo(name = "approval_state") val approvalState: String?,
    @ColumnInfo(name = "prev_hash") val prevHash: ByteArray,
    @ColumnInfo(name = "entry_hash") val entryHash: ByteArray,
)

@Entity(tableName = "audit_checkpoints")
data class AuditCheckpointEntity(
    @PrimaryKey val seq: Long,
    @ColumnInfo(name = "entry_hash") val entryHash: ByteArray,
    val mac: ByteArray,
    val ts: Long,
)

@Entity(
    tableName = "memories",
    indices = [Index(value = ["idempotency_key"], unique = true)],
)
data class MemoryEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val content: String,
    val tags: String = "",
    val sensitivity: String,
    val trust: String,
    @ColumnInfo(name = "sources_json") val sourcesJson: String = "[]",
    @ColumnInfo(name = "idempotency_key") val idempotencyKey: String,
    @ColumnInfo(name = "created_at") val createdAt: Long,
)

@Entity(
    tableName = "reminders",
    indices = [Index(value = ["idempotency_key"], unique = true)],
)
data class ReminderEntity(
    @PrimaryKey val id: String,
    val title: String,
    @ColumnInfo(name = "trigger_at") val triggerAt: Long,
    val status: String,
    @ColumnInfo(name = "idempotency_key") val idempotencyKey: String,
    @ColumnInfo(name = "undo_until") val undoUntil: Long? = null,
    @ColumnInfo(name = "work_name") val workName: String,
)

@Entity(tableName = "llm_usage")
data class LlmUsageEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    @ColumnInfo(name = "task_id") val taskId: String?,
    val role: String,
    val provider: String,
    val model: String,
    @ColumnInfo(name = "tokens_in") val tokensIn: Int,
    @ColumnInfo(name = "tokens_out") val tokensOut: Int,
    @ColumnInfo(name = "cost_micros") val costMicros: Long,
    @ColumnInfo(name = "latency_ms") val latencyMs: Long,
    val ts: Long,
)
