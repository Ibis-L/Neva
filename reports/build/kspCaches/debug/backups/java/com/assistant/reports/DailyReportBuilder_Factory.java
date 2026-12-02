package com.assistant.reports;

import com.assistant.core.data.db.ActivityDao;
import com.assistant.core.data.db.AuditDao;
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
public final class DailyReportBuilder_Factory implements Factory<DailyReportBuilder> {
  private final Provider<ActivityDao> activityDaoProvider;

  private final Provider<AuditDao> auditDaoProvider;

  private final Provider<ValueDao> valueDaoProvider;

  private DailyReportBuilder_Factory(Provider<ActivityDao> activityDaoProvider,
      Provider<AuditDao> auditDaoProvider, Provider<ValueDao> valueDaoProvider) {
    this.activityDaoProvider = activityDaoProvider;
    this.auditDaoProvider = auditDaoProvider;
    this.valueDaoProvider = valueDaoProvider;
  }

  @Override
  public DailyReportBuilder get() {
    return newInstance(activityDaoProvider.get(), auditDaoProvider.get(), valueDaoProvider.get());
  }

  public static DailyReportBuilder_Factory create(Provider<ActivityDao> activityDaoProvider,
      Provider<AuditDao> auditDaoProvider, Provider<ValueDao> valueDaoProvider) {
    return new DailyReportBuilder_Factory(activityDaoProvider, auditDaoProvider, valueDaoProvider);
  }

  public static DailyReportBuilder newInstance(ActivityDao activityDao, AuditDao auditDao,
      ValueDao valueDao) {
    return new DailyReportBuilder(activityDao, auditDao, valueDao);
  }
}
