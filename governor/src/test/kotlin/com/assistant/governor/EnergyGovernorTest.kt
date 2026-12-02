package com.assistant.governor

import com.assistant.core.model.EnergyState
import com.assistant.core.model.WorkClass
import com.assistant.core.security.KillSwitch
import com.assistant.core.security.TaskRegistry
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class EnergyGovernorTest {
    private fun makeGovernor(signals: DeviceSignals): Pair<EnergyGovernorImpl, KillSwitch> {
        val killSwitch = KillSwitch(TaskRegistry())
        val gov = EnergyGovernorImpl(
            telemetry = object : DeviceTelemetrySource {
                override fun sample(): DeviceSignals = signals
            },
            killSwitch = killSwitch,
        )
        return gov to killSwitch
    }

    @Test
    fun `charging with screen off enters DREAMING and allows CONSOLIDATION`() {
        val (gov, _) = makeGovernor(
            DeviceSignals(batteryPct = 80, isCharging = true, isScreenOn = false, thermalThrottled = false, hourOfDay = 23),
        )
        assertEquals(EnergyState.DREAMING, gov.refreshState(hasActiveTask = false))
        assertTrue(gov.allow(WorkClass.CONSOLIDATION))
    }

    @Test
    fun `battery under 20 percent blocks scheduled jobs unless charging`() {
        val (gov, _) = makeGovernor(
            DeviceSignals(batteryPct = 15, isCharging = false, isScreenOn = true, thermalThrottled = false, hourOfDay = 14),
        )
        assertFalse(gov.allow(WorkClass.SCHEDULED_JOB))
        assertTrue(gov.allow(WorkClass.DIRECT_TASK))
    }

    @Test
    fun `thermal throttling blocks background work`() {
        val (gov, _) = makeGovernor(
            DeviceSignals(batteryPct = 90, isCharging = true, isScreenOn = false, thermalThrottled = true, hourOfDay = 14),
        )
        assertFalse(gov.allow(WorkClass.CONSOLIDATION))
        assertFalse(gov.allow(WorkClass.SCHEDULED_JOB))
        assertTrue(gov.allow(WorkClass.DIRECT_TASK))
    }

    @Test
    fun `kill switch blocks all work and forces DEEP_SLEEP`() {
        val (gov, ks) = makeGovernor(
            DeviceSignals(batteryPct = 90, isCharging = true, isScreenOn = true, thermalThrottled = false, hourOfDay = 12),
        )
        ks.trigger("test")
        assertEquals(EnergyState.DEEP_SLEEP, gov.refreshState(hasActiveTask = true))
        assertFalse(gov.allow(WorkClass.DIRECT_TASK))
    }
}
