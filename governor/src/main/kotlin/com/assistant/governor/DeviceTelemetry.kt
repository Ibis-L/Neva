package com.assistant.governor

import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.BatteryManager
import android.os.Build
import android.os.PowerManager
import dagger.hilt.android.qualifiers.ApplicationContext
import java.time.LocalTime
import javax.inject.Inject
import javax.inject.Singleton

data class DeviceSignals(
    val batteryPct: Int,
    val isCharging: Boolean,
    val isScreenOn: Boolean,
    val thermalThrottled: Boolean,
    val hourOfDay: Int,
)

interface DeviceTelemetrySource {
    fun sample(): DeviceSignals
}

@Singleton
class AndroidDeviceTelemetry @Inject constructor(
    @ApplicationContext private val context: Context,
) : DeviceTelemetrySource {

    override fun sample(): DeviceSignals {
        val batteryIntent = context.registerReceiver(null, IntentFilter(Intent.ACTION_BATTERY_CHANGED))
        val level = batteryIntent?.getIntExtra(BatteryManager.EXTRA_LEVEL, -1) ?: -1
        val scale = batteryIntent?.getIntExtra(BatteryManager.EXTRA_SCALE, 100) ?: 100
        val batteryPct = if (level >= 0 && scale > 0) (level * 100) / scale else 100

        val status = batteryIntent?.getIntExtra(BatteryManager.EXTRA_STATUS, -1) ?: -1
        val isCharging = status == BatteryManager.BATTERY_STATUS_CHARGING ||
            status == BatteryManager.BATTERY_STATUS_FULL

        val pm = context.getSystemService(Context.POWER_SERVICE) as PowerManager
        val isScreenOn = pm.isInteractive
        val thermalThrottled = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            pm.currentThermalStatus >= PowerManager.THERMAL_STATUS_MODERATE
        } else {
            false
        }

        return DeviceSignals(
            batteryPct = batteryPct,
            isCharging = isCharging,
            isScreenOn = isScreenOn,
            thermalThrottled = thermalThrottled,
            hourOfDay = LocalTime.now().hour,
        )
    }
}
