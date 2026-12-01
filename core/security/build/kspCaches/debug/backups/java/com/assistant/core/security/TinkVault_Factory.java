package com.assistant.core.security;

import android.content.Context;
import dagger.internal.DaggerGenerated;
import dagger.internal.Factory;
import dagger.internal.Provider;
import dagger.internal.QualifierMetadata;
import dagger.internal.ScopeMetadata;
import javax.annotation.processing.Generated;

@ScopeMetadata("javax.inject.Singleton")
@QualifierMetadata("dagger.hilt.android.qualifiers.ApplicationContext")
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
public final class TinkVault_Factory implements Factory<TinkVault> {
  private final Provider<Context> contextProvider;

  private TinkVault_Factory(Provider<Context> contextProvider) {
    this.contextProvider = contextProvider;
  }

  @Override
  public TinkVault get() {
    return newInstance(contextProvider.get());
  }

  public static TinkVault_Factory create(Provider<Context> contextProvider) {
    return new TinkVault_Factory(contextProvider);
  }

  public static TinkVault newInstance(Context context) {
    return new TinkVault(context);
  }
}
