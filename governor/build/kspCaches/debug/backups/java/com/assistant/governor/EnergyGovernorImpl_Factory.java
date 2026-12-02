package com.assistant.governor;

import com.assistant.core.security.KillSwitch;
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
public final class EnergyGovernorImpl_Factory implements Factory<EnergyGovernorImpl> {
  private final Provider<DeviceTelemetrySource> telemetryProvider;

  private final Provider<KillSwitch> killSwitchProvider;

  private EnergyGovernorImpl_Factory(Provider<DeviceTelemetrySource> telemetryProvider,
      Provider<KillSwitch> killSwitchProvider) {
    this.telemetryProvider = telemetryProvider;
    this.killSwitchProvider = killSwitchProvider;
  }

  @Override
  public EnergyGovernorImpl get() {
    return newInstance(telemetryProvider.get(), killSwitchProvider.get());
  }

  public static EnergyGovernorImpl_Factory create(Provider<DeviceTelemetrySource> telemetryProvider,
      Provider<KillSwitch> killSwitchProvider) {
    return new EnergyGovernorImpl_Factory(telemetryProvider, killSwitchProvider);
  }

  public static EnergyGovernorImpl newInstance(DeviceTelemetrySource telemetry,
      KillSwitch killSwitch) {
    return new EnergyGovernorImpl(telemetry, killSwitch);
  }
}
