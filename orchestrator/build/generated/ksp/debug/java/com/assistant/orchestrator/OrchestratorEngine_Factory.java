package com.assistant.orchestrator;

import com.assistant.core.data.audit.AuditAppender;
import com.assistant.core.data.db.AssistantDatabase;
import com.assistant.core.data.repo.ValueStore;
import com.assistant.core.model.Tool;
import com.assistant.core.security.KillSwitch;
import com.assistant.core.security.TaskRegistry;
import com.assistant.core.security.TinkVault;
import dagger.internal.DaggerGenerated;
import dagger.internal.Factory;
import dagger.internal.Provider;
import dagger.internal.QualifierMetadata;
import dagger.internal.ScopeMetadata;
import java.util.Set;
import javax.annotation.processing.Generated;

@ScopeMetadata("javax.inject.Singleton")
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
public final class OrchestratorEngine_Factory implements Factory<OrchestratorEngine> {
  private final Provider<AssistantDatabase> dbProvider;

  private final Provider<Planner> plannerProvider;

  private final Provider<ArgResolver> argResolverProvider;

  private final Provider<PolicyGate> policyGateProvider;

  private final Provider<ApprovalService> approvalServiceProvider;

  private final Provider<ValueStore> valueStoreProvider;

  private final Provider<AuditAppender> auditAppenderProvider;

  private final Provider<QuarantinedReader> quarantinedReaderProvider;

  private final Provider<Renderer> rendererProvider;

  private final Provider<KillSwitch> killSwitchProvider;

  private final Provider<TaskRegistry> taskRegistryProvider;

  private final Provider<TinkVault> vaultProvider;

  private final Provider<Set<Tool>> toolsProvider;

  private OrchestratorEngine_Factory(Provider<AssistantDatabase> dbProvider,
      Provider<Planner> plannerProvider, Provider<ArgResolver> argResolverProvider,
      Provider<PolicyGate> policyGateProvider, Provider<ApprovalService> approvalServiceProvider,
      Provider<ValueStore> valueStoreProvider, Provider<AuditAppender> auditAppenderProvider,
      Provider<QuarantinedReader> quarantinedReaderProvider, Provider<Renderer> rendererProvider,
      Provider<KillSwitch> killSwitchProvider, Provider<TaskRegistry> taskRegistryProvider,
      Provider<TinkVault> vaultProvider, Provider<Set<Tool>> toolsProvider) {
    this.dbProvider = dbProvider;
    this.plannerProvider = plannerProvider;
    this.argResolverProvider = argResolverProvider;
    this.policyGateProvider = policyGateProvider;
    this.approvalServiceProvider = approvalServiceProvider;
    this.valueStoreProvider = valueStoreProvider;
    this.auditAppenderProvider = auditAppenderProvider;
    this.quarantinedReaderProvider = quarantinedReaderProvider;
    this.rendererProvider = rendererProvider;
    this.killSwitchProvider = killSwitchProvider;
    this.taskRegistryProvider = taskRegistryProvider;
    this.vaultProvider = vaultProvider;
    this.toolsProvider = toolsProvider;
  }

  @Override
  public OrchestratorEngine get() {
    return newInstance(dbProvider.get(), plannerProvider.get(), argResolverProvider.get(), policyGateProvider.get(), approvalServiceProvider.get(), valueStoreProvider.get(), auditAppenderProvider.get(), quarantinedReaderProvider.get(), rendererProvider.get(), killSwitchProvider.get(), taskRegistryProvider.get(), vaultProvider.get(), toolsProvider.get());
  }

  public static OrchestratorEngine_Factory create(Provider<AssistantDatabase> dbProvider,
      Provider<Planner> plannerProvider, Provider<ArgResolver> argResolverProvider,
      Provider<PolicyGate> policyGateProvider, Provider<ApprovalService> approvalServiceProvider,
      Provider<ValueStore> valueStoreProvider, Provider<AuditAppender> auditAppenderProvider,
      Provider<QuarantinedReader> quarantinedReaderProvider, Provider<Renderer> rendererProvider,
      Provider<KillSwitch> killSwitchProvider, Provider<TaskRegistry> taskRegistryProvider,
      Provider<TinkVault> vaultProvider, Provider<Set<Tool>> toolsProvider) {
    return new OrchestratorEngine_Factory(dbProvider, plannerProvider, argResolverProvider, policyGateProvider, approvalServiceProvider, valueStoreProvider, auditAppenderProvider, quarantinedReaderProvider, rendererProvider, killSwitchProvider, taskRegistryProvider, vaultProvider, toolsProvider);
  }

  public static OrchestratorEngine newInstance(AssistantDatabase db, Planner planner,
      ArgResolver argResolver, PolicyGate policyGate, ApprovalService approvalService,
      ValueStore valueStore, AuditAppender auditAppender, QuarantinedReader quarantinedReader,
      Renderer renderer, KillSwitch killSwitch, TaskRegistry taskRegistry, TinkVault vault,
      Set<Tool> tools) {
    return new OrchestratorEngine(db, planner, argResolver, policyGate, approvalService, valueStore, auditAppender, quarantinedReader, renderer, killSwitch, taskRegistry, vault, tools);
  }
}
