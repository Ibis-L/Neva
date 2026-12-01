package com.assistant.orchestrator;

import com.assistant.core.model.ModelRouter;
import com.assistant.core.model.Tool;
import dagger.internal.DaggerGenerated;
import dagger.internal.Factory;
import dagger.internal.Provider;
import dagger.internal.QualifierMetadata;
import dagger.internal.ScopeMetadata;
import java.util.Set;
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
public final class Planner_Factory implements Factory<Planner> {
  private final Provider<ModelRouter> routerProvider;

  private final Provider<Set<Tool>> toolsProvider;

  private final Provider<PlanValidator> validatorProvider;

  private Planner_Factory(Provider<ModelRouter> routerProvider, Provider<Set<Tool>> toolsProvider,
      Provider<PlanValidator> validatorProvider) {
    this.routerProvider = routerProvider;
    this.toolsProvider = toolsProvider;
    this.validatorProvider = validatorProvider;
  }

  @Override
  public Planner get() {
    return newInstance(routerProvider.get(), toolsProvider.get(), validatorProvider.get());
  }

  public static Planner_Factory create(Provider<ModelRouter> routerProvider,
      Provider<Set<Tool>> toolsProvider, Provider<PlanValidator> validatorProvider) {
    return new Planner_Factory(routerProvider, toolsProvider, validatorProvider);
  }

  public static Planner newInstance(ModelRouter router, Set<Tool> tools, PlanValidator validator) {
    return new Planner(router, tools, validator);
  }
}
