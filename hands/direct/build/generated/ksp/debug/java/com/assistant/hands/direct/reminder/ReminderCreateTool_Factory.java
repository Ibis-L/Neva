package com.assistant.hands.direct.reminder;

import com.assistant.core.data.db.ReminderDao;
import dagger.internal.DaggerGenerated;
import dagger.internal.Factory;
import dagger.internal.Provider;
import dagger.internal.QualifierMetadata;
import dagger.internal.ScopeMetadata;
import javax.annotation.processing.Generated;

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
public final class ReminderCreateTool_Factory implements Factory<ReminderCreateTool> {
  private final Provider<ReminderDao> reminderDaoProvider;

  private final Provider<ReminderScheduler> schedulerProvider;

  private ReminderCreateTool_Factory(Provider<ReminderDao> reminderDaoProvider,
      Provider<ReminderScheduler> schedulerProvider) {
    this.reminderDaoProvider = reminderDaoProvider;
    this.schedulerProvider = schedulerProvider;
  }

  @Override
  public ReminderCreateTool get() {
    return newInstance(reminderDaoProvider.get(), schedulerProvider.get());
  }

  public static ReminderCreateTool_Factory create(Provider<ReminderDao> reminderDaoProvider,
      Provider<ReminderScheduler> schedulerProvider) {
    return new ReminderCreateTool_Factory(reminderDaoProvider, schedulerProvider);
  }

  public static ReminderCreateTool newInstance(ReminderDao reminderDao,
      ReminderScheduler scheduler) {
    return new ReminderCreateTool(reminderDao, scheduler);
  }
}
