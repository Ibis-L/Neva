package com.assistant.hands.direct.reminder

import com.assistant.core.data.db.ReminderDao
import com.assistant.core.data.db.ReminderEntity
import com.assistant.core.model.Egress
import com.assistant.core.model.FailureCode
import com.assistant.core.model.Idempotency
import com.assistant.core.model.Label
import com.assistant.core.model.ResolvedCall
import com.assistant.core.model.RiskTier
import com.assistant.core.model.Sensitivity
import com.assistant.core.model.Tool
import com.assistant.core.model.ToolContext
import com.assistant.core.model.ToolOutcome
import com.assistant.core.model.ToolSpec
import com.assistant.core.model.Trust
import com.assistant.core.model.Verification
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.contentOrNull
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import kotlinx.serialization.json.longOrNull
import kotlinx.serialization.json.put
import java.util.UUID
import javax.inject.Inject

interface ReminderScheduler {
    suspend fun scheduleUnique(workName: String, reminderId: String, title: String, delayMs: Long)
    suspend fun cancelUnique(workName: String)
    suspend fun isEnqueued(workName: String): Boolean
}

class ReminderCreateTool @Inject constructor(
    private val reminderDao: ReminderDao,
    private val scheduler: ReminderScheduler,
) : Tool {
    private val json = Json { ignoreUnknownKeys = true }

    override val spec = ToolSpec(
        name = "reminder.create",
        description = "Schedules a future reminder notification (inexact under Doze via WorkManager).",
        inputSchemaJson = """{"type":"object","properties":{"title":{"type":"string"},"triggerAtMs":{"type":"integer"}},"required":["title","triggerAtMs"]}""",
        outputSchemaJson = """{"type":"object","properties":{"reminderId":{"type":"string"},"workName":{"type":"string"},"precision":{"type":"string"}}}""",
        risk = RiskTier.REVERSIBLE,
        maxSensitivityRead = Sensitivity.PERSONAL,
        outputTrust = Trust.SYSTEM,
        egress = Egress.NONE,
        idempotency = Idempotency.KEYED,
        timeoutMs = 5_000L,
        privateArgFields = setOf("title"),
    )

    override suspend fun execute(call: ResolvedCall, ctx: ToolContext): ToolOutcome {
        val args = runCatching { json.parseToJsonElement(call.argsJson).jsonObject }.getOrNull()
            ?: return ToolOutcome.Failure(FailureCode.INVALID_ARGS, false, "Invalid JSON")
        val title = args["title"]?.jsonPrimitive?.contentOrNull?.trim().orEmpty()
        val triggerAtMs = args["triggerAtMs"]?.jsonPrimitive?.longOrNull
        val now = System.currentTimeMillis()
        if (title.isEmpty() || triggerAtMs == null || triggerAtMs <= now || triggerAtMs > now + ONE_YEAR_MS) {
            return ToolOutcome.Failure(
                FailureCode.INVALID_ARGS,
                false,
                "Reminder time must be in the future and within 1 year.",
            )
        }

        val existing = reminderDao.getByIdempotencyKey(ctx.idempotencyKey)
        val reminderId = existing?.id ?: UUID.randomUUID().toString()
        val workName = "reminder_${ctx.idempotencyKey}"

        if (existing == null) {
            reminderDao.insertIgnore(
                ReminderEntity(
                    id = reminderId,
                    title = title,
                    triggerAt = triggerAtMs,
                    status = "SCHEDULED",
                    idempotencyKey = ctx.idempotencyKey,
                    undoUntil = now + UNDO_WINDOW_MS,
                    workName = workName,
                ),
            )
        }

        val delayMs = (triggerAtMs - now).coerceAtLeast(1_000L)
        scheduler.scheduleUnique(workName, reminderId, title, delayMs)

        return ToolOutcome.Success(
            json = buildJsonObject {
                put("reminderId", reminderId)
                put("workName", workName)
                put("precision", "workmanager_inexact")
            }.toString(),
            label = Label(Trust.SYSTEM, Sensitivity.PERSONAL, setOf("reminder.create")),
            type = "ReminderScheduled",
        )
    }

    override suspend fun verify(call: ResolvedCall, out: ToolOutcome.Success, ctx: ToolContext): Verification {
        val row = reminderDao.getByIdempotencyKey(ctx.idempotencyKey)
        val enqueued = row?.let { scheduler.isEnqueued(it.workName) } ?: false
        return if (row != null && row.status == "SCHEDULED" && enqueued) {
            Verification(passed = true, evidenceJson = """{"reminderId":"${row.id}","status":"SCHEDULED"}""")
        } else {
            Verification(passed = false, evidenceJson = "{}", failureDetail = "Reminder row or WorkInfo missing")
        }
    }

    companion object {
        private const val ONE_YEAR_MS = 365L * 24 * 60 * 60 * 1000L
        private const val UNDO_WINDOW_MS = 10 * 60 * 1000L
    }
}
