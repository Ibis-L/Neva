package com.assistant.core.security

import com.assistant.core.model.TaskId
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.atomic.AtomicBoolean
import javax.inject.Inject
import javax.inject.Singleton

data class KillState(
    val active: Boolean = false,
    val reason: String? = null,
    val triggeredAtMs: Long? = null,
)

class KilledCancellationException(reason: String) : CancellationException("Killed: $reason")

@Singleton
class TaskRegistry @Inject constructor() {
    private val jobs = ConcurrentHashMap<TaskId, Job>()

    fun register(taskId: TaskId, job: Job) {
        jobs[taskId] = job
        job.invokeOnCompletion { jobs.remove(taskId, job) }
    }

    fun cancelAll(reason: String) {
        val cause = KilledCancellationException(reason)
        jobs.values.forEach { it.cancel(cause) }
        jobs.clear()
    }
}

/**
 * Global kill switch: atomic reads for hot paths, StateFlow for UI,
 * and immediate coroutine + network cancellation hooks.
 */
@Singleton
class KillSwitch @Inject constructor(
    private val taskRegistry: TaskRegistry,
) {
    private val flag = AtomicBoolean(false)
    private val _state = MutableStateFlow(KillState())
    val state: StateFlow<KillState> = _state.asStateFlow()

    private val cancelHooks = ConcurrentHashMap.newKeySet<() -> Unit>()

    val isKilled: Boolean get() = flag.get()

    fun registerCancelHook(hook: () -> Unit) {
        cancelHooks.add(hook)
    }

    fun trigger(reason: String = "User triggered kill switch") {
        flag.set(true)
        _state.value = KillState(
            active = true,
            reason = reason,
            triggeredAtMs = System.currentTimeMillis(),
        )
        taskRegistry.cancelAll(reason)
        cancelHooks.forEach { runCatching { it() } }
    }

    fun rearm() {
        flag.set(false)
        _state.value = KillState(active = false)
    }
}
