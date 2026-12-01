package com.assistant.core.data.di;

import com.assistant.core.data.db.AssistantDatabase;
import com.assistant.core.data.db.LlmUsageDao;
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
public final class DataModule_ProvideLlmUsageDaoFactory implements Factory<LlmUsageDao> {
  private final Provider<AssistantDatabase> dbProvider;

  private DataModule_ProvideLlmUsageDaoFactory(Provider<AssistantDatabase> dbProvider) {
    this.dbProvider = dbProvider;
  }

  @Override
  public LlmUsageDao get() {
    return provideLlmUsageDao(dbProvider.get());
  }

  public static DataModule_ProvideLlmUsageDaoFactory create(
      Provider<AssistantDatabase> dbProvider) {
    return new DataModule_ProvideLlmUsageDaoFactory(dbProvider);
  }

  public static LlmUsageDao provideLlmUsageDao(AssistantDatabase db) {
    return Preconditions.checkNotNullFromProvides(DataModule.INSTANCE.provideLlmUsageDao(db));
  }
}
