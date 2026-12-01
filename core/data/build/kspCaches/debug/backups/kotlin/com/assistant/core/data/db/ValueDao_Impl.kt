package com.assistant.core.`data`.db

import androidx.room.EntityInsertAdapter
import androidx.room.RoomDatabase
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

@Generated(value = ["androidx.room.RoomProcessor"])
@Suppress(names = ["UNCHECKED_CAST", "DEPRECATION", "REDUNDANT_PROJECTION", "REMOVAL"])
public class ValueDao_Impl(
  __db: RoomDatabase,
) : ValueDao {
  private val __db: RoomDatabase

  private val __insertAdapterOfStepValueEntity: EntityInsertAdapter<StepValueEntity>
  init {
    this.__db = __db
    this.__insertAdapterOfStepValueEntity = object : EntityInsertAdapter<StepValueEntity>() {
      protected override fun createQuery(): String =
          "INSERT OR REPLACE INTO `step_values` (`id`,`task_id`,`step_id`,`type`,`json`,`blob_path`,`trust`,`sensitivity`,`sources_json`,`expires_at`) VALUES (?,?,?,?,?,?,?,?,?,?)"

      protected override fun bind(statement: SQLiteStatement, entity: StepValueEntity) {
        statement.bindText(1, entity.id)
        statement.bindText(2, entity.taskId)
        statement.bindText(3, entity.stepId)
        statement.bindText(4, entity.type)
        val _tmpJson: String? = entity.json
        if (_tmpJson == null) {
          statement.bindNull(5)
        } else {
          statement.bindText(5, _tmpJson)
        }
        val _tmpBlobPath: String? = entity.blobPath
        if (_tmpBlobPath == null) {
          statement.bindNull(6)
        } else {
          statement.bindText(6, _tmpBlobPath)
        }
        statement.bindText(7, entity.trust)
        statement.bindText(8, entity.sensitivity)
        statement.bindText(9, entity.sourcesJson)
        val _tmpExpiresAt: Long? = entity.expiresAt
        if (_tmpExpiresAt == null) {
          statement.bindNull(10)
        } else {
          statement.bindLong(10, _tmpExpiresAt)
        }
      }
    }
  }

  public override suspend fun insert(`value`: StepValueEntity): Unit = performSuspending(__db,
      false, true) { _connection ->
    __insertAdapterOfStepValueEntity.insert(_connection, value)
  }

  public override suspend fun getById(id: String): StepValueEntity? {
    val _sql: String = "SELECT * FROM step_values WHERE id = ?"
    return performSuspending(__db, true, false) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        var _argIndex: Int = 1
        _stmt.bindText(_argIndex, id)
        val _columnIndexOfId: Int = getColumnIndexOrThrow(_stmt, "id")
        val _columnIndexOfTaskId: Int = getColumnIndexOrThrow(_stmt, "task_id")
        val _columnIndexOfStepId: Int = getColumnIndexOrThrow(_stmt, "step_id")
        val _columnIndexOfType: Int = getColumnIndexOrThrow(_stmt, "type")
        val _columnIndexOfJson: Int = getColumnIndexOrThrow(_stmt, "json")
        val _columnIndexOfBlobPath: Int = getColumnIndexOrThrow(_stmt, "blob_path")
        val _columnIndexOfTrust: Int = getColumnIndexOrThrow(_stmt, "trust")
        val _columnIndexOfSensitivity: Int = getColumnIndexOrThrow(_stmt, "sensitivity")
        val _columnIndexOfSourcesJson: Int = getColumnIndexOrThrow(_stmt, "sources_json")
        val _columnIndexOfExpiresAt: Int = getColumnIndexOrThrow(_stmt, "expires_at")
        val _result: StepValueEntity?
        if (_stmt.step()) {
          val _tmpId: String
          _tmpId = _stmt.getText(_columnIndexOfId)
          val _tmpTaskId: String
          _tmpTaskId = _stmt.getText(_columnIndexOfTaskId)
          val _tmpStepId: String
          _tmpStepId = _stmt.getText(_columnIndexOfStepId)
          val _tmpType: String
          _tmpType = _stmt.getText(_columnIndexOfType)
          val _tmpJson: String?
          if (_stmt.isNull(_columnIndexOfJson)) {
            _tmpJson = null
          } else {
            _tmpJson = _stmt.getText(_columnIndexOfJson)
          }
          val _tmpBlobPath: String?
          if (_stmt.isNull(_columnIndexOfBlobPath)) {
            _tmpBlobPath = null
          } else {
            _tmpBlobPath = _stmt.getText(_columnIndexOfBlobPath)
          }
          val _tmpTrust: String
          _tmpTrust = _stmt.getText(_columnIndexOfTrust)
          val _tmpSensitivity: String
          _tmpSensitivity = _stmt.getText(_columnIndexOfSensitivity)
          val _tmpSourcesJson: String
          _tmpSourcesJson = _stmt.getText(_columnIndexOfSourcesJson)
          val _tmpExpiresAt: Long?
          if (_stmt.isNull(_columnIndexOfExpiresAt)) {
            _tmpExpiresAt = null
          } else {
            _tmpExpiresAt = _stmt.getLong(_columnIndexOfExpiresAt)
          }
          _result =
              StepValueEntity(_tmpId,_tmpTaskId,_tmpStepId,_tmpType,_tmpJson,_tmpBlobPath,_tmpTrust,_tmpSensitivity,_tmpSourcesJson,_tmpExpiresAt)
        } else {
          _result = null
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override suspend fun getByTask(taskId: String): List<StepValueEntity> {
    val _sql: String = "SELECT * FROM step_values WHERE task_id = ?"
    return performSuspending(__db, true, false) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        var _argIndex: Int = 1
        _stmt.bindText(_argIndex, taskId)
        val _columnIndexOfId: Int = getColumnIndexOrThrow(_stmt, "id")
        val _columnIndexOfTaskId: Int = getColumnIndexOrThrow(_stmt, "task_id")
        val _columnIndexOfStepId: Int = getColumnIndexOrThrow(_stmt, "step_id")
        val _columnIndexOfType: Int = getColumnIndexOrThrow(_stmt, "type")
        val _columnIndexOfJson: Int = getColumnIndexOrThrow(_stmt, "json")
        val _columnIndexOfBlobPath: Int = getColumnIndexOrThrow(_stmt, "blob_path")
        val _columnIndexOfTrust: Int = getColumnIndexOrThrow(_stmt, "trust")
        val _columnIndexOfSensitivity: Int = getColumnIndexOrThrow(_stmt, "sensitivity")
        val _columnIndexOfSourcesJson: Int = getColumnIndexOrThrow(_stmt, "sources_json")
        val _columnIndexOfExpiresAt: Int = getColumnIndexOrThrow(_stmt, "expires_at")
        val _result: MutableList<StepValueEntity> = mutableListOf()
        while (_stmt.step()) {
          val _item: StepValueEntity
          val _tmpId: String
          _tmpId = _stmt.getText(_columnIndexOfId)
          val _tmpTaskId: String
          _tmpTaskId = _stmt.getText(_columnIndexOfTaskId)
          val _tmpStepId: String
          _tmpStepId = _stmt.getText(_columnIndexOfStepId)
          val _tmpType: String
          _tmpType = _stmt.getText(_columnIndexOfType)
          val _tmpJson: String?
          if (_stmt.isNull(_columnIndexOfJson)) {
            _tmpJson = null
          } else {
            _tmpJson = _stmt.getText(_columnIndexOfJson)
          }
          val _tmpBlobPath: String?
          if (_stmt.isNull(_columnIndexOfBlobPath)) {
            _tmpBlobPath = null
          } else {
            _tmpBlobPath = _stmt.getText(_columnIndexOfBlobPath)
          }
          val _tmpTrust: String
          _tmpTrust = _stmt.getText(_columnIndexOfTrust)
          val _tmpSensitivity: String
          _tmpSensitivity = _stmt.getText(_columnIndexOfSensitivity)
          val _tmpSourcesJson: String
          _tmpSourcesJson = _stmt.getText(_columnIndexOfSourcesJson)
          val _tmpExpiresAt: Long?
          if (_stmt.isNull(_columnIndexOfExpiresAt)) {
            _tmpExpiresAt = null
          } else {
            _tmpExpiresAt = _stmt.getLong(_columnIndexOfExpiresAt)
          }
          _item =
              StepValueEntity(_tmpId,_tmpTaskId,_tmpStepId,_tmpType,_tmpJson,_tmpBlobPath,_tmpTrust,_tmpSensitivity,_tmpSourcesJson,_tmpExpiresAt)
          _result.add(_item)
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override suspend fun purgeExpired(nowMs: Long) {
    val _sql: String = "DELETE FROM step_values WHERE expires_at IS NOT NULL AND expires_at < ?"
    return performSuspending(__db, false, true) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        var _argIndex: Int = 1
        _stmt.bindLong(_argIndex, nowMs)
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
