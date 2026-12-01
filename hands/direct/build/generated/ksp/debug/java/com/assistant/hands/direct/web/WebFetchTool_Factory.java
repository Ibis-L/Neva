package com.assistant.hands.direct.web;

import dagger.internal.DaggerGenerated;
import dagger.internal.Factory;
import dagger.internal.Provider;
import dagger.internal.QualifierMetadata;
import dagger.internal.ScopeMetadata;
import javax.annotation.processing.Generated;
import okhttp3.OkHttpClient;

@ScopeMetadata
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
public final class WebFetchTool_Factory implements Factory<WebFetchTool> {
  private final Provider<OkHttpClient> okHttpClientProvider;

  private WebFetchTool_Factory(Provider<OkHttpClient> okHttpClientProvider) {
    this.okHttpClientProvider = okHttpClientProvider;
  }

  @Override
  public WebFetchTool get() {
    return newInstance(okHttpClientProvider.get());
  }

  public static WebFetchTool_Factory create(Provider<OkHttpClient> okHttpClientProvider) {
    return new WebFetchTool_Factory(okHttpClientProvider);
  }

  public static WebFetchTool newInstance(OkHttpClient okHttpClient) {
    return new WebFetchTool(okHttpClient);
  }
}
