package com.assistant.core.data.audit

import com.assistant.core.data.db.AuditCheckpointEntity
import com.assistant.core.data.db.AuditDao
import com.assistant.core.data.db.AuditLogEntity
import com.assistant.core.security.AuditSigner
import com.assistant.core.security.Redactor
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Mutex-guarded append-only audit log writer.
 * Computes canonical SHA-256 hash chains and creates Keystore HMAC checkpoints every 100 entries.
 */
@Singleton
class AuditAppender @Inject constructor(
    private val auditDao: AuditDao,
    private val signer: AuditSigner,
) {
    private val mutex = Mutex()

    suspend fun append(
        actionType: String,
        taskId: String? = null,
        stepId: String? = null,
        toolName: String? = null,
        argsRedactedJson: String? = null,
        resultSummary: String? = null,
        approvalState: String? = null,
        forceCheckpoint: Boolean = false,
    ): Long = mutex.withLock {
        val ts = System.currentTimeMillis()
        val prev = auditDao.getLastEntry()
        val prevHash = prev?.entryHash ?: AuditSigner.GENESIS_HASH
        val cappedSummary = resultSummary?.let { Redactor.capSummary(it) }

        val entryHash = signer.computeEntryHash(
            prevHash = prevHash,
            ts = ts,
            taskId = taskId,
            stepId = stepId,
            actionType = actionType,
            toolName = toolName,
            argsRedactedJson = argsRedactedJson,
            resultSummary = cappedSummary,
            approvalState = approvalState,
        )

        val seq = auditDao.insert(
            AuditLogEntity(
                ts = ts,
                taskId = taskId,
                stepId = stepId,
                actionType = actionType,
                toolName = toolName,
                argsRedactedJson = argsRedactedJson,
                resultSummary = cappedSummary,
                approvalState = approvalState,
                prevHash = prevHash,
                entryHash = entryHash,
            ),
        )

        if (forceCheckpoint || seq % CHECKPOINT_INTERVAL == 0L) {
            val mac = signer.signCheckpoint(seq, entryHash)
            auditDao.insertCheckpoint(
                AuditCheckpointEntity(
                    seq = seq,
                    entryHash = entryHash,
                    mac = mac,
                    ts = ts,
                ),
            )
        }
        seq
    }

    companion object {
        const val CHECKPOINT_INTERVAL = 100L
    }
}
