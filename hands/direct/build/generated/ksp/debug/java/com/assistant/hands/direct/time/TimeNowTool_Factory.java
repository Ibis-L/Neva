package com.assistant.hands.direct.time;

import dagger.internal.DaggerGenerated;
import dagger.internal.Factory;
import dagger.internal.Provider;
import dagger.internal.QualifierMetadata;
import dagger.internal.ScopeMetadata;
import java.time.Clock;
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
public final class TimeNowTool_Factory implements Factory<TimeNowTool> {
  private final Provider<Clock> clockProvider;

  private TimeNowTool_Factory(Provider<Clock> clockProvider) {
    this.clockProvider = clockProvider;
  }

  @Override
  public TimeNowTool get() {
    return newInstance(clockProvider.get());
  }

  public static TimeNowTool_Factory create(Provider<Clock> clockProvider) {
    return new TimeNowTool_Factory(clockProvider);
  }

  public static TimeNowTool newInstance(Clock clock) {
    return new TimeNowTool(clock);
  }
}
