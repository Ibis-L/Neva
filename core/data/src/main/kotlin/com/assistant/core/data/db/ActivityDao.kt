package com.assistant.core.data.db

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface ActivityDao {
    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertEvents(events: List<ActivityEventEntity>)

    @Query("SELECT * FROM activity_events WHERE sessionised = 0 ORDER BY ts ASC LIMIT :limit")
    suspend fun getUnsessionisedEvents(limit: Int = 500): List<ActivityEventEntity>

    @Query("UPDATE activity_events SET sessionised = 1 WHERE id IN (:ids)")
    suspend fun markSessionised(ids: List<String>)

    @Query("DELETE FROM activity_events WHERE ts < :cutoffMs")
    suspend fun pruneEventsBefore(cutoffMs: Long): Int

    @Query("SELECT COALESCE(MAX(ts), 0) FROM activity_events WHERE source = :source")
    suspend fun latestTimestampForSource(source: String): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertSessions(sessions: List<ActivitySessionEntity>)

    @Query("SELECT * FROM activity_sessions WHERE start_ts BETWEEN :startMs AND :endMs ORDER BY start_ts ASC")
    suspend fun getSessionsBetween(startMs: Long, endMs: Long): List<ActivitySessionEntity>

    @Query("SELECT * FROM activity_sessions WHERE start_ts BETWEEN :startMs AND :endMs ORDER BY start_ts DESC")
    fun observeSessionsBetween(startMs: Long, endMs: Long): Flow<List<ActivitySessionEntity>>

    @Query("DELETE FROM activity_sessions WHERE end_ts < :cutoffMs")
    suspend fun pruneSessionsBefore(cutoffMs: Long): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertDay(day: ActivityDayEntity)

    @Query("SELECT * FROM activity_days WHERE date = :date")
    suspend fun getDay(date: String): ActivityDayEntity?

    @Query("SELECT * FROM activity_days ORDER BY date DESC LIMIT :limit")
    fun observeRecentDays(limit: Int = 14): Flow<List<ActivityDayEntity>>
}
