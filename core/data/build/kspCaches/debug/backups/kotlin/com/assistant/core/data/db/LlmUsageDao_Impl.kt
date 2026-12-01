package com.assistant.core.`data`.db

import androidx.room.EntityInsertAdapter
import androidx.room.RoomDatabase
import androidx.room.util.performSuspending
import androidx.sqlite.SQLiteStatement
import javax.`annotation`.processing.Generated
import kotlin.Int
import kotlin.Long
import kotlin.String
import kotlin.Suppress
import kotlin.Unit
import kotlin.collections.List
import kotlin.reflect.KClass

@Generated(value = ["androidx.room.RoomProcessor"])
@Suppress(names = ["UNCHECKED_CAST", "DEPRECATION", "REDUNDANT_PROJECTION", "REMOVAL"])
public class LlmUsageDao_Impl(
  __db: RoomDatabase,
) : LlmUsageDao {
  private val __db: RoomDatabase

  private val __insertAdapterOfLlmUsageEntity: EntityInsertAdapter<LlmUsageEntity>
  init {
    this.__db = __db
    this.__insertAdapterOfLlmUsageEntity = object : EntityInsertAdapter<LlmUsageEntity>() {
      protected override fun createQuery(): String =
          "INSERT OR ABORT INTO `llm_usage` (`id`,`task_id`,`role`,`provider`,`model`,`tokens_in`,`tokens_out`,`cost_micros`,`latency_ms`,`ts`) VALUES (nullif(?, 0),?,?,?,?,?,?,?,?,?)"

      protected override fun bind(statement: SQLiteStatement, entity: LlmUsageEntity) {
        statement.bindLong(1, entity.id)
        val _tmpTaskId: String? = entity.taskId
        if (_tmpTaskId == null) {
          statement.bindNull(2)
        } else {
          statement.bindText(2, _tmpTaskId)
        }
        statement.bindText(3, entity.role)
        statement.bindText(4, entity.provider)
        statement.bindText(5, entity.model)
        statement.bindLong(6, entity.tokensIn.toLong())
        statement.bindLong(7, entity.tokensOut.toLong())
        statement.bindLong(8, entity.costMicros)
        statement.bindLong(9, entity.latencyMs)
        statement.bindLong(10, entity.ts)
      }
    }
  }

  public override suspend fun insert(usage: LlmUsageEntity): Unit = performSuspending(__db, false,
      true) { _connection ->
    __insertAdapterOfLlmUsageEntity.insert(_connection, usage)
  }

  public override suspend fun taskTokens(taskId: String): Int {
    val _sql: String =
        "SELECT COALESCE(SUM(tokens_in + tokens_out), 0) FROM llm_usage WHERE task_id = ?"
    return performSuspending(__db, true, false) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        var _argIndex: Int = 1
        _stmt.bindText(_argIndex, taskId)
        val _result: Int
        if (_stmt.step()) {
          val _tmp: Int
          _tmp = _stmt.getLong(0).toInt()
          _result = _tmp
        } else {
          _result = 0
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override suspend fun taskCostMicros(taskId: String): Long {
    val _sql: String = "SELECT COALESCE(SUM(cost_micros), 0) FROM llm_usage WHERE task_id = ?"
    return performSuspending(__db, true, false) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        var _argIndex: Int = 1
        _stmt.bindText(_argIndex, taskId)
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

  public override suspend fun totalCostSince(sinceMs: Long): Long {
    val _sql: String = "SELECT COALESCE(SUM(cost_micros), 0) FROM llm_usage WHERE ts >= ?"
    return performSuspending(__db, true, false) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        var _argIndex: Int = 1
        _stmt.bindLong(_argIndex, sinceMs)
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

  public companion object {
    public fun getRequiredConverters(): List<KClass<*>> = emptyList()
  }
}
