package com.assistant.core.model

import kotlinx.coroutines.flow.Flow
import kotlinx.serialization.Serializable

@Serializable
enum class ModelRole {
    PLANNER,
    READER,
    RENDERER,
}

data class ModelCaps(
    val maxContextTokens: Int,
    val supportsSchemaOutput: Boolean,
    val supportsToolCalls: Boolean,
    val supportsCaching: Boolean,
)

@Serializable
data class Msg(
    val role: String, // "user" | "assistant" | "system"
    val content: String,
)

@Serializable
data class ToolDef(
    val name: String,
    val description: String,
    val inputSchemaJson: String,
)

data class LlmRequest(
    val role: ModelRole,
    val system: String,
    val messages: List<Msg>,
    val tools: List<ToolDef> = emptyList(),
    val outputSchemaJson: String? = null,
    val maxTokens: Int = 2048,
    val taskId: TaskId? = null,
    val maxSensitivity: Sensitivity = Sensitivity.PUBLIC,
)

data class LlmUsage(
    val tokensIn: Int,
    val tokensOut: Int,
    val costMicros: Long,
    val latencyMs: Long,
    val provider: String,
    val model: String,
)

data class LlmResponse(
    val text: String,
    val usage: LlmUsage,
)

sealed interface LlmEvent {
    data class TextDelta(val text: String) : LlmEvent
    data class Usage(val usage: LlmUsage) : LlmEvent
    data object Done : LlmEvent
    data class Error(val message: String, val retryable: Boolean) : LlmEvent
}

interface ModelTier {
    val id: String
    val capabilities: ModelCaps
    suspend fun complete(req: LlmRequest): LlmResponse
    fun stream(req: LlmRequest): Flow<LlmEvent>
}

interface ModelRouter {
    fun tierFor(role: ModelRole): ModelTier
}
