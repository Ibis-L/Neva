package com.assistant.core.data.di;

import com.assistant.core.data.db.AssistantDatabase;
import com.assistant.core.data.db.ValueDao;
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
public final class DataModule_ProvideValueDaoFactory implements Factory<ValueDao> {
  private final Provider<AssistantDatabase> dbProvider;

  private DataModule_ProvideValueDaoFactory(Provider<AssistantDatabase> dbProvider) {
    this.dbProvider = dbProvider;
  }

  @Override
  public ValueDao get() {
    return provideValueDao(dbProvider.get());
  }

  public static DataModule_ProvideValueDaoFactory create(Provider<AssistantDatabase> dbProvider) {
    return new DataModule_ProvideValueDaoFactory(dbProvider);
  }

  public static ValueDao provideValueDao(AssistantDatabase db) {
    return Preconditions.checkNotNullFromProvides(DataModule.INSTANCE.provideValueDao(db));
  }
}
