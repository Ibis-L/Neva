package com.assistant.orchestrator

import com.assistant.core.model.FailureCode
import com.assistant.core.model.LlmRequest
import com.assistant.core.model.ModelRole
import com.assistant.core.model.ModelRouter
import com.assistant.core.model.Msg
import com.assistant.core.model.PlanChecklist
import com.assistant.core.model.PlanStep
import com.assistant.core.model.RiskTier
import com.assistant.core.model.Sensitivity
import com.assistant.core.model.StepId
import com.assistant.core.model.StepKind
import com.assistant.core.model.TaskId
import com.assistant.core.model.TaskStatus
import com.assistant.core.model.Tool
import com.assistant.core.security.Redactor
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonObject
import java.time.ZonedDateTime
import java.util.UUID
import javax.inject.Inject
import javax.inject.Singleton

@Serializable
private data class RawPlanOutput(
    val steps: List<RawStepOutput>,
)

@Serializable
private data class RawStepOutput(
    val id: String,
    val kind: String = "TOOL",
    val toolName: String,
    val args: JsonObject,
    val dependsOn: List<String> = emptyList(),
)

/**
 * Control-Plane Planner (P-LLM).
 * Never sees untrusted external text; operates solely on user prompt, tool catalog,
 * trusted system context, and value handles.
 */
