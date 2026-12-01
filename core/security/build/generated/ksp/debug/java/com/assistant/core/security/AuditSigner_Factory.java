package com.assistant.core.security;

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
public final class AuditSigner_Factory implements Factory<AuditSigner> {
  private final Provider<KeystoreKeyManager> keyManagerProvider;

  private AuditSigner_Factory(Provider<KeystoreKeyManager> keyManagerProvider) {
    this.keyManagerProvider = keyManagerProvider;
  }

  @Override
  public AuditSigner get() {
    return newInstance(keyManagerProvider.get());
  }

  public static AuditSigner_Factory create(Provider<KeystoreKeyManager> keyManagerProvider) {
    return new AuditSigner_Factory(keyManagerProvider);
  }

  public static AuditSigner newInstance(KeystoreKeyManager keyManager) {
    return new AuditSigner(keyManager);
  }
}
