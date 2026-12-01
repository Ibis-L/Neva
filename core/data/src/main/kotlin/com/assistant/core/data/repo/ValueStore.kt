package com.assistant.core.data.repo

import com.assistant.core.data.db.StepValueEntity
import com.assistant.core.data.db.ValueDao
import com.assistant.core.model.Label
import com.assistant.core.model.LabeledValue
import com.assistant.core.model.Sensitivity
import com.assistant.core.model.StepId
import com.assistant.core.model.TaskId
import com.assistant.core.model.Trust
import com.assistant.core.model.ValueId
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ValueStore @Inject constructor(
    private val valueDao: ValueDao,
) {
    private val json = Json { ignoreUnknownKeys = true }

    suspend fun put(
        taskId: TaskId,
        stepId: StepId,
        valueId: ValueId,
        type: String,
        payloadJson: String,
        label: Label,
    ) {
        val expiresAt = if (label.trust == Trust.EXTERNAL) {
            System.currentTimeMillis() + EXTERNAL_TTL_MS
        } else {
            null
        }
        valueDao.insert(
            StepValueEntity(
                id = valueId.raw,
                taskId = taskId.raw,
                stepId = stepId.raw,
                type = type,
                json = payloadJson,
                trust = label.trust.name,
                sensitivity = label.sensitivity.name,
                sourcesJson = json.encodeToString(label.sources.toList()),
                expiresAt = expiresAt,
            ),
        )
    }

    suspend fun get(valueId: ValueId): LabeledValue? {
        val entity = valueDao.getById(valueId.raw) ?: return null
        val sources = runCatching { json.decodeFromString<List<String>>(entity.sourcesJson).toSet() }
            .getOrDefault(emptySet())
        return LabeledValue(
            id = ValueId(entity.id),
            type = entity.type,
            json = entity.json ?: "{}",
            label = Label(
                trust = Trust.valueOf(entity.trust),
                sensitivity = Sensitivity.valueOf(entity.sensitivity),
                sources = sources,
            ),
            producedBy = StepId(entity.stepId),
        )
    }

    companion object {
        private const val EXTERNAL_TTL_MS = 7L * 24 * 60 * 60 * 1000L
    }
}
