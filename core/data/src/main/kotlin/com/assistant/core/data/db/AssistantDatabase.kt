package com.assistant.core.data.db

import androidx.room.Database
import androidx.room.RoomDatabase

@Database(
    entities = [
        TaskEntity::class,
        PlanStepEntity::class,
        StepValueEntity::class,
        ApprovalEntity::class,
        AuditLogEntity::class,
        AuditCheckpointEntity::class,
        MemoryEntity::class,
        ReminderEntity::class,
        LlmUsageEntity::class,
        ActivityEventEntity::class,
        ActivitySessionEntity::class,
        ActivityDayEntity::class,
    ],
    version = 2,
    exportSchema = true,
)
abstract class AssistantDatabase : RoomDatabase() {
    abstract fun taskDao(): TaskDao
    abstract fun stepDao(): StepDao
    abstract fun valueDao(): ValueDao
    abstract fun approvalDao(): ApprovalDao
    abstract fun auditDao(): AuditDao
    abstract fun memoryDao(): MemoryDao
    abstract fun reminderDao(): ReminderDao
    abstract fun llmUsageDao(): LlmUsageDao
    abstract fun activityDao(): ActivityDao
}
