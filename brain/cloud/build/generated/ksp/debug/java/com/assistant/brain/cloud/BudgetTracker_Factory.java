package com.assistant.brain.cloud;

import com.assistant.core.data.db.LlmUsageDao;
import com.assistant.core.security.TinkVault;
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
public final class BudgetTracker_Factory implements Factory<BudgetTracker> {
  private final Provider<LlmUsageDao> usageDaoProvider;

  private final Provider<TinkVault> vaultProvider;

  private BudgetTracker_Factory(Provider<LlmUsageDao> usageDaoProvider,
      Provider<TinkVault> vaultProvider) {
    this.usageDaoProvider = usageDaoProvider;
    this.vaultProvider = vaultProvider;
  }

  @Override
  public BudgetTracker get() {
    return newInstance(usageDaoProvider.get(), vaultProvider.get());
  }

  public static BudgetTracker_Factory create(Provider<LlmUsageDao> usageDaoProvider,
      Provider<TinkVault> vaultProvider) {
    return new BudgetTracker_Factory(usageDaoProvider, vaultProvider);
  }

  public static BudgetTracker newInstance(LlmUsageDao usageDao, TinkVault vault) {
    return new BudgetTracker(usageDao, vault);
  }
}
