package com.assistant.brain.cloud.provider

import com.assistant.brain.cloud.SseFrame
import com.assistant.core.model.LlmRequest
import com.assistant.core.model.LlmResponse
import com.assistant.core.model.LlmUsage
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.buildJsonArray
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.contentOrNull
import kotlinx.serialization.json.intOrNull
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import kotlinx.serialization.json.put

enum class CloudProviderKind {
    GEMINI,
    OPENAI,
    ANTHROPIC,
}

interface LlmProviderAdapter {
    val providerName: String
    fun endpoint(modelId: String, streaming: Boolean, apiKey: String): String
    fun headers(apiKey: String): Map<String, String>
    fun buildRequestBody(modelId: String, req: LlmRequest, streaming: Boolean): String
    fun parseCompleteResponse(modelId: String, body: String, latencyMs: Long): LlmResponse
    fun parseStreamDelta(frame: SseFrame): String?
}

class GeminiAdapter(
    private val json: Json = Json { ignoreUnknownKeys = true },
) : LlmProviderAdapter {
    override val providerName = "gemini"

    override fun endpoint(modelId: String, streaming: Boolean, apiKey: String): String {
        val method = if (streaming) "streamGenerateContent?alt=sse&key=$apiKey" else "generateContent?key=$apiKey"
        return "https://generativelanguage.googleapis.com/v1beta/models/$modelId:$method"
    }

    override fun headers(apiKey: String): Map<String, String> = mapOf(
        "Content-Type" to "application/json",
    )

    override fun buildRequestBody(modelId: String, req: LlmRequest, streaming: Boolean): String {
        val body = buildJsonObject {
            put(
                "systemInstruction",
                buildJsonObject {
                    put("parts", buildJsonArray { add(buildJsonObject { put("text", req.system) }) })
                },
            )
            put(
                "contents",
                buildJsonArray {
                    for (m in req.messages) {
                        add(
                            buildJsonObject {
                                put("role", if (m.role == "assistant") "model" else "user")
                                put("parts", buildJsonArray { add(buildJsonObject { put("text", m.content) }) })
                            },
                        )
                    }
                },
            )
            put(
                "generationConfig",
                buildJsonObject {
                    put("maxOutputTokens", req.maxTokens)
                    if (req.outputSchemaJson != null) {
                        put("responseMimeType", "application/json")
                    }
                },
            )
        }
        return body.toString()
    }

    override fun parseCompleteResponse(modelId: String, body: String, latencyMs: Long): LlmResponse {
        val root = json.parseToJsonElement(body).jsonObject
        val text = root["candidates"]?.jsonArray?.firstOrNull()?.jsonObject
            ?.get("content")?.jsonObject
            ?.get("parts")?.jsonArray?.firstOrNull()?.jsonObject
            ?.get("text")?.jsonPrimitive?.contentOrNull.orEmpty()
        val usageMeta = root["usageMetadata"]?.jsonObject
        val tokensIn = usageMeta?.get("promptTokenCount")?.jsonPrimitive?.intOrNull ?: 0
        val tokensOut = usageMeta?.get("candidatesTokenCount")?.jsonPrimitive?.intOrNull ?: 0
        return LlmResponse(
            text = text,
            usage = LlmUsage(tokensIn, tokensOut, estimateCost(tokensIn, tokensOut), latencyMs, providerName, modelId),
        )
    }

    override fun parseStreamDelta(frame: SseFrame): String? {
        val root = runCatching { json.parseToJsonElement(frame.data).jsonObject }.getOrNull() ?: return null
        return root["candidates"]?.jsonArray?.firstOrNull()?.jsonObject
            ?.get("content")?.jsonObject
            ?.get("parts")?.jsonArray?.firstOrNull()?.jsonObject
            ?.get("text")?.jsonPrimitive?.contentOrNull
    }

    private fun estimateCost(inTok: Int, outTok: Int): Long = (inTok * 15L + outTok * 60L) / 100L
}

