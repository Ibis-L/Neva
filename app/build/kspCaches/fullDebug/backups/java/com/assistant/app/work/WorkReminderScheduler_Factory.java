package com.assistant.app.work;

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
public final class WorkReminderScheduler_Factory implements Factory<WorkReminderScheduler> {
  private final Provider<Context> contextProvider;

  private WorkReminderScheduler_Factory(Provider<Context> contextProvider) {
    this.contextProvider = contextProvider;
  }

  @Override
  public WorkReminderScheduler get() {
    return newInstance(contextProvider.get());
  }

  public static WorkReminderScheduler_Factory create(Provider<Context> contextProvider) {
    return new WorkReminderScheduler_Factory(contextProvider);
  }

  public static WorkReminderScheduler newInstance(Context context) {
    return new WorkReminderScheduler(context);
  }
}
