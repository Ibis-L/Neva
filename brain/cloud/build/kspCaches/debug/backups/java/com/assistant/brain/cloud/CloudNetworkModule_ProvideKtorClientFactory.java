package com.assistant.brain.cloud;

import dagger.internal.DaggerGenerated;
import dagger.internal.Factory;
import dagger.internal.Preconditions;
import dagger.internal.Provider;
import dagger.internal.QualifierMetadata;
import dagger.internal.ScopeMetadata;
import io.ktor.client.HttpClient;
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
public final class CloudNetworkModule_ProvideKtorClientFactory implements Factory<HttpClient> {
  private final Provider<OkHttpClient> okHttpClientProvider;

  private CloudNetworkModule_ProvideKtorClientFactory(Provider<OkHttpClient> okHttpClientProvider) {
    this.okHttpClientProvider = okHttpClientProvider;
  }

  @Override
  public HttpClient get() {
    return provideKtorClient(okHttpClientProvider.get());
  }

  public static CloudNetworkModule_ProvideKtorClientFactory create(
      Provider<OkHttpClient> okHttpClientProvider) {
    return new CloudNetworkModule_ProvideKtorClientFactory(okHttpClientProvider);
  }

  public static HttpClient provideKtorClient(OkHttpClient okHttpClient) {
    return Preconditions.checkNotNullFromProvides(CloudNetworkModule.INSTANCE.provideKtorClient(okHttpClient));
  }
}
