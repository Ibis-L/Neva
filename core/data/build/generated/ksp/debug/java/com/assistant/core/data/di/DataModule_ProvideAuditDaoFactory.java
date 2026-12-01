package com.assistant.core.data.di;

import com.assistant.core.data.db.AssistantDatabase;
import com.assistant.core.data.db.AuditDao;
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
public final class DataModule_ProvideAuditDaoFactory implements Factory<AuditDao> {
  private final Provider<AssistantDatabase> dbProvider;

  private DataModule_ProvideAuditDaoFactory(Provider<AssistantDatabase> dbProvider) {
    this.dbProvider = dbProvider;
  }

  @Override
  public AuditDao get() {
    return provideAuditDao(dbProvider.get());
  }

  public static DataModule_ProvideAuditDaoFactory create(Provider<AssistantDatabase> dbProvider) {
    return new DataModule_ProvideAuditDaoFactory(dbProvider);
  }

  public static AuditDao provideAuditDao(AssistantDatabase db) {
    return Preconditions.checkNotNullFromProvides(DataModule.INSTANCE.provideAuditDao(db));
  }
}
