package com.assistant.orchestrator

import com.assistant.core.data.audit.AuditAppender
import com.assistant.core.data.db.ApprovalDao
import com.assistant.core.data.db.StepDao
import com.assistant.core.data.db.TaskDao
import com.assistant.core.model.FailureCode
import com.assistant.core.model.Idempotency
import com.assistant.core.model.StepStatus
import com.assistant.core.model.TaskId
import com.assistant.core.model.TaskStatus
import com.assistant.core.model.Tool
import javax.inject.Inject
import javax.inject.Singleton

data class RecoveryAction(
    val taskId: TaskId,
    val autoResumed: Boolean,
    val reason: String,
)

/**
 * Recovers interrupted tasks after process death or reboot according to Section 7.3.
 */
@Singleton
class TaskRecoveryManager @Inject constructor(
    private val taskDao: TaskDao,
    private val stepDao: StepDao,
    private val approvalDao: ApprovalDao,
    private val auditAppender: AuditAppender,
    private val orchestrator: OrchestratorEngine,
    private val tools: Set<@JvmSuppressWildcards Tool>,
) {
    private val toolMap by lazy { tools.associateBy { it.spec.name } }

    suspend fun recoverOnLaunch(): List<RecoveryAction> {
        val openTasks = taskDao.getOpenTasks()
        val now = System.currentTimeMillis()
        val actions = mutableListOf<RecoveryAction>()

        for (task in openTasks) {
            val taskId = TaskId(task.id)
            val steps = stepDao.getByTask(task.id)
            val stale = (now - task.updatedAt) > STALE_THRESHOLD_MS

            // Handle expired approvals
            for (s in steps.filter { it.status == StepStatus.AWAITING_APPROVAL.name }) {
                val pending = approvalDao.getPendingForStep(s.id)
                if (pending != null && now > pending.expiresAt) {
                    approvalDao.updateState(pending.id, "EXPIRED")
                    stepDao.updateStatus(s.id, StepStatus.CANCELLED.name, FailureCode.APPROVAL_EXPIRED.name, now)
                    taskDao.updateStatus(task.id, TaskStatus.CANCELLED.name, now)
                }
            }

            // Handle RUNNING steps interrupted mid-flight
            for (s in steps.filter { it.status == StepStatus.RUNNING.name }) {
                val idempotency = toolMap[s.toolName]?.spec?.idempotency ?: Idempotency.PURE
                when (idempotency) {
                    Idempotency.PURE, Idempotency.KEYED -> {
                        stepDao.updateStatus(s.id, StepStatus.PENDING.name, null, now)
                    }
                    Idempotency.NONE -> {
                        stepDao.updateStatus(
                            s.id,
                            StepStatus.NEEDS_RECONCILIATION.name,
                            FailureCode.NEEDS_RECONCILIATION.name,
                            now,
                        )
                        taskDao.updateStatus(task.id, TaskStatus.NEEDS_RECONCILIATION.name, now)
                    }
                }
            }

            // VERIFYING steps are side-effect free: reset to PENDING to re-run or verify
            for (s in steps.filter { it.status == StepStatus.VERIFYING.name }) {
                stepDao.updateStatus(s.id, StepStatus.PENDING.name, null, now)
            }

            if (!stale && task.status != TaskStatus.AWAITING_APPROVAL.name) {
                auditAppender.append(
                    actionType = "TASK_RECOVERED",
                    taskId = task.id,
                    resultSummary = "Auto-resumed after process restart",
                )
                orchestrator.resumeTask(taskId)
                actions.add(RecoveryAction(taskId, autoResumed = true, reason = "Auto-resumed"))
            } else {
                actions.add(RecoveryAction(taskId, autoResumed = false, reason = "Awaiting user decision"))
            }
        }
        return actions
    }

    companion object {
        private const val STALE_THRESHOLD_MS = 30 * 60 * 1000L
    }
}
