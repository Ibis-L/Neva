package com.assistant.core.`data`.db

import androidx.room.InvalidationTracker
import androidx.room.RoomOpenDelegate
import androidx.room.migration.AutoMigrationSpec
import androidx.room.migration.Migration
import androidx.room.util.TableInfo
import androidx.room.util.TableInfo.Companion.read
import androidx.room.util.dropFtsSyncTriggers
import androidx.sqlite.SQLiteConnection
import androidx.sqlite.execSQL
import javax.`annotation`.processing.Generated
import kotlin.Lazy
import kotlin.String
import kotlin.Suppress
import kotlin.collections.List
import kotlin.collections.Map
import kotlin.collections.MutableList
import kotlin.collections.MutableMap
import kotlin.collections.MutableSet
import kotlin.collections.Set
import kotlin.collections.mutableListOf
import kotlin.collections.mutableMapOf
import kotlin.collections.mutableSetOf
import kotlin.reflect.KClass

@Generated(value = ["androidx.room.RoomProcessor"])
@Suppress(names = ["UNCHECKED_CAST", "DEPRECATION", "REDUNDANT_PROJECTION", "REMOVAL"])
public class AssistantDatabase_Impl : AssistantDatabase() {
  private val _taskDao: Lazy<TaskDao> = lazy {
    TaskDao_Impl(this)
  }

  private val _stepDao: Lazy<StepDao> = lazy {
    StepDao_Impl(this)
  }

  private val _valueDao: Lazy<ValueDao> = lazy {
    ValueDao_Impl(this)
  }

  private val _approvalDao: Lazy<ApprovalDao> = lazy {
    ApprovalDao_Impl(this)
  }

  private val _auditDao: Lazy<AuditDao> = lazy {
    AuditDao_Impl(this)
  }

  private val _memoryDao: Lazy<MemoryDao> = lazy {
    MemoryDao_Impl(this)
  }

  private val _reminderDao: Lazy<ReminderDao> = lazy {
    ReminderDao_Impl(this)
  }

  private val _llmUsageDao: Lazy<LlmUsageDao> = lazy {
    LlmUsageDao_Impl(this)
  }

  private val _activityDao: Lazy<ActivityDao> = lazy {
    ActivityDao_Impl(this)
  }

