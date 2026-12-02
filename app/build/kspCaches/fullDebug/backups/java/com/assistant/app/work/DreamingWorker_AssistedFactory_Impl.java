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
public final class DreamingWorker_AssistedFactory_Impl implements DreamingWorker_AssistedFactory {
  private final DreamingWorker_Factory delegateFactory;

  DreamingWorker_AssistedFactory_Impl(DreamingWorker_Factory delegateFactory) {
    this.delegateFactory = delegateFactory;
  }

  @Override
  public DreamingWorker create(Context p0, WorkerParameters p1) {
    return delegateFactory.get(p0, p1);
  }

  public static Provider<DreamingWorker_AssistedFactory> create(
      DreamingWorker_Factory delegateFactory) {
    return InstanceFactory.create(new DreamingWorker_AssistedFactory_Impl(delegateFactory));
  }

  public static dagger.internal.Provider<DreamingWorker_AssistedFactory> createFactoryProvider(
      DreamingWorker_Factory delegateFactory) {
    return InstanceFactory.create(new DreamingWorker_AssistedFactory_Impl(delegateFactory));
  }
}
