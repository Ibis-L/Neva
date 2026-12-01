package com.assistant.orchestrator;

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
public final class PlanValidator_Factory implements Factory<PlanValidator> {
  private final Provider<Set<Tool>> toolsProvider;

  private PlanValidator_Factory(Provider<Set<Tool>> toolsProvider) {
    this.toolsProvider = toolsProvider;
  }

  @Override
  public PlanValidator get() {
    return newInstance(toolsProvider.get());
  }

  public static PlanValidator_Factory create(Provider<Set<Tool>> toolsProvider) {
    return new PlanValidator_Factory(toolsProvider);
  }

  public static PlanValidator newInstance(Set<Tool> tools) {
    return new PlanValidator(tools);
  }
}
