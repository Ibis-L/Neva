package com.assistant.app;

import androidx.hilt.work.HiltWorkerFactory;
import com.assistant.orchestrator.TaskRecoveryManager;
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
public final class AssistantApplication_MembersInjector implements MembersInjector<AssistantApplication> {
  private final Provider<HiltWorkerFactory> workerFactoryProvider;

  private final Provider<TaskRecoveryManager> recoveryManagerProvider;

  private AssistantApplication_MembersInjector(Provider<HiltWorkerFactory> workerFactoryProvider,
      Provider<TaskRecoveryManager> recoveryManagerProvider) {
    this.workerFactoryProvider = workerFactoryProvider;
    this.recoveryManagerProvider = recoveryManagerProvider;
  }

  @Override
  public void injectMembers(AssistantApplication instance) {
    injectWorkerFactory(instance, workerFactoryProvider.get());
    injectRecoveryManager(instance, recoveryManagerProvider.get());
  }

  public static MembersInjector<AssistantApplication> create(
      Provider<HiltWorkerFactory> workerFactoryProvider,
      Provider<TaskRecoveryManager> recoveryManagerProvider) {
    return new AssistantApplication_MembersInjector(workerFactoryProvider, recoveryManagerProvider);
  }

  @InjectedFieldSignature("com.assistant.app.AssistantApplication.workerFactory")
  public static void injectWorkerFactory(AssistantApplication instance,
      HiltWorkerFactory workerFactory) {
    instance.workerFactory = workerFactory;
  }

  @InjectedFieldSignature("com.assistant.app.AssistantApplication.recoveryManager")
  public static void injectRecoveryManager(AssistantApplication instance,
      TaskRecoveryManager recoveryManager) {
    instance.recoveryManager = recoveryManager;
  }
}
