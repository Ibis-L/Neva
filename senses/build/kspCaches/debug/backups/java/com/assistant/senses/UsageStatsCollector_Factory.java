package com.assistant.senses;

import android.content.Context;
import com.assistant.core.data.db.ActivityDao;
import dagger.internal.DaggerGenerated;
import dagger.internal.Factory;
import dagger.internal.Provider;
import dagger.internal.QualifierMetadata;
import dagger.internal.ScopeMetadata;
import javax.annotation.processing.Generated;

@ScopeMetadata("javax.inject.Singleton")
@QualifierMetadata("dagger.hilt.android.qualifiers.ApplicationContext")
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
public final class UsageStatsCollector_Factory implements Factory<UsageStatsCollector> {
  private final Provider<Context> contextProvider;

  private final Provider<ActivityDao> activityDaoProvider;

  private final Provider<SensorEventBus> eventBusProvider;

  private UsageStatsCollector_Factory(Provider<Context> contextProvider,
      Provider<ActivityDao> activityDaoProvider, Provider<SensorEventBus> eventBusProvider) {
    this.contextProvider = contextProvider;
    this.activityDaoProvider = activityDaoProvider;
    this.eventBusProvider = eventBusProvider;
  }

  @Override
  public UsageStatsCollector get() {
    return newInstance(contextProvider.get(), activityDaoProvider.get(), eventBusProvider.get());
  }

  public static UsageStatsCollector_Factory create(Provider<Context> contextProvider,
      Provider<ActivityDao> activityDaoProvider, Provider<SensorEventBus> eventBusProvider) {
    return new UsageStatsCollector_Factory(contextProvider, activityDaoProvider, eventBusProvider);
  }

  public static UsageStatsCollector newInstance(Context context, ActivityDao activityDao,
      SensorEventBus eventBus) {
    return new UsageStatsCollector(context, activityDao, eventBus);
  }
}
