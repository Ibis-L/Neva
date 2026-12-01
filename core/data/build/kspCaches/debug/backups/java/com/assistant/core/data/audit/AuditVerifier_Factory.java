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
public final class AuditVerifier_Factory implements Factory<AuditVerifier> {
  private final Provider<AuditDao> auditDaoProvider;

  private final Provider<AuditSigner> signerProvider;

  private AuditVerifier_Factory(Provider<AuditDao> auditDaoProvider,
      Provider<AuditSigner> signerProvider) {
    this.auditDaoProvider = auditDaoProvider;
    this.signerProvider = signerProvider;
  }

  @Override
  public AuditVerifier get() {
    return newInstance(auditDaoProvider.get(), signerProvider.get());
  }

  public static AuditVerifier_Factory create(Provider<AuditDao> auditDaoProvider,
      Provider<AuditSigner> signerProvider) {
    return new AuditVerifier_Factory(auditDaoProvider, signerProvider);
  }

  public static AuditVerifier newInstance(AuditDao auditDao, AuditSigner signer) {
    return new AuditVerifier(auditDao, signer);
  }
}
