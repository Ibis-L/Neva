package com.assistant.governor

import com.assistant.core.model.EnergyGovernor
import com.assistant.core.model.EnergyState
import com.assistant.core.model.WorkClass
import com.assistant.core.security.KillSwitch
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Event-driven 4-state Energy Governor (Deep sleep -> Light sleep -> Awake -> Dreaming).
 * Enforces battery, thermal, and active-hours policies before any expensive work runs.
 */
@Singleton
class EnergyGovernorImpl @Inject constructor(
    private val telemetry: DeviceTelemetrySource,
    private val killSwitch: KillSwitch,
) : EnergyGovernor {

    private val _state = MutableStateFlow(EnergyState.LIGHT_SLEEP)
    override val state: StateFlow<EnergyState> = _state.asStateFlow()

    @Volatile
    private var lastActiveWorkMs: Long = 0L

    fun markAwakeActivity(nowMs: Long = System.currentTimeMillis()) {
        lastActiveWorkMs = nowMs
        refreshState(hasActiveTask = true, nowMs = nowMs)
    }

    fun refreshState(hasActiveTask: Boolean = false, nowMs: Long = System.currentTimeMillis()): EnergyState {
        val signals = telemetry.sample()
        val next = when {
            killSwitch.isKilled -> EnergyState.DEEP_SLEEP
            signals.isCharging && !signals.isScreenOn && !hasActiveTask -> EnergyState.DREAMING
            hasActiveTask || (nowMs - lastActiveWorkMs) < AWAKE_IDLE_TIMEOUT_MS -> EnergyState.AWAKE
            signals.batteryPct < LOW_BATTERY_SLEEP_PCT || !inActiveHours(signals.hourOfDay) -> EnergyState.DEEP_SLEEP
            else -> EnergyState.LIGHT_SLEEP
        }
        _state.value = next
        return next
    }

    override fun allow(work: WorkClass): Boolean {
        if (killSwitch.isKilled) return false
        val signals = telemetry.sample()

        if (signals.thermalThrottled && work != WorkClass.DIRECT_TASK) {
            return false
        }

        return when (work) {
            WorkClass.DIRECT_TASK -> true
            WorkClass.SCHEDULED_JOB -> {
                if (signals.batteryPct < 20 && !signals.isCharging) return false
                inActiveHours(signals.hourOfDay)
            }
            WorkClass.CONSOLIDATION -> {
                signals.isCharging && !signals.isScreenOn && !signals.thermalThrottled
            }
        }
    }

    private fun inActiveHours(hour: Int): Boolean = hour in ACTIVE_START_HOUR until ACTIVE_END_HOUR

    companion object {
        private const val AWAKE_IDLE_TIMEOUT_MS = 2 * 60 * 1000L
        private const val LOW_BATTERY_SLEEP_PCT = 10
        private const val ACTIVE_START_HOUR = 8
        private const val ACTIVE_END_HOUR = 23
    }
}

@Module
@InstallIn(SingletonComponent::class)
abstract class GovernorBindingsModule {
    @Binds
    @Singleton
    abstract fun bindEnergyGovernor(impl: EnergyGovernorImpl): EnergyGovernor

    @Binds
    @Singleton
    abstract fun bindTelemetrySource(impl: AndroidDeviceTelemetry): DeviceTelemetrySource
}
