package com.assistant.core.data.repo;

import com.assistant.core.data.db.MemoryDao;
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
public final class RoomMemoryStore_Factory implements Factory<RoomMemoryStore> {
  private final Provider<MemoryDao> memoryDaoProvider;

  private RoomMemoryStore_Factory(Provider<MemoryDao> memoryDaoProvider) {
    this.memoryDaoProvider = memoryDaoProvider;
  }

  @Override
  public RoomMemoryStore get() {
    return newInstance(memoryDaoProvider.get());
  }

  public static RoomMemoryStore_Factory create(Provider<MemoryDao> memoryDaoProvider) {
    return new RoomMemoryStore_Factory(memoryDaoProvider);
  }

  public static RoomMemoryStore newInstance(MemoryDao memoryDao) {
    return new RoomMemoryStore(memoryDao);
  }
}
