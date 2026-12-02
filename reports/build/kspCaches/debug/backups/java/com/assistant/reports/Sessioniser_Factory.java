package com.assistant.reports;

import com.assistant.core.data.db.ActivityDao;
import com.assistant.core.data.db.AssistantDatabase;
import dagger.internal.DaggerGenerated;
import dagger.internal.Factory;
import dagger.internal.Provider;
import dagger.internal.QualifierMetadata;
import dagger.internal.ScopeMetadata;
import javax.annotation.processing.Generated;

@ScopeMetadata("javax.inject.Singleton")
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
public final class Sessioniser_Factory implements Factory<Sessioniser> {
  private final Provider<AssistantDatabase> dbProvider;

  private final Provider<ActivityDao> activityDaoProvider;

  private Sessioniser_Factory(Provider<AssistantDatabase> dbProvider,
      Provider<ActivityDao> activityDaoProvider) {
    this.dbProvider = dbProvider;
    this.activityDaoProvider = activityDaoProvider;
  }

  @Override
  public Sessioniser get() {
    return newInstance(dbProvider.get(), activityDaoProvider.get());
  }

  public static Sessioniser_Factory create(Provider<AssistantDatabase> dbProvider,
      Provider<ActivityDao> activityDaoProvider) {
    return new Sessioniser_Factory(dbProvider, activityDaoProvider);
  }

  public static Sessioniser newInstance(AssistantDatabase db, ActivityDao activityDao) {
    return new Sessioniser(db, activityDao);
  }
}
