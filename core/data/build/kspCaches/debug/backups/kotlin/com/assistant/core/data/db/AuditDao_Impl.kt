package com.assistant.core.`data`.db

import androidx.room.EntityInsertAdapter
import androidx.room.RoomDatabase
import androidx.room.coroutines.createFlow
import androidx.room.util.getColumnIndexOrThrow
import androidx.room.util.performSuspending
import androidx.sqlite.SQLiteStatement
import javax.`annotation`.processing.Generated
import kotlin.ByteArray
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
public class AuditDao_Impl(
  __db: RoomDatabase,
) : AuditDao {
  private val __db: RoomDatabase

  private val __insertAdapterOfAuditLogEntity: EntityInsertAdapter<AuditLogEntity>

  private val __insertAdapterOfAuditCheckpointEntity: EntityInsertAdapter<AuditCheckpointEntity>
  init {
    this.__db = __db
    this.__insertAdapterOfAuditLogEntity = object : EntityInsertAdapter<AuditLogEntity>() {
      protected override fun createQuery(): String =
          "INSERT OR ABORT INTO `audit_logs` (`seq`,`ts`,`task_id`,`step_id`,`action_type`,`tool_name`,`args_redacted_json`,`result_summary`,`approval_state`,`prev_hash`,`entry_hash`) VALUES (nullif(?, 0),?,?,?,?,?,?,?,?,?,?)"

      protected override fun bind(statement: SQLiteStatement, entity: AuditLogEntity) {
        statement.bindLong(1, entity.seq)
        statement.bindLong(2, entity.ts)
        val _tmpTaskId: String? = entity.taskId
        if (_tmpTaskId == null) {
          statement.bindNull(3)
        } else {
          statement.bindText(3, _tmpTaskId)
        }
        val _tmpStepId: String? = entity.stepId
        if (_tmpStepId == null) {
          statement.bindNull(4)
        } else {
          statement.bindText(4, _tmpStepId)
        }
        statement.bindText(5, entity.actionType)
        val _tmpToolName: String? = entity.toolName
        if (_tmpToolName == null) {
          statement.bindNull(6)
        } else {
          statement.bindText(6, _tmpToolName)
        }
        val _tmpArgsRedactedJson: String? = entity.argsRedactedJson
        if (_tmpArgsRedactedJson == null) {
          statement.bindNull(7)
        } else {
          statement.bindText(7, _tmpArgsRedactedJson)
        }
        val _tmpResultSummary: String? = entity.resultSummary
        if (_tmpResultSummary == null) {
          statement.bindNull(8)
        } else {
          statement.bindText(8, _tmpResultSummary)
        }
        val _tmpApprovalState: String? = entity.approvalState
        if (_tmpApprovalState == null) {
          statement.bindNull(9)
        } else {
          statement.bindText(9, _tmpApprovalState)
        }
        statement.bindBlob(10, entity.prevHash)
        statement.bindBlob(11, entity.entryHash)
      }
    }
    this.__insertAdapterOfAuditCheckpointEntity = object :
        EntityInsertAdapter<AuditCheckpointEntity>() {
      protected override fun createQuery(): String =
          "INSERT OR REPLACE INTO `audit_checkpoints` (`seq`,`entry_hash`,`mac`,`ts`) VALUES (?,?,?,?)"

      protected override fun bind(statement: SQLiteStatement, entity: AuditCheckpointEntity) {
        statement.bindLong(1, entity.seq)
        statement.bindBlob(2, entity.entryHash)
        statement.bindBlob(3, entity.mac)
        statement.bindLong(4, entity.ts)
      }
    }
  }

  public override suspend fun insert(entry: AuditLogEntity): Long = performSuspending(__db, false,
      true) { _connection ->
    val _result: Long = __insertAdapterOfAuditLogEntity.insertAndReturnId(_connection, entry)
    _result
  }

  public override suspend fun insertCheckpoint(checkpoint: AuditCheckpointEntity): Unit =
      performSuspending(__db, false, true) { _connection ->
    __insertAdapterOfAuditCheckpointEntity.insert(_connection, checkpoint)
  }

  public override suspend fun getLastEntry(): AuditLogEntity? {
    val _sql: String = "SELECT * FROM audit_logs ORDER BY seq DESC LIMIT 1"
    return performSuspending(__db, true, false) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        val _columnIndexOfSeq: Int = getColumnIndexOrThrow(_stmt, "seq")
        val _columnIndexOfTs: Int = getColumnIndexOrThrow(_stmt, "ts")
        val _columnIndexOfTaskId: Int = getColumnIndexOrThrow(_stmt, "task_id")
        val _columnIndexOfStepId: Int = getColumnIndexOrThrow(_stmt, "step_id")
        val _columnIndexOfActionType: Int = getColumnIndexOrThrow(_stmt, "action_type")
        val _columnIndexOfToolName: Int = getColumnIndexOrThrow(_stmt, "tool_name")
        val _columnIndexOfArgsRedactedJson: Int = getColumnIndexOrThrow(_stmt, "args_redacted_json")
        val _columnIndexOfResultSummary: Int = getColumnIndexOrThrow(_stmt, "result_summary")
        val _columnIndexOfApprovalState: Int = getColumnIndexOrThrow(_stmt, "approval_state")
        val _columnIndexOfPrevHash: Int = getColumnIndexOrThrow(_stmt, "prev_hash")
        val _columnIndexOfEntryHash: Int = getColumnIndexOrThrow(_stmt, "entry_hash")
        val _result: AuditLogEntity?
        if (_stmt.step()) {
          val _tmpSeq: Long
          _tmpSeq = _stmt.getLong(_columnIndexOfSeq)
          val _tmpTs: Long
          _tmpTs = _stmt.getLong(_columnIndexOfTs)
          val _tmpTaskId: String?
          if (_stmt.isNull(_columnIndexOfTaskId)) {
            _tmpTaskId = null
          } else {
            _tmpTaskId = _stmt.getText(_columnIndexOfTaskId)
          }
          val _tmpStepId: String?
          if (_stmt.isNull(_columnIndexOfStepId)) {
            _tmpStepId = null
          } else {
            _tmpStepId = _stmt.getText(_columnIndexOfStepId)
          }
          val _tmpActionType: String
          _tmpActionType = _stmt.getText(_columnIndexOfActionType)
          val _tmpToolName: String?
          if (_stmt.isNull(_columnIndexOfToolName)) {
            _tmpToolName = null
          } else {
            _tmpToolName = _stmt.getText(_columnIndexOfToolName)
          }
          val _tmpArgsRedactedJson: String?
          if (_stmt.isNull(_columnIndexOfArgsRedactedJson)) {
            _tmpArgsRedactedJson = null
          } else {
            _tmpArgsRedactedJson = _stmt.getText(_columnIndexOfArgsRedactedJson)
          }
          val _tmpResultSummary: String?
          if (_stmt.isNull(_columnIndexOfResultSummary)) {
            _tmpResultSummary = null
          } else {
            _tmpResultSummary = _stmt.getText(_columnIndexOfResultSummary)
          }
          val _tmpApprovalState: String?
          if (_stmt.isNull(_columnIndexOfApprovalState)) {
            _tmpApprovalState = null
          } else {
            _tmpApprovalState = _stmt.getText(_columnIndexOfApprovalState)
          }
          val _tmpPrevHash: ByteArray
          _tmpPrevHash = _stmt.getBlob(_columnIndexOfPrevHash)
          val _tmpEntryHash: ByteArray
          _tmpEntryHash = _stmt.getBlob(_columnIndexOfEntryHash)
          _result =
              AuditLogEntity(_tmpSeq,_tmpTs,_tmpTaskId,_tmpStepId,_tmpActionType,_tmpToolName,_tmpArgsRedactedJson,_tmpResultSummary,_tmpApprovalState,_tmpPrevHash,_tmpEntryHash)
        } else {
          _result = null
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override suspend fun getAllAsc(): List<AuditLogEntity> {
    val _sql: String = "SELECT * FROM audit_logs ORDER BY seq ASC"
    return performSuspending(__db, true, false) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        val _columnIndexOfSeq: Int = getColumnIndexOrThrow(_stmt, "seq")
        val _columnIndexOfTs: Int = getColumnIndexOrThrow(_stmt, "ts")
        val _columnIndexOfTaskId: Int = getColumnIndexOrThrow(_stmt, "task_id")
        val _columnIndexOfStepId: Int = getColumnIndexOrThrow(_stmt, "step_id")
        val _columnIndexOfActionType: Int = getColumnIndexOrThrow(_stmt, "action_type")
        val _columnIndexOfToolName: Int = getColumnIndexOrThrow(_stmt, "tool_name")
        val _columnIndexOfArgsRedactedJson: Int = getColumnIndexOrThrow(_stmt, "args_redacted_json")
        val _columnIndexOfResultSummary: Int = getColumnIndexOrThrow(_stmt, "result_summary")
        val _columnIndexOfApprovalState: Int = getColumnIndexOrThrow(_stmt, "approval_state")
        val _columnIndexOfPrevHash: Int = getColumnIndexOrThrow(_stmt, "prev_hash")
        val _columnIndexOfEntryHash: Int = getColumnIndexOrThrow(_stmt, "entry_hash")
        val _result: MutableList<AuditLogEntity> = mutableListOf()
        while (_stmt.step()) {
          val _item: AuditLogEntity
          val _tmpSeq: Long
          _tmpSeq = _stmt.getLong(_columnIndexOfSeq)
          val _tmpTs: Long
          _tmpTs = _stmt.getLong(_columnIndexOfTs)
          val _tmpTaskId: String?
          if (_stmt.isNull(_columnIndexOfTaskId)) {
            _tmpTaskId = null
          } else {
            _tmpTaskId = _stmt.getText(_columnIndexOfTaskId)
          }
          val _tmpStepId: String?
          if (_stmt.isNull(_columnIndexOfStepId)) {
            _tmpStepId = null
          } else {
            _tmpStepId = _stmt.getText(_columnIndexOfStepId)
          }
          val _tmpActionType: String
          _tmpActionType = _stmt.getText(_columnIndexOfActionType)
          val _tmpToolName: String?
          if (_stmt.isNull(_columnIndexOfToolName)) {
            _tmpToolName = null
          } else {
            _tmpToolName = _stmt.getText(_columnIndexOfToolName)
          }
          val _tmpArgsRedactedJson: String?
          if (_stmt.isNull(_columnIndexOfArgsRedactedJson)) {
            _tmpArgsRedactedJson = null
          } else {
            _tmpArgsRedactedJson = _stmt.getText(_columnIndexOfArgsRedactedJson)
          }
          val _tmpResultSummary: String?
          if (_stmt.isNull(_columnIndexOfResultSummary)) {
            _tmpResultSummary = null
          } else {
            _tmpResultSummary = _stmt.getText(_columnIndexOfResultSummary)
          }
          val _tmpApprovalState: String?
          if (_stmt.isNull(_columnIndexOfApprovalState)) {
            _tmpApprovalState = null
          } else {
            _tmpApprovalState = _stmt.getText(_columnIndexOfApprovalState)
          }
          val _tmpPrevHash: ByteArray
          _tmpPrevHash = _stmt.getBlob(_columnIndexOfPrevHash)
          val _tmpEntryHash: ByteArray
          _tmpEntryHash = _stmt.getBlob(_columnIndexOfEntryHash)
          _item =
              AuditLogEntity(_tmpSeq,_tmpTs,_tmpTaskId,_tmpStepId,_tmpActionType,_tmpToolName,_tmpArgsRedactedJson,_tmpResultSummary,_tmpApprovalState,_tmpPrevHash,_tmpEntryHash)
          _result.add(_item)
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override fun observeRecent(limit: Int): Flow<List<AuditLogEntity>> {
    val _sql: String = "SELECT * FROM audit_logs ORDER BY seq DESC LIMIT ?"
    return createFlow(__db, false, arrayOf("audit_logs")) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        var _argIndex: Int = 1
        _stmt.bindLong(_argIndex, limit.toLong())
        val _columnIndexOfSeq: Int = getColumnIndexOrThrow(_stmt, "seq")
        val _columnIndexOfTs: Int = getColumnIndexOrThrow(_stmt, "ts")
        val _columnIndexOfTaskId: Int = getColumnIndexOrThrow(_stmt, "task_id")
        val _columnIndexOfStepId: Int = getColumnIndexOrThrow(_stmt, "step_id")
        val _columnIndexOfActionType: Int = getColumnIndexOrThrow(_stmt, "action_type")
        val _columnIndexOfToolName: Int = getColumnIndexOrThrow(_stmt, "tool_name")
        val _columnIndexOfArgsRedactedJson: Int = getColumnIndexOrThrow(_stmt, "args_redacted_json")
        val _columnIndexOfResultSummary: Int = getColumnIndexOrThrow(_stmt, "result_summary")
        val _columnIndexOfApprovalState: Int = getColumnIndexOrThrow(_stmt, "approval_state")
        val _columnIndexOfPrevHash: Int = getColumnIndexOrThrow(_stmt, "prev_hash")
        val _columnIndexOfEntryHash: Int = getColumnIndexOrThrow(_stmt, "entry_hash")
        val _result: MutableList<AuditLogEntity> = mutableListOf()
        while (_stmt.step()) {
          val _item: AuditLogEntity
          val _tmpSeq: Long
          _tmpSeq = _stmt.getLong(_columnIndexOfSeq)
          val _tmpTs: Long
          _tmpTs = _stmt.getLong(_columnIndexOfTs)
          val _tmpTaskId: String?
          if (_stmt.isNull(_columnIndexOfTaskId)) {
            _tmpTaskId = null
          } else {
            _tmpTaskId = _stmt.getText(_columnIndexOfTaskId)
          }
          val _tmpStepId: String?
          if (_stmt.isNull(_columnIndexOfStepId)) {
            _tmpStepId = null
          } else {
            _tmpStepId = _stmt.getText(_columnIndexOfStepId)
          }
          val _tmpActionType: String
          _tmpActionType = _stmt.getText(_columnIndexOfActionType)
          val _tmpToolName: String?
          if (_stmt.isNull(_columnIndexOfToolName)) {
            _tmpToolName = null
          } else {
            _tmpToolName = _stmt.getText(_columnIndexOfToolName)
          }
          val _tmpArgsRedactedJson: String?
          if (_stmt.isNull(_columnIndexOfArgsRedactedJson)) {
            _tmpArgsRedactedJson = null
          } else {
            _tmpArgsRedactedJson = _stmt.getText(_columnIndexOfArgsRedactedJson)
          }
          val _tmpResultSummary: String?
          if (_stmt.isNull(_columnIndexOfResultSummary)) {
            _tmpResultSummary = null
          } else {
            _tmpResultSummary = _stmt.getText(_columnIndexOfResultSummary)
          }
          val _tmpApprovalState: String?
          if (_stmt.isNull(_columnIndexOfApprovalState)) {
            _tmpApprovalState = null
          } else {
            _tmpApprovalState = _stmt.getText(_columnIndexOfApprovalState)
          }
          val _tmpPrevHash: ByteArray
          _tmpPrevHash = _stmt.getBlob(_columnIndexOfPrevHash)
          val _tmpEntryHash: ByteArray
          _tmpEntryHash = _stmt.getBlob(_columnIndexOfEntryHash)
          _item =
              AuditLogEntity(_tmpSeq,_tmpTs,_tmpTaskId,_tmpStepId,_tmpActionType,_tmpToolName,_tmpArgsRedactedJson,_tmpResultSummary,_tmpApprovalState,_tmpPrevHash,_tmpEntryHash)
          _result.add(_item)
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override suspend fun getCheckpointsAsc(): List<AuditCheckpointEntity> {
    val _sql: String = "SELECT * FROM audit_checkpoints ORDER BY seq ASC"
    return performSuspending(__db, true, false) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        val _columnIndexOfSeq: Int = getColumnIndexOrThrow(_stmt, "seq")
        val _columnIndexOfEntryHash: Int = getColumnIndexOrThrow(_stmt, "entry_hash")
        val _columnIndexOfMac: Int = getColumnIndexOrThrow(_stmt, "mac")
        val _columnIndexOfTs: Int = getColumnIndexOrThrow(_stmt, "ts")
        val _result: MutableList<AuditCheckpointEntity> = mutableListOf()
        while (_stmt.step()) {
          val _item: AuditCheckpointEntity
          val _tmpSeq: Long
          _tmpSeq = _stmt.getLong(_columnIndexOfSeq)
          val _tmpEntryHash: ByteArray
          _tmpEntryHash = _stmt.getBlob(_columnIndexOfEntryHash)
          val _tmpMac: ByteArray
          _tmpMac = _stmt.getBlob(_columnIndexOfMac)
          val _tmpTs: Long
          _tmpTs = _stmt.getLong(_columnIndexOfTs)
          _item = AuditCheckpointEntity(_tmpSeq,_tmpEntryHash,_tmpMac,_tmpTs)
          _result.add(_item)
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override suspend fun getLatestCheckpoint(): AuditCheckpointEntity? {
    val _sql: String = "SELECT * FROM audit_checkpoints ORDER BY seq DESC LIMIT 1"
    return performSuspending(__db, true, false) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        val _columnIndexOfSeq: Int = getColumnIndexOrThrow(_stmt, "seq")
        val _columnIndexOfEntryHash: Int = getColumnIndexOrThrow(_stmt, "entry_hash")
        val _columnIndexOfMac: Int = getColumnIndexOrThrow(_stmt, "mac")
        val _columnIndexOfTs: Int = getColumnIndexOrThrow(_stmt, "ts")
        val _result: AuditCheckpointEntity?
        if (_stmt.step()) {
          val _tmpSeq: Long
          _tmpSeq = _stmt.getLong(_columnIndexOfSeq)
          val _tmpEntryHash: ByteArray
          _tmpEntryHash = _stmt.getBlob(_columnIndexOfEntryHash)
          val _tmpMac: ByteArray
          _tmpMac = _stmt.getBlob(_columnIndexOfMac)
          val _tmpTs: Long
          _tmpTs = _stmt.getLong(_columnIndexOfTs)
          _result = AuditCheckpointEntity(_tmpSeq,_tmpEntryHash,_tmpMac,_tmpTs)
        } else {
          _result = null
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public companion object {
    public fun getRequiredConverters(): List<KClass<*>> = emptyList()
  }
}
