package com.assistant.core.data.di

import android.content.Context
import androidx.room.Room
import com.assistant.core.data.db.ActivityDao
import com.assistant.core.data.db.ApprovalDao
import com.assistant.core.data.db.AssistantDatabase
import com.assistant.core.data.db.AuditDao
import com.assistant.core.data.db.FtsSetup
import com.assistant.core.data.db.LlmUsageDao
import com.assistant.core.data.db.MemoryDao
import com.assistant.core.data.db.Migrations
import com.assistant.core.data.db.ReminderDao
import com.assistant.core.data.db.StepDao
import com.assistant.core.data.db.TaskDao
import com.assistant.core.data.db.ValueDao
import com.assistant.core.data.repo.RoomMemoryStore
import com.assistant.core.model.MemoryStore
import com.assistant.core.security.KeystoreKeyManager
import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import net.zetetic.database.sqlcipher.SupportOpenHelperFactory
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DataModule {

    @Provides
    @Singleton
    fun provideDatabase(
        @ApplicationContext context: Context,
        keyManager: KeystoreKeyManager,
    ): AssistantDatabase {
        System.loadLibrary("sqlcipher")
        val passphrase = keyManager.getOrCreateDbPassphrase()
        val factory = SupportOpenHelperFactory(passphrase)
        return Room.databaseBuilder(
            context,
            AssistantDatabase::class.java,
            "assistant_encrypted.db",
        )
            .openHelperFactory(factory)
            .addMigrations(Migrations.MIGRATION_1_2)
            .addCallback(FtsSetup.callback)
            .build()
            .also { passphrase.fill(0) }
    }

    @Provides fun provideTaskDao(db: AssistantDatabase): TaskDao = db.taskDao()
    @Provides fun provideStepDao(db: AssistantDatabase): StepDao = db.stepDao()
    @Provides fun provideValueDao(db: AssistantDatabase): ValueDao = db.valueDao()
    @Provides fun provideApprovalDao(db: AssistantDatabase): ApprovalDao = db.approvalDao()
    @Provides fun provideAuditDao(db: AssistantDatabase): AuditDao = db.auditDao()
    @Provides fun provideMemoryDao(db: AssistantDatabase): MemoryDao = db.memoryDao()
    @Provides fun provideReminderDao(db: AssistantDatabase): ReminderDao = db.reminderDao()
    @Provides fun provideLlmUsageDao(db: AssistantDatabase): LlmUsageDao = db.llmUsageDao()
    @Provides fun provideActivityDao(db: AssistantDatabase): ActivityDao = db.activityDao()
}

@Module
@InstallIn(SingletonComponent::class)
abstract class DataBindingsModule {
    @Binds
    @Singleton
    abstract fun bindMemoryStore(impl: RoomMemoryStore): MemoryStore
}