  protected override fun createOpenDelegate(): RoomOpenDelegate {
    val _openDelegate: RoomOpenDelegate = object : RoomOpenDelegate(2,
        "53abf98a1e9ec416f2a7659864b7fc11", "b0fc9dfda397ab15048ab604446ee23a") {
      public override fun createAllTables(connection: SQLiteConnection) {
        connection.execSQL("CREATE TABLE IF NOT EXISTS `tasks` (`id` TEXT NOT NULL, `user_prompt` TEXT NOT NULL, `status` TEXT NOT NULL, `replan_count` INTEGER NOT NULL, `budget_json` TEXT NOT NULL, `created_at` INTEGER NOT NULL, `updated_at` INTEGER NOT NULL, PRIMARY KEY(`id`))")
        connection.execSQL("CREATE TABLE IF NOT EXISTS `plan_steps` (`id` TEXT NOT NULL, `task_id` TEXT NOT NULL, `order_index` INTEGER NOT NULL, `kind` TEXT NOT NULL, `tool_name` TEXT NOT NULL, `args_template_json` TEXT NOT NULL, `args_template_hash` TEXT NOT NULL, `depends_on_json` TEXT NOT NULL, `risk_tier` TEXT NOT NULL, `status` TEXT NOT NULL, `idempotency_key` TEXT NOT NULL, `intent_json` TEXT, `evidence_json` TEXT, `error_code` TEXT, `attempt_count` INTEGER NOT NULL, `output_value_id` TEXT, `updated_at` INTEGER NOT NULL, PRIMARY KEY(`id`), FOREIGN KEY(`task_id`) REFERENCES `tasks`(`id`) ON UPDATE NO ACTION ON DELETE CASCADE )")
        connection.execSQL("CREATE INDEX IF NOT EXISTS `idx_steps_task` ON `plan_steps` (`task_id`, `order_index`)")
        connection.execSQL("CREATE UNIQUE INDEX IF NOT EXISTS `index_plan_steps_idempotency_key` ON `plan_steps` (`idempotency_key`)")
        connection.execSQL("CREATE TABLE IF NOT EXISTS `step_values` (`id` TEXT NOT NULL, `task_id` TEXT NOT NULL, `step_id` TEXT NOT NULL, `type` TEXT NOT NULL, `json` TEXT, `blob_path` TEXT, `trust` TEXT NOT NULL, `sensitivity` TEXT NOT NULL, `sources_json` TEXT NOT NULL, `expires_at` INTEGER, PRIMARY KEY(`id`))")
        connection.execSQL("CREATE INDEX IF NOT EXISTS `index_step_values_task_id_step_id` ON `step_values` (`task_id`, `step_id`)")
        connection.execSQL("CREATE TABLE IF NOT EXISTS `approvals` (`id` TEXT NOT NULL, `step_id` TEXT NOT NULL, `task_id` TEXT NOT NULL, `args_hash` TEXT NOT NULL, `args_preview_json` TEXT NOT NULL, `reason` TEXT NOT NULL, `requires_reauth` INTEGER NOT NULL, `expires_at` INTEGER NOT NULL, `state` TEXT NOT NULL, `mac` BLOB NOT NULL, `notification_id` INTEGER, PRIMARY KEY(`id`))")
        connection.execSQL("CREATE INDEX IF NOT EXISTS `index_approvals_step_id_state` ON `approvals` (`step_id`, `state`)")
        connection.execSQL("CREATE TABLE IF NOT EXISTS `audit_logs` (`seq` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `ts` INTEGER NOT NULL, `task_id` TEXT, `step_id` TEXT, `action_type` TEXT NOT NULL, `tool_name` TEXT, `args_redacted_json` TEXT, `result_summary` TEXT, `approval_state` TEXT, `prev_hash` BLOB NOT NULL, `entry_hash` BLOB NOT NULL)")
        connection.execSQL("CREATE TABLE IF NOT EXISTS `audit_checkpoints` (`seq` INTEGER NOT NULL, `entry_hash` BLOB NOT NULL, `mac` BLOB NOT NULL, `ts` INTEGER NOT NULL, PRIMARY KEY(`seq`))")
        connection.execSQL("CREATE TABLE IF NOT EXISTS `memories` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `content` TEXT NOT NULL, `tags` TEXT NOT NULL, `sensitivity` TEXT NOT NULL, `trust` TEXT NOT NULL, `sources_json` TEXT NOT NULL, `idempotency_key` TEXT NOT NULL, `created_at` INTEGER NOT NULL)")
        connection.execSQL("CREATE UNIQUE INDEX IF NOT EXISTS `index_memories_idempotency_key` ON `memories` (`idempotency_key`)")
        connection.execSQL("CREATE TABLE IF NOT EXISTS `reminders` (`id` TEXT NOT NULL, `title` TEXT NOT NULL, `trigger_at` INTEGER NOT NULL, `status` TEXT NOT NULL, `idempotency_key` TEXT NOT NULL, `undo_until` INTEGER, `work_name` TEXT NOT NULL, PRIMARY KEY(`id`))")
        connection.execSQL("CREATE UNIQUE INDEX IF NOT EXISTS `index_reminders_idempotency_key` ON `reminders` (`idempotency_key`)")
        connection.execSQL("CREATE TABLE IF NOT EXISTS `llm_usage` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `task_id` TEXT, `role` TEXT NOT NULL, `provider` TEXT NOT NULL, `model` TEXT NOT NULL, `tokens_in` INTEGER NOT NULL, `tokens_out` INTEGER NOT NULL, `cost_micros` INTEGER NOT NULL, `latency_ms` INTEGER NOT NULL, `ts` INTEGER NOT NULL)")
        connection.execSQL("CREATE TABLE IF NOT EXISTS `activity_events` (`id` TEXT NOT NULL, `ts` INTEGER NOT NULL, `source` TEXT NOT NULL, `app` TEXT NOT NULL, `kind` TEXT NOT NULL, `ref` TEXT NOT NULL, `sensitivity` TEXT NOT NULL, `sessionised` INTEGER NOT NULL, PRIMARY KEY(`id`))")
        connection.execSQL("CREATE INDEX IF NOT EXISTS `index_activity_events_ts` ON `activity_events` (`ts`)")
        connection.execSQL("CREATE INDEX IF NOT EXISTS `index_activity_events_app_ts` ON `activity_events` (`app`, `ts`)")
        connection.execSQL("CREATE TABLE IF NOT EXISTS `activity_sessions` (`id` TEXT NOT NULL, `start_ts` INTEGER NOT NULL, `end_ts` INTEGER NOT NULL, `app` TEXT NOT NULL, `category` TEXT NOT NULL, `title` TEXT NOT NULL, `place` TEXT, `task_id` TEXT, PRIMARY KEY(`id`))")
        connection.execSQL("CREATE INDEX IF NOT EXISTS `index_activity_sessions_start_ts` ON `activity_sessions` (`start_ts`)")
        connection.execSQL("CREATE INDEX IF NOT EXISTS `index_activity_sessions_app_start_ts` ON `activity_sessions` (`app`, `start_ts`)")
        connection.execSQL("CREATE TABLE IF NOT EXISTS `activity_days` (`date` TEXT NOT NULL, `summary` TEXT NOT NULL, `screen_time_ms` INTEGER NOT NULL, `top_apps_json` TEXT NOT NULL, `done_json` TEXT NOT NULL, `open_json` TEXT NOT NULL, `updated_at` INTEGER NOT NULL, PRIMARY KEY(`date`))")
        connection.execSQL("CREATE TABLE IF NOT EXISTS room_master_table (id INTEGER PRIMARY KEY,identity_hash TEXT)")
        connection.execSQL("INSERT OR REPLACE INTO room_master_table (id,identity_hash) VALUES(42, '53abf98a1e9ec416f2a7659864b7fc11')")
      }

      public override fun dropAllTables(connection: SQLiteConnection) {
        connection.execSQL("DROP TABLE IF EXISTS `tasks`")
        connection.execSQL("DROP TABLE IF EXISTS `plan_steps`")
        connection.execSQL("DROP TABLE IF EXISTS `step_values`")
        connection.execSQL("DROP TABLE IF EXISTS `approvals`")
        connection.execSQL("DROP TABLE IF EXISTS `audit_logs`")
        connection.execSQL("DROP TABLE IF EXISTS `audit_checkpoints`")
        connection.execSQL("DROP TABLE IF EXISTS `memories`")
        connection.execSQL("DROP TABLE IF EXISTS `reminders`")
        connection.execSQL("DROP TABLE IF EXISTS `llm_usage`")
        connection.execSQL("DROP TABLE IF EXISTS `activity_events`")
        connection.execSQL("DROP TABLE IF EXISTS `activity_sessions`")
        connection.execSQL("DROP TABLE IF EXISTS `activity_days`")
      }

      public override fun onCreate(connection: SQLiteConnection) {
      }

      public override fun onOpen(connection: SQLiteConnection) {
        connection.execSQL("PRAGMA foreign_keys = ON")
        internalInitInvalidationTracker(connection)
      }

      public override fun onPreMigrate(connection: SQLiteConnection) {
        dropFtsSyncTriggers(connection)
      }

      public override fun onPostMigrate(connection: SQLiteConnection) {
      }

      public override fun onValidateSchema(connection: SQLiteConnection):
          RoomOpenDelegate.ValidationResult {
        val _columnsTasks: MutableMap<String, TableInfo.Column> = mutableMapOf()
        _columnsTasks.put("id", TableInfo.Column("id", "TEXT", true, 1, null,
            TableInfo.CREATED_FROM_ENTITY))
        _columnsTasks.put("user_prompt", TableInfo.Column("user_prompt", "TEXT", true, 0, null,
            TableInfo.CREATED_FROM_ENTITY))
        _columnsTasks.put("status", TableInfo.Column("status", "TEXT", true, 0, null,
            TableInfo.CREATED_FROM_ENTITY))
        _columnsTasks.put("replan_count", TableInfo.Column("replan_count", "INTEGER", true, 0, null,
            TableInfo.CREATED_FROM_ENTITY))
        _columnsTasks.put("budget_json", TableInfo.Column("budget_json", "TEXT", true, 0, null,
            TableInfo.CREATED_FROM_ENTITY))
        _columnsTasks.put("created_at", TableInfo.Column("created_at", "INTEGER", true, 0, null,
            TableInfo.CREATED_FROM_ENTITY))
        _columnsTasks.put("updated_at", TableInfo.Column("updated_at", "INTEGER", true, 0, null,
            TableInfo.CREATED_FROM_ENTITY))
        val _foreignKeysTasks: MutableSet<TableInfo.ForeignKey> = mutableSetOf()
        val _indicesTasks: MutableSet<TableInfo.Index> = mutableSetOf()
        val _infoTasks: TableInfo = TableInfo("tasks", _columnsTasks, _foreignKeysTasks,
            _indicesTasks)
        val _existingTasks: TableInfo = read(connection, "tasks")
        if (!_infoTasks.equals(_existingTasks)) {
          return RoomOpenDelegate.ValidationResult(false, """
              |tasks(com.assistant.core.data.db.TaskEntity).
              | Expected:
              |""".trimMargin() + _infoTasks + """
              |
              | Found:
              |""".trimMargin() + _existingTasks)
        }
        val _columnsPlanSteps: MutableMap<String, TableInfo.Column> = mutableMapOf()
        _columnsPlanSteps.put("id", TableInfo.Column("id", "TEXT", true, 1, null,
            TableInfo.CREATED_FROM_ENTITY))
        _columnsPlanSteps.put("task_id", TableInfo.Column("task_id", "TEXT", true, 0, null,
            TableInfo.CREATED_FROM_ENTITY))
        _columnsPlanSteps.put("order_index", TableInfo.Column("order_index", "INTEGER", true, 0,
            null, TableInfo.CREATED_FROM_ENTITY))
        _columnsPlanSteps.put("kind", TableInfo.Column("kind", "TEXT", true, 0, null,
            TableInfo.CREATED_FROM_ENTITY))
        _columnsPlanSteps.put("tool_name", TableInfo.Column("tool_name", "TEXT", true, 0, null,
            TableInfo.CREATED_FROM_ENTITY))
        _columnsPlanSteps.put("args_template_json", TableInfo.Column("args_template_json", "TEXT",
            true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsPlanSteps.put("args_template_hash", TableInfo.Column("args_template_hash", "TEXT",
            true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsPlanSteps.put("depends_on_json", TableInfo.Column("depends_on_json", "TEXT", true,
            0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsPlanSteps.put("risk_tier", TableInfo.Column("risk_tier", "TEXT", true, 0, null,
            TableInfo.CREATED_FROM_ENTITY))
        _columnsPlanSteps.put("status", TableInfo.Column("status", "TEXT", true, 0, null,
            TableInfo.CREATED_FROM_ENTITY))
        _columnsPlanSteps.put("idempotency_key", TableInfo.Column("idempotency_key", "TEXT", true,
            0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsPlanSteps.put("intent_json", TableInfo.Column("intent_json", "TEXT", false, 0, null,
            TableInfo.CREATED_FROM_ENTITY))
        _columnsPlanSteps.put("evidence_json", TableInfo.Column("evidence_json", "TEXT", false, 0,
            null, TableInfo.CREATED_FROM_ENTITY))
        _columnsPlanSteps.put("error_code", TableInfo.Column("error_code", "TEXT", false, 0, null,
            TableInfo.CREATED_FROM_ENTITY))
        _columnsPlanSteps.put("attempt_count", TableInfo.Column("attempt_count", "INTEGER", true, 0,
            null, TableInfo.CREATED_FROM_ENTITY))
        _columnsPlanSteps.put("output_value_id", TableInfo.Column("output_value_id", "TEXT", false,
            0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsPlanSteps.put("updated_at", TableInfo.Column("updated_at", "INTEGER", true, 0, null,
            TableInfo.CREATED_FROM_ENTITY))
        val _foreignKeysPlanSteps: MutableSet<TableInfo.ForeignKey> = mutableSetOf()
        _foreignKeysPlanSteps.add(TableInfo.ForeignKey("tasks", "CASCADE", "NO ACTION",
            listOf("task_id"), listOf("id")))
        val _indicesPlanSteps: MutableSet<TableInfo.Index> = mutableSetOf()
        _indicesPlanSteps.add(TableInfo.Index("idx_steps_task", false, listOf("task_id",
            "order_index"), listOf("ASC", "ASC")))
        _indicesPlanSteps.add(TableInfo.Index("index_plan_steps_idempotency_key", true,
            listOf("idempotency_key"), listOf("ASC")))
        val _infoPlanSteps: TableInfo = TableInfo("plan_steps", _columnsPlanSteps,
            _foreignKeysPlanSteps, _indicesPlanSteps)
        val _existingPlanSteps: TableInfo = read(connection, "plan_steps")
        if (!_infoPlanSteps.equals(_existingPlanSteps)) {
          return RoomOpenDelegate.ValidationResult(false, """
              |plan_steps(com.assistant.core.data.db.PlanStepEntity).
              | Expected:
              |""".trimMargin() + _infoPlanSteps + """
              |
              | Found:
              |""".trimMargin() + _existingPlanSteps)
        }
        val _columnsStepValues: MutableMap<String, TableInfo.Column> = mutableMapOf()
        _columnsStepValues.put("id", TableInfo.Column("id", "TEXT", true, 1, null,
            TableInfo.CREATED_FROM_ENTITY))
        _columnsStepValues.put("task_id", TableInfo.Column("task_id", "TEXT", true, 0, null,
            TableInfo.CREATED_FROM_ENTITY))
        _columnsStepValues.put("step_id", TableInfo.Column("step_id", "TEXT", true, 0, null,
            TableInfo.CREATED_FROM_ENTITY))
        _columnsStepValues.put("type", TableInfo.Column("type", "TEXT", true, 0, null,
            TableInfo.CREATED_FROM_ENTITY))
        _columnsStepValues.put("json", TableInfo.Column("json", "TEXT", false, 0, null,
            TableInfo.CREATED_FROM_ENTITY))
        _columnsStepValues.put("blob_path", TableInfo.Column("blob_path", "TEXT", false, 0, null,
            TableInfo.CREATED_FROM_ENTITY))
        _columnsStepValues.put("trust", TableInfo.Column("trust", "TEXT", true, 0, null,
            TableInfo.CREATED_FROM_ENTITY))
        _columnsStepValues.put("sensitivity", TableInfo.Column("sensitivity", "TEXT", true, 0, null,
            TableInfo.CREATED_FROM_ENTITY))
        _columnsStepValues.put("sources_json", TableInfo.Column("sources_json", "TEXT", true, 0,
            null, TableInfo.CREATED_FROM_ENTITY))
        _columnsStepValues.put("expires_at", TableInfo.Column("expires_at", "INTEGER", false, 0,
            null, TableInfo.CREATED_FROM_ENTITY))
        val _foreignKeysStepValues: MutableSet<TableInfo.ForeignKey> = mutableSetOf()
        val _indicesStepValues: MutableSet<TableInfo.Index> = mutableSetOf()
        _indicesStepValues.add(TableInfo.Index("index_step_values_task_id_step_id", false,
            listOf("task_id", "step_id"), listOf("ASC", "ASC")))
        val _infoStepValues: TableInfo = TableInfo("step_values", _columnsStepValues,
            _foreignKeysStepValues, _indicesStepValues)
        val _existingStepValues: TableInfo = read(connection, "step_values")
        if (!_infoStepValues.equals(_existingStepValues)) {
          return RoomOpenDelegate.ValidationResult(false, """
              |step_values(com.assistant.core.data.db.StepValueEntity).
              | Expected:
              |""".trimMargin() + _infoStepValues + """
              |
              | Found:
              |""".trimMargin() + _existingStepValues)
        }
        val _columnsApprovals: MutableMap<String, TableInfo.Column> = mutableMapOf()
        _columnsApprovals.put("id", TableInfo.Column("id", "TEXT", true, 1, null,
            TableInfo.CREATED_FROM_ENTITY))
        _columnsApprovals.put("step_id", TableInfo.Column("step_id", "TEXT", true, 0, null,
            TableInfo.CREATED_FROM_ENTITY))
        _columnsApprovals.put("task_id", TableInfo.Column("task_id", "TEXT", true, 0, null,
            TableInfo.CREATED_FROM_ENTITY))
        _columnsApprovals.put("args_hash", TableInfo.Column("args_hash", "TEXT", true, 0, null,
            TableInfo.CREATED_FROM_ENTITY))
        _columnsApprovals.put("args_preview_json", TableInfo.Column("args_preview_json", "TEXT",
            true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsApprovals.put("reason", TableInfo.Column("reason", "TEXT", true, 0, null,
            TableInfo.CREATED_FROM_ENTITY))
        _columnsApprovals.put("requires_reauth", TableInfo.Column("requires_reauth", "INTEGER",
            true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsApprovals.put("expires_at", TableInfo.Column("expires_at", "INTEGER", true, 0, null,
            TableInfo.CREATED_FROM_ENTITY))
        _columnsApprovals.put("state", TableInfo.Column("state", "TEXT", true, 0, null,
            TableInfo.CREATED_FROM_ENTITY))
        _columnsApprovals.put("mac", TableInfo.Column("mac", "BLOB", true, 0, null,
            TableInfo.CREATED_FROM_ENTITY))
        _columnsApprovals.put("notification_id", TableInfo.Column("notification_id", "INTEGER",
            false, 0, null, TableInfo.CREATED_FROM_ENTITY))
        val _foreignKeysApprovals: MutableSet<TableInfo.ForeignKey> = mutableSetOf()
        val _indicesApprovals: MutableSet<TableInfo.Index> = mutableSetOf()
        _indicesApprovals.add(TableInfo.Index("index_approvals_step_id_state", false,
            listOf("step_id", "state"), listOf("ASC", "ASC")))
        val _infoApprovals: TableInfo = TableInfo("approvals", _columnsApprovals,
            _foreignKeysApprovals, _indicesApprovals)
        val _existingApprovals: TableInfo = read(connection, "approvals")
        if (!_infoApprovals.equals(_existingApprovals)) {
          return RoomOpenDelegate.ValidationResult(false, """
              |approvals(com.assistant.core.data.db.ApprovalEntity).
              | Expected:
              |""".trimMargin() + _infoApprovals + """
              |
              | Found:
              |""".trimMargin() + _existingApprovals)
        }
        val _columnsAuditLogs: MutableMap<String, TableInfo.Column> = mutableMapOf()
        _columnsAuditLogs.put("seq", TableInfo.Column("seq", "INTEGER", true, 1, null,
            TableInfo.CREATED_FROM_ENTITY))
        _columnsAuditLogs.put("ts", TableInfo.Column("ts", "INTEGER", true, 0, null,
            TableInfo.CREATED_FROM_ENTITY))
        _columnsAuditLogs.put("task_id", TableInfo.Column("task_id", "TEXT", false, 0, null,
            TableInfo.CREATED_FROM_ENTITY))
        _columnsAuditLogs.put("step_id", TableInfo.Column("step_id", "TEXT", false, 0, null,
            TableInfo.CREATED_FROM_ENTITY))
        _columnsAuditLogs.put("action_type", TableInfo.Column("action_type", "TEXT", true, 0, null,
            TableInfo.CREATED_FROM_ENTITY))
        _columnsAuditLogs.put("tool_name", TableInfo.Column("tool_name", "TEXT", false, 0, null,
            TableInfo.CREATED_FROM_ENTITY))
        _columnsAuditLogs.put("args_redacted_json", TableInfo.Column("args_redacted_json", "TEXT",
            false, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsAuditLogs.put("result_summary", TableInfo.Column("result_summary", "TEXT", false, 0,
            null, TableInfo.CREATED_FROM_ENTITY))
        _columnsAuditLogs.put("approval_state", TableInfo.Column("approval_state", "TEXT", false, 0,
            null, TableInfo.CREATED_FROM_ENTITY))
        _columnsAuditLogs.put("prev_hash", TableInfo.Column("prev_hash", "BLOB", true, 0, null,
            TableInfo.CREATED_FROM_ENTITY))
        _columnsAuditLogs.put("entry_hash", TableInfo.Column("entry_hash", "BLOB", true, 0, null,
            TableInfo.CREATED_FROM_ENTITY))
        val _foreignKeysAuditLogs: MutableSet<TableInfo.ForeignKey> = mutableSetOf()
        val _indicesAuditLogs: MutableSet<TableInfo.Index> = mutableSetOf()
        val _infoAuditLogs: TableInfo = TableInfo("audit_logs", _columnsAuditLogs,
            _foreignKeysAuditLogs, _indicesAuditLogs)
        val _existingAuditLogs: TableInfo = read(connection, "audit_logs")
        if (!_infoAuditLogs.equals(_existingAuditLogs)) {
          return RoomOpenDelegate.ValidationResult(false, """
              |audit_logs(com.assistant.core.data.db.AuditLogEntity).
              | Expected:
              |""".trimMargin() + _infoAuditLogs + """
              |
              | Found:
              |""".trimMargin() + _existingAuditLogs)
        }
        val _columnsAuditCheckpoints: MutableMap<String, TableInfo.Column> = mutableMapOf()
        _columnsAuditCheckpoints.put("seq", TableInfo.Column("seq", "INTEGER", true, 1, null,
            TableInfo.CREATED_FROM_ENTITY))
        _columnsAuditCheckpoints.put("entry_hash", TableInfo.Column("entry_hash", "BLOB", true, 0,
            null, TableInfo.CREATED_FROM_ENTITY))
        _columnsAuditCheckpoints.put("mac", TableInfo.Column("mac", "BLOB", true, 0, null,
            TableInfo.CREATED_FROM_ENTITY))
        _columnsAuditCheckpoints.put("ts", TableInfo.Column("ts", "INTEGER", true, 0, null,
            TableInfo.CREATED_FROM_ENTITY))
        val _foreignKeysAuditCheckpoints: MutableSet<TableInfo.ForeignKey> = mutableSetOf()
        val _indicesAuditCheckpoints: MutableSet<TableInfo.Index> = mutableSetOf()
        val _infoAuditCheckpoints: TableInfo = TableInfo("audit_checkpoints",
            _columnsAuditCheckpoints, _foreignKeysAuditCheckpoints, _indicesAuditCheckpoints)
        val _existingAuditCheckpoints: TableInfo = read(connection, "audit_checkpoints")
        if (!_infoAuditCheckpoints.equals(_existingAuditCheckpoints)) {
          return RoomOpenDelegate.ValidationResult(false, """
              |audit_checkpoints(com.assistant.core.data.db.AuditCheckpointEntity).
              | Expected:
              |""".trimMargin() + _infoAuditCheckpoints + """
              |
              | Found:
              |""".trimMargin() + _existingAuditCheckpoints)
        }
        val _columnsMemories: MutableMap<String, TableInfo.Column> = mutableMapOf()
        _columnsMemories.put("id", TableInfo.Column("id", "INTEGER", true, 1, null,
            TableInfo.CREATED_FROM_ENTITY))
        _columnsMemories.put("content", TableInfo.Column("content", "TEXT", true, 0, null,
            TableInfo.CREATED_FROM_ENTITY))
        _columnsMemories.put("tags", TableInfo.Column("tags", "TEXT", true, 0, null,
            TableInfo.CREATED_FROM_ENTITY))
        _columnsMemories.put("sensitivity", TableInfo.Column("sensitivity", "TEXT", true, 0, null,
            TableInfo.CREATED_FROM_ENTITY))
        _columnsMemories.put("trust", TableInfo.Column("trust", "TEXT", true, 0, null,
            TableInfo.CREATED_FROM_ENTITY))
        _columnsMemories.put("sources_json", TableInfo.Column("sources_json", "TEXT", true, 0, null,
            TableInfo.CREATED_FROM_ENTITY))
        _columnsMemories.put("idempotency_key", TableInfo.Column("idempotency_key", "TEXT", true, 0,
            null, TableInfo.CREATED_FROM_ENTITY))
        _columnsMemories.put("created_at", TableInfo.Column("created_at", "INTEGER", true, 0, null,
            TableInfo.CREATED_FROM_ENTITY))
        val _foreignKeysMemories: MutableSet<TableInfo.ForeignKey> = mutableSetOf()
        val _indicesMemories: MutableSet<TableInfo.Index> = mutableSetOf()
        _indicesMemories.add(TableInfo.Index("index_memories_idempotency_key", true,
            listOf("idempotency_key"), listOf("ASC")))
        val _infoMemories: TableInfo = TableInfo("memories", _columnsMemories, _foreignKeysMemories,
            _indicesMemories)
        val _existingMemories: TableInfo = read(connection, "memories")
        if (!_infoMemories.equals(_existingMemories)) {
          return RoomOpenDelegate.ValidationResult(false, """
              |memories(com.assistant.core.data.db.MemoryEntity).
              | Expected:
              |""".trimMargin() + _infoMemories + """
              |
              | Found:
              |""".trimMargin() + _existingMemories)
        }
        val _columnsReminders: MutableMap<String, TableInfo.Column> = mutableMapOf()
        _columnsReminders.put("id", TableInfo.Column("id", "TEXT", true, 1, null,
            TableInfo.CREATED_FROM_ENTITY))
        _columnsReminders.put("title", TableInfo.Column("title", "TEXT", true, 0, null,
            TableInfo.CREATED_FROM_ENTITY))
        _columnsReminders.put("trigger_at", TableInfo.Column("trigger_at", "INTEGER", true, 0, null,
            TableInfo.CREATED_FROM_ENTITY))
        _columnsReminders.put("status", TableInfo.Column("status", "TEXT", true, 0, null,
            TableInfo.CREATED_FROM_ENTITY))
        _columnsReminders.put("idempotency_key", TableInfo.Column("idempotency_key", "TEXT", true,
            0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsReminders.put("undo_until", TableInfo.Column("undo_until", "INTEGER", false, 0,
            null, TableInfo.CREATED_FROM_ENTITY))
        _columnsReminders.put("work_name", TableInfo.Column("work_name", "TEXT", true, 0, null,
            TableInfo.CREATED_FROM_ENTITY))
        val _foreignKeysReminders: MutableSet<TableInfo.ForeignKey> = mutableSetOf()
        val _indicesReminders: MutableSet<TableInfo.Index> = mutableSetOf()
        _indicesReminders.add(TableInfo.Index("index_reminders_idempotency_key", true,
            listOf("idempotency_key"), listOf("ASC")))
        val _infoReminders: TableInfo = TableInfo("reminders", _columnsReminders,
            _foreignKeysReminders, _indicesReminders)
        val _existingReminders: TableInfo = read(connection, "reminders")
        if (!_infoReminders.equals(_existingReminders)) {
          return RoomOpenDelegate.ValidationResult(false, """
              |reminders(com.assistant.core.data.db.ReminderEntity).
              | Expected:
              |""".trimMargin() + _infoReminders + """
              |
              | Found:
              |""".trimMargin() + _existingReminders)
        }
        val _columnsLlmUsage: MutableMap<String, TableInfo.Column> = mutableMapOf()
        _columnsLlmUsage.put("id", TableInfo.Column("id", "INTEGER", true, 1, null,
            TableInfo.CREATED_FROM_ENTITY))
        _columnsLlmUsage.put("task_id", TableInfo.Column("task_id", "TEXT", false, 0, null,
            TableInfo.CREATED_FROM_ENTITY))
        _columnsLlmUsage.put("role", TableInfo.Column("role", "TEXT", true, 0, null,
            TableInfo.CREATED_FROM_ENTITY))
        _columnsLlmUsage.put("provider", TableInfo.Column("provider", "TEXT", true, 0, null,
            TableInfo.CREATED_FROM_ENTITY))
        _columnsLlmUsage.put("model", TableInfo.Column("model", "TEXT", true, 0, null,
            TableInfo.CREATED_FROM_ENTITY))
        _columnsLlmUsage.put("tokens_in", TableInfo.Column("tokens_in", "INTEGER", true, 0, null,
            TableInfo.CREATED_FROM_ENTITY))
        _columnsLlmUsage.put("tokens_out", TableInfo.Column("tokens_out", "INTEGER", true, 0, null,
            TableInfo.CREATED_FROM_ENTITY))
        _columnsLlmUsage.put("cost_micros", TableInfo.Column("cost_micros", "INTEGER", true, 0,
            null, TableInfo.CREATED_FROM_ENTITY))
        _columnsLlmUsage.put("latency_ms", TableInfo.Column("latency_ms", "INTEGER", true, 0, null,
            TableInfo.CREATED_FROM_ENTITY))
        _columnsLlmUsage.put("ts", TableInfo.Column("ts", "INTEGER", true, 0, null,
            TableInfo.CREATED_FROM_ENTITY))
        val _foreignKeysLlmUsage: MutableSet<TableInfo.ForeignKey> = mutableSetOf()
        val _indicesLlmUsage: MutableSet<TableInfo.Index> = mutableSetOf()
        val _infoLlmUsage: TableInfo = TableInfo("llm_usage", _columnsLlmUsage,
            _foreignKeysLlmUsage, _indicesLlmUsage)
        val _existingLlmUsage: TableInfo = read(connection, "llm_usage")
        if (!_infoLlmUsage.equals(_existingLlmUsage)) {
          return RoomOpenDelegate.ValidationResult(false, """
              |llm_usage(com.assistant.core.data.db.LlmUsageEntity).
              | Expected:
              |""".trimMargin() + _infoLlmUsage + """
              |
              | Found:
              |""".trimMargin() + _existingLlmUsage)
        }
        val _columnsActivityEvents: MutableMap<String, TableInfo.Column> = mutableMapOf()
        _columnsActivityEvents.put("id", TableInfo.Column("id", "TEXT", true, 1, null,
            TableInfo.CREATED_FROM_ENTITY))
        _columnsActivityEvents.put("ts", TableInfo.Column("ts", "INTEGER", true, 0, null,
            TableInfo.CREATED_FROM_ENTITY))
        _columnsActivityEvents.put("source", TableInfo.Column("source", "TEXT", true, 0, null,
            TableInfo.CREATED_FROM_ENTITY))
        _columnsActivityEvents.put("app", TableInfo.Column("app", "TEXT", true, 0, null,
            TableInfo.CREATED_FROM_ENTITY))
        _columnsActivityEvents.put("kind", TableInfo.Column("kind", "TEXT", true, 0, null,
            TableInfo.CREATED_FROM_ENTITY))
        _columnsActivityEvents.put("ref", TableInfo.Column("ref", "TEXT", true, 0, null,
            TableInfo.CREATED_FROM_ENTITY))
        _columnsActivityEvents.put("sensitivity", TableInfo.Column("sensitivity", "TEXT", true, 0,
            null, TableInfo.CREATED_FROM_ENTITY))
        _columnsActivityEvents.put("sessionised", TableInfo.Column("sessionised", "INTEGER", true,
            0, null, TableInfo.CREATED_FROM_ENTITY))
        val _foreignKeysActivityEvents: MutableSet<TableInfo.ForeignKey> = mutableSetOf()
        val _indicesActivityEvents: MutableSet<TableInfo.Index> = mutableSetOf()
        _indicesActivityEvents.add(TableInfo.Index("index_activity_events_ts", false, listOf("ts"),
            listOf("ASC")))
        _indicesActivityEvents.add(TableInfo.Index("index_activity_events_app_ts", false,
            listOf("app", "ts"), listOf("ASC", "ASC")))
        val _infoActivityEvents: TableInfo = TableInfo("activity_events", _columnsActivityEvents,
            _foreignKeysActivityEvents, _indicesActivityEvents)
        val _existingActivityEvents: TableInfo = read(connection, "activity_events")
        if (!_infoActivityEvents.equals(_existingActivityEvents)) {
          return RoomOpenDelegate.ValidationResult(false, """
              |activity_events(com.assistant.core.data.db.ActivityEventEntity).
              | Expected:
              |""".trimMargin() + _infoActivityEvents + """
              |
              | Found:
              |""".trimMargin() + _existingActivityEvents)
        }
        val _columnsActivitySessions: MutableMap<String, TableInfo.Column> = mutableMapOf()
        _columnsActivitySessions.put("id", TableInfo.Column("id", "TEXT", true, 1, null,
            TableInfo.CREATED_FROM_ENTITY))
        _columnsActivitySessions.put("start_ts", TableInfo.Column("start_ts", "INTEGER", true, 0,
            null, TableInfo.CREATED_FROM_ENTITY))
        _columnsActivitySessions.put("end_ts", TableInfo.Column("end_ts", "INTEGER", true, 0, null,
            TableInfo.CREATED_FROM_ENTITY))
        _columnsActivitySessions.put("app", TableInfo.Column("app", "TEXT", true, 0, null,
            TableInfo.CREATED_FROM_ENTITY))
        _columnsActivitySessions.put("category", TableInfo.Column("category", "TEXT", true, 0, null,
            TableInfo.CREATED_FROM_ENTITY))
        _columnsActivitySessions.put("title", TableInfo.Column("title", "TEXT", true, 0, null,
            TableInfo.CREATED_FROM_ENTITY))
        _columnsActivitySessions.put("place", TableInfo.Column("place", "TEXT", false, 0, null,
            TableInfo.CREATED_FROM_ENTITY))
        _columnsActivitySessions.put("task_id", TableInfo.Column("task_id", "TEXT", false, 0, null,
            TableInfo.CREATED_FROM_ENTITY))
        val _foreignKeysActivitySessions: MutableSet<TableInfo.ForeignKey> = mutableSetOf()
        val _indicesActivitySessions: MutableSet<TableInfo.Index> = mutableSetOf()
        _indicesActivitySessions.add(TableInfo.Index("index_activity_sessions_start_ts", false,
            listOf("start_ts"), listOf("ASC")))
        _indicesActivitySessions.add(TableInfo.Index("index_activity_sessions_app_start_ts", false,
            listOf("app", "start_ts"), listOf("ASC", "ASC")))
        val _infoActivitySessions: TableInfo = TableInfo("activity_sessions",
            _columnsActivitySessions, _foreignKeysActivitySessions, _indicesActivitySessions)
        val _existingActivitySessions: TableInfo = read(connection, "activity_sessions")
        if (!_infoActivitySessions.equals(_existingActivitySessions)) {
          return RoomOpenDelegate.ValidationResult(false, """
              |activity_sessions(com.assistant.core.data.db.ActivitySessionEntity).
              | Expected:
              |""".trimMargin() + _infoActivitySessions + """
              |
              | Found:
              |""".trimMargin() + _existingActivitySessions)
        }
        val _columnsActivityDays: MutableMap<String, TableInfo.Column> = mutableMapOf()
        _columnsActivityDays.put("date", TableInfo.Column("date", "TEXT", true, 1, null,
            TableInfo.CREATED_FROM_ENTITY))
        _columnsActivityDays.put("summary", TableInfo.Column("summary", "TEXT", true, 0, null,
            TableInfo.CREATED_FROM_ENTITY))
        _columnsActivityDays.put("screen_time_ms", TableInfo.Column("screen_time_ms", "INTEGER",
            true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsActivityDays.put("top_apps_json", TableInfo.Column("top_apps_json", "TEXT", true, 0,
            null, TableInfo.CREATED_FROM_ENTITY))
        _columnsActivityDays.put("done_json", TableInfo.Column("done_json", "TEXT", true, 0, null,
            TableInfo.CREATED_FROM_ENTITY))
        _columnsActivityDays.put("open_json", TableInfo.Column("open_json", "TEXT", true, 0, null,
            TableInfo.CREATED_FROM_ENTITY))
        _columnsActivityDays.put("updated_at", TableInfo.Column("updated_at", "INTEGER", true, 0,
            null, TableInfo.CREATED_FROM_ENTITY))
        val _foreignKeysActivityDays: MutableSet<TableInfo.ForeignKey> = mutableSetOf()
        val _indicesActivityDays: MutableSet<TableInfo.Index> = mutableSetOf()
        val _infoActivityDays: TableInfo = TableInfo("activity_days", _columnsActivityDays,
            _foreignKeysActivityDays, _indicesActivityDays)
        val _existingActivityDays: TableInfo = read(connection, "activity_days")
        if (!_infoActivityDays.equals(_existingActivityDays)) {
          return RoomOpenDelegate.ValidationResult(false, """
              |activity_days(com.assistant.core.data.db.ActivityDayEntity).
              | Expected:
              |""".trimMargin() + _infoActivityDays + """
              |
              | Found:
              |""".trimMargin() + _existingActivityDays)
        }
        return RoomOpenDelegate.ValidationResult(true, null)
      }
    }
    return _openDelegate
  }

  protected override fun createInvalidationTracker(): InvalidationTracker {
    val _shadowTablesMap: MutableMap<String, String> = mutableMapOf()
    val _viewTables: MutableMap<String, Set<String>> = mutableMapOf()
    return InvalidationTracker(this, _shadowTablesMap, _viewTables, "tasks", "plan_steps",
        "step_values", "approvals", "audit_logs", "audit_checkpoints", "memories", "reminders",
        "llm_usage", "activity_events", "activity_sessions", "activity_days")
  }

  public override fun clearAllTables() {
    super.performClear(true, "tasks", "plan_steps", "step_values", "approvals", "audit_logs",
        "audit_checkpoints", "memories", "reminders", "llm_usage", "activity_events",
        "activity_sessions", "activity_days")
  }

  protected override fun getRequiredTypeConverterClasses(): Map<KClass<*>, List<KClass<*>>> {
    val _typeConvertersMap: MutableMap<KClass<*>, List<KClass<*>>> = mutableMapOf()
    _typeConvertersMap.put(TaskDao::class, TaskDao_Impl.getRequiredConverters())
    _typeConvertersMap.put(StepDao::class, StepDao_Impl.getRequiredConverters())
    _typeConvertersMap.put(ValueDao::class, ValueDao_Impl.getRequiredConverters())
    _typeConvertersMap.put(ApprovalDao::class, ApprovalDao_Impl.getRequiredConverters())
    _typeConvertersMap.put(AuditDao::class, AuditDao_Impl.getRequiredConverters())
    _typeConvertersMap.put(MemoryDao::class, MemoryDao_Impl.getRequiredConverters())
    _typeConvertersMap.put(ReminderDao::class, ReminderDao_Impl.getRequiredConverters())
    _typeConvertersMap.put(LlmUsageDao::class, LlmUsageDao_Impl.getRequiredConverters())
    _typeConvertersMap.put(ActivityDao::class, ActivityDao_Impl.getRequiredConverters())
    return _typeConvertersMap
  }

  public override fun getRequiredAutoMigrationSpecClasses(): Set<KClass<out AutoMigrationSpec>> {
    val _autoMigrationSpecsSet: MutableSet<KClass<out AutoMigrationSpec>> = mutableSetOf()
    return _autoMigrationSpecsSet
  }

  public override
      fun createAutoMigrations(autoMigrationSpecs: Map<KClass<out AutoMigrationSpec>, AutoMigrationSpec>):
      List<Migration> {
    val _autoMigrations: MutableList<Migration> = mutableListOf()
    return _autoMigrations
  }

  public override fun taskDao(): TaskDao = _taskDao.value

  public override fun stepDao(): StepDao = _stepDao.value

  public override fun valueDao(): ValueDao = _valueDao.value

  public override fun approvalDao(): ApprovalDao = _approvalDao.value

  public override fun auditDao(): AuditDao = _auditDao.value

  public override fun memoryDao(): MemoryDao = _memoryDao.value

  public override fun reminderDao(): ReminderDao = _reminderDao.value

  public override fun llmUsageDao(): LlmUsageDao = _llmUsageDao.value

  public override fun activityDao(): ActivityDao = _activityDao.value
}
