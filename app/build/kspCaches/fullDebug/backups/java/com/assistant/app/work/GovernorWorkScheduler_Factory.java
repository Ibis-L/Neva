package com.assistant.app.work;

import android.content.Context;
import dagger.internal.DaggerGenerated;
import dagger.internal.Factory;
import dagger.internal.Provider;
import dagger.internal.QualifierMetadata;
import dagger.internal.ScopeMetadata;
import javax.annotation.processing.Generated;

@ScopeMetadata("javax.inject.Singleton")
@QualifierMetadata("dagger.hilt.android.qualifiers.ApplicationContext")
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
public final class GovernorWorkScheduler_Factory implements Factory<GovernorWorkScheduler> {
  private final Provider<Context> contextProvider;

  private GovernorWorkScheduler_Factory(Provider<Context> contextProvider) {
    this.contextProvider = contextProvider;
  }

  @Override
  public GovernorWorkScheduler get() {
    return newInstance(contextProvider.get());
  }

  public static GovernorWorkScheduler_Factory create(Provider<Context> contextProvider) {
    return new GovernorWorkScheduler_Factory(contextProvider);
  }

  public static GovernorWorkScheduler newInstance(Context context) {
    return new GovernorWorkScheduler(context);
  }
}
