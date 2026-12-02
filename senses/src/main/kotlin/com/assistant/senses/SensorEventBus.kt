package com.assistant.senses

import com.assistant.core.data.db.ActivityDao
import com.assistant.core.data.db.ActivityEventEntity
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.launch
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Single event bus fed by sensors (UsageStats, NotificationListener, etc.).
 * Persists compact edge-summarised events to Room on Dispatchers.IO.
 */
@Singleton
class SensorEventBus @Inject constructor(
    private val activityDao: ActivityDao,
) {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val _events = MutableSharedFlow<ActivityEventEntity>(extraBufferCapacity = 64)
    val events: SharedFlow<ActivityEventEntity> = _events.asSharedFlow()

    fun emitAsync(event: ActivityEventEntity) {
        _events.tryEmit(event)
        scope.launch {
            runCatching { activityDao.insertEvents(listOf(event)) }
        }
    }

    suspend fun emitBatch(events: List<ActivityEventEntity>) {
        if (events.isEmpty()) return
        activityDao.insertEvents(events)
        events.forEach { _events.tryEmit(it) }
    }
}
