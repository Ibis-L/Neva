package com.assistant.orchestrator;

import com.assistant.core.model.ModelRouter;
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
public final class QuarantinedReader_Factory implements Factory<QuarantinedReader> {
  private final Provider<ModelRouter> routerProvider;

  private QuarantinedReader_Factory(Provider<ModelRouter> routerProvider) {
    this.routerProvider = routerProvider;
  }

  @Override
  public QuarantinedReader get() {
    return newInstance(routerProvider.get());
  }

  public static QuarantinedReader_Factory create(Provider<ModelRouter> routerProvider) {
    return new QuarantinedReader_Factory(routerProvider);
  }

  public static QuarantinedReader newInstance(ModelRouter router) {
    return new QuarantinedReader(router);
  }
}
