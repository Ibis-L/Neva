package com.assistant.hands.direct.time

import com.assistant.core.model.Egress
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
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put
import java.time.Clock
import java.time.ZonedDateTime
import java.time.format.DateTimeFormatter
import javax.inject.Inject

class TimeNowTool @Inject constructor(
    private val clock: Clock,
) : Tool {
    override val spec = ToolSpec(
        name = "time.now",
        description = "Returns the current local date, time, timezone, and day of week.",
        inputSchemaJson = """{"type":"object","properties":{},"additionalProperties":false}""",
        outputSchemaJson = """{"type":"object","properties":{"iso":{"type":"string"},"zone":{"type":"string"},"weekday":{"type":"string"},"epochMs":{"type":"integer"}}}""",
        risk = RiskTier.READ,
        maxSensitivityRead = Sensitivity.PUBLIC,
        outputTrust = Trust.SYSTEM,
        egress = Egress.NONE,
        idempotency = Idempotency.PURE,
        timeoutMs = 2_000L,
    )

    override suspend fun execute(call: ResolvedCall, ctx: ToolContext): ToolOutcome {
        val now = ZonedDateTime.now(clock)
        val payload = buildJsonObject {
            put("iso", now.format(DateTimeFormatter.ISO_OFFSET_DATE_TIME))
            put("zone", now.zone.id)
            put("weekday", now.dayOfWeek.name)
            put("epochMs", now.toInstant().toEpochMilli())
        }.toString()
        return ToolOutcome.Success(
            json = payload,
            label = Label(Trust.SYSTEM, Sensitivity.PUBLIC, setOf("time.now")),
            type = "TimeInfo",
        )
    }

    override suspend fun verify(call: ResolvedCall, out: ToolOutcome.Success, ctx: ToolContext): Verification =
        Verification(passed = out.json.contains("epochMs"), evidenceJson = """{"tool":"time.now","ok":true}""")
}
