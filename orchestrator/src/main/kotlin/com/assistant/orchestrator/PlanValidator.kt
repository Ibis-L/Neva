package com.assistant.orchestrator

import com.assistant.core.model.PlanChecklist
import com.assistant.core.model.StepKind
import com.assistant.core.model.Tool
import javax.inject.Inject
import javax.inject.Singleton

sealed interface PlanValidationResult {
    data object Valid : PlanValidationResult
    data class Invalid(val reason: String) : PlanValidationResult
}

@Singleton
class PlanValidator @Inject constructor(
    private val tools: Set<@JvmSuppressWildcards Tool>,
) {
    private val catalogNames by lazy {
        tools.map { it.spec.name }.toSet() + setOf(INTERNAL_READER, INTERNAL_RENDER)
    }

    fun validate(plan: PlanChecklist): PlanValidationResult {
        if (plan.steps.isEmpty()) return PlanValidationResult.Invalid("Plan has no steps.")
        if (plan.steps.size > MAX_STEPS) return PlanValidationResult.Invalid("Plan exceeds $MAX_STEPS steps.")

        val seenIds = mutableSetOf<String>()
        for (step in plan.steps.sortedBy { it.orderIndex }) {
            if (!seenIds.add(step.id.raw)) {
                return PlanValidationResult.Invalid("Duplicate step id: ${step.id.raw}")
            }
            if (step.toolName !in catalogNames) {
                return PlanValidationResult.Invalid("Unknown tool in plan: ${step.toolName}")
            }
            if (step.kind == StepKind.READER && step.toolName != INTERNAL_READER) {
                return PlanValidationResult.Invalid("READER step must use $INTERNAL_READER")
            }
            if (step.kind == StepKind.RENDER && step.toolName != INTERNAL_RENDER) {
                return PlanValidationResult.Invalid("RENDER step must use $INTERNAL_RENDER")
            }
            for (dep in step.dependsOn) {
                if (dep.raw !in seenIds || dep.raw == step.id.raw) {
                    return PlanValidationResult.Invalid("Invalid or cyclic dependency ${dep.raw} on ${step.id.raw}")
                }
            }
        }
        return PlanValidationResult.Valid
    }

    companion object {
        const val MAX_STEPS = 12
        const val INTERNAL_READER = "reader.extract"
        const val INTERNAL_RENDER = "render"
    }
}
