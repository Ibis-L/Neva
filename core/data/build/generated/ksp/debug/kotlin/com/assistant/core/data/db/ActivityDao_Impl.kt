package com.assistant.core.`data`.db

import androidx.room.EntityInsertAdapter
import androidx.room.RoomDatabase
import androidx.room.coroutines.createFlow
import androidx.room.util.appendPlaceholders
import androidx.room.util.getColumnIndexOrThrow
import androidx.room.util.getTotalChangedRows
import androidx.room.util.performSuspending
import androidx.sqlite.SQLiteStatement
import javax.`annotation`.processing.Generated
import kotlin.Boolean
import kotlin.Int
import kotlin.Long
import kotlin.String
import kotlin.Suppress
import kotlin.Unit
import kotlin.collections.List
import kotlin.collections.MutableList
import kotlin.collections.mutableListOf
import kotlin.reflect.KClass
import kotlin.text.StringBuilder
import kotlinx.coroutines.flow.Flow

@Generated(value = ["androidx.room.RoomProcessor"])
@Suppress(names = ["UNCHECKED_CAST", "DEPRECATION", "REDUNDANT_PROJECTION", "REMOVAL"])
public class ActivityDao_Impl(
  __db: RoomDatabase,
) : ActivityDao {
  private val __db: RoomDatabase

  private val __insertAdapterOfActivityEventEntity: EntityInsertAdapter<ActivityEventEntity>

  private val __insertAdapterOfActivitySessionEntity: EntityInsertAdapter<ActivitySessionEntity>

  private val __insertAdapterOfActivityDayEntity: EntityInsertAdapter<ActivityDayEntity>
  init {
    this.__db = __db
    this.__insertAdapterOfActivityEventEntity = object : EntityInsertAdapter<ActivityEventEntity>()
        {
      protected override fun createQuery(): String =
          "INSERT OR IGNORE INTO `activity_events` (`id`,`ts`,`source`,`app`,`kind`,`ref`,`sensitivity`,`sessionised`) VALUES (?,?,?,?,?,?,?,?)"

      protected override fun bind(statement: SQLiteStatement, entity: ActivityEventEntity) {
        statement.bindText(1, entity.id)
        statement.bindLong(2, entity.ts)
        statement.bindText(3, entity.source)
        statement.bindText(4, entity.app)
        statement.bindText(5, entity.kind)
        statement.bindText(6, entity.ref)
        statement.bindText(7, entity.sensitivity)
        val _tmp: Int = if (entity.sessionised) 1 else 0
        statement.bindLong(8, _tmp.toLong())
      }
    }
    this.__insertAdapterOfActivitySessionEntity = object :
        EntityInsertAdapter<ActivitySessionEntity>() {
      protected override fun createQuery(): String =
          "INSERT OR REPLACE INTO `activity_sessions` (`id`,`start_ts`,`end_ts`,`app`,`category`,`title`,`place`,`task_id`) VALUES (?,?,?,?,?,?,?,?)"

      protected override fun bind(statement: SQLiteStatement, entity: ActivitySessionEntity) {
        statement.bindText(1, entity.id)
        statement.bindLong(2, entity.startTs)
        statement.bindLong(3, entity.endTs)
        statement.bindText(4, entity.app)
        statement.bindText(5, entity.category)
        statement.bindText(6, entity.title)
        val _tmpPlace: String? = entity.place
        if (_tmpPlace == null) {
          statement.bindNull(7)
        } else {
          statement.bindText(7, _tmpPlace)
        }
        val _tmpTaskId: String? = entity.taskId
        if (_tmpTaskId == null) {
          statement.bindNull(8)
        } else {
          statement.bindText(8, _tmpTaskId)
        }
      }
    }
    this.__insertAdapterOfActivityDayEntity = object : EntityInsertAdapter<ActivityDayEntity>() {
      protected override fun createQuery(): String =
          "INSERT OR REPLACE INTO `activity_days` (`date`,`summary`,`screen_time_ms`,`top_apps_json`,`done_json`,`open_json`,`updated_at`) VALUES (?,?,?,?,?,?,?)"

      protected override fun bind(statement: SQLiteStatement, entity: ActivityDayEntity) {
        statement.bindText(1, entity.date)
        statement.bindText(2, entity.summary)
        statement.bindLong(3, entity.screenTimeMs)
        statement.bindText(4, entity.topAppsJson)
        statement.bindText(5, entity.doneJson)
        statement.bindText(6, entity.openJson)
        statement.bindLong(7, entity.updatedAt)
      }
    }
  }

  public override suspend fun insertEvents(events: List<ActivityEventEntity>): Unit =
      performSuspending(__db, false, true) { _connection ->
    __insertAdapterOfActivityEventEntity.insert(_connection, events)
  }

  public override suspend fun upsertSessions(sessions: List<ActivitySessionEntity>): Unit =
      performSuspending(__db, false, true) { _connection ->
    __insertAdapterOfActivitySessionEntity.insert(_connection, sessions)
  }

  public override suspend fun upsertDay(day: ActivityDayEntity): Unit = performSuspending(__db,
      false, true) { _connection ->
    __insertAdapterOfActivityDayEntity.insert(_connection, day)
  }

  public override suspend fun getUnsessionisedEvents(limit: Int): List<ActivityEventEntity> {
    val _sql: String = "SELECT * FROM activity_events WHERE sessionised = 0 ORDER BY ts ASC LIMIT ?"
    return performSuspending(__db, true, false) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        var _argIndex: Int = 1
        _stmt.bindLong(_argIndex, limit.toLong())
        val _columnIndexOfId: Int = getColumnIndexOrThrow(_stmt, "id")
        val _columnIndexOfTs: Int = getColumnIndexOrThrow(_stmt, "ts")
        val _columnIndexOfSource: Int = getColumnIndexOrThrow(_stmt, "source")
        val _columnIndexOfApp: Int = getColumnIndexOrThrow(_stmt, "app")
        val _columnIndexOfKind: Int = getColumnIndexOrThrow(_stmt, "kind")
        val _columnIndexOfRef: Int = getColumnIndexOrThrow(_stmt, "ref")
        val _columnIndexOfSensitivity: Int = getColumnIndexOrThrow(_stmt, "sensitivity")
        val _columnIndexOfSessionised: Int = getColumnIndexOrThrow(_stmt, "sessionised")
        val _result: MutableList<ActivityEventEntity> = mutableListOf()
        while (_stmt.step()) {
          val _item: ActivityEventEntity
          val _tmpId: String
          _tmpId = _stmt.getText(_columnIndexOfId)
          val _tmpTs: Long
          _tmpTs = _stmt.getLong(_columnIndexOfTs)
          val _tmpSource: String
          _tmpSource = _stmt.getText(_columnIndexOfSource)
          val _tmpApp: String
          _tmpApp = _stmt.getText(_columnIndexOfApp)
          val _tmpKind: String
          _tmpKind = _stmt.getText(_columnIndexOfKind)
          val _tmpRef: String
          _tmpRef = _stmt.getText(_columnIndexOfRef)
          val _tmpSensitivity: String
          _tmpSensitivity = _stmt.getText(_columnIndexOfSensitivity)
          val _tmpSessionised: Boolean
          val _tmp: Int
          _tmp = _stmt.getLong(_columnIndexOfSessionised).toInt()
          _tmpSessionised = _tmp != 0
          _item =
              ActivityEventEntity(_tmpId,_tmpTs,_tmpSource,_tmpApp,_tmpKind,_tmpRef,_tmpSensitivity,_tmpSessionised)
          _result.add(_item)
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override suspend fun latestTimestampForSource(source: String): Long {
    val _sql: String = "SELECT COALESCE(MAX(ts), 0) FROM activity_events WHERE source = ?"
    return performSuspending(__db, true, false) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        var _argIndex: Int = 1
        _stmt.bindText(_argIndex, source)
        val _result: Long
        if (_stmt.step()) {
          val _tmp: Long
          _tmp = _stmt.getLong(0)
          _result = _tmp
        } else {
          _result = 0L
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override suspend fun getSessionsBetween(startMs: Long, endMs: Long):
      List<ActivitySessionEntity> {
    val _sql: String =
        "SELECT * FROM activity_sessions WHERE start_ts BETWEEN ? AND ? ORDER BY start_ts ASC"
    return performSuspending(__db, true, false) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        var _argIndex: Int = 1
        _stmt.bindLong(_argIndex, startMs)
        _argIndex = 2
        _stmt.bindLong(_argIndex, endMs)
        val _columnIndexOfId: Int = getColumnIndexOrThrow(_stmt, "id")
        val _columnIndexOfStartTs: Int = getColumnIndexOrThrow(_stmt, "start_ts")
        val _columnIndexOfEndTs: Int = getColumnIndexOrThrow(_stmt, "end_ts")
        val _columnIndexOfApp: Int = getColumnIndexOrThrow(_stmt, "app")
        val _columnIndexOfCategory: Int = getColumnIndexOrThrow(_stmt, "category")
        val _columnIndexOfTitle: Int = getColumnIndexOrThrow(_stmt, "title")
        val _columnIndexOfPlace: Int = getColumnIndexOrThrow(_stmt, "place")
        val _columnIndexOfTaskId: Int = getColumnIndexOrThrow(_stmt, "task_id")
        val _result: MutableList<ActivitySessionEntity> = mutableListOf()
        while (_stmt.step()) {
          val _item: ActivitySessionEntity
          val _tmpId: String
          _tmpId = _stmt.getText(_columnIndexOfId)
          val _tmpStartTs: Long
          _tmpStartTs = _stmt.getLong(_columnIndexOfStartTs)
          val _tmpEndTs: Long
          _tmpEndTs = _stmt.getLong(_columnIndexOfEndTs)
          val _tmpApp: String
          _tmpApp = _stmt.getText(_columnIndexOfApp)
          val _tmpCategory: String
          _tmpCategory = _stmt.getText(_columnIndexOfCategory)
          val _tmpTitle: String
          _tmpTitle = _stmt.getText(_columnIndexOfTitle)
          val _tmpPlace: String?
          if (_stmt.isNull(_columnIndexOfPlace)) {
            _tmpPlace = null
          } else {
            _tmpPlace = _stmt.getText(_columnIndexOfPlace)
          }
          val _tmpTaskId: String?
          if (_stmt.isNull(_columnIndexOfTaskId)) {
            _tmpTaskId = null
          } else {
            _tmpTaskId = _stmt.getText(_columnIndexOfTaskId)
          }
          _item =
              ActivitySessionEntity(_tmpId,_tmpStartTs,_tmpEndTs,_tmpApp,_tmpCategory,_tmpTitle,_tmpPlace,_tmpTaskId)
          _result.add(_item)
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override fun observeSessionsBetween(startMs: Long, endMs: Long):
      Flow<List<ActivitySessionEntity>> {
    val _sql: String =
        "SELECT * FROM activity_sessions WHERE start_ts BETWEEN ? AND ? ORDER BY start_ts DESC"
    return createFlow(__db, false, arrayOf("activity_sessions")) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        var _argIndex: Int = 1
        _stmt.bindLong(_argIndex, startMs)
        _argIndex = 2
        _stmt.bindLong(_argIndex, endMs)
        val _columnIndexOfId: Int = getColumnIndexOrThrow(_stmt, "id")
        val _columnIndexOfStartTs: Int = getColumnIndexOrThrow(_stmt, "start_ts")
        val _columnIndexOfEndTs: Int = getColumnIndexOrThrow(_stmt, "end_ts")
        val _columnIndexOfApp: Int = getColumnIndexOrThrow(_stmt, "app")
        val _columnIndexOfCategory: Int = getColumnIndexOrThrow(_stmt, "category")
        val _columnIndexOfTitle: Int = getColumnIndexOrThrow(_stmt, "title")
        val _columnIndexOfPlace: Int = getColumnIndexOrThrow(_stmt, "place")
        val _columnIndexOfTaskId: Int = getColumnIndexOrThrow(_stmt, "task_id")
        val _result: MutableList<ActivitySessionEntity> = mutableListOf()
        while (_stmt.step()) {
          val _item: ActivitySessionEntity
          val _tmpId: String
          _tmpId = _stmt.getText(_columnIndexOfId)
          val _tmpStartTs: Long
          _tmpStartTs = _stmt.getLong(_columnIndexOfStartTs)
          val _tmpEndTs: Long
          _tmpEndTs = _stmt.getLong(_columnIndexOfEndTs)
          val _tmpApp: String
          _tmpApp = _stmt.getText(_columnIndexOfApp)
          val _tmpCategory: String
          _tmpCategory = _stmt.getText(_columnIndexOfCategory)
          val _tmpTitle: String
          _tmpTitle = _stmt.getText(_columnIndexOfTitle)
          val _tmpPlace: String?
          if (_stmt.isNull(_columnIndexOfPlace)) {
            _tmpPlace = null
          } else {
            _tmpPlace = _stmt.getText(_columnIndexOfPlace)
          }
          val _tmpTaskId: String?
          if (_stmt.isNull(_columnIndexOfTaskId)) {
            _tmpTaskId = null
          } else {
            _tmpTaskId = _stmt.getText(_columnIndexOfTaskId)
          }
          _item =
              ActivitySessionEntity(_tmpId,_tmpStartTs,_tmpEndTs,_tmpApp,_tmpCategory,_tmpTitle,_tmpPlace,_tmpTaskId)
          _result.add(_item)
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override suspend fun getDay(date: String): ActivityDayEntity? {
    val _sql: String = "SELECT * FROM activity_days WHERE date = ?"
    return performSuspending(__db, true, false) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        var _argIndex: Int = 1
        _stmt.bindText(_argIndex, date)
        val _columnIndexOfDate: Int = getColumnIndexOrThrow(_stmt, "date")
        val _columnIndexOfSummary: Int = getColumnIndexOrThrow(_stmt, "summary")
        val _columnIndexOfScreenTimeMs: Int = getColumnIndexOrThrow(_stmt, "screen_time_ms")
        val _columnIndexOfTopAppsJson: Int = getColumnIndexOrThrow(_stmt, "top_apps_json")
        val _columnIndexOfDoneJson: Int = getColumnIndexOrThrow(_stmt, "done_json")
        val _columnIndexOfOpenJson: Int = getColumnIndexOrThrow(_stmt, "open_json")
        val _columnIndexOfUpdatedAt: Int = getColumnIndexOrThrow(_stmt, "updated_at")
        val _result: ActivityDayEntity?
        if (_stmt.step()) {
          val _tmpDate: String
          _tmpDate = _stmt.getText(_columnIndexOfDate)
          val _tmpSummary: String
          _tmpSummary = _stmt.getText(_columnIndexOfSummary)
          val _tmpScreenTimeMs: Long
          _tmpScreenTimeMs = _stmt.getLong(_columnIndexOfScreenTimeMs)
          val _tmpTopAppsJson: String
          _tmpTopAppsJson = _stmt.getText(_columnIndexOfTopAppsJson)
          val _tmpDoneJson: String
          _tmpDoneJson = _stmt.getText(_columnIndexOfDoneJson)
          val _tmpOpenJson: String
          _tmpOpenJson = _stmt.getText(_columnIndexOfOpenJson)
          val _tmpUpdatedAt: Long
          _tmpUpdatedAt = _stmt.getLong(_columnIndexOfUpdatedAt)
          _result =
              ActivityDayEntity(_tmpDate,_tmpSummary,_tmpScreenTimeMs,_tmpTopAppsJson,_tmpDoneJson,_tmpOpenJson,_tmpUpdatedAt)
        } else {
          _result = null
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override fun observeRecentDays(limit: Int): Flow<List<ActivityDayEntity>> {
    val _sql: String = "SELECT * FROM activity_days ORDER BY date DESC LIMIT ?"
    return createFlow(__db, false, arrayOf("activity_days")) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        var _argIndex: Int = 1
        _stmt.bindLong(_argIndex, limit.toLong())
        val _columnIndexOfDate: Int = getColumnIndexOrThrow(_stmt, "date")
        val _columnIndexOfSummary: Int = getColumnIndexOrThrow(_stmt, "summary")
        val _columnIndexOfScreenTimeMs: Int = getColumnIndexOrThrow(_stmt, "screen_time_ms")
        val _columnIndexOfTopAppsJson: Int = getColumnIndexOrThrow(_stmt, "top_apps_json")
        val _columnIndexOfDoneJson: Int = getColumnIndexOrThrow(_stmt, "done_json")
        val _columnIndexOfOpenJson: Int = getColumnIndexOrThrow(_stmt, "open_json")
        val _columnIndexOfUpdatedAt: Int = getColumnIndexOrThrow(_stmt, "updated_at")
        val _result: MutableList<ActivityDayEntity> = mutableListOf()
        while (_stmt.step()) {
          val _item: ActivityDayEntity
          val _tmpDate: String
          _tmpDate = _stmt.getText(_columnIndexOfDate)
          val _tmpSummary: String
          _tmpSummary = _stmt.getText(_columnIndexOfSummary)
          val _tmpScreenTimeMs: Long
          _tmpScreenTimeMs = _stmt.getLong(_columnIndexOfScreenTimeMs)
          val _tmpTopAppsJson: String
          _tmpTopAppsJson = _stmt.getText(_columnIndexOfTopAppsJson)
          val _tmpDoneJson: String
          _tmpDoneJson = _stmt.getText(_columnIndexOfDoneJson)
          val _tmpOpenJson: String
          _tmpOpenJson = _stmt.getText(_columnIndexOfOpenJson)
          val _tmpUpdatedAt: Long
          _tmpUpdatedAt = _stmt.getLong(_columnIndexOfUpdatedAt)
          _item =
              ActivityDayEntity(_tmpDate,_tmpSummary,_tmpScreenTimeMs,_tmpTopAppsJson,_tmpDoneJson,_tmpOpenJson,_tmpUpdatedAt)
          _result.add(_item)
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override suspend fun markSessionised(ids: List<String>) {
    val _stringBuilder: StringBuilder = StringBuilder()
    _stringBuilder.append("UPDATE activity_events SET sessionised = 1 WHERE id IN (")
    val _inputSize: Int = ids.size
    appendPlaceholders(_stringBuilder, _inputSize)
    _stringBuilder.append(")")
    val _sql: String = _stringBuilder.toString()
    return performSuspending(__db, false, true) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        var _argIndex: Int = 1
        for (_item: String in ids) {
          _stmt.bindText(_argIndex, _item)
          _argIndex++
        }
        _stmt.step()
      } finally {
        _stmt.close()
      }
    }
  }

  public override suspend fun pruneEventsBefore(cutoffMs: Long): Int {
    val _sql: String = "DELETE FROM activity_events WHERE ts < ?"
    return performSuspending(__db, false, true) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        var _argIndex: Int = 1
        _stmt.bindLong(_argIndex, cutoffMs)
        _stmt.step()
        getTotalChangedRows(_connection)
      } finally {
        _stmt.close()
      }
    }
  }

  public override suspend fun pruneSessionsBefore(cutoffMs: Long): Int {
    val _sql: String = "DELETE FROM activity_sessions WHERE end_ts < ?"
    return performSuspending(__db, false, true) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        var _argIndex: Int = 1
        _stmt.bindLong(_argIndex, cutoffMs)
        _stmt.step()
        getTotalChangedRows(_connection)
      } finally {
        _stmt.close()
      }
    }
  }

  public companion object {
    public fun getRequiredConverters(): List<KClass<*>> = emptyList()
  }
}
