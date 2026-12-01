package com.assistant.orchestrator;

import com.assistant.core.data.audit.AuditAppender;
import com.assistant.core.data.db.ApprovalDao;
import com.assistant.core.data.db.StepDao;
import com.assistant.core.data.db.TaskDao;
import com.assistant.core.security.AuditSigner;
import dagger.internal.DaggerGenerated;
import dagger.internal.Factory;
import dagger.internal.Provider;
import dagger.internal.QualifierMetadata;
import dagger.internal.ScopeMetadata;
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
public final class ApprovalService_Factory implements Factory<ApprovalService> {
  private final Provider<ApprovalDao> approvalDaoProvider;

  private final Provider<StepDao> stepDaoProvider;

  private final Provider<TaskDao> taskDaoProvider;

  private final Provider<AuditAppender> auditAppenderProvider;

  private final Provider<AuditSigner> signerProvider;

  private ApprovalService_Factory(Provider<ApprovalDao> approvalDaoProvider,
      Provider<StepDao> stepDaoProvider, Provider<TaskDao> taskDaoProvider,
      Provider<AuditAppender> auditAppenderProvider, Provider<AuditSigner> signerProvider) {
    this.approvalDaoProvider = approvalDaoProvider;
    this.stepDaoProvider = stepDaoProvider;
    this.taskDaoProvider = taskDaoProvider;
    this.auditAppenderProvider = auditAppenderProvider;
    this.signerProvider = signerProvider;
  }

  @Override
  public ApprovalService get() {
    return newInstance(approvalDaoProvider.get(), stepDaoProvider.get(), taskDaoProvider.get(), auditAppenderProvider.get(), signerProvider.get());
  }

  public static ApprovalService_Factory create(Provider<ApprovalDao> approvalDaoProvider,
      Provider<StepDao> stepDaoProvider, Provider<TaskDao> taskDaoProvider,
      Provider<AuditAppender> auditAppenderProvider, Provider<AuditSigner> signerProvider) {
    return new ApprovalService_Factory(approvalDaoProvider, stepDaoProvider, taskDaoProvider, auditAppenderProvider, signerProvider);
  }

  public static ApprovalService newInstance(ApprovalDao approvalDao, StepDao stepDao,
      TaskDao taskDao, AuditAppender auditAppender, AuditSigner signer) {
    return new ApprovalService(approvalDao, stepDao, taskDao, auditAppender, signer);
  }
}
