package com.assistant.core.data.audit;

import com.assistant.core.data.db.AuditDao;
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
public final class AuditAppender_Factory implements Factory<AuditAppender> {
  private final Provider<AuditDao> auditDaoProvider;

  private final Provider<AuditSigner> signerProvider;

  private AuditAppender_Factory(Provider<AuditDao> auditDaoProvider,
      Provider<AuditSigner> signerProvider) {
    this.auditDaoProvider = auditDaoProvider;
    this.signerProvider = signerProvider;
  }

  @Override
  public AuditAppender get() {
    return newInstance(auditDaoProvider.get(), signerProvider.get());
  }

  public static AuditAppender_Factory create(Provider<AuditDao> auditDaoProvider,
      Provider<AuditSigner> signerProvider) {
    return new AuditAppender_Factory(auditDaoProvider, signerProvider);
  }

  public static AuditAppender newInstance(AuditDao auditDao, AuditSigner signer) {
    return new AuditAppender(auditDao, signer);
  }
}
