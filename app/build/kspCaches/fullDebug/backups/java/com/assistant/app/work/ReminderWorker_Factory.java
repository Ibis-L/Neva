package com.assistant.app.work;

import android.content.Context;
import androidx.work.WorkerParameters;
import com.assistant.core.data.db.ReminderDao;
import dagger.internal.DaggerGenerated;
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
public final class ReminderWorker_Factory {
  private final Provider<ReminderDao> reminderDaoProvider;

  private ReminderWorker_Factory(Provider<ReminderDao> reminderDaoProvider) {
    this.reminderDaoProvider = reminderDaoProvider;
  }

  public ReminderWorker get(Context context, WorkerParameters params) {
    return newInstance(context, params, reminderDaoProvider.get());
  }

  public static ReminderWorker_Factory create(Provider<ReminderDao> reminderDaoProvider) {
    return new ReminderWorker_Factory(reminderDaoProvider);
  }

  public static ReminderWorker newInstance(Context context, WorkerParameters params,
      ReminderDao reminderDao) {
    return new ReminderWorker(context, params, reminderDao);
  }
}
