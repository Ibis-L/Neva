package com.assistant.core.`data`.db

import androidx.room.EntityInsertAdapter
import androidx.room.RoomDatabase
import androidx.room.coroutines.createFlow
import androidx.room.util.getColumnIndexOrThrow
import androidx.room.util.performSuspending
import androidx.sqlite.SQLiteStatement
import javax.`annotation`.processing.Generated
import kotlin.Boolean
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
public class ApprovalDao_Impl(
  __db: RoomDatabase,
) : ApprovalDao {
  private val __db: RoomDatabase

  private val __insertAdapterOfApprovalEntity: EntityInsertAdapter<ApprovalEntity>
  init {
    this.__db = __db
    this.__insertAdapterOfApprovalEntity = object : EntityInsertAdapter<ApprovalEntity>() {
      protected override fun createQuery(): String =
          "INSERT OR REPLACE INTO `approvals` (`id`,`step_id`,`task_id`,`args_hash`,`args_preview_json`,`reason`,`requires_reauth`,`expires_at`,`state`,`mac`,`notification_id`) VALUES (?,?,?,?,?,?,?,?,?,?,?)"

      protected override fun bind(statement: SQLiteStatement, entity: ApprovalEntity) {
        statement.bindText(1, entity.id)
        statement.bindText(2, entity.stepId)
        statement.bindText(3, entity.taskId)
        statement.bindText(4, entity.argsHash)
        statement.bindText(5, entity.argsPreviewJson)
        statement.bindText(6, entity.reason)
        val _tmp: Int = if (entity.requiresReauth) 1 else 0
        statement.bindLong(7, _tmp.toLong())
        statement.bindLong(8, entity.expiresAt)
        statement.bindText(9, entity.state)
        statement.bindBlob(10, entity.mac)
        val _tmpNotificationId: Int? = entity.notificationId
        if (_tmpNotificationId == null) {
          statement.bindNull(11)
        } else {
          statement.bindLong(11, _tmpNotificationId.toLong())
        }
      }
    }
  }

  public override suspend fun insert(approval: ApprovalEntity): Unit = performSuspending(__db,
      false, true) { _connection ->
    __insertAdapterOfApprovalEntity.insert(_connection, approval)
  }

  public override suspend fun getById(id: String): ApprovalEntity? {
    val _sql: String = "SELECT * FROM approvals WHERE id = ?"
    return performSuspending(__db, true, false) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        var _argIndex: Int = 1
        _stmt.bindText(_argIndex, id)
        val _columnIndexOfId: Int = getColumnIndexOrThrow(_stmt, "id")
        val _columnIndexOfStepId: Int = getColumnIndexOrThrow(_stmt, "step_id")
        val _columnIndexOfTaskId: Int = getColumnIndexOrThrow(_stmt, "task_id")
        val _columnIndexOfArgsHash: Int = getColumnIndexOrThrow(_stmt, "args_hash")
        val _columnIndexOfArgsPreviewJson: Int = getColumnIndexOrThrow(_stmt, "args_preview_json")
        val _columnIndexOfReason: Int = getColumnIndexOrThrow(_stmt, "reason")
        val _columnIndexOfRequiresReauth: Int = getColumnIndexOrThrow(_stmt, "requires_reauth")
        val _columnIndexOfExpiresAt: Int = getColumnIndexOrThrow(_stmt, "expires_at")
        val _columnIndexOfState: Int = getColumnIndexOrThrow(_stmt, "state")
        val _columnIndexOfMac: Int = getColumnIndexOrThrow(_stmt, "mac")
        val _columnIndexOfNotificationId: Int = getColumnIndexOrThrow(_stmt, "notification_id")
        val _result: ApprovalEntity?
        if (_stmt.step()) {
          val _tmpId: String
          _tmpId = _stmt.getText(_columnIndexOfId)
          val _tmpStepId: String
          _tmpStepId = _stmt.getText(_columnIndexOfStepId)
          val _tmpTaskId: String
          _tmpTaskId = _stmt.getText(_columnIndexOfTaskId)
          val _tmpArgsHash: String
          _tmpArgsHash = _stmt.getText(_columnIndexOfArgsHash)
          val _tmpArgsPreviewJson: String
          _tmpArgsPreviewJson = _stmt.getText(_columnIndexOfArgsPreviewJson)
          val _tmpReason: String
          _tmpReason = _stmt.getText(_columnIndexOfReason)
          val _tmpRequiresReauth: Boolean
          val _tmp: Int
          _tmp = _stmt.getLong(_columnIndexOfRequiresReauth).toInt()
          _tmpRequiresReauth = _tmp != 0
          val _tmpExpiresAt: Long
          _tmpExpiresAt = _stmt.getLong(_columnIndexOfExpiresAt)
          val _tmpState: String
          _tmpState = _stmt.getText(_columnIndexOfState)
          val _tmpMac: ByteArray
          _tmpMac = _stmt.getBlob(_columnIndexOfMac)
          val _tmpNotificationId: Int?
          if (_stmt.isNull(_columnIndexOfNotificationId)) {
            _tmpNotificationId = null
          } else {
            _tmpNotificationId = _stmt.getLong(_columnIndexOfNotificationId).toInt()
          }
          _result =
              ApprovalEntity(_tmpId,_tmpStepId,_tmpTaskId,_tmpArgsHash,_tmpArgsPreviewJson,_tmpReason,_tmpRequiresReauth,_tmpExpiresAt,_tmpState,_tmpMac,_tmpNotificationId)
        } else {
          _result = null
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override suspend fun getPendingForStep(stepId: String): ApprovalEntity? {
    val _sql: String = "SELECT * FROM approvals WHERE step_id = ? AND state = 'PENDING' LIMIT 1"
    return performSuspending(__db, true, false) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        var _argIndex: Int = 1
        _stmt.bindText(_argIndex, stepId)
        val _columnIndexOfId: Int = getColumnIndexOrThrow(_stmt, "id")
        val _columnIndexOfStepId: Int = getColumnIndexOrThrow(_stmt, "step_id")
        val _columnIndexOfTaskId: Int = getColumnIndexOrThrow(_stmt, "task_id")
        val _columnIndexOfArgsHash: Int = getColumnIndexOrThrow(_stmt, "args_hash")
        val _columnIndexOfArgsPreviewJson: Int = getColumnIndexOrThrow(_stmt, "args_preview_json")
        val _columnIndexOfReason: Int = getColumnIndexOrThrow(_stmt, "reason")
        val _columnIndexOfRequiresReauth: Int = getColumnIndexOrThrow(_stmt, "requires_reauth")
        val _columnIndexOfExpiresAt: Int = getColumnIndexOrThrow(_stmt, "expires_at")
        val _columnIndexOfState: Int = getColumnIndexOrThrow(_stmt, "state")
        val _columnIndexOfMac: Int = getColumnIndexOrThrow(_stmt, "mac")
        val _columnIndexOfNotificationId: Int = getColumnIndexOrThrow(_stmt, "notification_id")
        val _result: ApprovalEntity?
        if (_stmt.step()) {
          val _tmpId: String
          _tmpId = _stmt.getText(_columnIndexOfId)
          val _tmpStepId: String
          _tmpStepId = _stmt.getText(_columnIndexOfStepId)
          val _tmpTaskId: String
          _tmpTaskId = _stmt.getText(_columnIndexOfTaskId)
          val _tmpArgsHash: String
          _tmpArgsHash = _stmt.getText(_columnIndexOfArgsHash)
          val _tmpArgsPreviewJson: String
          _tmpArgsPreviewJson = _stmt.getText(_columnIndexOfArgsPreviewJson)
          val _tmpReason: String
          _tmpReason = _stmt.getText(_columnIndexOfReason)
          val _tmpRequiresReauth: Boolean
          val _tmp: Int
          _tmp = _stmt.getLong(_columnIndexOfRequiresReauth).toInt()
          _tmpRequiresReauth = _tmp != 0
          val _tmpExpiresAt: Long
          _tmpExpiresAt = _stmt.getLong(_columnIndexOfExpiresAt)
          val _tmpState: String
          _tmpState = _stmt.getText(_columnIndexOfState)
          val _tmpMac: ByteArray
          _tmpMac = _stmt.getBlob(_columnIndexOfMac)
          val _tmpNotificationId: Int?
          if (_stmt.isNull(_columnIndexOfNotificationId)) {
            _tmpNotificationId = null
          } else {
            _tmpNotificationId = _stmt.getLong(_columnIndexOfNotificationId).toInt()
          }
          _result =
              ApprovalEntity(_tmpId,_tmpStepId,_tmpTaskId,_tmpArgsHash,_tmpArgsPreviewJson,_tmpReason,_tmpRequiresReauth,_tmpExpiresAt,_tmpState,_tmpMac,_tmpNotificationId)
        } else {
          _result = null
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override suspend fun getApprovedForStep(stepId: String, argsHash: String):
      ApprovalEntity? {
    val _sql: String =
        "SELECT * FROM approvals WHERE step_id = ? AND args_hash = ? AND state = 'APPROVED' LIMIT 1"
    return performSuspending(__db, true, false) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        var _argIndex: Int = 1
        _stmt.bindText(_argIndex, stepId)
        _argIndex = 2
        _stmt.bindText(_argIndex, argsHash)
        val _columnIndexOfId: Int = getColumnIndexOrThrow(_stmt, "id")
        val _columnIndexOfStepId: Int = getColumnIndexOrThrow(_stmt, "step_id")
        val _columnIndexOfTaskId: Int = getColumnIndexOrThrow(_stmt, "task_id")
        val _columnIndexOfArgsHash: Int = getColumnIndexOrThrow(_stmt, "args_hash")
        val _columnIndexOfArgsPreviewJson: Int = getColumnIndexOrThrow(_stmt, "args_preview_json")
        val _columnIndexOfReason: Int = getColumnIndexOrThrow(_stmt, "reason")
        val _columnIndexOfRequiresReauth: Int = getColumnIndexOrThrow(_stmt, "requires_reauth")
        val _columnIndexOfExpiresAt: Int = getColumnIndexOrThrow(_stmt, "expires_at")
        val _columnIndexOfState: Int = getColumnIndexOrThrow(_stmt, "state")
        val _columnIndexOfMac: Int = getColumnIndexOrThrow(_stmt, "mac")
        val _columnIndexOfNotificationId: Int = getColumnIndexOrThrow(_stmt, "notification_id")
        val _result: ApprovalEntity?
        if (_stmt.step()) {
          val _tmpId: String
          _tmpId = _stmt.getText(_columnIndexOfId)
          val _tmpStepId: String
          _tmpStepId = _stmt.getText(_columnIndexOfStepId)
          val _tmpTaskId: String
          _tmpTaskId = _stmt.getText(_columnIndexOfTaskId)
          val _tmpArgsHash: String
          _tmpArgsHash = _stmt.getText(_columnIndexOfArgsHash)
          val _tmpArgsPreviewJson: String
          _tmpArgsPreviewJson = _stmt.getText(_columnIndexOfArgsPreviewJson)
          val _tmpReason: String
          _tmpReason = _stmt.getText(_columnIndexOfReason)
          val _tmpRequiresReauth: Boolean
          val _tmp: Int
          _tmp = _stmt.getLong(_columnIndexOfRequiresReauth).toInt()
          _tmpRequiresReauth = _tmp != 0
          val _tmpExpiresAt: Long
          _tmpExpiresAt = _stmt.getLong(_columnIndexOfExpiresAt)
          val _tmpState: String
          _tmpState = _stmt.getText(_columnIndexOfState)
          val _tmpMac: ByteArray
          _tmpMac = _stmt.getBlob(_columnIndexOfMac)
          val _tmpNotificationId: Int?
          if (_stmt.isNull(_columnIndexOfNotificationId)) {
            _tmpNotificationId = null
          } else {
            _tmpNotificationId = _stmt.getLong(_columnIndexOfNotificationId).toInt()
          }
          _result =
              ApprovalEntity(_tmpId,_tmpStepId,_tmpTaskId,_tmpArgsHash,_tmpArgsPreviewJson,_tmpReason,_tmpRequiresReauth,_tmpExpiresAt,_tmpState,_tmpMac,_tmpNotificationId)
        } else {
          _result = null
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override fun observePending(): Flow<List<ApprovalEntity>> {
    val _sql: String = "SELECT * FROM approvals WHERE state = 'PENDING'"
    return createFlow(__db, false, arrayOf("approvals")) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        val _columnIndexOfId: Int = getColumnIndexOrThrow(_stmt, "id")
        val _columnIndexOfStepId: Int = getColumnIndexOrThrow(_stmt, "step_id")
        val _columnIndexOfTaskId: Int = getColumnIndexOrThrow(_stmt, "task_id")
        val _columnIndexOfArgsHash: Int = getColumnIndexOrThrow(_stmt, "args_hash")
        val _columnIndexOfArgsPreviewJson: Int = getColumnIndexOrThrow(_stmt, "args_preview_json")
        val _columnIndexOfReason: Int = getColumnIndexOrThrow(_stmt, "reason")
        val _columnIndexOfRequiresReauth: Int = getColumnIndexOrThrow(_stmt, "requires_reauth")
        val _columnIndexOfExpiresAt: Int = getColumnIndexOrThrow(_stmt, "expires_at")
        val _columnIndexOfState: Int = getColumnIndexOrThrow(_stmt, "state")
        val _columnIndexOfMac: Int = getColumnIndexOrThrow(_stmt, "mac")
        val _columnIndexOfNotificationId: Int = getColumnIndexOrThrow(_stmt, "notification_id")
        val _result: MutableList<ApprovalEntity> = mutableListOf()
        while (_stmt.step()) {
          val _item: ApprovalEntity
          val _tmpId: String
          _tmpId = _stmt.getText(_columnIndexOfId)
          val _tmpStepId: String
          _tmpStepId = _stmt.getText(_columnIndexOfStepId)
          val _tmpTaskId: String
          _tmpTaskId = _stmt.getText(_columnIndexOfTaskId)
          val _tmpArgsHash: String
          _tmpArgsHash = _stmt.getText(_columnIndexOfArgsHash)
          val _tmpArgsPreviewJson: String
          _tmpArgsPreviewJson = _stmt.getText(_columnIndexOfArgsPreviewJson)
          val _tmpReason: String
          _tmpReason = _stmt.getText(_columnIndexOfReason)
          val _tmpRequiresReauth: Boolean
          val _tmp: Int
          _tmp = _stmt.getLong(_columnIndexOfRequiresReauth).toInt()
          _tmpRequiresReauth = _tmp != 0
          val _tmpExpiresAt: Long
          _tmpExpiresAt = _stmt.getLong(_columnIndexOfExpiresAt)
          val _tmpState: String
          _tmpState = _stmt.getText(_columnIndexOfState)
          val _tmpMac: ByteArray
          _tmpMac = _stmt.getBlob(_columnIndexOfMac)
          val _tmpNotificationId: Int?
          if (_stmt.isNull(_columnIndexOfNotificationId)) {
            _tmpNotificationId = null
          } else {
            _tmpNotificationId = _stmt.getLong(_columnIndexOfNotificationId).toInt()
          }
          _item =
              ApprovalEntity(_tmpId,_tmpStepId,_tmpTaskId,_tmpArgsHash,_tmpArgsPreviewJson,_tmpReason,_tmpRequiresReauth,_tmpExpiresAt,_tmpState,_tmpMac,_tmpNotificationId)
          _result.add(_item)
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override suspend fun updateState(id: String, state: String) {
    val _sql: String = "UPDATE approvals SET state = ? WHERE id = ?"
    return performSuspending(__db, false, true) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        var _argIndex: Int = 1
        _stmt.bindText(_argIndex, state)
        _argIndex = 2
        _stmt.bindText(_argIndex, id)
        _stmt.step()
      } finally {
        _stmt.close()
      }
    }
  }

  public override suspend fun denyAllPending() {
    val _sql: String = "UPDATE approvals SET state = 'DENIED' WHERE state = 'PENDING'"
    return performSuspending(__db, false, true) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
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
