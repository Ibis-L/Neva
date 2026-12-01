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
public final class Renderer_Factory implements Factory<Renderer> {
  private final Provider<ModelRouter> routerProvider;

  private Renderer_Factory(Provider<ModelRouter> routerProvider) {
    this.routerProvider = routerProvider;
  }

  @Override
  public Renderer get() {
    return newInstance(routerProvider.get());
  }

  public static Renderer_Factory create(Provider<ModelRouter> routerProvider) {
    return new Renderer_Factory(routerProvider);
  }

  public static Renderer newInstance(ModelRouter router) {
    return new Renderer(router);
  }
}
