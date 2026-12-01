package com.assistant.orchestrator;

import com.assistant.core.data.repo.ValueStore;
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
public final class ArgResolver_Factory implements Factory<ArgResolver> {
  private final Provider<ValueStore> valueStoreProvider;

  private ArgResolver_Factory(Provider<ValueStore> valueStoreProvider) {
    this.valueStoreProvider = valueStoreProvider;
  }

  @Override
  public ArgResolver get() {
    return newInstance(valueStoreProvider.get());
  }

  public static ArgResolver_Factory create(Provider<ValueStore> valueStoreProvider) {
    return new ArgResolver_Factory(valueStoreProvider);
  }

  public static ArgResolver newInstance(ValueStore valueStore) {
    return new ArgResolver(valueStore);
  }
}
