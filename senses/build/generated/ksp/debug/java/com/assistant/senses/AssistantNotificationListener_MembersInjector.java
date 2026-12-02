package com.assistant.senses;

import com.assistant.core.security.KillSwitch;
import dagger.MembersInjector;
import dagger.internal.DaggerGenerated;
import dagger.internal.InjectedFieldSignature;
import dagger.internal.Provider;
import dagger.internal.QualifierMetadata;
import javax.annotation.processing.Generated;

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
public final class AssistantNotificationListener_MembersInjector implements MembersInjector<AssistantNotificationListener> {
  private final Provider<SensorEventBus> eventBusProvider;

  private final Provider<KillSwitch> killSwitchProvider;

  private AssistantNotificationListener_MembersInjector(Provider<SensorEventBus> eventBusProvider,
      Provider<KillSwitch> killSwitchProvider) {
    this.eventBusProvider = eventBusProvider;
    this.killSwitchProvider = killSwitchProvider;
  }

  @Override
  public void injectMembers(AssistantNotificationListener instance) {
    injectEventBus(instance, eventBusProvider.get());
    injectKillSwitch(instance, killSwitchProvider.get());
  }

  public static MembersInjector<AssistantNotificationListener> create(
      Provider<SensorEventBus> eventBusProvider, Provider<KillSwitch> killSwitchProvider) {
    return new AssistantNotificationListener_MembersInjector(eventBusProvider, killSwitchProvider);
  }

  @InjectedFieldSignature("com.assistant.senses.AssistantNotificationListener.eventBus")
  public static void injectEventBus(AssistantNotificationListener instance,
      SensorEventBus eventBus) {
    instance.eventBus = eventBus;
  }

  @InjectedFieldSignature("com.assistant.senses.AssistantNotificationListener.killSwitch")
  public static void injectKillSwitch(AssistantNotificationListener instance,
      KillSwitch killSwitch) {
    instance.killSwitch = killSwitch;
  }
}
