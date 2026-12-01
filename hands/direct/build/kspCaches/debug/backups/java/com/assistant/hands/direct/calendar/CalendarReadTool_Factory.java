package com.assistant.hands.direct.calendar;

import android.content.Context;
import dagger.internal.DaggerGenerated;
import dagger.internal.Factory;
import dagger.internal.Provider;
import dagger.internal.QualifierMetadata;
import dagger.internal.ScopeMetadata;
import javax.annotation.processing.Generated;

@ScopeMetadata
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
public final class CalendarReadTool_Factory implements Factory<CalendarReadTool> {
  private final Provider<Context> contextProvider;

  private CalendarReadTool_Factory(Provider<Context> contextProvider) {
    this.contextProvider = contextProvider;
  }

  @Override
  public CalendarReadTool get() {
    return newInstance(contextProvider.get());
  }

  public static CalendarReadTool_Factory create(Provider<Context> contextProvider) {
    return new CalendarReadTool_Factory(contextProvider);
  }

  public static CalendarReadTool newInstance(Context context) {
    return new CalendarReadTool(context);
  }
}
