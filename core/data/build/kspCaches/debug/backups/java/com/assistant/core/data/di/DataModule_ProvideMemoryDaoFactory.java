package com.assistant.core.data.di;

import com.assistant.core.data.db.AssistantDatabase;
import com.assistant.core.data.db.MemoryDao;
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
public final class DataModule_ProvideMemoryDaoFactory implements Factory<MemoryDao> {
  private final Provider<AssistantDatabase> dbProvider;

  private DataModule_ProvideMemoryDaoFactory(Provider<AssistantDatabase> dbProvider) {
    this.dbProvider = dbProvider;
  }

  @Override
  public MemoryDao get() {
    return provideMemoryDao(dbProvider.get());
  }

  public static DataModule_ProvideMemoryDaoFactory create(Provider<AssistantDatabase> dbProvider) {
    return new DataModule_ProvideMemoryDaoFactory(dbProvider);
  }

  public static MemoryDao provideMemoryDao(AssistantDatabase db) {
    return Preconditions.checkNotNullFromProvides(DataModule.INSTANCE.provideMemoryDao(db));
  }
}
