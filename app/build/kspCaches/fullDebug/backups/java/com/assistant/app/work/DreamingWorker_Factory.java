package com.assistant.app.work;

import android.content.Context;
import androidx.work.WorkerParameters;
import com.assistant.core.model.EnergyGovernor;
import com.assistant.reports.DailyReportBuilder;
import com.assistant.reports.Sessioniser;
import com.assistant.senses.UsageStatsCollector;
import dagger.internal.DaggerGenerated;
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
public final class DreamingWorker_Factory {
  private final Provider<EnergyGovernor> governorProvider;

  private final Provider<UsageStatsCollector> usageStatsCollectorProvider;

  private final Provider<Sessioniser> sessioniserProvider;

  private final Provider<DailyReportBuilder> reportBuilderProvider;

  private DreamingWorker_Factory(Provider<EnergyGovernor> governorProvider,
      Provider<UsageStatsCollector> usageStatsCollectorProvider,
      Provider<Sessioniser> sessioniserProvider,
      Provider<DailyReportBuilder> reportBuilderProvider) {
    this.governorProvider = governorProvider;
    this.usageStatsCollectorProvider = usageStatsCollectorProvider;
    this.sessioniserProvider = sessioniserProvider;
    this.reportBuilderProvider = reportBuilderProvider;
  }

  public DreamingWorker get(Context context, WorkerParameters params) {
    return newInstance(context, params, governorProvider.get(), usageStatsCollectorProvider.get(), sessioniserProvider.get(), reportBuilderProvider.get());
  }

  public static DreamingWorker_Factory create(Provider<EnergyGovernor> governorProvider,
      Provider<UsageStatsCollector> usageStatsCollectorProvider,
      Provider<Sessioniser> sessioniserProvider,
      Provider<DailyReportBuilder> reportBuilderProvider) {
    return new DreamingWorker_Factory(governorProvider, usageStatsCollectorProvider, sessioniserProvider, reportBuilderProvider);
  }

  public static DreamingWorker newInstance(Context context, WorkerParameters params,
      EnergyGovernor governor, UsageStatsCollector usageStatsCollector, Sessioniser sessioniser,
      DailyReportBuilder reportBuilder) {
    return new DreamingWorker(context, params, governor, usageStatsCollector, sessioniser, reportBuilder);
  }
}
