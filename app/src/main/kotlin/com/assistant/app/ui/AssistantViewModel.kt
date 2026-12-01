package com.assistant.app.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.assistant.brain.cloud.provider.CloudProviderKind
import com.assistant.core.data.audit.AuditVerifier
import com.assistant.core.data.audit.AuditVerifyResult
import com.assistant.core.data.db.ApprovalDao
import com.assistant.core.data.db.ApprovalEntity
import com.assistant.core.data.db.AuditDao
import com.assistant.core.data.db.AuditLogEntity
import com.assistant.core.data.db.PlanStepEntity
import com.assistant.core.data.db.StepDao
import com.assistant.core.data.db.TaskDao
import com.assistant.core.data.db.TaskEntity
import com.assistant.core.model.TaskId
import com.assistant.core.security.KillState
import com.assistant.core.security.KillSwitch
import com.assistant.core.security.TinkVault
import com.assistant.orchestrator.ApprovalService
import com.assistant.orchestrator.OrchestratorEngine
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class AssistantViewModel @Inject constructor(
    private val orchestrator: OrchestratorEngine,
    private val approvalService: ApprovalService,
    private val taskDao: TaskDao,
    private val stepDao: StepDao,
    private val approvalDao: ApprovalDao,
    private val auditDao: AuditDao,
    private val auditVerifier: AuditVerifier,
    private val killSwitch: KillSwitch,
    private val vault: TinkVault,
) : ViewModel() {

    val killState: StateFlow<KillState> = killSwitch.state
    val tasks: StateFlow<List<TaskEntity>> = taskDao.observeAll()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())
    val pendingApprovals: StateFlow<List<ApprovalEntity>> = approvalDao.observePending()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())
    val auditLogs: StateFlow<List<AuditLogEntity>> = auditDao.observeRecent(200)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    private val _selectedTaskId = MutableStateFlow<String?>(null)
    val selectedTaskId: StateFlow<String?> = _selectedTaskId.asStateFlow()

    val selectedTaskSteps: StateFlow<List<PlanStepEntity>> = _selectedTaskId
        .flatMapLatest { id -> if (id == null) flowOf(emptyList()) else stepDao.observeByTask(id) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    private val _verifyResult = MutableStateFlow<AuditVerifyResult?>(null)
    val verifyResult: StateFlow<AuditVerifyResult?> = _verifyResult.asStateFlow()

    fun submitPrompt(prompt: String) {
        if (prompt.isBlank()) return
        val id = orchestrator.submitTask(prompt.trim())
        _selectedTaskId.value = id.raw
    }

    fun selectTask(taskId: String) {
        _selectedTaskId.value = taskId
    }

    fun approve(approvalId: String, taskId: String) {
        viewModelScope.launch {
            if (approvalService.approve(approvalId)) {
                orchestrator.resumeTask(TaskId(taskId))
            }
        }
    }

    fun deny(approvalId: String) {
        viewModelScope.launch { approvalService.deny(approvalId) }
    }

    fun triggerKillSwitch() {
        killSwitch.trigger("User pressed Kill Switch")
    }

    fun rearmKillSwitch() {
        killSwitch.rearm()
    }

    fun verifyAuditChain() {
        viewModelScope.launch {
            _verifyResult.value = auditVerifier.verifyAll()
        }
    }

    fun saveSettings(
        provider: CloudProviderKind,
        apiKey: String,
        excludePrivate: Boolean,
        allowlistCsv: String,
    ) {
        vault.putSecret(TinkVault.KEY_PROVIDER_NAME, provider.name)
        if (apiKey.isNotBlank()) {
            vault.putSecret(TinkVault.KEY_PROVIDER_API_KEY, apiKey.trim())
        }
        vault.putBoolean(TinkVault.KEY_EXCLUDE_PRIVATE_FROM_CLOUD, excludePrivate)
        val hosts = allowlistCsv.split(",").map { it.trim().lowercase() }.filter { it.isNotEmpty() }.toSet()
        vault.putStringSet(TinkVault.KEY_HOST_ALLOWLIST, hosts)
    }

    fun currentProvider(): CloudProviderKind {
        val raw = vault.getSecret(TinkVault.KEY_PROVIDER_NAME) ?: CloudProviderKind.GEMINI.name
        return runCatching { CloudProviderKind.valueOf(raw) }.getOrDefault(CloudProviderKind.GEMINI)
    }

    fun hasApiKey(): Boolean = !vault.getSecret(TinkVault.KEY_PROVIDER_API_KEY).isNullOrBlank()
    fun excludePrivate(): Boolean = vault.getBoolean(TinkVault.KEY_EXCLUDE_PRIVATE_FROM_CLOUD, false)
    fun hostAllowlistCsv(): String = vault.getStringSet(TinkVault.KEY_HOST_ALLOWLIST).joinToString(", ")
}
