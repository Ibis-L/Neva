package com.assistant.app.ui;

import com.assistant.core.data.audit.AuditVerifier;
import com.assistant.core.data.db.ApprovalDao;
import com.assistant.core.data.db.AuditDao;
import com.assistant.core.data.db.StepDao;
import com.assistant.core.data.db.TaskDao;
import com.assistant.core.security.KillSwitch;
import com.assistant.core.security.TinkVault;
import com.assistant.orchestrator.ApprovalService;
import com.assistant.orchestrator.OrchestratorEngine;
import dagger.internal.DaggerGenerated;
import dagger.internal.Factory;
import dagger.internal.Provider;
import dagger.internal.QualifierMetadata;
import dagger.internal.ScopeMetadata;
import javax.annotation.processing.Generated;

@ScopeMetadata
@QualifierMetadata
@DaggerGenerated
@Generated(
    value = "dagger.internal.codegen.ComponentProcessor",
    comments = "https://dagger.dev"
)
@SuppressWarnings({
    "unchecked",
    "rawtypes",
    "KotlinInternal",
    "KotlinInternalInJava",
    "cast",
    "deprecation",
    "nullness:initialization.field.uninitialized"
})
public final class AssistantViewModel_Factory implements Factory<AssistantViewModel> {
  private final Provider<OrchestratorEngine> orchestratorProvider;

  private final Provider<ApprovalService> approvalServiceProvider;

  private final Provider<TaskDao> taskDaoProvider;

  private final Provider<StepDao> stepDaoProvider;

  private final Provider<ApprovalDao> approvalDaoProvider;

  private final Provider<AuditDao> auditDaoProvider;

  private final Provider<AuditVerifier> auditVerifierProvider;

  private final Provider<KillSwitch> killSwitchProvider;

  private final Provider<TinkVault> vaultProvider;

  private AssistantViewModel_Factory(Provider<OrchestratorEngine> orchestratorProvider,
      Provider<ApprovalService> approvalServiceProvider, Provider<TaskDao> taskDaoProvider,
      Provider<StepDao> stepDaoProvider, Provider<ApprovalDao> approvalDaoProvider,
      Provider<AuditDao> auditDaoProvider, Provider<AuditVerifier> auditVerifierProvider,
      Provider<KillSwitch> killSwitchProvider, Provider<TinkVault> vaultProvider) {
    this.orchestratorProvider = orchestratorProvider;
    this.approvalServiceProvider = approvalServiceProvider;
    this.taskDaoProvider = taskDaoProvider;
    this.stepDaoProvider = stepDaoProvider;
    this.approvalDaoProvider = approvalDaoProvider;
    this.auditDaoProvider = auditDaoProvider;
    this.auditVerifierProvider = auditVerifierProvider;
    this.killSwitchProvider = killSwitchProvider;
    this.vaultProvider = vaultProvider;
  }

  @Override
  public AssistantViewModel get() {
    return newInstance(orchestratorProvider.get(), approvalServiceProvider.get(), taskDaoProvider.get(), stepDaoProvider.get(), approvalDaoProvider.get(), auditDaoProvider.get(), auditVerifierProvider.get(), killSwitchProvider.get(), vaultProvider.get());
  }

  public static AssistantViewModel_Factory create(Provider<OrchestratorEngine> orchestratorProvider,
      Provider<ApprovalService> approvalServiceProvider, Provider<TaskDao> taskDaoProvider,
      Provider<StepDao> stepDaoProvider, Provider<ApprovalDao> approvalDaoProvider,
      Provider<AuditDao> auditDaoProvider, Provider<AuditVerifier> auditVerifierProvider,
      Provider<KillSwitch> killSwitchProvider, Provider<TinkVault> vaultProvider) {
    return new AssistantViewModel_Factory(orchestratorProvider, approvalServiceProvider, taskDaoProvider, stepDaoProvider, approvalDaoProvider, auditDaoProvider, auditVerifierProvider, killSwitchProvider, vaultProvider);
  }

  public static AssistantViewModel newInstance(OrchestratorEngine orchestrator,
      ApprovalService approvalService, TaskDao taskDao, StepDao stepDao, ApprovalDao approvalDao,
      AuditDao auditDao, AuditVerifier auditVerifier, KillSwitch killSwitch, TinkVault vault) {
    return new AssistantViewModel(orchestrator, approvalService, taskDao, stepDao, approvalDao, auditDao, auditVerifier, killSwitch, vault);
  }
}
