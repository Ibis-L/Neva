package com.assistant.core.data.di;

import com.assistant.core.data.db.AssistantDatabase;
import com.assistant.core.data.db.StepDao;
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
public final class DataModule_ProvideStepDaoFactory implements Factory<StepDao> {
  private final Provider<AssistantDatabase> dbProvider;

  private DataModule_ProvideStepDaoFactory(Provider<AssistantDatabase> dbProvider) {
    this.dbProvider = dbProvider;
  }

  @Override
  public StepDao get() {
    return provideStepDao(dbProvider.get());
  }

  public static DataModule_ProvideStepDaoFactory create(Provider<AssistantDatabase> dbProvider) {
    return new DataModule_ProvideStepDaoFactory(dbProvider);
  }

  public static StepDao provideStepDao(AssistantDatabase db) {
    return Preconditions.checkNotNullFromProvides(DataModule.INSTANCE.provideStepDao(db));
  }
}
