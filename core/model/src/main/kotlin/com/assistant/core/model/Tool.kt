package com.assistant.core.model

import kotlinx.serialization.Serializable

@JvmInline
@Serializable
value class ValueId(val raw: String)

@JvmInline
@Serializable
value class StepId(val raw: String)

@JvmInline
@Serializable
value class TaskId(val raw: String)

@Serializable
data class LabeledValue(
    val id: ValueId,
    val type: String,
    val json: String,
    val label: Label,
    val producedBy: StepId,
)

@Serializable
data class ToolSpec(
    val name: String,
    val description: String,
    val inputSchemaJson: String,
    val outputSchemaJson: String,
    val risk: RiskTier,
    val maxSensitivityRead: Sensitivity,
    val outputTrust: Trust,
    val egress: Egress,
    val idempotency: Idempotency,
    val timeoutMs: Long,
    val requiredPermissions: List<String> = emptyList(),
    /** Argument field names that contain PRIVATE data and must be hashed in audit logs. */
    val privateArgFields: Set<String> = emptySet(),
)

data class ResolvedCall(
    val taskId: TaskId,
    val stepId: StepId,
    val spec: ToolSpec,
    val argsJson: String,
    val argsLabel: Label,
    val argsHash: String,
    val idempotencyKey: String,
    val hasLiteralUserUrl: Boolean = false,
)

@Serializable
enum class FailureCode {
    INVALID_ARGS,
    PERMISSION_DENIED,
    TIMEOUT,
    NETWORK_ERROR,
    SSRF_BLOCKED,
    VERIFICATION_FAILED,
    KILLED,
    POLICY_DENIED,
    APPROVAL_EXPIRED,
    NEEDS_RECONCILIATION,
    INTERNAL_ERROR,
}

sealed interface ToolOutcome {
    data class Success(
        val json: String,
        val label: Label,
        val type: String = "json",
        /** Optional split outputs (e.g. calendar.read separating USER times from EXTERNAL free text). */
        val additionalValues: List<AdditionalValue> = emptyList(),
    ) : ToolOutcome

    data class Failure(
        val code: FailureCode,
        val retryable: Boolean,
        val trustedDetail: String?,
    ) : ToolOutcome

    data class NeedsPermission(val permission: String) : ToolOutcome
}

data class AdditionalValue(
    val suffix: String,
    val type: String,
    val json: String,
    val label: Label,
)

data class Verification(
    val passed: Boolean,
    val evidenceJson: String,
    val failureDetail: String? = null,
)

sealed interface Reconciliation {
    data class EffectObserved(val outcome: ToolOutcome.Success) : Reconciliation
    data object NotObserved : Reconciliation
    data object Unknown : Reconciliation
}

data class ToolContext(
    val taskId: TaskId,
    val stepId: StepId,
    val idempotencyKey: String,
)

interface Tool {
    val spec: ToolSpec

    /** Must be cancellable: no blocking calls, no NonCancellable sections > 50 ms. */
    suspend fun execute(call: ResolvedCall, ctx: ToolContext): ToolOutcome

    /** Side-effect free and idempotent; may be re-run during recovery. */
    suspend fun verify(call: ResolvedCall, out: ToolOutcome.Success, ctx: ToolContext): Verification

    /** Required when idempotency == NONE: probes whether the side effect already occurred. */
    suspend fun reconcile(call: ResolvedCall, ctx: ToolContext): Reconciliation = Reconciliation.Unknown
}
