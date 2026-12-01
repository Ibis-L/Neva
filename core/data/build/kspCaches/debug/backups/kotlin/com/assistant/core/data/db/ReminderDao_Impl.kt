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
import kotlin.collections.List
import kotlin.collections.MutableList
import kotlin.collections.mutableListOf
import kotlin.reflect.KClass
import kotlinx.coroutines.flow.Flow

@Generated(value = ["androidx.room.RoomProcessor"])
@Suppress(names = ["UNCHECKED_CAST", "DEPRECATION", "REDUNDANT_PROJECTION", "REMOVAL"])
public class ReminderDao_Impl(
  __db: RoomDatabase,
) : ReminderDao {
  private val __db: RoomDatabase

  private val __insertAdapterOfReminderEntity: EntityInsertAdapter<ReminderEntity>
  init {
    this.__db = __db
    this.__insertAdapterOfReminderEntity = object : EntityInsertAdapter<ReminderEntity>() {
      protected override fun createQuery(): String =
          "INSERT OR IGNORE INTO `reminders` (`id`,`title`,`trigger_at`,`status`,`idempotency_key`,`undo_until`,`work_name`) VALUES (?,?,?,?,?,?,?)"

      protected override fun bind(statement: SQLiteStatement, entity: ReminderEntity) {
        statement.bindText(1, entity.id)
        statement.bindText(2, entity.title)
        statement.bindLong(3, entity.triggerAt)
        statement.bindText(4, entity.status)
        statement.bindText(5, entity.idempotencyKey)
        val _tmpUndoUntil: Long? = entity.undoUntil
        if (_tmpUndoUntil == null) {
          statement.bindNull(6)
        } else {
          statement.bindLong(6, _tmpUndoUntil)
        }
        statement.bindText(7, entity.workName)
      }
    }
  }

  public override suspend fun insertIgnore(reminder: ReminderEntity): Long = performSuspending(__db,
      false, true) { _connection ->
    val _result: Long = __insertAdapterOfReminderEntity.insertAndReturnId(_connection, reminder)
    _result
  }

  public override suspend fun getById(id: String): ReminderEntity? {
    val _sql: String = "SELECT * FROM reminders WHERE id = ?"
    return performSuspending(__db, true, false) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        var _argIndex: Int = 1
        _stmt.bindText(_argIndex, id)
        val _columnIndexOfId: Int = getColumnIndexOrThrow(_stmt, "id")
        val _columnIndexOfTitle: Int = getColumnIndexOrThrow(_stmt, "title")
        val _columnIndexOfTriggerAt: Int = getColumnIndexOrThrow(_stmt, "trigger_at")
        val _columnIndexOfStatus: Int = getColumnIndexOrThrow(_stmt, "status")
        val _columnIndexOfIdempotencyKey: Int = getColumnIndexOrThrow(_stmt, "idempotency_key")
        val _columnIndexOfUndoUntil: Int = getColumnIndexOrThrow(_stmt, "undo_until")
        val _columnIndexOfWorkName: Int = getColumnIndexOrThrow(_stmt, "work_name")
        val _result: ReminderEntity?
        if (_stmt.step()) {
          val _tmpId: String
          _tmpId = _stmt.getText(_columnIndexOfId)
          val _tmpTitle: String
          _tmpTitle = _stmt.getText(_columnIndexOfTitle)
          val _tmpTriggerAt: Long
          _tmpTriggerAt = _stmt.getLong(_columnIndexOfTriggerAt)
          val _tmpStatus: String
          _tmpStatus = _stmt.getText(_columnIndexOfStatus)
          val _tmpIdempotencyKey: String
          _tmpIdempotencyKey = _stmt.getText(_columnIndexOfIdempotencyKey)
          val _tmpUndoUntil: Long?
          if (_stmt.isNull(_columnIndexOfUndoUntil)) {
            _tmpUndoUntil = null
          } else {
            _tmpUndoUntil = _stmt.getLong(_columnIndexOfUndoUntil)
          }
          val _tmpWorkName: String
          _tmpWorkName = _stmt.getText(_columnIndexOfWorkName)
          _result =
              ReminderEntity(_tmpId,_tmpTitle,_tmpTriggerAt,_tmpStatus,_tmpIdempotencyKey,_tmpUndoUntil,_tmpWorkName)
        } else {
          _result = null
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override suspend fun getByIdempotencyKey(key: String): ReminderEntity? {
    val _sql: String = "SELECT * FROM reminders WHERE idempotency_key = ? LIMIT 1"
    return performSuspending(__db, true, false) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        var _argIndex: Int = 1
        _stmt.bindText(_argIndex, key)
        val _columnIndexOfId: Int = getColumnIndexOrThrow(_stmt, "id")
        val _columnIndexOfTitle: Int = getColumnIndexOrThrow(_stmt, "title")
        val _columnIndexOfTriggerAt: Int = getColumnIndexOrThrow(_stmt, "trigger_at")
        val _columnIndexOfStatus: Int = getColumnIndexOrThrow(_stmt, "status")
        val _columnIndexOfIdempotencyKey: Int = getColumnIndexOrThrow(_stmt, "idempotency_key")
        val _columnIndexOfUndoUntil: Int = getColumnIndexOrThrow(_stmt, "undo_until")
        val _columnIndexOfWorkName: Int = getColumnIndexOrThrow(_stmt, "work_name")
        val _result: ReminderEntity?
        if (_stmt.step()) {
          val _tmpId: String
          _tmpId = _stmt.getText(_columnIndexOfId)
          val _tmpTitle: String
          _tmpTitle = _stmt.getText(_columnIndexOfTitle)
          val _tmpTriggerAt: Long
          _tmpTriggerAt = _stmt.getLong(_columnIndexOfTriggerAt)
          val _tmpStatus: String
          _tmpStatus = _stmt.getText(_columnIndexOfStatus)
          val _tmpIdempotencyKey: String
          _tmpIdempotencyKey = _stmt.getText(_columnIndexOfIdempotencyKey)
          val _tmpUndoUntil: Long?
          if (_stmt.isNull(_columnIndexOfUndoUntil)) {
            _tmpUndoUntil = null
          } else {
            _tmpUndoUntil = _stmt.getLong(_columnIndexOfUndoUntil)
          }
          val _tmpWorkName: String
          _tmpWorkName = _stmt.getText(_columnIndexOfWorkName)
          _result =
              ReminderEntity(_tmpId,_tmpTitle,_tmpTriggerAt,_tmpStatus,_tmpIdempotencyKey,_tmpUndoUntil,_tmpWorkName)
        } else {
          _result = null
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override fun observeAll(): Flow<List<ReminderEntity>> {
    val _sql: String = "SELECT * FROM reminders ORDER BY trigger_at ASC"
    return createFlow(__db, false, arrayOf("reminders")) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        val _columnIndexOfId: Int = getColumnIndexOrThrow(_stmt, "id")
        val _columnIndexOfTitle: Int = getColumnIndexOrThrow(_stmt, "title")
        val _columnIndexOfTriggerAt: Int = getColumnIndexOrThrow(_stmt, "trigger_at")
        val _columnIndexOfStatus: Int = getColumnIndexOrThrow(_stmt, "status")
        val _columnIndexOfIdempotencyKey: Int = getColumnIndexOrThrow(_stmt, "idempotency_key")
        val _columnIndexOfUndoUntil: Int = getColumnIndexOrThrow(_stmt, "undo_until")
        val _columnIndexOfWorkName: Int = getColumnIndexOrThrow(_stmt, "work_name")
        val _result: MutableList<ReminderEntity> = mutableListOf()
        while (_stmt.step()) {
          val _item: ReminderEntity
          val _tmpId: String
          _tmpId = _stmt.getText(_columnIndexOfId)
          val _tmpTitle: String
          _tmpTitle = _stmt.getText(_columnIndexOfTitle)
          val _tmpTriggerAt: Long
          _tmpTriggerAt = _stmt.getLong(_columnIndexOfTriggerAt)
          val _tmpStatus: String
          _tmpStatus = _stmt.getText(_columnIndexOfStatus)
          val _tmpIdempotencyKey: String
          _tmpIdempotencyKey = _stmt.getText(_columnIndexOfIdempotencyKey)
          val _tmpUndoUntil: Long?
          if (_stmt.isNull(_columnIndexOfUndoUntil)) {
            _tmpUndoUntil = null
          } else {
            _tmpUndoUntil = _stmt.getLong(_columnIndexOfUndoUntil)
          }
          val _tmpWorkName: String
          _tmpWorkName = _stmt.getText(_columnIndexOfWorkName)
          _item =
              ReminderEntity(_tmpId,_tmpTitle,_tmpTriggerAt,_tmpStatus,_tmpIdempotencyKey,_tmpUndoUntil,_tmpWorkName)
          _result.add(_item)
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override suspend fun updateStatus(id: String, status: String) {
    val _sql: String = "UPDATE reminders SET status = ? WHERE id = ?"
    return performSuspending(__db, false, true) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        var _argIndex: Int = 1
        _stmt.bindText(_argIndex, status)
        _argIndex = 2
        _stmt.bindText(_argIndex, id)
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
