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
public final class MemorySearchTool_Factory implements Factory<MemorySearchTool> {
  private final Provider<MemoryStore> memoryStoreProvider;

  private MemorySearchTool_Factory(Provider<MemoryStore> memoryStoreProvider) {
    this.memoryStoreProvider = memoryStoreProvider;
  }

  @Override
  public MemorySearchTool get() {
    return newInstance(memoryStoreProvider.get());
  }

  public static MemorySearchTool_Factory create(Provider<MemoryStore> memoryStoreProvider) {
    return new MemorySearchTool_Factory(memoryStoreProvider);
  }

  public static MemorySearchTool newInstance(MemoryStore memoryStore) {
    return new MemorySearchTool(memoryStore);
  }
}
