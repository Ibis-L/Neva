package com.assistant.app.work

import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import androidx.core.app.NotificationCompat
import androidx.hilt.work.HiltWorker
import androidx.work.CoroutineWorker
import androidx.work.Data
import androidx.work.ExistingWorkPolicy
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkInfo
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import com.assistant.core.data.db.ReminderDao
import com.assistant.hands.direct.reminder.ReminderScheduler
import dagger.Binds
import dagger.Module
import dagger.assisted.Assisted
import dagger.assisted.AssistedInject
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.util.concurrent.TimeUnit
import javax.inject.Inject
import javax.inject.Singleton

@HiltWorker
class ReminderWorker @AssistedInject constructor(
    @Assisted private val context: Context,
    @Assisted params: WorkerParameters,
    private val reminderDao: ReminderDao,
) : CoroutineWorker(context, params) {

    override suspend fun doWork(): Result {
        val reminderId = inputData.getString("reminder_id") ?: return Result.failure()
        val title = inputData.getString("title") ?: "Reminder"

        val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        val channel = NotificationChannel(
            CHANNEL_ID,
            "Assistant Reminders",
            NotificationManager.IMPORTANCE_HIGH,
        )
        manager.createNotificationChannel(channel)

        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(android.R.drawable.ic_lock_idle_alarm)
            .setContentTitle("Reminder")
            .setContentText(title)
            .setAutoCancel(true)
            .build()

        manager.notify(reminderId.hashCode(), notification)
        reminderDao.updateStatus(reminderId, "FIRED")
        return Result.success()
    }

    companion object {
        private const val CHANNEL_ID = "assistant_reminders"
    }
}

@Singleton
class WorkReminderScheduler @Inject constructor(
    @ApplicationContext private val context: Context,
) : ReminderScheduler {
    override suspend fun scheduleUnique(workName: String, reminderId: String, title: String, delayMs: Long) {
        val req = OneTimeWorkRequestBuilder<ReminderWorker>()
            .setInitialDelay(delayMs, TimeUnit.MILLISECONDS)
            .addTag("assistant_reminder")
            .setInputData(
                Data.Builder()
                    .putString("reminder_id", reminderId)
                    .putString("title", title)
                    .build(),
            )
            .build()
        WorkManager.getInstance(context).enqueueUniqueWork(workName, ExistingWorkPolicy.KEEP, req)
    }

    override suspend fun cancelUnique(workName: String) {
        WorkManager.getInstance(context).cancelUniqueWork(workName)
    }

    override suspend fun isEnqueued(workName: String): Boolean = withContext(Dispatchers.IO) {
        val infos = WorkManager.getInstance(context).getWorkInfosForUniqueWork(workName).get()
        infos.any { it.state == WorkInfo.State.ENQUEUED || it.state == WorkInfo.State.RUNNING }
    }
}

@Module
@InstallIn(SingletonComponent::class)
abstract class WorkBindingsModule {
    @Binds
    @Singleton
    abstract fun bindReminderScheduler(impl: WorkReminderScheduler): ReminderScheduler
}
