package com.assistant.core.model

import kotlinx.serialization.Serializable

@Serializable
enum class DenyReason {
    KILLED,
    NOT_IN_PLAN,
    BAD_ARGS,
    MISSING_PERMISSION,
}

@Serializable
enum class AskReason {
    BUDGET,
    FINANCIAL_OR_SECURITY,
    EXFIL_RISK,
    ATTACKER_CONTROLLED_DESTINATION_OR_PAYLOAD,
    UNKNOWN_HOST,
    IRREVERSIBLE_ACTION,
    UNTRUSTED_SIDE_EFFECT,
}

sealed interface PolicyDecision {
    data object Allow : PolicyDecision
    data class AllowWithUndo(val undoWindowMs: Long = 10 * 60 * 1000L) : PolicyDecision
    data class Ask(
        val reason: AskReason,
        val detail: String,
        val requiresReauth: Boolean = false,
    ) : PolicyDecision
    data class Deny(val reason: DenyReason, val detail: String) : PolicyDecision
}

data class PolicyEnvironment(
    val killSwitchActive: Boolean,
    val toolCallsUsed: Int,
    val wallTimeElapsedMs: Long,
    val tokensUsed: Int,
    val costMicrosUsed: Long,
    val budget: TaskBudget,
    val hostAllowlist: Set<String>,
    val missingPermissions: Set<String> = emptySet(),
    val excludePrivateFromCloud: Boolean = false,
)
