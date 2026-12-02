package com.assistant.reports

import com.assistant.core.data.db.ActivityEventEntity
import com.assistant.core.data.db.AssistantDatabase
import io.mockk.mockk
import org.junit.Assert.assertEquals
import org.junit.Test

class SessioniserTest {
    private val sessioniser = Sessioniser(db = mockk<AssistantDatabase>(relaxed = true), activityDao = mockk(relaxed = true))

    @Test
    fun `merges foreground and background events into classified sessions`() {
        val events = listOf(
            ActivityEventEntity("1", 1_000L, "USAGE_STATS", "com.whatsapp", "FOREGROUND", "", "PERSONAL"),
            ActivityEventEntity("2", 61_000L, "USAGE_STATS", "com.whatsapp", "BACKGROUND", "", "PERSONAL"),
            ActivityEventEntity("3", 70_000L, "USAGE_STATS", "com.google.android.youtube", "FOREGROUND", "", "PERSONAL"),
            ActivityEventEntity("4", 190_000L, "USAGE_STATS", "com.google.android.youtube", "BACKGROUND", "", "PERSONAL"),
        )

        val sessions = sessioniser.buildSessions(events)
        assertEquals(2, sessions.size)
        assertEquals("COMMUNICATION", sessions[0].category)
        assertEquals(60_000L, sessions[0].endTs - sessions[0].startTs)
        assertEquals("MEDIA", sessions[1].category)
        assertEquals(120_000L, sessions[1].endTs - sessions[1].startTs)
    }
}
