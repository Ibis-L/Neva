package com.assistant.hands.direct.memory

import com.assistant.core.model.Egress
import com.assistant.core.model.FailureCode
import com.assistant.core.model.Idempotency
import com.assistant.core.model.Label
import com.assistant.core.model.MemoryEntry
import com.assistant.core.model.MemoryStore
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
import kotlinx.serialization.json.buildJsonArray
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.contentOrNull
import kotlinx.serialization.json.intOrNull
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import kotlinx.serialization.json.put
import javax.inject.Inject

class MemorySaveTool @Inject constructor(
    private val memoryStore: MemoryStore,
) : Tool {
    private val json = Json { ignoreUnknownKeys = true }

    override val spec = ToolSpec(
        name = "memory.save",
        description = "Saves a concise note or fact to local encrypted memory.",
        inputSchemaJson = """{"type":"object","properties":{"content":{"type":"string"},"tags":{"type":"string"}},"required":["content"]}""",
        outputSchemaJson = """{"type":"object","properties":{"memoryId":{"type":"integer"}}}""",
        risk = RiskTier.REVERSIBLE,
        maxSensitivityRead = Sensitivity.PERSONAL,
        outputTrust = Trust.USER,
        egress = Egress.NONE,
        idempotency = Idempotency.KEYED,
        timeoutMs = 3_000L,
        privateArgFields = setOf("content"),
    )

    override suspend fun execute(call: ResolvedCall, ctx: ToolContext): ToolOutcome {
        val args = runCatching { json.parseToJsonElement(call.argsJson).jsonObject }.getOrNull()
            ?: return ToolOutcome.Failure(FailureCode.INVALID_ARGS, false, "Invalid JSON")
        val content = args["content"]?.jsonPrimitive?.contentOrNull?.trim().orEmpty()
        val tags = args["tags"]?.jsonPrimitive?.contentOrNull?.trim().orEmpty()
        if (content.isEmpty()) {
            return ToolOutcome.Failure(FailureCode.INVALID_ARGS, false, "content is required")
        }

        val id = memoryStore.write(
            MemoryEntry(
                content = content,
                tags = tags,
                label = call.argsLabel,
                idempotencyKey = ctx.idempotencyKey,
                createdAt = System.currentTimeMillis(),
            ),
        )
        return ToolOutcome.Success(
            json = buildJsonObject { put("memoryId", id) }.toString(),
            label = call.argsLabel,
            type = "MemorySaved",
        )
    }

    override suspend fun verify(call: ResolvedCall, out: ToolOutcome.Success, ctx: ToolContext): Verification =
        Verification(passed = !out.json.contains("-1"), evidenceJson = out.json)
}

class MemorySearchTool @Inject constructor(
    private val memoryStore: MemoryStore,
) : Tool {
    private val json = Json { ignoreUnknownKeys = true }

    override val spec = ToolSpec(
        name = "memory.search",
        description = "Searches saved local memories using FTS5 BM25 ranking.",
        inputSchemaJson = """{"type":"object","properties":{"query":{"type":"string"},"limit":{"type":"integer"}},"required":["query"]}""",
        outputSchemaJson = """{"type":"object","properties":{"items":{"type":"array"}}}""",
        risk = RiskTier.READ,
        maxSensitivityRead = Sensitivity.PRIVATE,
        outputTrust = Trust.USER,
        egress = Egress.NONE,
        idempotency = Idempotency.PURE,
        timeoutMs = 3_000L,
    )

    override suspend fun execute(call: ResolvedCall, ctx: ToolContext): ToolOutcome {
        val args = runCatching { json.parseToJsonElement(call.argsJson).jsonObject }.getOrNull()
            ?: return ToolOutcome.Failure(FailureCode.INVALID_ARGS, false, "Invalid JSON")
        val query = args["query"]?.jsonPrimitive?.contentOrNull.orEmpty()
        val limit = (args["limit"]?.jsonPrimitive?.intOrNull ?: 10).coerceIn(1, 10)

        val entries = memoryStore.recall(query, limit)
        var maxLabel = Label(Trust.USER, Sensitivity.PUBLIC, setOf("memory.search"))
        for (e in entries) {
            maxLabel = maxLabel join e.label
        }

        val payload = buildJsonObject {
            put(
                "items",
                buildJsonArray {
                    for (e in entries) {
                        add(
                            buildJsonObject {
                                put("id", e.id)
                                put("content", e.content)
                                put("tags", e.tags)
                                put("trust", e.label.trust.name)
                            },
                        )
                    }
                },
            )
        }.toString()

        return ToolOutcome.Success(json = payload, label = maxLabel, type = "MemoryResults")
    }

    override suspend fun verify(call: ResolvedCall, out: ToolOutcome.Success, ctx: ToolContext): Verification =
        Verification(passed = true, evidenceJson = """{"tool":"memory.search","ok":true}""")
}
