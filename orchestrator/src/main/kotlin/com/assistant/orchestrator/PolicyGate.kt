package com.assistant.orchestrator

import com.assistant.core.model.AskReason
import com.assistant.core.model.DenyReason
import com.assistant.core.model.Egress
import com.assistant.core.model.PlanStep
import com.assistant.core.model.PolicyDecision
import com.assistant.core.model.PolicyEnvironment
import com.assistant.core.model.ResolvedCall
import com.assistant.core.model.RiskTier
import com.assistant.core.model.Sensitivity
import com.assistant.core.model.Trust
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.contentOrNull
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import java.net.URI
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Pure, deterministic PolicyGate implementing Section 6 rules in strict order.
 * Never inspects tool names for security decisions (except host allowlist for web.fetch);
 * relies on ToolSpec properties and resolved argument Labels.
 */
@Singleton
class PolicyGate @Inject constructor() {
    private val json = Json { ignoreUnknownKeys = true }

    fun decide(
        call: ResolvedCall,
        persistedStep: PlanStep?,
        env: PolicyEnvironment,
    ): PolicyDecision {
        // 0. Kill switch active
        if (env.killSwitchActive) {
            return PolicyDecision.Deny(DenyReason.KILLED, "Kill switch is active.")
        }

        // 1. Call must match a persisted plan step
        if (persistedStep == null || persistedStep.toolName != call.spec.name) {
            return PolicyDecision.Deny(DenyReason.NOT_IN_PLAN, "Call does not match any persisted plan step.")
        }

        // 2. JSON args validation & required permissions
        val parsedArgs = runCatching { json.parseToJsonElement(call.argsJson).jsonObject }.getOrNull()
            ?: return PolicyDecision.Deny(DenyReason.BAD_ARGS, "Arguments are not a valid JSON object.")
        val missingPerm = call.spec.requiredPermissions.firstOrNull { it in env.missingPermissions }
        if (missingPerm != null) {
            return PolicyDecision.Deny(DenyReason.MISSING_PERMISSION, "Missing permission: $missingPerm")
        }

        // 3. Task budget exceeded
        if (env.toolCallsUsed >= env.budget.maxToolCalls ||
            env.wallTimeElapsedMs >= env.budget.maxWallTimeMs ||
            env.tokensUsed >= env.budget.maxTokens ||
            env.costMicrosUsed >= env.budget.maxCostMicros
        ) {
            return PolicyDecision.Ask(
                reason = AskReason.BUDGET,
                detail = "Task budget reached (calls=${env.toolCallsUsed}/${env.budget.maxToolCalls}).",
            )
        }

        val spec = call.spec

        // 4. Financial / Security
        if (spec.risk == RiskTier.FINANCIAL_SECURITY) {
            return PolicyDecision.Ask(
                reason = AskReason.FINANCIAL_OR_SECURITY,
                detail = "Financial or security-sensitive action requires biometric confirmation.",
                requiresReauth = true,
            )
        }

        // 5. Egress with PRIVATE data
        if ((spec.egress == Egress.NETWORK || spec.egress == Egress.EXTERNAL_PARTY) &&
            call.argsLabel.sensitivity == Sensitivity.PRIVATE
        ) {
            return PolicyDecision.Ask(
                reason = AskReason.EXFIL_RISK,
                detail = "Network egress would carry PRIVATE data from ${call.argsLabel.sources}.",
            )
        }

        // 6. Egress with EXTERNAL (untrusted) data
        if ((spec.egress == Egress.NETWORK || spec.egress == Egress.EXTERNAL_PARTY) &&
            call.argsLabel.trust == Trust.EXTERNAL
        ) {
            return PolicyDecision.Ask(
                reason = AskReason.ATTACKER_CONTROLLED_DESTINATION_OR_PAYLOAD,
                detail = "Network egress argument is derived from untrusted external data.",
            )
        }

        // 7. Unknown host for web.fetch when URL is not a literal from user prompt
        if (spec.name == "web.fetch" && !call.hasLiteralUserUrl) {
            val host = parsedArgs["url"]?.jsonPrimitive?.contentOrNull
                ?.let { runCatching { URI(it).host?.lowercase() }.getOrNull() }
            if (host == null || host !in env.hostAllowlist) {
                return PolicyDecision.Ask(
                    reason = AskReason.UNKNOWN_HOST,
                    detail = "Host '${host ?: "unknown"}' is not in your allowlist.",
                )
            }
        }

        // 8. Irreversible action
        if (spec.risk == RiskTier.IRREVERSIBLE) {
            return PolicyDecision.Ask(
                reason = AskReason.IRREVERSIBLE_ACTION,
                detail = "Irreversible action requires your confirmation.",
            )
        }

        // 9. Side effect shaped by untrusted data
        if (call.argsLabel.trust == Trust.EXTERNAL && spec.risk >= RiskTier.REVERSIBLE) {
            return PolicyDecision.Ask(
                reason = AskReason.UNTRUSTED_SIDE_EFFECT,
                detail = "Action with side effects uses untrusted external data.",
            )
        }

        // 10. Reversible
        if (spec.risk == RiskTier.REVERSIBLE) {
            return PolicyDecision.AllowWithUndo()
        }

        // 11. READ or DRAFT
        return PolicyDecision.Allow
    }
}
