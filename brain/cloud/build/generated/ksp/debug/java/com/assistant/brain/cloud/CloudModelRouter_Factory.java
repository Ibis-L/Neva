package com.assistant.brain.cloud;

import com.assistant.core.security.KillSwitch;
import com.assistant.core.security.TinkVault;
import dagger.internal.DaggerGenerated;
import dagger.internal.Factory;
import dagger.internal.Provider;
import dagger.internal.QualifierMetadata;
import dagger.internal.ScopeMetadata;
import io.ktor.client.HttpClient;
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
public final class CloudModelRouter_Factory implements Factory<CloudModelRouter> {
  private final Provider<HttpClient> httpClientProvider;

  private final Provider<TinkVault> vaultProvider;

  private final Provider<KillSwitch> killSwitchProvider;

  private final Provider<BudgetTracker> budgetTrackerProvider;

  private CloudModelRouter_Factory(Provider<HttpClient> httpClientProvider,
      Provider<TinkVault> vaultProvider, Provider<KillSwitch> killSwitchProvider,
      Provider<BudgetTracker> budgetTrackerProvider) {
    this.httpClientProvider = httpClientProvider;
    this.vaultProvider = vaultProvider;
    this.killSwitchProvider = killSwitchProvider;
    this.budgetTrackerProvider = budgetTrackerProvider;
  }

  @Override
  public CloudModelRouter get() {
    return newInstance(httpClientProvider.get(), vaultProvider.get(), killSwitchProvider.get(), budgetTrackerProvider.get());
  }

  public static CloudModelRouter_Factory create(Provider<HttpClient> httpClientProvider,
      Provider<TinkVault> vaultProvider, Provider<KillSwitch> killSwitchProvider,
      Provider<BudgetTracker> budgetTrackerProvider) {
    return new CloudModelRouter_Factory(httpClientProvider, vaultProvider, killSwitchProvider, budgetTrackerProvider);
  }

  public static CloudModelRouter newInstance(HttpClient httpClient, TinkVault vault,
      KillSwitch killSwitch, BudgetTracker budgetTracker) {
    return new CloudModelRouter(httpClient, vault, killSwitch, budgetTracker);
  }
}
