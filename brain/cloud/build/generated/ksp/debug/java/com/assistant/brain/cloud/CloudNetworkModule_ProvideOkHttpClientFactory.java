package com.assistant.brain.cloud;

import com.assistant.core.security.KillSwitch;
import dagger.internal.DaggerGenerated;
import dagger.internal.Factory;
import dagger.internal.Preconditions;
import dagger.internal.Provider;
import dagger.internal.QualifierMetadata;
import dagger.internal.ScopeMetadata;
import javax.annotation.processing.Generated;
import okhttp3.OkHttpClient;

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
public final class CloudNetworkModule_ProvideOkHttpClientFactory implements Factory<OkHttpClient> {
  private final Provider<KillSwitch> killSwitchProvider;

  private CloudNetworkModule_ProvideOkHttpClientFactory(Provider<KillSwitch> killSwitchProvider) {
    this.killSwitchProvider = killSwitchProvider;
  }

  @Override
  public OkHttpClient get() {
    return provideOkHttpClient(killSwitchProvider.get());
  }

  public static CloudNetworkModule_ProvideOkHttpClientFactory create(
      Provider<KillSwitch> killSwitchProvider) {
    return new CloudNetworkModule_ProvideOkHttpClientFactory(killSwitchProvider);
  }

  public static OkHttpClient provideOkHttpClient(KillSwitch killSwitch) {
    return Preconditions.checkNotNullFromProvides(CloudNetworkModule.INSTANCE.provideOkHttpClient(killSwitch));
  }
}
