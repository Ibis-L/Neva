package com.assistant.governor;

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
public final class AndroidDeviceTelemetry_Factory implements Factory<AndroidDeviceTelemetry> {
  private final Provider<Context> contextProvider;

  private AndroidDeviceTelemetry_Factory(Provider<Context> contextProvider) {
    this.contextProvider = contextProvider;
  }

  @Override
  public AndroidDeviceTelemetry get() {
    return newInstance(contextProvider.get());
  }

  public static AndroidDeviceTelemetry_Factory create(Provider<Context> contextProvider) {
    return new AndroidDeviceTelemetry_Factory(contextProvider);
  }

  public static AndroidDeviceTelemetry newInstance(Context context) {
    return new AndroidDeviceTelemetry(context);
  }
}
