package com.assistant.orchestrator

import androidx.room.withTransaction
import com.assistant.core.data.audit.AuditAppender
import com.assistant.core.data.db.AssistantDatabase
import com.assistant.core.data.db.PlanStepEntity
import com.assistant.core.data.db.TaskEntity
import com.assistant.core.data.repo.ValueStore
import com.assistant.core.model.Egress
import com.assistant.core.model.FailureCode
import com.assistant.core.model.Idempotency
import com.assistant.core.model.Label
import com.assistant.core.model.PlanChecklist
import com.assistant.core.model.PlanStep
import com.assistant.core.model.PolicyDecision
import com.assistant.core.model.PolicyEnvironment
import com.assistant.core.model.Reconciliation
import com.assistant.core.model.RiskTier
import com.assistant.core.model.Sensitivity
import com.assistant.core.model.StepId
import com.assistant.core.model.StepKind
import com.assistant.core.model.StepStatus
import com.assistant.core.model.TaskBudget
import com.assistant.core.model.TaskId
import com.assistant.core.model.TaskStatus
import com.assistant.core.model.Tool
import com.assistant.core.model.ToolContext
import com.assistant.core.model.ToolOutcome
import com.assistant.core.model.ToolSpec
import com.assistant.core.model.Trust
import com.assistant.core.model.ValueId
import com.assistant.core.model.Verification
import com.assistant.core.security.KillSwitch
import com.assistant.core.security.Redactor
import com.assistant.core.security.TaskRegistry
import com.assistant.core.security.TinkVault
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeout
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import java.util.UUID
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class OrchestratorEngine @Inject constructor(
    private val db: AssistantDatabase,
    private val planner: Planner,
    private val argResolver: ArgResolver,
    private val policyGate: PolicyGate,
    private val approvalService: ApprovalService,
    private val valueStore: ValueStore,
    private val auditAppender: AuditAppender,
    private val quarantinedReader: QuarantinedReader,
    private val renderer: Renderer,
    private val killSwitch: KillSwitch,
    private val taskRegistry: TaskRegistry,
    private val vault: TinkVault,
    private val tools: Set<@JvmSuppressWildcards Tool>,
) {
    private val json = Json { ignoreUnknownKeys = true }
    private val toolMap by lazy { tools.associateBy { it.spec.name } }
    private val supervisorScope = CoroutineScope(SupervisorJob() + Dispatchers.Default)

    fun submitTask(userPrompt: String): TaskId {
        val taskId = TaskId(UUID.randomUUID().toString())
        val job: Job = supervisorScope.launch {
            runCatching { executeNewTask(taskId, userPrompt) }
                .onFailure { err ->
                    val now = System.currentTimeMillis()
                    db.taskDao().updateStatus(taskId.raw, TaskStatus.FAILED.name, now)
                    auditAppender.append(
                        actionType = "TASK_FAILED",
                        taskId = taskId.raw,
                        resultSummary = err.message ?: "Unknown error",
                    )
                }
        }
        taskRegistry.register(taskId, job)
        return taskId
    }

    fun resumeTask(taskId: TaskId) {
        val job = supervisorScope.launch {
            runTaskLoop(taskId)
        }
        taskRegistry.register(taskId, job)
    }

    private suspend fun executeNewTask(taskId: TaskId, userPrompt: String) {
        val now = System.currentTimeMillis()
        val budget = TaskBudget()
        db.taskDao().upsert(
            TaskEntity(
                id = taskId.raw,
                userPrompt = userPrompt,
                status = TaskStatus.PLANNING.name,
                budgetJson = json.encodeToString(budget),
                createdAt = now,
                updatedAt = now,
            ),
        )
        auditAppender.append(actionType = "TASK_CREATED", taskId = taskId.raw, resultSummary = "Planning started")

        val plan = planner.createPlan(taskId, userPrompt)
        persistPlan(plan)
        runTaskLoop(taskId)
    }

    private suspend fun persistPlan(plan: PlanChecklist) {
        val now = System.currentTimeMillis()
        db.withTransaction {
            db.taskDao().updateStatus(plan.taskId.raw, TaskStatus.RUNNING.name, now)
            db.stepDao().insertAll(
                plan.steps.map { s ->
                    PlanStepEntity(
                        id = s.id.raw,
                        taskId = s.taskId.raw,
                        orderIndex = s.orderIndex,
                        kind = s.kind.name,
                        toolName = s.toolName,
                        argsTemplateJson = s.argsTemplateJson,
                        argsTemplateHash = s.argsTemplateHash,
                        dependsOnJson = json.encodeToString(s.dependsOn.map { it.raw }),
                        riskTier = s.riskTier.name,
                        status = s.status.name,
                        idempotencyKey = s.idempotencyKey,
                        updatedAt = now,
                    )
                },
            )
            auditAppender.append(
                actionType = "PLAN_PERSISTED",
                taskId = plan.taskId.raw,
                resultSummary = "Persisted ${plan.steps.size} steps",
            )
        }
    }

    suspend fun runTaskLoop(taskId: TaskId) {
        val task = db.taskDao().getById(taskId.raw) ?: return
        val budget = runCatching { json.decodeFromString<TaskBudget>(task.budgetJson) }.getOrDefault(TaskBudget())

        while (!killSwitch.isKilled) {
            val steps = db.stepDao().getByTask(taskId.raw)
            val next = steps.firstOrNull { it.status == StepStatus.PENDING.name }
            if (next == null) {
                val anyWaiting = steps.any {
                    it.status == StepStatus.AWAITING_APPROVAL.name ||
                        it.status == StepStatus.NEEDS_RECONCILIATION.name
                }
                if (!anyWaiting) {
                    val anyFailed = steps.any { it.status == StepStatus.FAILED.name }
                    val finalStatus = if (anyFailed) TaskStatus.FAILED else TaskStatus.COMPLETED
                    db.taskDao().updateStatus(taskId.raw, finalStatus.name, System.currentTimeMillis())
                }
                return
            }
            val shouldContinue = runStep(task, next, budget, steps.count { it.status == StepStatus.COMPLETED.name })
            if (!shouldContinue) return
        }
    }

    private suspend fun runStep(
        task: TaskEntity,
        entity: PlanStepEntity,
        budget: TaskBudget,
        completedCount: Int,
    ): Boolean {
        val taskId = TaskId(task.id)
        val step = entity.toDomain()
        val spec = specFor(step)
        val call = argResolver.resolve(taskId, step, spec, task.userPrompt)

        val env = PolicyEnvironment(
            killSwitchActive = killSwitch.isKilled,
            toolCallsUsed = completedCount,
            wallTimeElapsedMs = System.currentTimeMillis() - task.createdAt,
            tokensUsed = db.llmUsageDao().taskTokens(taskId.raw),
            costMicrosUsed = db.llmUsageDao().taskCostMicros(taskId.raw),
            budget = budget,
            hostAllowlist = vault.getStringSet(TinkVault.KEY_HOST_ALLOWLIST),
            excludePrivateFromCloud = vault.getBoolean(TinkVault.KEY_EXCLUDE_PRIVATE_FROM_CLOUD),
        )

        val decision = policyGate.decide(call, step, env)
        auditAppender.append(
            actionType = "POLICY_DECISION",
            taskId = taskId.raw,
            stepId = step.id.raw,
            toolName = spec.name,
            argsRedactedJson = Redactor.redactArgsJson(call.argsJson, spec.privateArgFields),
            resultSummary = decision.toString(),
        )

        when (decision) {
            is PolicyDecision.Deny -> {
                db.stepDao().updateStatus(step.id.raw, StepStatus.FAILED.name, decision.reason.name, System.currentTimeMillis())
                db.taskDao().updateStatus(taskId.raw, TaskStatus.FAILED.name, System.currentTimeMillis())
                return false
            }
            is PolicyDecision.Ask -> {
                val alreadyApproved = approvalService.consumeValidApproval(step.id.raw, call.argsHash)
                if (!alreadyApproved) {
                    approvalService.requestApproval(call, decision)
                    return false
                }
            }
            is PolicyDecision.Allow, is PolicyDecision.AllowWithUndo -> Unit
        }

        // 1. Write-ahead intent transaction
        db.withTransaction {
            db.stepDao().markRunning(
                stepId = step.id.raw,
                intentJson = Redactor.redactArgsJson(call.argsJson, spec.privateArgFields),
                updatedAt = System.currentTimeMillis(),
            )
            auditAppender.append(
                actionType = "INTENT",
                taskId = taskId.raw,
                stepId = step.id.raw,
                toolName = spec.name,
                argsRedactedJson = Redactor.redactArgsJson(call.argsJson, spec.privateArgFields),
            )
        }

        // 2. Execute (cancellable)
        val ctx = ToolContext(taskId, step.id, step.idempotencyKey)
        val outcome = withTimeout(spec.timeoutMs) {
            when (step.kind) {
                StepKind.READER -> quarantinedReader.extract(call)
                StepKind.RENDER -> renderer.render(task.userPrompt, call)
                StepKind.TOOL -> {
                    val tool = toolMap[spec.name]
                        ?: ToolOutcome.Failure(FailureCode.INVALID_ARGS, false, "Missing tool ${spec.name}")
                    if (tool is Tool) tool.execute(call, ctx) else tool as ToolOutcome
                }
            }
        }

        if (outcome !is ToolOutcome.Success) {
            val code = (outcome as? ToolOutcome.Failure)?.code ?: FailureCode.PERMISSION_DENIED
            val detail = (outcome as? ToolOutcome.Failure)?.trustedDetail
            db.stepDao().updateStatus(step.id.raw, StepStatus.FAILED.name, code.name, System.currentTimeMillis())
            auditAppender.append(
                actionType = "RESULT",
                taskId = taskId.raw,
                stepId = step.id.raw,
                toolName = spec.name,
                resultSummary = "Failed: $code ${detail.orEmpty()}",
            )
            return false
        }

        // 3. Persist result + VERIFYING
        val outValId = ValueId("v_${step.id.raw}")
        db.withTransaction {
            valueStore.put(taskId, step.id, outValId, outcome.type, outcome.json, outcome.label)
            for (extra in outcome.additionalValues) {
                valueStore.put(
                    taskId,
                    step.id,
                    ValueId("v_${step.id.raw}_${extra.suffix}"),
                    extra.type,
                    extra.json,
                    extra.label,
                )
            }
            db.stepDao().markVerifying(step.id.raw, outValId.raw, System.currentTimeMillis())
            auditAppender.append(
                actionType = "RESULT",
                taskId = taskId.raw,
                stepId = step.id.raw,
                toolName = spec.name,
                resultSummary = "type=${outcome.type} len=${outcome.json.length}",
            )
        }

        // 4. Verify
        val verification = when (step.kind) {
            StepKind.READER, StepKind.RENDER -> Verification(true, """{"ok":true}""")
            StepKind.TOOL -> toolMap[spec.name]?.verify(call, outcome, ctx)
                ?: Verification(false, "{}", "Missing tool")
        }

        db.withTransaction {
            if (verification.passed) {
                db.stepDao().markCompleted(step.id.raw, verification.evidenceJson, System.currentTimeMillis())
            } else {
                db.stepDao().updateStatus(step.id.raw, StepStatus.FAILED.name, FailureCode.VERIFICATION_FAILED.name, System.currentTimeMillis())
            }
            auditAppender.append(
                actionType = "VERIFY",
                taskId = taskId.raw,
                stepId = step.id.raw,
                toolName = spec.name,
                resultSummary = "passed=${verification.passed}",
            )
        }
        return verification.passed
    }

    private fun specFor(step: PlanStep): ToolSpec = when (step.kind) {
        StepKind.READER -> ToolSpec(
            name = PlanValidator.INTERNAL_READER,
            description = "Quarantined reader",
            inputSchemaJson = "{}",
            outputSchemaJson = "{}",
            risk = RiskTier.READ,
            maxSensitivityRead = Sensitivity.PRIVATE,
            outputTrust = Trust.EXTERNAL,
            egress = Egress.NONE,
            idempotency = Idempotency.PURE,
            timeoutMs = 20_000L,
        )
        StepKind.RENDER -> ToolSpec(
            name = PlanValidator.INTERNAL_RENDER,
            description = "Renderer",
            inputSchemaJson = "{}",
            outputSchemaJson = "{}",
            risk = RiskTier.DRAFT,
            maxSensitivityRead = Sensitivity.PRIVATE,
            outputTrust = Trust.SYSTEM,
            egress = Egress.USER_ONLY,
            idempotency = Idempotency.PURE,
            timeoutMs = 20_000L,
        )
        StepKind.TOOL -> toolMap[step.toolName]?.spec
            ?: ToolSpec(
                name = step.toolName,
                description = "Unknown",
                inputSchemaJson = "{}",
                outputSchemaJson = "{}",
                risk = RiskTier.IRREVERSIBLE,
                maxSensitivityRead = Sensitivity.PRIVATE,
                outputTrust = Trust.EXTERNAL,
                egress = Egress.EXTERNAL_PARTY,
                idempotency = Idempotency.NONE,
                timeoutMs = 10_000L,
            )
    }

    private fun PlanStepEntity.toDomain(): PlanStep = PlanStep(
        id = StepId(id),
        taskId = TaskId(taskId),
        orderIndex = orderIndex,
        kind = StepKind.valueOf(kind),
        toolName = toolName,
        argsTemplateJson = argsTemplateJson,
        argsTemplateHash = argsTemplateHash,
        dependsOn = runCatching { json.decodeFromString<List<String>>(dependsOnJson).map { StepId(it) } }.getOrDefault(emptyList()),
        riskTier = RiskTier.valueOf(riskTier),
        status = StepStatus.valueOf(status),
        idempotencyKey = idempotencyKey,
        attemptCount = attemptCount,
        evidenceJson = evidenceJson,
        errorCode = errorCode?.let { runCatching { FailureCode.valueOf(it) }.getOrNull() },
        outputValueId = outputValueId?.let { ValueId(it) },
    )
}
