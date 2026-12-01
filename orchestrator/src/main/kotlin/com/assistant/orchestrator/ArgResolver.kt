package com.assistant.orchestrator

import com.assistant.core.data.repo.ValueStore
import com.assistant.core.model.Label
import com.assistant.core.model.PlanStep
import com.assistant.core.model.ResolvedCall
import com.assistant.core.model.TaskId
import com.assistant.core.model.ToolSpec
import com.assistant.core.model.ValueId
import com.assistant.core.security.Redactor
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.buildJsonArray
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.contentOrNull
import kotlinx.serialization.json.jsonPrimitive
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Resolves `$v<id>` references inside step argument templates from ValueStore,
 * computes the joined Label over all referenced values, and hashes the resolved args.
 */
@Singleton
class ArgResolver @Inject constructor(
    private val valueStore: ValueStore,
) {
    private val json = Json { ignoreUnknownKeys = true }
    private val refRegex = Regex("^\\$(v_[A-Za-z0-9_-]+)(?:\\.([A-Za-z0-9_]+))?$")

    suspend fun resolve(
        taskId: TaskId,
        step: PlanStep,
        spec: ToolSpec,
        userPrompt: String,
    ): ResolvedCall {
        var joinedLabel = Label.USER_PUBLIC
        val templateElement = runCatching { json.parseToJsonElement(step.argsTemplateJson) }
            .getOrElse { buildJsonObject {} }

        suspend fun resolveElement(el: JsonElement): JsonElement = when (el) {
            is JsonPrimitive -> {
                if (!el.isString) {
                    el
                } else {
                    val match = refRegex.matchEntire(el.content)
                    if (match != null) {
                        val valId = ValueId(match.groupValues[1])
                        val field = match.groupValues.getOrNull(2)?.takeIf { it.isNotEmpty() }
                        val stored = valueStore.get(valId)
                        if (stored != null) {
                            joinedLabel = joinedLabel join stored.label
                            val parsedVal = runCatching { json.parseToJsonElement(stored.json) }.getOrNull()
                            if (field != null && parsedVal is JsonObject) {
                                parsedVal[field] ?: JsonPrimitive(stored.json)
                            } else {
                                parsedVal ?: JsonPrimitive(stored.json)
                            }
                        } else {
                            el
                        }
                    } else {
                        el
                    }
                }
            }
            is JsonObject -> buildJsonObject {
                for ((k, v) in el) put(k, resolveElement(v))
            }
            is JsonArray -> buildJsonArray {
                for (item in el) add(resolveElement(item))
            }
        }

        val resolvedEl = resolveElement(templateElement)
        val resolvedJson = resolvedEl.toString()
        val argsHash = Redactor.sha256Hex(resolvedJson)

        val hasLiteralUserUrl = if (spec.name == "web.fetch" && resolvedEl is JsonObject) {
            val url = resolvedEl["url"]?.jsonPrimitive?.contentOrNull
            url != null && joinedLabel.trust != com.assistant.core.model.Trust.EXTERNAL && userPrompt.contains(url)
        } else {
            false
        }

        return ResolvedCall(
            taskId = taskId,
            stepId = step.id,
            spec = spec,
            argsJson = resolvedJson,
            argsLabel = joinedLabel,
            argsHash = argsHash,
            idempotencyKey = step.idempotencyKey,
            hasLiteralUserUrl = hasLiteralUserUrl,
        )
    }
}
