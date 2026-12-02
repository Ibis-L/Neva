package com.assistant.app.work;

import android.content.Context;
import androidx.work.WorkerParameters;
import dagger.internal.DaggerGenerated;
import dagger.internal.InstanceFactory;
import javax.annotation.processing.Generated;
import javax.inject.Provider;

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
public final class SessioniseWorker_AssistedFactory_Impl implements SessioniseWorker_AssistedFactory {
  private final SessioniseWorker_Factory delegateFactory;

  SessioniseWorker_AssistedFactory_Impl(SessioniseWorker_Factory delegateFactory) {
    this.delegateFactory = delegateFactory;
  }

  @Override
  public SessioniseWorker create(Context p0, WorkerParameters p1) {
    return delegateFactory.get(p0, p1);
  }

  public static Provider<SessioniseWorker_AssistedFactory> create(
      SessioniseWorker_Factory delegateFactory) {
    return InstanceFactory.create(new SessioniseWorker_AssistedFactory_Impl(delegateFactory));
  }

  public static dagger.internal.Provider<SessioniseWorker_AssistedFactory> createFactoryProvider(
      SessioniseWorker_Factory delegateFactory) {
    return InstanceFactory.create(new SessioniseWorker_AssistedFactory_Impl(delegateFactory));
  }
}
