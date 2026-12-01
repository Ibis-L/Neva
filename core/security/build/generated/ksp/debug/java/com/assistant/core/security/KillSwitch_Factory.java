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
public final class KillSwitch_Factory implements Factory<KillSwitch> {
  private final Provider<TaskRegistry> taskRegistryProvider;

  private KillSwitch_Factory(Provider<TaskRegistry> taskRegistryProvider) {
    this.taskRegistryProvider = taskRegistryProvider;
  }

  @Override
  public KillSwitch get() {
    return newInstance(taskRegistryProvider.get());
  }

  public static KillSwitch_Factory create(Provider<TaskRegistry> taskRegistryProvider) {
    return new KillSwitch_Factory(taskRegistryProvider);
  }

  public static KillSwitch newInstance(TaskRegistry taskRegistry) {
    return new KillSwitch(taskRegistry);
  }
}
