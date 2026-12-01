package com.assistant.core.security;

import dagger.internal.DaggerGenerated;
import dagger.internal.Factory;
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
public final class TaskRegistry_Factory implements Factory<TaskRegistry> {
  @Override
  public TaskRegistry get() {
    return newInstance();
  }

  public static TaskRegistry_Factory create() {
    return InstanceHolder.INSTANCE;
  }

  public static TaskRegistry newInstance() {
    return new TaskRegistry();
  }

  private static final class InstanceHolder {
    static final TaskRegistry_Factory INSTANCE = new TaskRegistry_Factory();
  }
}
