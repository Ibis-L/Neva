package com.assistant.brain.cloud

import com.assistant.core.data.db.LlmUsageDao
import com.assistant.core.data.db.LlmUsageEntity
import com.assistant.core.model.LlmRequest
import com.assistant.core.model.LlmUsage
import com.assistant.core.model.Sensitivity
import com.assistant.core.model.TaskId
import com.assistant.core.security.TinkVault
import javax.inject.Inject
import javax.inject.Singleton

class CloudPrivacyBlockedException(message: String) : IllegalStateException(message)

@Singleton
class BudgetTracker @Inject constructor(
    private val usageDao: LlmUsageDao,
    private val vault: TinkVault,
) {
    fun enforceCloudPrivacy(req: LlmRequest) {
        val excludePrivate = vault.getBoolean(TinkVault.KEY_EXCLUDE_PRIVATE_FROM_CLOUD, default = false)
        if (excludePrivate && req.maxSensitivity == Sensitivity.PRIVATE) {
            throw CloudPrivacyBlockedException(
                "Cloud call blocked: 'Exclude PRIVATE from cloud calls' is enabled in Settings.",
            )
        }
    }

    suspend fun recordUsage(taskId: TaskId?, role: String, usage: LlmUsage) {
        usageDao.insert(
            LlmUsageEntity(
                taskId = taskId?.raw,
                role = role,
                provider = usage.provider,
                model = usage.model,
                tokensIn = usage.tokensIn,
                tokensOut = usage.tokensOut,
                costMicros = usage.costMicros,
                latencyMs = usage.latencyMs,
                ts = System.currentTimeMillis(),
            ),
        )
    }

    suspend fun getTaskTokens(taskId: TaskId): Int = usageDao.taskTokens(taskId.raw)
    suspend fun getTaskCostMicros(taskId: TaskId): Long = usageDao.taskCostMicros(taskId.raw)
}
