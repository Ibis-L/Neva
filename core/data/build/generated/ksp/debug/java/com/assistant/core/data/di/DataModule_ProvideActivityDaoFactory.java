package com.assistant.core.data.di;

import com.assistant.core.data.db.ActivityDao;
import com.assistant.core.data.db.AssistantDatabase;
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
public final class DataModule_ProvideActivityDaoFactory implements Factory<ActivityDao> {
  private final Provider<AssistantDatabase> dbProvider;

  private DataModule_ProvideActivityDaoFactory(Provider<AssistantDatabase> dbProvider) {
    this.dbProvider = dbProvider;
  }

  @Override
  public ActivityDao get() {
    return provideActivityDao(dbProvider.get());
  }

  public static DataModule_ProvideActivityDaoFactory create(
      Provider<AssistantDatabase> dbProvider) {
    return new DataModule_ProvideActivityDaoFactory(dbProvider);
  }

  public static ActivityDao provideActivityDao(AssistantDatabase db) {
    return Preconditions.checkNotNullFromProvides(DataModule.INSTANCE.provideActivityDao(db));
  }
}
