package com.assistant.hands.direct.memory;

import com.assistant.core.model.MemoryStore;
import dagger.internal.DaggerGenerated;
import dagger.internal.Factory;
import dagger.internal.Provider;
import dagger.internal.QualifierMetadata;
import dagger.internal.ScopeMetadata;
import javax.annotation.processing.Generated;

@ScopeMetadata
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
public final class MemorySaveTool_Factory implements Factory<MemorySaveTool> {
  private final Provider<MemoryStore> memoryStoreProvider;

  private MemorySaveTool_Factory(Provider<MemoryStore> memoryStoreProvider) {
    this.memoryStoreProvider = memoryStoreProvider;
  }

  @Override
  public MemorySaveTool get() {
    return newInstance(memoryStoreProvider.get());
  }

  public static MemorySaveTool_Factory create(Provider<MemoryStore> memoryStoreProvider) {
    return new MemorySaveTool_Factory(memoryStoreProvider);
  }

  public static MemorySaveTool newInstance(MemoryStore memoryStore) {
    return new MemorySaveTool(memoryStore);
  }
}