class OpenAiAdapter(
    private val json: Json = Json { ignoreUnknownKeys = true },
) : LlmProviderAdapter {
    override val providerName = "openai"

    override fun endpoint(modelId: String, streaming: Boolean, apiKey: String): String =
        "https://api.openai.com/v1/chat/completions"

    override fun headers(apiKey: String): Map<String, String> = mapOf(
        "Content-Type" to "application/json",
        "Authorization" to "Bearer $apiKey",
    )

    override fun buildRequestBody(modelId: String, req: LlmRequest, streaming: Boolean): String {
        val body = buildJsonObject {
            put("model", modelId)
            put("stream", streaming)
            put("max_tokens", req.maxTokens)
            if (req.outputSchemaJson != null) {
                put("response_format", buildJsonObject { put("type", "json_object") })
            }
            put(
                "messages",
                buildJsonArray {
                    add(buildJsonObject { put("role", "system"); put("content", req.system) })
                    for (m in req.messages) {
                        add(buildJsonObject { put("role", m.role); put("content", m.content) })
                    }
                },
            )
        }
        return body.toString()
    }

    override fun parseCompleteResponse(modelId: String, body: String, latencyMs: Long): LlmResponse {
        val root = json.parseToJsonElement(body).jsonObject
        val text = root["choices"]?.jsonArray?.firstOrNull()?.jsonObject
            ?.get("message")?.jsonObject
            ?.get("content")?.jsonPrimitive?.contentOrNull.orEmpty()
        val usage = root["usage"]?.jsonObject
        val tokensIn = usage?.get("prompt_tokens")?.jsonPrimitive?.intOrNull ?: 0
        val tokensOut = usage?.get("completion_tokens")?.jsonPrimitive?.intOrNull ?: 0
        return LlmResponse(
            text = text,
            usage = LlmUsage(tokensIn, tokensOut, (tokensIn * 25L + tokensOut * 100L) / 100L, latencyMs, providerName, modelId),
        )
    }

    override fun parseStreamDelta(frame: SseFrame): String? {
        val root = runCatching { json.parseToJsonElement(frame.data).jsonObject }.getOrNull() ?: return null
        return root["choices"]?.jsonArray?.firstOrNull()?.jsonObject
            ?.get("delta")?.jsonObject
            ?.get("content")?.jsonPrimitive?.contentOrNull
    }
}

class AnthropicAdapter(
    private val json: Json = Json { ignoreUnknownKeys = true },
) : LlmProviderAdapter {
    override val providerName = "anthropic"

    override fun endpoint(modelId: String, streaming: Boolean, apiKey: String): String =
        "https://api.anthropic.com/v1/messages"

    override fun headers(apiKey: String): Map<String, String> = mapOf(
        "Content-Type" to "application/json",
        "x-api-key" to apiKey,
        "anthropic-version" to "2023-06-01",
    )

    override fun buildRequestBody(modelId: String, req: LlmRequest, streaming: Boolean): String {
        val body = buildJsonObject {
            put("model", modelId)
            put("stream", streaming)
            put("max_tokens", req.maxTokens)
            put("system", req.system)
            put(
                "messages",
                buildJsonArray {
                    for (m in req.messages) {
                        add(buildJsonObject { put("role", m.role); put("content", m.content) })
                    }
                },
            )
        }
        return body.toString()
    }

    override fun parseCompleteResponse(modelId: String, body: String, latencyMs: Long): LlmResponse {
        val root = json.parseToJsonElement(body).jsonObject
        val text = root["content"]?.jsonArray?.firstOrNull()?.jsonObject
            ?.get("text")?.jsonPrimitive?.contentOrNull.orEmpty()
        val usage = root["usage"]?.jsonObject
        val tokensIn = usage?.get("input_tokens")?.jsonPrimitive?.intOrNull ?: 0
        val tokensOut = usage?.get("output_tokens")?.jsonPrimitive?.intOrNull ?: 0
        return LlmResponse(
            text = text,
            usage = LlmUsage(tokensIn, tokensOut, (tokensIn * 30L + tokensOut * 150L) / 100L, latencyMs, providerName, modelId),
        )
    }

    override fun parseStreamDelta(frame: SseFrame): String? {
        val root = runCatching { json.parseToJsonElement(frame.data).jsonObject }.getOrNull() ?: return null
        return root["delta"]?.jsonObject?.get("text")?.jsonPrimitive?.contentOrNull
    }
}
