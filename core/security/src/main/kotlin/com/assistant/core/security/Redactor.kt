package com.assistant.core.security

import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.buildJsonObject
import java.security.MessageDigest

object Redactor {
    private val json = Json { ignoreUnknownKeys = true }

    fun sha256Hex(input: String): String =
        MessageDigest.getInstance("SHA-256")
            .digest(input.toByteArray(Charsets.UTF_8))
            .joinToString("") { "%02x".format(it) }

    fun redactArgsJson(argsJson: String, privateFields: Set<String>): String {
        if (privateFields.isEmpty()) return argsJson.take(512)
        val parsed = runCatching { json.parseToJsonElement(argsJson) }.getOrNull()
        if (parsed !is JsonObject) return "sha256:${sha256Hex(argsJson).take(16)}"
        val redacted = buildJsonObject {
            for ((k, v) in parsed) {
                if (k in privateFields) {
                    put(k, JsonPrimitive("sha256:${sha256Hex(v.toString()).take(16)}"))
                } else {
                    put(k, v)
                }
            }
        }
        return redacted.toString().take(512)
    }

    fun capSummary(summary: String): String =
        summary.replace('\n', ' ').trim().take(280)
}
