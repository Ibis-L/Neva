package com.assistant.core.model

import kotlinx.serialization.Serializable

@Serializable
enum class StepKind {
    TOOL,
    READER,
    RENDER,
}

@Serializable
enum class StepStatus {
    PENDING,
    AWAITING_APPROVAL,
    RUNNING,
    VERIFYING,
    COMPLETED,
    FAILED,
    CANCELLED,
    NEEDS_RECONCILIATION,
}

@Serializable
enum class TaskStatus {
    PLANNING,
    RUNNING,
    AWAITING_APPROVAL,
    COMPLETED,
    FAILED,
    CANCELLED,
    NEEDS_RECONCILIATION,
}

@Serializable
data class TaskBudget(
    val maxToolCalls: Int = 20,
    val maxWallTimeMs: Long = 5 * 60 * 1000L,
    val maxTokens: Int = 60_000,
    val maxCostMicros: Long = 500_000L, // $0.50 default cap per task
)

@Serializable
data class PlanStep(
    val id: StepId,
    val taskId: TaskId,
    val orderIndex: Int,
    val kind: StepKind,
    val toolName: String,
    val argsTemplateJson: String,
    val argsTemplateHash: String,
    val dependsOn: List<StepId> = emptyList(),
    val riskTier: RiskTier,
    val status: StepStatus = StepStatus.PENDING,
    val idempotencyKey: String,
    val attemptCount: Int = 0,
    val evidenceJson: String? = null,
    val errorCode: FailureCode? = null,
    val outputValueId: ValueId? = null,
)

@Serializable
data class PlanChecklist(
    val taskId: TaskId,
    val userPrompt: String,
    val steps: List<PlanStep>,
    val budget: TaskBudget = TaskBudget(),
    val replanCount: Int = 0,
    val status: TaskStatus = TaskStatus.PLANNING,
)
