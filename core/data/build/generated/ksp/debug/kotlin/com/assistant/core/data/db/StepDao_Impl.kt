package com.assistant.core.`data`.db

import androidx.room.EntityInsertAdapter
import androidx.room.RoomDatabase
import androidx.room.coroutines.createFlow
import androidx.room.util.getColumnIndexOrThrow
import androidx.room.util.performSuspending
import androidx.sqlite.SQLiteStatement
import javax.`annotation`.processing.Generated
import kotlin.Int
import kotlin.Long
import kotlin.String
import kotlin.Suppress
import kotlin.Unit
import kotlin.collections.List
import kotlin.collections.MutableList
import kotlin.collections.mutableListOf
import kotlin.reflect.KClass
import kotlinx.coroutines.flow.Flow

@Generated(value = ["androidx.room.RoomProcessor"])
@Suppress(names = ["UNCHECKED_CAST", "DEPRECATION", "REDUNDANT_PROJECTION", "REMOVAL"])
public class StepDao_Impl(
  __db: RoomDatabase,
) : StepDao {
  private val __db: RoomDatabase

  private val __insertAdapterOfPlanStepEntity: EntityInsertAdapter<PlanStepEntity>
  init {
    this.__db = __db
    this.__insertAdapterOfPlanStepEntity = object : EntityInsertAdapter<PlanStepEntity>() {
      protected override fun createQuery(): String =
          "INSERT OR ABORT INTO `plan_steps` (`id`,`task_id`,`order_index`,`kind`,`tool_name`,`args_template_json`,`args_template_hash`,`depends_on_json`,`risk_tier`,`status`,`idempotency_key`,`intent_json`,`evidence_json`,`error_code`,`attempt_count`,`output_value_id`,`updated_at`) VALUES (?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?)"

      protected override fun bind(statement: SQLiteStatement, entity: PlanStepEntity) {
        statement.bindText(1, entity.id)
        statement.bindText(2, entity.taskId)
        statement.bindLong(3, entity.orderIndex.toLong())
        statement.bindText(4, entity.kind)
        statement.bindText(5, entity.toolName)
        statement.bindText(6, entity.argsTemplateJson)
        statement.bindText(7, entity.argsTemplateHash)
        statement.bindText(8, entity.dependsOnJson)
        statement.bindText(9, entity.riskTier)
        statement.bindText(10, entity.status)
        statement.bindText(11, entity.idempotencyKey)
        val _tmpIntentJson: String? = entity.intentJson
        if (_tmpIntentJson == null) {
          statement.bindNull(12)
        } else {
          statement.bindText(12, _tmpIntentJson)
        }
        val _tmpEvidenceJson: String? = entity.evidenceJson
        if (_tmpEvidenceJson == null) {
          statement.bindNull(13)
        } else {
          statement.bindText(13, _tmpEvidenceJson)
        }
        val _tmpErrorCode: String? = entity.errorCode
        if (_tmpErrorCode == null) {
          statement.bindNull(14)
        } else {
          statement.bindText(14, _tmpErrorCode)
        }
        statement.bindLong(15, entity.attemptCount.toLong())
        val _tmpOutputValueId: String? = entity.outputValueId
        if (_tmpOutputValueId == null) {
          statement.bindNull(16)
        } else {
          statement.bindText(16, _tmpOutputValueId)
        }
        statement.bindLong(17, entity.updatedAt)
      }
    }
  }

  public override suspend fun insertAll(steps: List<PlanStepEntity>): Unit = performSuspending(__db,
      false, true) { _connection ->
    __insertAdapterOfPlanStepEntity.insert(_connection, steps)
  }

  public override suspend fun getByTask(taskId: String): List<PlanStepEntity> {
    val _sql: String = "SELECT * FROM plan_steps WHERE task_id = ? ORDER BY order_index ASC"
    return performSuspending(__db, true, false) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        var _argIndex: Int = 1
        _stmt.bindText(_argIndex, taskId)
        val _columnIndexOfId: Int = getColumnIndexOrThrow(_stmt, "id")
        val _columnIndexOfTaskId: Int = getColumnIndexOrThrow(_stmt, "task_id")
        val _columnIndexOfOrderIndex: Int = getColumnIndexOrThrow(_stmt, "order_index")
        val _columnIndexOfKind: Int = getColumnIndexOrThrow(_stmt, "kind")
        val _columnIndexOfToolName: Int = getColumnIndexOrThrow(_stmt, "tool_name")
        val _columnIndexOfArgsTemplateJson: Int = getColumnIndexOrThrow(_stmt, "args_template_json")
        val _columnIndexOfArgsTemplateHash: Int = getColumnIndexOrThrow(_stmt, "args_template_hash")
        val _columnIndexOfDependsOnJson: Int = getColumnIndexOrThrow(_stmt, "depends_on_json")
        val _columnIndexOfRiskTier: Int = getColumnIndexOrThrow(_stmt, "risk_tier")
        val _columnIndexOfStatus: Int = getColumnIndexOrThrow(_stmt, "status")
        val _columnIndexOfIdempotencyKey: Int = getColumnIndexOrThrow(_stmt, "idempotency_key")
        val _columnIndexOfIntentJson: Int = getColumnIndexOrThrow(_stmt, "intent_json")
        val _columnIndexOfEvidenceJson: Int = getColumnIndexOrThrow(_stmt, "evidence_json")
        val _columnIndexOfErrorCode: Int = getColumnIndexOrThrow(_stmt, "error_code")
        val _columnIndexOfAttemptCount: Int = getColumnIndexOrThrow(_stmt, "attempt_count")
        val _columnIndexOfOutputValueId: Int = getColumnIndexOrThrow(_stmt, "output_value_id")
        val _columnIndexOfUpdatedAt: Int = getColumnIndexOrThrow(_stmt, "updated_at")
        val _result: MutableList<PlanStepEntity> = mutableListOf()
        while (_stmt.step()) {
          val _item: PlanStepEntity
          val _tmpId: String
          _tmpId = _stmt.getText(_columnIndexOfId)
          val _tmpTaskId: String
          _tmpTaskId = _stmt.getText(_columnIndexOfTaskId)
          val _tmpOrderIndex: Int
          _tmpOrderIndex = _stmt.getLong(_columnIndexOfOrderIndex).toInt()
          val _tmpKind: String
          _tmpKind = _stmt.getText(_columnIndexOfKind)
          val _tmpToolName: String
          _tmpToolName = _stmt.getText(_columnIndexOfToolName)
          val _tmpArgsTemplateJson: String
          _tmpArgsTemplateJson = _stmt.getText(_columnIndexOfArgsTemplateJson)
          val _tmpArgsTemplateHash: String
          _tmpArgsTemplateHash = _stmt.getText(_columnIndexOfArgsTemplateHash)
          val _tmpDependsOnJson: String
          _tmpDependsOnJson = _stmt.getText(_columnIndexOfDependsOnJson)
          val _tmpRiskTier: String
          _tmpRiskTier = _stmt.getText(_columnIndexOfRiskTier)
          val _tmpStatus: String
          _tmpStatus = _stmt.getText(_columnIndexOfStatus)
          val _tmpIdempotencyKey: String
          _tmpIdempotencyKey = _stmt.getText(_columnIndexOfIdempotencyKey)
          val _tmpIntentJson: String?
          if (_stmt.isNull(_columnIndexOfIntentJson)) {
            _tmpIntentJson = null
          } else {
            _tmpIntentJson = _stmt.getText(_columnIndexOfIntentJson)
          }
          val _tmpEvidenceJson: String?
          if (_stmt.isNull(_columnIndexOfEvidenceJson)) {
            _tmpEvidenceJson = null
          } else {
            _tmpEvidenceJson = _stmt.getText(_columnIndexOfEvidenceJson)
          }
          val _tmpErrorCode: String?
          if (_stmt.isNull(_columnIndexOfErrorCode)) {
            _tmpErrorCode = null
          } else {
            _tmpErrorCode = _stmt.getText(_columnIndexOfErrorCode)
          }
          val _tmpAttemptCount: Int
          _tmpAttemptCount = _stmt.getLong(_columnIndexOfAttemptCount).toInt()
          val _tmpOutputValueId: String?
          if (_stmt.isNull(_columnIndexOfOutputValueId)) {
            _tmpOutputValueId = null
          } else {
            _tmpOutputValueId = _stmt.getText(_columnIndexOfOutputValueId)
          }
          val _tmpUpdatedAt: Long
          _tmpUpdatedAt = _stmt.getLong(_columnIndexOfUpdatedAt)
          _item =
              PlanStepEntity(_tmpId,_tmpTaskId,_tmpOrderIndex,_tmpKind,_tmpToolName,_tmpArgsTemplateJson,_tmpArgsTemplateHash,_tmpDependsOnJson,_tmpRiskTier,_tmpStatus,_tmpIdempotencyKey,_tmpIntentJson,_tmpEvidenceJson,_tmpErrorCode,_tmpAttemptCount,_tmpOutputValueId,_tmpUpdatedAt)
          _result.add(_item)
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override fun observeByTask(taskId: String): Flow<List<PlanStepEntity>> {
    val _sql: String = "SELECT * FROM plan_steps WHERE task_id = ? ORDER BY order_index ASC"
    return createFlow(__db, false, arrayOf("plan_steps")) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        var _argIndex: Int = 1
        _stmt.bindText(_argIndex, taskId)
        val _columnIndexOfId: Int = getColumnIndexOrThrow(_stmt, "id")
        val _columnIndexOfTaskId: Int = getColumnIndexOrThrow(_stmt, "task_id")
        val _columnIndexOfOrderIndex: Int = getColumnIndexOrThrow(_stmt, "order_index")
        val _columnIndexOfKind: Int = getColumnIndexOrThrow(_stmt, "kind")
        val _columnIndexOfToolName: Int = getColumnIndexOrThrow(_stmt, "tool_name")
        val _columnIndexOfArgsTemplateJson: Int = getColumnIndexOrThrow(_stmt, "args_template_json")
        val _columnIndexOfArgsTemplateHash: Int = getColumnIndexOrThrow(_stmt, "args_template_hash")
        val _columnIndexOfDependsOnJson: Int = getColumnIndexOrThrow(_stmt, "depends_on_json")
        val _columnIndexOfRiskTier: Int = getColumnIndexOrThrow(_stmt, "risk_tier")
        val _columnIndexOfStatus: Int = getColumnIndexOrThrow(_stmt, "status")
        val _columnIndexOfIdempotencyKey: Int = getColumnIndexOrThrow(_stmt, "idempotency_key")
        val _columnIndexOfIntentJson: Int = getColumnIndexOrThrow(_stmt, "intent_json")
        val _columnIndexOfEvidenceJson: Int = getColumnIndexOrThrow(_stmt, "evidence_json")
        val _columnIndexOfErrorCode: Int = getColumnIndexOrThrow(_stmt, "error_code")
        val _columnIndexOfAttemptCount: Int = getColumnIndexOrThrow(_stmt, "attempt_count")
        val _columnIndexOfOutputValueId: Int = getColumnIndexOrThrow(_stmt, "output_value_id")
        val _columnIndexOfUpdatedAt: Int = getColumnIndexOrThrow(_stmt, "updated_at")
        val _result: MutableList<PlanStepEntity> = mutableListOf()
        while (_stmt.step()) {
          val _item: PlanStepEntity
          val _tmpId: String
          _tmpId = _stmt.getText(_columnIndexOfId)
          val _tmpTaskId: String
          _tmpTaskId = _stmt.getText(_columnIndexOfTaskId)
          val _tmpOrderIndex: Int
          _tmpOrderIndex = _stmt.getLong(_columnIndexOfOrderIndex).toInt()
          val _tmpKind: String
          _tmpKind = _stmt.getText(_columnIndexOfKind)
          val _tmpToolName: String
          _tmpToolName = _stmt.getText(_columnIndexOfToolName)
          val _tmpArgsTemplateJson: String
          _tmpArgsTemplateJson = _stmt.getText(_columnIndexOfArgsTemplateJson)
          val _tmpArgsTemplateHash: String
          _tmpArgsTemplateHash = _stmt.getText(_columnIndexOfArgsTemplateHash)
          val _tmpDependsOnJson: String
          _tmpDependsOnJson = _stmt.getText(_columnIndexOfDependsOnJson)
          val _tmpRiskTier: String
          _tmpRiskTier = _stmt.getText(_columnIndexOfRiskTier)
          val _tmpStatus: String
          _tmpStatus = _stmt.getText(_columnIndexOfStatus)
          val _tmpIdempotencyKey: String
          _tmpIdempotencyKey = _stmt.getText(_columnIndexOfIdempotencyKey)
          val _tmpIntentJson: String?
          if (_stmt.isNull(_columnIndexOfIntentJson)) {
            _tmpIntentJson = null
          } else {
            _tmpIntentJson = _stmt.getText(_columnIndexOfIntentJson)
          }
          val _tmpEvidenceJson: String?
          if (_stmt.isNull(_columnIndexOfEvidenceJson)) {
            _tmpEvidenceJson = null
          } else {
            _tmpEvidenceJson = _stmt.getText(_columnIndexOfEvidenceJson)
          }
          val _tmpErrorCode: String?
          if (_stmt.isNull(_columnIndexOfErrorCode)) {
            _tmpErrorCode = null
          } else {
            _tmpErrorCode = _stmt.getText(_columnIndexOfErrorCode)
          }
          val _tmpAttemptCount: Int
          _tmpAttemptCount = _stmt.getLong(_columnIndexOfAttemptCount).toInt()
          val _tmpOutputValueId: String?
          if (_stmt.isNull(_columnIndexOfOutputValueId)) {
            _tmpOutputValueId = null
          } else {
            _tmpOutputValueId = _stmt.getText(_columnIndexOfOutputValueId)
          }
          val _tmpUpdatedAt: Long
          _tmpUpdatedAt = _stmt.getLong(_columnIndexOfUpdatedAt)
          _item =
              PlanStepEntity(_tmpId,_tmpTaskId,_tmpOrderIndex,_tmpKind,_tmpToolName,_tmpArgsTemplateJson,_tmpArgsTemplateHash,_tmpDependsOnJson,_tmpRiskTier,_tmpStatus,_tmpIdempotencyKey,_tmpIntentJson,_tmpEvidenceJson,_tmpErrorCode,_tmpAttemptCount,_tmpOutputValueId,_tmpUpdatedAt)
          _result.add(_item)
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override suspend fun getById(stepId: String): PlanStepEntity? {
    val _sql: String = "SELECT * FROM plan_steps WHERE id = ?"
    return performSuspending(__db, true, false) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        var _argIndex: Int = 1
        _stmt.bindText(_argIndex, stepId)
        val _columnIndexOfId: Int = getColumnIndexOrThrow(_stmt, "id")
        val _columnIndexOfTaskId: Int = getColumnIndexOrThrow(_stmt, "task_id")
        val _columnIndexOfOrderIndex: Int = getColumnIndexOrThrow(_stmt, "order_index")
        val _columnIndexOfKind: Int = getColumnIndexOrThrow(_stmt, "kind")
        val _columnIndexOfToolName: Int = getColumnIndexOrThrow(_stmt, "tool_name")
        val _columnIndexOfArgsTemplateJson: Int = getColumnIndexOrThrow(_stmt, "args_template_json")
        val _columnIndexOfArgsTemplateHash: Int = getColumnIndexOrThrow(_stmt, "args_template_hash")
        val _columnIndexOfDependsOnJson: Int = getColumnIndexOrThrow(_stmt, "depends_on_json")
        val _columnIndexOfRiskTier: Int = getColumnIndexOrThrow(_stmt, "risk_tier")
        val _columnIndexOfStatus: Int = getColumnIndexOrThrow(_stmt, "status")
        val _columnIndexOfIdempotencyKey: Int = getColumnIndexOrThrow(_stmt, "idempotency_key")
        val _columnIndexOfIntentJson: Int = getColumnIndexOrThrow(_stmt, "intent_json")
        val _columnIndexOfEvidenceJson: Int = getColumnIndexOrThrow(_stmt, "evidence_json")
        val _columnIndexOfErrorCode: Int = getColumnIndexOrThrow(_stmt, "error_code")
        val _columnIndexOfAttemptCount: Int = getColumnIndexOrThrow(_stmt, "attempt_count")
        val _columnIndexOfOutputValueId: Int = getColumnIndexOrThrow(_stmt, "output_value_id")
        val _columnIndexOfUpdatedAt: Int = getColumnIndexOrThrow(_stmt, "updated_at")
        val _result: PlanStepEntity?
        if (_stmt.step()) {
          val _tmpId: String
          _tmpId = _stmt.getText(_columnIndexOfId)
          val _tmpTaskId: String
          _tmpTaskId = _stmt.getText(_columnIndexOfTaskId)
          val _tmpOrderIndex: Int
          _tmpOrderIndex = _stmt.getLong(_columnIndexOfOrderIndex).toInt()
          val _tmpKind: String
          _tmpKind = _stmt.getText(_columnIndexOfKind)
          val _tmpToolName: String
          _tmpToolName = _stmt.getText(_columnIndexOfToolName)
          val _tmpArgsTemplateJson: String
          _tmpArgsTemplateJson = _stmt.getText(_columnIndexOfArgsTemplateJson)
          val _tmpArgsTemplateHash: String
          _tmpArgsTemplateHash = _stmt.getText(_columnIndexOfArgsTemplateHash)
          val _tmpDependsOnJson: String
          _tmpDependsOnJson = _stmt.getText(_columnIndexOfDependsOnJson)
          val _tmpRiskTier: String
          _tmpRiskTier = _stmt.getText(_columnIndexOfRiskTier)
          val _tmpStatus: String
          _tmpStatus = _stmt.getText(_columnIndexOfStatus)
          val _tmpIdempotencyKey: String
          _tmpIdempotencyKey = _stmt.getText(_columnIndexOfIdempotencyKey)
          val _tmpIntentJson: String?
          if (_stmt.isNull(_columnIndexOfIntentJson)) {
            _tmpIntentJson = null
          } else {
            _tmpIntentJson = _stmt.getText(_columnIndexOfIntentJson)
          }
          val _tmpEvidenceJson: String?
          if (_stmt.isNull(_columnIndexOfEvidenceJson)) {
            _tmpEvidenceJson = null
          } else {
            _tmpEvidenceJson = _stmt.getText(_columnIndexOfEvidenceJson)
          }
          val _tmpErrorCode: String?
          if (_stmt.isNull(_columnIndexOfErrorCode)) {
            _tmpErrorCode = null
          } else {
            _tmpErrorCode = _stmt.getText(_columnIndexOfErrorCode)
          }
          val _tmpAttemptCount: Int
          _tmpAttemptCount = _stmt.getLong(_columnIndexOfAttemptCount).toInt()
          val _tmpOutputValueId: String?
          if (_stmt.isNull(_columnIndexOfOutputValueId)) {
            _tmpOutputValueId = null
          } else {
            _tmpOutputValueId = _stmt.getText(_columnIndexOfOutputValueId)
          }
          val _tmpUpdatedAt: Long
          _tmpUpdatedAt = _stmt.getLong(_columnIndexOfUpdatedAt)
          _result =
              PlanStepEntity(_tmpId,_tmpTaskId,_tmpOrderIndex,_tmpKind,_tmpToolName,_tmpArgsTemplateJson,_tmpArgsTemplateHash,_tmpDependsOnJson,_tmpRiskTier,_tmpStatus,_tmpIdempotencyKey,_tmpIntentJson,_tmpEvidenceJson,_tmpErrorCode,_tmpAttemptCount,_tmpOutputValueId,_tmpUpdatedAt)
        } else {
          _result = null
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override suspend fun getNonTerminalSteps(): List<PlanStepEntity> {
    val _sql: String =
        "SELECT * FROM plan_steps WHERE status IN ('PENDING','RUNNING','AWAITING_APPROVAL','VERIFYING')"
    return performSuspending(__db, true, false) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        val _columnIndexOfId: Int = getColumnIndexOrThrow(_stmt, "id")
        val _columnIndexOfTaskId: Int = getColumnIndexOrThrow(_stmt, "task_id")
        val _columnIndexOfOrderIndex: Int = getColumnIndexOrThrow(_stmt, "order_index")
        val _columnIndexOfKind: Int = getColumnIndexOrThrow(_stmt, "kind")
        val _columnIndexOfToolName: Int = getColumnIndexOrThrow(_stmt, "tool_name")
        val _columnIndexOfArgsTemplateJson: Int = getColumnIndexOrThrow(_stmt, "args_template_json")
        val _columnIndexOfArgsTemplateHash: Int = getColumnIndexOrThrow(_stmt, "args_template_hash")
        val _columnIndexOfDependsOnJson: Int = getColumnIndexOrThrow(_stmt, "depends_on_json")
        val _columnIndexOfRiskTier: Int = getColumnIndexOrThrow(_stmt, "risk_tier")
        val _columnIndexOfStatus: Int = getColumnIndexOrThrow(_stmt, "status")
        val _columnIndexOfIdempotencyKey: Int = getColumnIndexOrThrow(_stmt, "idempotency_key")
        val _columnIndexOfIntentJson: Int = getColumnIndexOrThrow(_stmt, "intent_json")
        val _columnIndexOfEvidenceJson: Int = getColumnIndexOrThrow(_stmt, "evidence_json")
        val _columnIndexOfErrorCode: Int = getColumnIndexOrThrow(_stmt, "error_code")
        val _columnIndexOfAttemptCount: Int = getColumnIndexOrThrow(_stmt, "attempt_count")
        val _columnIndexOfOutputValueId: Int = getColumnIndexOrThrow(_stmt, "output_value_id")
        val _columnIndexOfUpdatedAt: Int = getColumnIndexOrThrow(_stmt, "updated_at")
        val _result: MutableList<PlanStepEntity> = mutableListOf()
        while (_stmt.step()) {
          val _item: PlanStepEntity
          val _tmpId: String
          _tmpId = _stmt.getText(_columnIndexOfId)
          val _tmpTaskId: String
          _tmpTaskId = _stmt.getText(_columnIndexOfTaskId)
          val _tmpOrderIndex: Int
          _tmpOrderIndex = _stmt.getLong(_columnIndexOfOrderIndex).toInt()
          val _tmpKind: String
          _tmpKind = _stmt.getText(_columnIndexOfKind)
          val _tmpToolName: String
          _tmpToolName = _stmt.getText(_columnIndexOfToolName)
          val _tmpArgsTemplateJson: String
          _tmpArgsTemplateJson = _stmt.getText(_columnIndexOfArgsTemplateJson)
          val _tmpArgsTemplateHash: String
          _tmpArgsTemplateHash = _stmt.getText(_columnIndexOfArgsTemplateHash)
          val _tmpDependsOnJson: String
          _tmpDependsOnJson = _stmt.getText(_columnIndexOfDependsOnJson)
          val _tmpRiskTier: String
          _tmpRiskTier = _stmt.getText(_columnIndexOfRiskTier)
          val _tmpStatus: String
          _tmpStatus = _stmt.getText(_columnIndexOfStatus)
          val _tmpIdempotencyKey: String
          _tmpIdempotencyKey = _stmt.getText(_columnIndexOfIdempotencyKey)
          val _tmpIntentJson: String?
          if (_stmt.isNull(_columnIndexOfIntentJson)) {
            _tmpIntentJson = null
          } else {
            _tmpIntentJson = _stmt.getText(_columnIndexOfIntentJson)
          }
          val _tmpEvidenceJson: String?
          if (_stmt.isNull(_columnIndexOfEvidenceJson)) {
            _tmpEvidenceJson = null
          } else {
            _tmpEvidenceJson = _stmt.getText(_columnIndexOfEvidenceJson)
          }
          val _tmpErrorCode: String?
          if (_stmt.isNull(_columnIndexOfErrorCode)) {
            _tmpErrorCode = null
          } else {
            _tmpErrorCode = _stmt.getText(_columnIndexOfErrorCode)
          }
          val _tmpAttemptCount: Int
          _tmpAttemptCount = _stmt.getLong(_columnIndexOfAttemptCount).toInt()
          val _tmpOutputValueId: String?
          if (_stmt.isNull(_columnIndexOfOutputValueId)) {
            _tmpOutputValueId = null
          } else {
            _tmpOutputValueId = _stmt.getText(_columnIndexOfOutputValueId)
          }
          val _tmpUpdatedAt: Long
          _tmpUpdatedAt = _stmt.getLong(_columnIndexOfUpdatedAt)
          _item =
              PlanStepEntity(_tmpId,_tmpTaskId,_tmpOrderIndex,_tmpKind,_tmpToolName,_tmpArgsTemplateJson,_tmpArgsTemplateHash,_tmpDependsOnJson,_tmpRiskTier,_tmpStatus,_tmpIdempotencyKey,_tmpIntentJson,_tmpEvidenceJson,_tmpErrorCode,_tmpAttemptCount,_tmpOutputValueId,_tmpUpdatedAt)
          _result.add(_item)
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override suspend fun markRunning(
    stepId: String,
    intentJson: String,
    updatedAt: Long,
  ) {
    val _sql: String =
        "UPDATE plan_steps SET status = 'RUNNING', attempt_count = attempt_count + 1, intent_json = ?, updated_at = ? WHERE id = ?"
    return performSuspending(__db, false, true) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        var _argIndex: Int = 1
        _stmt.bindText(_argIndex, intentJson)
        _argIndex = 2
        _stmt.bindLong(_argIndex, updatedAt)
        _argIndex = 3
        _stmt.bindText(_argIndex, stepId)
        _stmt.step()
      } finally {
        _stmt.close()
      }
    }
  }

  public override suspend fun markVerifying(
    stepId: String,
    outputValueId: String?,
    updatedAt: Long,
  ) {
    val _sql: String =
        "UPDATE plan_steps SET status = 'VERIFYING', output_value_id = ?, updated_at = ? WHERE id = ?"
    return performSuspending(__db, false, true) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        var _argIndex: Int = 1
        if (outputValueId == null) {
          _stmt.bindNull(_argIndex)
        } else {
          _stmt.bindText(_argIndex, outputValueId)
        }
        _argIndex = 2
        _stmt.bindLong(_argIndex, updatedAt)
        _argIndex = 3
        _stmt.bindText(_argIndex, stepId)
        _stmt.step()
      } finally {
        _stmt.close()
      }
    }
  }

  public override suspend fun markCompleted(
    stepId: String,
    evidenceJson: String,
    updatedAt: Long,
  ) {
    val _sql: String =
        "UPDATE plan_steps SET status = 'COMPLETED', evidence_json = ?, updated_at = ? WHERE id = ?"
    return performSuspending(__db, false, true) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        var _argIndex: Int = 1
        _stmt.bindText(_argIndex, evidenceJson)
        _argIndex = 2
        _stmt.bindLong(_argIndex, updatedAt)
        _argIndex = 3
        _stmt.bindText(_argIndex, stepId)
        _stmt.step()
      } finally {
        _stmt.close()
      }
    }
  }

  public override suspend fun updateStatus(
    stepId: String,
    status: String,
    errorCode: String?,
    updatedAt: Long,
  ) {
    val _sql: String =
        "UPDATE plan_steps SET status = ?, error_code = ?, updated_at = ? WHERE id = ?"
    return performSuspending(__db, false, true) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        var _argIndex: Int = 1
        _stmt.bindText(_argIndex, status)
        _argIndex = 2
        if (errorCode == null) {
          _stmt.bindNull(_argIndex)
        } else {
          _stmt.bindText(_argIndex, errorCode)
        }
        _argIndex = 3
        _stmt.bindLong(_argIndex, updatedAt)
        _argIndex = 4
        _stmt.bindText(_argIndex, stepId)
        _stmt.step()
      } finally {
        _stmt.close()
      }
    }
  }

  public override suspend fun cancelAllOpen(updatedAt: Long) {
    val _sql: String =
        "UPDATE plan_steps SET status = 'CANCELLED', updated_at = ? WHERE status IN ('PENDING','RUNNING','AWAITING_APPROVAL','VERIFYING')"
    return performSuspending(__db, false, true) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        var _argIndex: Int = 1
        _stmt.bindLong(_argIndex, updatedAt)
        _stmt.step()
      } finally {
        _stmt.close()
      }
    }
  }

  public companion object {
    public fun getRequiredConverters(): List<KClass<*>> = emptyList()
  }
}