@Singleton
class Planner @Inject constructor(
    private val router: ModelRouter,
    private val tools: Set<@JvmSuppressWildcards Tool>,
    private val validator: PlanValidator,
) {
    private val json = Json { ignoreUnknownKeys = true }
    private val toolMap by lazy { tools.associateBy { it.spec.name } }

    suspend fun createPlan(taskId: TaskId, userPrompt: String): PlanChecklist {
        val tier = router.tierFor(ModelRole.PLANNER)
        val systemPrompt = buildSystemPrompt()
        val req = LlmRequest(
            role = ModelRole.PLANNER,
            system = systemPrompt,
            messages = listOf(Msg("user", userPrompt)),
            maxTokens = 2048,
            taskId = taskId,
            maxSensitivity = Sensitivity.PUBLIC,
        )

        var responseText = tier.complete(req).text
        var parsed = parsePlan(taskId, userPrompt, responseText)
        if (parsed == null) {
            // One schema-repair attempt with trusted validator error
            val repairReq = req.copy(
                messages = listOf(
                    Msg("user", userPrompt),
                    Msg("assistant", responseText),
                    Msg("user", "Your JSON did not match the required schema {steps:[{id,kind,toolName,args,dependsOn}]}. Return ONLY valid JSON."),
                ),
            )
            responseText = tier.complete(repairReq).text
            parsed = parsePlan(taskId, userPrompt, responseText)
        }

        val checklist = parsed ?: fallbackPlan(taskId, userPrompt)
        return when (val v = validator.validate(checklist)) {
            is PlanValidationResult.Valid -> checklist
            is PlanValidationResult.Invalid -> throw IllegalStateException("Invalid plan: ${v.reason}")
        }
    }

    suspend fun replanRemaining(
        taskId: TaskId,
        userPrompt: String,
        failedStep: PlanStep,
        failureCode: FailureCode,
        trustedDetail: String?,
        completedHandles: List<String>,
    ): List<PlanStep> {
        val tier = router.tierFor(ModelRole.PLANNER)
        val prompt = """
            Original user request: $userPrompt
            Failed step: ${failedStep.id.raw} (${failedStep.toolName})
            Failure code: ${failureCode.name}
            Trusted detail: ${trustedDetail ?: "none"}
            Completed value handles: ${completedHandles.joinToString(", ")}
            Produce replacement remaining steps as JSON {steps:[...]}.
        """.trimIndent()

        val req = LlmRequest(
            role = ModelRole.PLANNER,
            system = buildSystemPrompt(),
            messages = listOf(Msg("user", prompt)),
            maxTokens = 1536,
            taskId = taskId,
            maxSensitivity = Sensitivity.PUBLIC,
        )
        val resp = tier.complete(req)
        val parsed = parsePlan(taskId, userPrompt, resp.text)
            ?: throw IllegalStateException("Replanner produced invalid JSON")
        return parsed.steps
    }

    private fun parsePlan(taskId: TaskId, userPrompt: String, raw: String): PlanChecklist? {
        val cleaned = raw.trim()
            .removePrefix("```json")
            .removePrefix("```")
            .removeSuffix("```")
            .trim()
        val decoded = runCatching { json.decodeFromString<RawPlanOutput>(cleaned) }.getOrNull() ?: return null
        val steps = decoded.steps.mapIndexed { idx, s ->
            val kind = runCatching { StepKind.valueOf(s.kind.uppercase()) }.getOrDefault(StepKind.TOOL)
            val risk = when (kind) {
                StepKind.READER -> RiskTier.READ
                StepKind.RENDER -> RiskTier.DRAFT
                StepKind.TOOL -> toolMap[s.toolName]?.spec?.risk ?: RiskTier.IRREVERSIBLE
            }
            val argsStr = s.args.toString()
            PlanStep(
                id = StepId("${taskId.raw}_${s.id}"),
                taskId = taskId,
                orderIndex = idx,
                kind = kind,
                toolName = s.toolName,
                argsTemplateJson = argsStr,
                argsTemplateHash = Redactor.sha256Hex(argsStr),
                dependsOn = s.dependsOn.map { StepId("${taskId.raw}_$it") },
                riskTier = risk,
                idempotencyKey = UUID.randomUUID().toString(),
            )
        }
        return PlanChecklist(
            taskId = taskId,
            userPrompt = userPrompt,
            steps = steps,
            status = TaskStatus.RUNNING,
        )
    }

    private fun fallbackPlan(taskId: TaskId, userPrompt: String): PlanChecklist {
        val step1Id = StepId("${taskId.raw}_s1")
        val step2Id = StepId("${taskId.raw}_s2")
        return PlanChecklist(
            taskId = taskId,
            userPrompt = userPrompt,
            steps = listOf(
                PlanStep(
                    id = step1Id,
                    taskId = taskId,
                    orderIndex = 0,
                    kind = StepKind.TOOL,
                    toolName = "time.now",
                    argsTemplateJson = "{}",
                    argsTemplateHash = Redactor.sha256Hex("{}"),
                    riskTier = RiskTier.READ,
                    idempotencyKey = UUID.randomUUID().toString(),
                ),
                PlanStep(
                    id = step2Id,
                    taskId = taskId,
                    orderIndex = 1,
                    kind = StepKind.RENDER,
                    toolName = PlanValidator.INTERNAL_RENDER,
                    argsTemplateJson = """{"prompt":"$userPrompt"}""",
                    argsTemplateHash = Redactor.sha256Hex("""{"prompt":"$userPrompt"}"""),
                    dependsOn = listOf(step1Id),
                    riskTier = RiskTier.DRAFT,
                    idempotencyKey = UUID.randomUUID().toString(),
                ),
            ),
            status = TaskStatus.RUNNING,
        )
    }

    private fun buildSystemPrompt(): String {
        val catalog = tools.joinToString("\n") { t ->
            "- ${t.spec.name} (risk=${t.spec.risk}, egress=${t.spec.egress}): ${t.spec.description} | schema=${t.spec.inputSchemaJson}"
        }
        return """
            You are the Control-Plane Planner for an Android personal assistant.
            Current system date/time: ${ZonedDateTime.now()}
            Available tools:
            $catalog
            - reader.extract (kind=READER): Extracts structured JSON from an untrusted value handle. args: {"source":"${'$'}v_<stepId>","schema":"..."}
            - render (kind=RENDER): Composes the final user-facing answer from value handles. args: {"inputs":["${'$'}v_<stepId>"]}
            Rules:
            1. Return ONLY JSON: {"steps":[{"id":"s1","kind":"TOOL|READER|RENDER","toolName":"...","args":{...},"dependsOn":[]}]}
            2. Maximum 12 steps. Always end with a RENDER step.
            3. Reference outputs of earlier step s1 as "${'$'}v_${'$'}{taskId}_s1" or "${'$'}v_s1".
        """.trimIndent()
    }
}
