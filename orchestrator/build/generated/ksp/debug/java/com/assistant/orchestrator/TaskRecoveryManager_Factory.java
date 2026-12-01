package com.assistant.orchestrator;

import com.assistant.core.data.audit.AuditAppender;
import com.assistant.core.data.db.ApprovalDao;
import com.assistant.core.data.db.StepDao;
import com.assistant.core.data.db.TaskDao;
import com.assistant.core.model.Tool;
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
public final class TaskRecoveryManager_Factory implements Factory<TaskRecoveryManager> {
  private final Provider<TaskDao> taskDaoProvider;

  private final Provider<StepDao> stepDaoProvider;

  private final Provider<ApprovalDao> approvalDaoProvider;

  private final Provider<AuditAppender> auditAppenderProvider;

  private final Provider<OrchestratorEngine> orchestratorProvider;

  private final Provider<Set<Tool>> toolsProvider;

  private TaskRecoveryManager_Factory(Provider<TaskDao> taskDaoProvider,
      Provider<StepDao> stepDaoProvider, Provider<ApprovalDao> approvalDaoProvider,
      Provider<AuditAppender> auditAppenderProvider,
      Provider<OrchestratorEngine> orchestratorProvider, Provider<Set<Tool>> toolsProvider) {
    this.taskDaoProvider = taskDaoProvider;
    this.stepDaoProvider = stepDaoProvider;
    this.approvalDaoProvider = approvalDaoProvider;
    this.auditAppenderProvider = auditAppenderProvider;
    this.orchestratorProvider = orchestratorProvider;
    this.toolsProvider = toolsProvider;
  }

  @Override
  public TaskRecoveryManager get() {
    return newInstance(taskDaoProvider.get(), stepDaoProvider.get(), approvalDaoProvider.get(), auditAppenderProvider.get(), orchestratorProvider.get(), toolsProvider.get());
  }

  public static TaskRecoveryManager_Factory create(Provider<TaskDao> taskDaoProvider,
      Provider<StepDao> stepDaoProvider, Provider<ApprovalDao> approvalDaoProvider,
      Provider<AuditAppender> auditAppenderProvider,
      Provider<OrchestratorEngine> orchestratorProvider, Provider<Set<Tool>> toolsProvider) {
    return new TaskRecoveryManager_Factory(taskDaoProvider, stepDaoProvider, approvalDaoProvider, auditAppenderProvider, orchestratorProvider, toolsProvider);
  }

  public static TaskRecoveryManager newInstance(TaskDao taskDao, StepDao stepDao,
      ApprovalDao approvalDao, AuditAppender auditAppender, OrchestratorEngine orchestrator,
      Set<Tool> tools) {
    return new TaskRecoveryManager(taskDao, stepDao, approvalDao, auditAppender, orchestrator, tools);
  }
}
