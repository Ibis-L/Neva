package com.assistant.core.`data`.db

import androidx.room.EntityInsertAdapter
import androidx.room.RoomDatabase
import androidx.room.RoomRawQuery
import androidx.room.RoomSQLiteQuery
import androidx.room.util.getColumnIndex
import androidx.room.util.getColumnIndexOrThrow
import androidx.room.util.performSuspending
import androidx.sqlite.SQLiteStatement
import androidx.sqlite.db.SupportSQLiteQuery
import javax.`annotation`.processing.Generated
import kotlin.Int
import kotlin.Long
import kotlin.String
import kotlin.Suppress
import kotlin.collections.List
import kotlin.collections.MutableList
import kotlin.collections.mutableListOf
import kotlin.reflect.KClass

@Generated(value = ["androidx.room.RoomProcessor"])
@Suppress(names = ["UNCHECKED_CAST", "DEPRECATION", "REDUNDANT_PROJECTION", "REMOVAL"])
public class MemoryDao_Impl(
  __db: RoomDatabase,
) : MemoryDao {
  private val __db: RoomDatabase

  private val __insertAdapterOfMemoryEntity: EntityInsertAdapter<MemoryEntity>
  init {
    this.__db = __db
    this.__insertAdapterOfMemoryEntity = object : EntityInsertAdapter<MemoryEntity>() {
      protected override fun createQuery(): String =
          "INSERT OR IGNORE INTO `memories` (`id`,`content`,`tags`,`sensitivity`,`trust`,`sources_json`,`idempotency_key`,`created_at`) VALUES (nullif(?, 0),?,?,?,?,?,?,?)"

      protected override fun bind(statement: SQLiteStatement, entity: MemoryEntity) {
        statement.bindLong(1, entity.id)
        statement.bindText(2, entity.content)
        statement.bindText(3, entity.tags)
        statement.bindText(4, entity.sensitivity)
        statement.bindText(5, entity.trust)
        statement.bindText(6, entity.sourcesJson)
        statement.bindText(7, entity.idempotencyKey)
        statement.bindLong(8, entity.createdAt)
      }
    }
  }

  public override suspend fun insertIgnore(memory: MemoryEntity): Long = performSuspending(__db,
      false, true) { _connection ->
    val _result: Long = __insertAdapterOfMemoryEntity.insertAndReturnId(_connection, memory)
    _result
  }

  public override suspend fun getByIdempotencyKey(key: String): MemoryEntity? {
    val _sql: String = "SELECT * FROM memories WHERE idempotency_key = ? LIMIT 1"
    return performSuspending(__db, true, false) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        var _argIndex: Int = 1
        _stmt.bindText(_argIndex, key)
        val _columnIndexOfId: Int = getColumnIndexOrThrow(_stmt, "id")
        val _columnIndexOfContent: Int = getColumnIndexOrThrow(_stmt, "content")
        val _columnIndexOfTags: Int = getColumnIndexOrThrow(_stmt, "tags")
        val _columnIndexOfSensitivity: Int = getColumnIndexOrThrow(_stmt, "sensitivity")
        val _columnIndexOfTrust: Int = getColumnIndexOrThrow(_stmt, "trust")
        val _columnIndexOfSourcesJson: Int = getColumnIndexOrThrow(_stmt, "sources_json")
        val _columnIndexOfIdempotencyKey: Int = getColumnIndexOrThrow(_stmt, "idempotency_key")
        val _columnIndexOfCreatedAt: Int = getColumnIndexOrThrow(_stmt, "created_at")
        val _result: MemoryEntity?
        if (_stmt.step()) {
          val _tmpId: Long
          _tmpId = _stmt.getLong(_columnIndexOfId)
          val _tmpContent: String
          _tmpContent = _stmt.getText(_columnIndexOfContent)
          val _tmpTags: String
          _tmpTags = _stmt.getText(_columnIndexOfTags)
          val _tmpSensitivity: String
          _tmpSensitivity = _stmt.getText(_columnIndexOfSensitivity)
          val _tmpTrust: String
          _tmpTrust = _stmt.getText(_columnIndexOfTrust)
          val _tmpSourcesJson: String
          _tmpSourcesJson = _stmt.getText(_columnIndexOfSourcesJson)
          val _tmpIdempotencyKey: String
          _tmpIdempotencyKey = _stmt.getText(_columnIndexOfIdempotencyKey)
          val _tmpCreatedAt: Long
          _tmpCreatedAt = _stmt.getLong(_columnIndexOfCreatedAt)
          _result =
              MemoryEntity(_tmpId,_tmpContent,_tmpTags,_tmpSensitivity,_tmpTrust,_tmpSourcesJson,_tmpIdempotencyKey,_tmpCreatedAt)
        } else {
          _result = null
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override suspend fun recent(limit: Int): List<MemoryEntity> {
    val _sql: String = "SELECT * FROM memories ORDER BY created_at DESC LIMIT ?"
    return performSuspending(__db, true, false) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        var _argIndex: Int = 1
        _stmt.bindLong(_argIndex, limit.toLong())
        val _columnIndexOfId: Int = getColumnIndexOrThrow(_stmt, "id")
        val _columnIndexOfContent: Int = getColumnIndexOrThrow(_stmt, "content")
        val _columnIndexOfTags: Int = getColumnIndexOrThrow(_stmt, "tags")
        val _columnIndexOfSensitivity: Int = getColumnIndexOrThrow(_stmt, "sensitivity")
        val _columnIndexOfTrust: Int = getColumnIndexOrThrow(_stmt, "trust")
        val _columnIndexOfSourcesJson: Int = getColumnIndexOrThrow(_stmt, "sources_json")
        val _columnIndexOfIdempotencyKey: Int = getColumnIndexOrThrow(_stmt, "idempotency_key")
        val _columnIndexOfCreatedAt: Int = getColumnIndexOrThrow(_stmt, "created_at")
        val _result: MutableList<MemoryEntity> = mutableListOf()
        while (_stmt.step()) {
          val _item: MemoryEntity
          val _tmpId: Long
          _tmpId = _stmt.getLong(_columnIndexOfId)
          val _tmpContent: String
          _tmpContent = _stmt.getText(_columnIndexOfContent)
          val _tmpTags: String
          _tmpTags = _stmt.getText(_columnIndexOfTags)
          val _tmpSensitivity: String
          _tmpSensitivity = _stmt.getText(_columnIndexOfSensitivity)
          val _tmpTrust: String
          _tmpTrust = _stmt.getText(_columnIndexOfTrust)
          val _tmpSourcesJson: String
          _tmpSourcesJson = _stmt.getText(_columnIndexOfSourcesJson)
          val _tmpIdempotencyKey: String
          _tmpIdempotencyKey = _stmt.getText(_columnIndexOfIdempotencyKey)
          val _tmpCreatedAt: Long
          _tmpCreatedAt = _stmt.getLong(_columnIndexOfCreatedAt)
          _item =
              MemoryEntity(_tmpId,_tmpContent,_tmpTags,_tmpSensitivity,_tmpTrust,_tmpSourcesJson,_tmpIdempotencyKey,_tmpCreatedAt)
          _result.add(_item)
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override suspend fun searchFts(query: SupportSQLiteQuery): List<MemoryEntity> {
    val _rawQuery: RoomRawQuery = RoomSQLiteQuery.copyFrom(query).toRoomRawQuery()
    val _sql: String = _rawQuery.sql
    return performSuspending(__db, true, false) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        _rawQuery.getBindingFunction().invoke(_stmt)
        val _result: MutableList<MemoryEntity> = mutableListOf()
        while (_stmt.step()) {
          val _item: MemoryEntity
          _item = __entityStatementConverter_comAssistantCoreDataDbMemoryEntity(_stmt)
          _result.add(_item)
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  private
      fun __entityStatementConverter_comAssistantCoreDataDbMemoryEntity(statement: SQLiteStatement):
      MemoryEntity {
    val _entity: MemoryEntity
    val _columnIndexOfId: Int = getColumnIndex(statement, "id")
    val _columnIndexOfContent: Int = getColumnIndex(statement, "content")
    val _columnIndexOfTags: Int = getColumnIndex(statement, "tags")
    val _columnIndexOfSensitivity: Int = getColumnIndex(statement, "sensitivity")
    val _columnIndexOfTrust: Int = getColumnIndex(statement, "trust")
    val _columnIndexOfSourcesJson: Int = getColumnIndex(statement, "sources_json")
    val _columnIndexOfIdempotencyKey: Int = getColumnIndex(statement, "idempotency_key")
    val _columnIndexOfCreatedAt: Int = getColumnIndex(statement, "created_at")
    val _tmpId: Long
    if (_columnIndexOfId == -1) {
      _tmpId = 0
    } else {
      _tmpId = statement.getLong(_columnIndexOfId)
    }
    val _tmpContent: String
    if (_columnIndexOfContent == -1) {
      error("Missing value for a NON-NULL column 'content', found NULL value instead.")
    } else {
      _tmpContent = statement.getText(_columnIndexOfContent)
    }
    val _tmpTags: String
    if (_columnIndexOfTags == -1) {
      error("Missing value for a NON-NULL column 'tags', found NULL value instead.")
    } else {
      _tmpTags = statement.getText(_columnIndexOfTags)
    }
    val _tmpSensitivity: String
    if (_columnIndexOfSensitivity == -1) {
      error("Missing value for a NON-NULL column 'sensitivity', found NULL value instead.")
    } else {
      _tmpSensitivity = statement.getText(_columnIndexOfSensitivity)
    }
    val _tmpTrust: String
    if (_columnIndexOfTrust == -1) {
      error("Missing value for a NON-NULL column 'trust', found NULL value instead.")
    } else {
      _tmpTrust = statement.getText(_columnIndexOfTrust)
    }
    val _tmpSourcesJson: String
    if (_columnIndexOfSourcesJson == -1) {
      error("Missing value for a NON-NULL column 'sources_json', found NULL value instead.")
    } else {
      _tmpSourcesJson = statement.getText(_columnIndexOfSourcesJson)
    }
    val _tmpIdempotencyKey: String
    if (_columnIndexOfIdempotencyKey == -1) {
      error("Missing value for a NON-NULL column 'idempotency_key', found NULL value instead.")
    } else {
      _tmpIdempotencyKey = statement.getText(_columnIndexOfIdempotencyKey)
    }
    val _tmpCreatedAt: Long
    if (_columnIndexOfCreatedAt == -1) {
      _tmpCreatedAt = 0
    } else {
      _tmpCreatedAt = statement.getLong(_columnIndexOfCreatedAt)
    }
    _entity =
        MemoryEntity(_tmpId,_tmpContent,_tmpTags,_tmpSensitivity,_tmpTrust,_tmpSourcesJson,_tmpIdempotencyKey,_tmpCreatedAt)
    return _entity
  }

  public companion object {
    public fun getRequiredConverters(): List<KClass<*>> = emptyList()
  }
}
