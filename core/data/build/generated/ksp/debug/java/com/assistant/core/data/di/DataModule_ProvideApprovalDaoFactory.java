package com.assistant.core.data.di;

import com.assistant.core.data.db.ApprovalDao;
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
public final class DataModule_ProvideApprovalDaoFactory implements Factory<ApprovalDao> {
  private final Provider<AssistantDatabase> dbProvider;

  private DataModule_ProvideApprovalDaoFactory(Provider<AssistantDatabase> dbProvider) {
    this.dbProvider = dbProvider;
  }

  @Override
  public ApprovalDao get() {
    return provideApprovalDao(dbProvider.get());
  }

  public static DataModule_ProvideApprovalDaoFactory create(
      Provider<AssistantDatabase> dbProvider) {
    return new DataModule_ProvideApprovalDaoFactory(dbProvider);
  }

  public static ApprovalDao provideApprovalDao(AssistantDatabase db) {
    return Preconditions.checkNotNullFromProvides(DataModule.INSTANCE.provideApprovalDao(db));
  }
}
