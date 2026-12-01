package com.assistant.core.data.audit

import com.assistant.core.data.db.AuditDao
import com.assistant.core.security.AuditSigner
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import javax.inject.Inject
import javax.inject.Singleton

sealed interface AuditVerifyResult {
    data class Valid(val entriesChecked: Int, val checkpointsChecked: Int) : AuditVerifyResult
    data class Tampered(val reason: String, val seq: Long?) : AuditVerifyResult
}

@Singleton
class AuditVerifier @Inject constructor(
    private val auditDao: AuditDao,
    private val signer: AuditSigner,
) {
    suspend fun verifyAll(): AuditVerifyResult = withContext(Dispatchers.Default) {
        val entries = auditDao.getAllAsc()
        val checkpoints = auditDao.getCheckpointsAsc().associateBy { it.seq }

        if (entries.isEmpty()) {
            return@withContext if (checkpoints.isEmpty()) {
                AuditVerifyResult.Valid(0, 0)
            } else {
                AuditVerifyResult.Tampered("Checkpoints exist for empty audit log (truncation)", null)
            }
        }

        var expectedPrevHash = AuditSigner.GENESIS_HASH
        var verifiedCheckpoints = 0

        for (entry in entries) {
            if (!entry.prevHash.contentEquals(expectedPrevHash)) {
                return@withContext AuditVerifyResult.Tampered("Broken prev_hash link", entry.seq)
            }
            val recomputed = signer.computeEntryHash(
                prevHash = entry.prevHash,
                ts = entry.ts,
                taskId = entry.taskId,
                stepId = entry.stepId,
                actionType = entry.actionType,
                toolName = entry.toolName,
                argsRedactedJson = entry.argsRedactedJson,
                resultSummary = entry.resultSummary,
                approvalState = entry.approvalState,
            )
            if (!recomputed.contentEquals(entry.entryHash)) {
                return@withContext AuditVerifyResult.Tampered("Entry hash mismatch", entry.seq)
            }

            checkpoints[entry.seq]?.let { cp ->
                if (!cp.entryHash.contentEquals(entry.entryHash)) {
                    return@withContext AuditVerifyResult.Tampered("Checkpoint hash mismatch", entry.seq)
                }
                val expectedMac = signer.signCheckpoint(cp.seq, cp.entryHash)
                if (!expectedMac.contentEquals(cp.mac)) {
                    return@withContext AuditVerifyResult.Tampered("Checkpoint HMAC invalid", entry.seq)
                }
                verifiedCheckpoints++
            }
            expectedPrevHash = entry.entryHash
        }

        val latestCheckpoint = checkpoints.keys.maxOrNull()
        val lastSeq = entries.last().seq
        if (latestCheckpoint != null && lastSeq < latestCheckpoint) {
            return@withContext AuditVerifyResult.Tampered(
                "Tail truncation detected: last seq $lastSeq < checkpoint seq $latestCheckpoint",
                latestCheckpoint,
            )
        }

        AuditVerifyResult.Valid(entries.size, verifiedCheckpoints)
    }
}
