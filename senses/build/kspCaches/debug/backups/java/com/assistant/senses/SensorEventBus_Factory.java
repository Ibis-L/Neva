package com.assistant.senses;

import com.assistant.core.data.db.ActivityDao;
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
public final class SensorEventBus_Factory implements Factory<SensorEventBus> {
  private final Provider<ActivityDao> activityDaoProvider;

  private SensorEventBus_Factory(Provider<ActivityDao> activityDaoProvider) {
    this.activityDaoProvider = activityDaoProvider;
  }

  @Override
  public SensorEventBus get() {
    return newInstance(activityDaoProvider.get());
  }

  public static SensorEventBus_Factory create(Provider<ActivityDao> activityDaoProvider) {
    return new SensorEventBus_Factory(activityDaoProvider);
  }

  public static SensorEventBus newInstance(ActivityDao activityDao) {
    return new SensorEventBus(activityDao);
  }
}
