package com.assistant.core.data.repo;

import com.assistant.core.data.db.ValueDao;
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
public final class ValueStore_Factory implements Factory<ValueStore> {
  private final Provider<ValueDao> valueDaoProvider;

  private ValueStore_Factory(Provider<ValueDao> valueDaoProvider) {
    this.valueDaoProvider = valueDaoProvider;
  }

  @Override
  public ValueStore get() {
    return newInstance(valueDaoProvider.get());
  }

  public static ValueStore_Factory create(Provider<ValueDao> valueDaoProvider) {
    return new ValueStore_Factory(valueDaoProvider);
  }

  public static ValueStore newInstance(ValueDao valueDao) {
    return new ValueStore(valueDao);
  }
}
