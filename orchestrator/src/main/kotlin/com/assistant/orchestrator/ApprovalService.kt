package com.assistant.orchestrator

import com.assistant.core.data.audit.AuditAppender
import com.assistant.core.data.db.ApprovalDao
import com.assistant.core.data.db.ApprovalEntity
import com.assistant.core.data.db.StepDao
import com.assistant.core.data.db.TaskDao
import com.assistant.core.model.PolicyDecision
import com.assistant.core.model.ResolvedCall
import com.assistant.core.model.StepStatus
import com.assistant.core.model.TaskStatus
import com.assistant.core.security.AuditSigner
import com.assistant.core.security.Redactor
import java.util.UUID
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ApprovalService @Inject constructor(
    private val approvalDao: ApprovalDao,
    private val stepDao: StepDao,
    private val taskDao: TaskDao,
    private val auditAppender: AuditAppender,
    private val signer: AuditSigner,
) {
    suspend fun requestApproval(call: ResolvedCall, ask: PolicyDecision.Ask): String {
        val id = UUID.randomUUID().toString()
        val expiresAt = System.currentTimeMillis() + APPROVAL_TTL_MS
        val mac = signer.signApproval(id, call.stepId.raw, call.argsHash, expiresAt)
        val preview = Redactor.redactArgsJson(call.argsJson, call.spec.privateArgFields)

        approvalDao.insert(
            ApprovalEntity(
                id = id,
                stepId = call.stepId.raw,
                taskId = call.taskId.raw,
                argsHash = call.argsHash,
                argsPreviewJson = preview,
                reason = "${ask.reason.name}: ${ask.detail}",
                requiresReauth = ask.requiresReauth,
                expiresAt = expiresAt,
                state = "PENDING",
                mac = mac,
            ),
        )
        val now = System.currentTimeMillis()
        stepDao.updateStatus(call.stepId.raw, StepStatus.AWAITING_APPROVAL.name, null, now)
        taskDao.updateStatus(call.taskId.raw, TaskStatus.AWAITING_APPROVAL.name, now)
        auditAppender.append(
            actionType = "APPROVAL_REQUESTED",
            taskId = call.taskId.raw,
            stepId = call.stepId.raw,
            toolName = call.spec.name,
            argsRedactedJson = preview,
            resultSummary = ask.reason.name,
            approvalState = "PENDING",
        )
        return id
    }

    suspend fun approve(approvalId: String): Boolean {
        val entity = approvalDao.getById(approvalId) ?: return false
        if (entity.state != "PENDING") return false
        if (System.currentTimeMillis() > entity.expiresAt) {
            approvalDao.updateState(approvalId, "EXPIRED")
            return false
        }
        approvalDao.updateState(approvalId, "APPROVED")
        auditAppender.append(
            actionType = "APPROVAL",
            taskId = entity.taskId,
            stepId = entity.stepId,
            approvalState = "APPROVED",
            resultSummary = "Approved by user",
        )
        return true
    }

    suspend fun deny(approvalId: String) {
        val entity = approvalDao.getById(approvalId) ?: return
        approvalDao.updateState(approvalId, "DENIED")
        val now = System.currentTimeMillis()
        stepDao.updateStatus(entity.stepId, StepStatus.CANCELLED.name, "USER_DENIED", now)
        taskDao.updateStatus(entity.taskId, TaskStatus.CANCELLED.name, now)
        auditAppender.append(
            actionType = "APPROVAL",
            taskId = entity.taskId,
            stepId = entity.stepId,
            approvalState = "DENIED",
            resultSummary = "Denied by user",
        )
    }

    suspend fun consumeValidApproval(stepId: String, argsHash: String): Boolean {
        val approved = approvalDao.getApprovedForStep(stepId, argsHash) ?: return false
        if (System.currentTimeMillis() > approved.expiresAt) {
            approvalDao.updateState(approved.id, "EXPIRED")
            return false
        }
        val expectedMac = signer.signApproval(approved.id, approved.stepId, approved.argsHash, approved.expiresAt)
        if (!expectedMac.contentEquals(approved.mac)) return false
        approvalDao.updateState(approved.id, "USED")
        return true
    }

    companion object {
        private const val APPROVAL_TTL_MS = 15 * 60 * 1000L
    }
}
