package com.assistant.senses

import android.app.Notification
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.provider.Settings
import android.service.notification.NotificationListenerService
import android.service.notification.StatusBarNotification
import com.assistant.core.data.db.ActivityEventEntity
import com.assistant.core.model.Sensitivity
import com.assistant.core.security.KillSwitch
import com.assistant.core.security.Redactor
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

/**
 * System-bound NotificationListenerService.
 * Performs minimal Tier-0 filtering and edge summarisation, never storing raw secret bodies (e.g. OTPs).
 */
@AndroidEntryPoint
class AssistantNotificationListener : NotificationListenerService() {

    @Inject lateinit var eventBus: SensorEventBus
    @Inject lateinit var killSwitch: KillSwitch

    override fun onNotificationPosted(sbn: StatusBarNotification?) {
        if (sbn == null || !::killSwitch.isInitialized || killSwitch.isKilled) return
        if (sbn.packageName == packageName) return
        if (sbn.isOngoing) return

        val extras = sbn.notification.extras
        val category = sbn.notification.category ?: "general"
        val title = extras?.getCharSequence(Notification.EXTRA_TITLE)?.toString().orEmpty()
        val text = extras?.getCharSequence(Notification.EXTRA_TEXT)?.toString().orEmpty()

        // Edge-summarise: drop likely OTPs/codes from ref, store compact metadata only
        val looksLikeOtp = otpRegex.containsMatchIn(text)
        val safeRef = if (looksLikeOtp) {
            "cat=$category|redacted_otp"
        } else {
            "cat=$category|title_hash=${Redactor.sha256Hex(title).take(10)}"
        }

        val id = Redactor.sha256Hex("notif|${sbn.postTime}|${sbn.packageName}|${sbn.key}").take(24)
        eventBus.emitAsync(
            ActivityEventEntity(
                id = id,
                ts = sbn.postTime,
                source = SOURCE_NOTIFICATION,
                app = sbn.packageName,
                kind = "NOTIF_POSTED",
                ref = safeRef,
                sensitivity = Sensitivity.PRIVATE.name,
            ),
        )
    }

    companion object {
        const val SOURCE_NOTIFICATION = "NOTIFICATION"
        private val otpRegex = Regex("\\b\\d{4,8}\\b")

        fun isEnabled(context: Context): Boolean {
            val flat = Settings.Secure.getString(context.contentResolver, "enabled_notification_listeners").orEmpty()
            val cn = ComponentName(context, AssistantNotificationListener::class.java).flattenToString()
            return flat.split(":").any { it.equals(cn, ignoreCase = true) }
        }

        fun settingsIntent(): Intent = Intent(Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS)
    }
}
