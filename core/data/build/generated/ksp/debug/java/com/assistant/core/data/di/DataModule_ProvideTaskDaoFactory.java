package com.assistant.core.data.di;

import com.assistant.core.data.db.AssistantDatabase;
import com.assistant.core.data.db.TaskDao;
import dagger.internal.DaggerGenerated;
import dagger.internal.Factory;
import dagger.internal.Preconditions;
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
public final class DataModule_ProvideTaskDaoFactory implements Factory<TaskDao> {
  private final Provider<AssistantDatabase> dbProvider;

  private DataModule_ProvideTaskDaoFactory(Provider<AssistantDatabase> dbProvider) {
    this.dbProvider = dbProvider;
  }

  @Override
  public TaskDao get() {
    return provideTaskDao(dbProvider.get());
  }

  public static DataModule_ProvideTaskDaoFactory create(Provider<AssistantDatabase> dbProvider) {
    return new DataModule_ProvideTaskDaoFactory(dbProvider);
  }

  public static TaskDao provideTaskDao(AssistantDatabase db) {
    return Preconditions.checkNotNullFromProvides(DataModule.INSTANCE.provideTaskDao(db));
  }
}
