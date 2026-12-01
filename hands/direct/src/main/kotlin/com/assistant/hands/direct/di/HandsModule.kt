package com.assistant.hands.direct.di

import com.assistant.core.model.Tool
import com.assistant.hands.direct.calendar.CalendarReadTool
import com.assistant.hands.direct.memory.MemorySaveTool
import com.assistant.hands.direct.memory.MemorySearchTool
import com.assistant.hands.direct.reminder.ReminderCreateTool
import com.assistant.hands.direct.time.TimeNowTool
import com.assistant.hands.direct.web.WebFetchTool
import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import dagger.multibindings.IntoSet
import java.time.Clock
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object HandsProvidesModule {
    @Provides
    @Singleton
    fun provideClock(): Clock = Clock.systemDefaultZone()
}

@Module
@InstallIn(SingletonComponent::class)
abstract class HandsBindingsModule {
    @Binds @IntoSet abstract fun bindTimeNow(impl: TimeNowTool): Tool
    @Binds @IntoSet abstract fun bindCalendarRead(impl: CalendarReadTool): Tool
    @Binds @IntoSet abstract fun bindWebFetch(impl: WebFetchTool): Tool
    @Binds @IntoSet abstract fun bindMemorySave(impl: MemorySaveTool): Tool
    @Binds @IntoSet abstract fun bindMemorySearch(impl: MemorySearchTool): Tool
    @Binds @IntoSet abstract fun bindReminderCreate(impl: ReminderCreateTool): Tool
}
