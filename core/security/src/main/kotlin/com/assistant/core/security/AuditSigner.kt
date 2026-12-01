package com.assistant.core.security

import java.nio.ByteBuffer
import java.security.MessageDigest
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Canonical SHA-256 hash chaining + Keystore-keyed HMAC checkpoint signing
 * for tamper-evident audit logs and approval MACs.
 */
@Singleton
class AuditSigner @Inject constructor(
    private val keyManager: KeystoreKeyManager,
) {
    fun computeEntryHash(
        prevHash: ByteArray,
        ts: Long,
        taskId: String?,
        stepId: String?,
        actionType: String,
        toolName: String?,
        argsRedactedJson: String?,
        resultSummary: String?,
        approvalState: String?,
    ): ByteArray {
        val md = MessageDigest.getInstance("SHA-256")
        md.update(prevHash)
        md.updateInt(SCHEMA_VERSION)
        md.updateLong(ts)
        md.updateLenPrefixed(taskId)
        md.updateLenPrefixed(stepId)
        md.updateLenPrefixed(actionType)
        md.updateLenPrefixed(toolName)
        md.updateLenPrefixed(argsRedactedJson)
        md.updateLenPrefixed(resultSummary)
        md.updateLenPrefixed(approvalState)
        return md.digest()
    }

    fun signCheckpoint(seq: Long, entryHash: ByteArray): ByteArray {
        val buf = ByteBuffer.allocate(8 + entryHash.size)
            .putLong(seq)
            .put(entryHash)
        return keyManager.hmacSha256(buf.array())
    }

    fun signApproval(approvalId: String, stepId: String, argsHash: String, expiresAt: Long): ByteArray {
        val payload = "$approvalId|$stepId|$argsHash|$expiresAt".toByteArray(Charsets.UTF_8)
        return keyManager.hmacSha256(payload)
    }

    private fun MessageDigest.updateInt(v: Int) {
        update(ByteBuffer.allocate(4).putInt(v).array())
    }

    private fun MessageDigest.updateLong(v: Long) {
        update(ByteBuffer.allocate(8).putLong(v).array())
    }

    private fun MessageDigest.updateLenPrefixed(s: String?) {
        if (s == null) {
            updateInt(-1)
        } else {
            val bytes = s.toByteArray(Charsets.UTF_8)
            updateInt(bytes.size)
            update(bytes)
        }
    }

    companion object {
        private const val SCHEMA_VERSION = 1
        val GENESIS_HASH = ByteArray(32) { 0 }
    }
}
