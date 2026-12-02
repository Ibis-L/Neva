package com.assistant.app;

import android.app.Activity;
import android.app.Service;
import android.content.Context;
import android.view.View;
import androidx.fragment.app.Fragment;
import androidx.hilt.work.HiltWorkerFactory;
import androidx.hilt.work.WorkerAssistedFactory;
import androidx.hilt.work.WorkerFactoryModule_ProvideFactoryFactory;
import androidx.lifecycle.SavedStateHandle;
import androidx.lifecycle.ViewModel;
import androidx.work.ListenableWorker;
import androidx.work.WorkerParameters;
import com.assistant.app.ui.AssistantViewModel;
import com.assistant.app.ui.AssistantViewModel_HiltModules;
import com.assistant.app.ui.AssistantViewModel_HiltModules_BindsModule_Binds_LazyMapKey;
import com.assistant.app.ui.AssistantViewModel_HiltModules_KeyModule_Provide_LazyMapKey;
import com.assistant.app.work.DreamingWorker;
import com.assistant.app.work.DreamingWorker_AssistedFactory;
import com.assistant.app.work.GovernorWorkScheduler;
import com.assistant.app.work.ReminderWorker;
import com.assistant.app.work.ReminderWorker_AssistedFactory;
import com.assistant.app.work.SessioniseWorker;
import com.assistant.app.work.SessioniseWorker_AssistedFactory;
import com.assistant.app.work.WorkReminderScheduler;
import com.assistant.brain.cloud.BudgetTracker;
import com.assistant.brain.cloud.CloudModelRouter;
import com.assistant.brain.cloud.CloudNetworkModule_ProvideKtorClientFactory;
import com.assistant.brain.cloud.CloudNetworkModule_ProvideOkHttpClientFactory;
import com.assistant.core.data.audit.AuditAppender;
import com.assistant.core.data.audit.AuditVerifier;
import com.assistant.core.data.db.ActivityDao;
import com.assistant.core.data.db.ApprovalDao;
import com.assistant.core.data.db.AssistantDatabase;
import com.assistant.core.data.db.AuditDao;
import com.assistant.core.data.db.LlmUsageDao;
import com.assistant.core.data.db.MemoryDao;
import com.assistant.core.data.db.ReminderDao;
import com.assistant.core.data.db.StepDao;
import com.assistant.core.data.db.TaskDao;
import com.assistant.core.data.db.ValueDao;
import com.assistant.core.data.di.DataModule_ProvideActivityDaoFactory;
import com.assistant.core.data.di.DataModule_ProvideApprovalDaoFactory;
import com.assistant.core.data.di.DataModule_ProvideAuditDaoFactory;
import com.assistant.core.data.di.DataModule_ProvideDatabaseFactory;
import com.assistant.core.data.di.DataModule_ProvideLlmUsageDaoFactory;
import com.assistant.core.data.di.DataModule_ProvideMemoryDaoFactory;
import com.assistant.core.data.di.DataModule_ProvideReminderDaoFactory;
import com.assistant.core.data.di.DataModule_ProvideStepDaoFactory;
import com.assistant.core.data.di.DataModule_ProvideTaskDaoFactory;
import com.assistant.core.data.di.DataModule_ProvideValueDaoFactory;
import com.assistant.core.data.repo.RoomMemoryStore;
import com.assistant.core.data.repo.ValueStore;
import com.assistant.core.model.Tool;
import com.assistant.core.security.AuditSigner;
import com.assistant.core.security.KeystoreKeyManager;
import com.assistant.core.security.KillSwitch;
import com.assistant.core.security.TaskRegistry;
import com.assistant.core.security.TinkVault;
import com.assistant.governor.AndroidDeviceTelemetry;
import com.assistant.governor.EnergyGovernorImpl;
import com.assistant.hands.direct.calendar.CalendarReadTool;
import com.assistant.hands.direct.di.HandsProvidesModule_ProvideClockFactory;
import com.assistant.hands.direct.memory.MemorySaveTool;
import com.assistant.hands.direct.memory.MemorySearchTool;
import com.assistant.hands.direct.reminder.ReminderCreateTool;
import com.assistant.hands.direct.time.TimeNowTool;
import com.assistant.hands.direct.web.WebFetchTool;
import com.assistant.orchestrator.ApprovalService;
import com.assistant.orchestrator.ArgResolver;
import com.assistant.orchestrator.OrchestratorEngine;
import com.assistant.orchestrator.PlanValidator;
import com.assistant.orchestrator.Planner;
import com.assistant.orchestrator.PolicyGate;
import com.assistant.orchestrator.QuarantinedReader;
import com.assistant.orchestrator.Renderer;
import com.assistant.orchestrator.TaskRecoveryManager;
import com.assistant.reports.DailyReportBuilder;
import com.assistant.reports.Sessioniser;
import com.assistant.senses.AssistantNotificationListener;
import com.assistant.senses.AssistantNotificationListener_MembersInjector;
import com.assistant.senses.SensorEventBus;
import com.assistant.senses.UsageStatsCollector;
import com.google.errorprone.annotations.CanIgnoreReturnValue;
import dagger.hilt.android.ActivityRetainedLifecycle;
import dagger.hilt.android.ViewModelLifecycle;
import dagger.hilt.android.internal.builders.ActivityComponentBuilder;
import dagger.hilt.android.internal.builders.ActivityRetainedComponentBuilder;
import dagger.hilt.android.internal.builders.FragmentComponentBuilder;
import dagger.hilt.android.internal.builders.ServiceComponentBuilder;
import dagger.hilt.android.internal.builders.ViewComponentBuilder;
import dagger.hilt.android.internal.builders.ViewModelComponentBuilder;
import dagger.hilt.android.internal.builders.ViewWithFragmentComponentBuilder;
import dagger.hilt.android.internal.lifecycle.DefaultViewModelFactories;
import dagger.hilt.android.internal.lifecycle.DefaultViewModelFactories_InternalFactoryFactory_Factory;
import dagger.hilt.android.internal.managers.ActivityRetainedComponentManager_LifecycleModule_ProvideActivityRetainedLifecycleFactory;
import dagger.hilt.android.internal.managers.SavedStateHandleHolder;
import dagger.hilt.android.internal.modules.ApplicationContextModule;
import dagger.hilt.android.internal.modules.ApplicationContextModule_ProvideContextFactory;
import dagger.internal.DaggerGenerated;
import dagger.internal.DoubleCheck;
import dagger.internal.LazyClassKeyMap;
import dagger.internal.MapBuilder;
import dagger.internal.Preconditions;
import dagger.internal.Provider;
import dagger.internal.SetBuilder;
import dagger.internal.SingleCheck;
import io.ktor.client.HttpClient;
import java.time.Clock;
import java.util.Collections;
import java.util.Map;
import java.util.Set;
import javax.annotation.processing.Generated;
import okhttp3.OkHttpClient;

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
public final class DaggerAssistantApplication_HiltComponents_SingletonC {
  private DaggerAssistantApplication_HiltComponents_SingletonC() {
  }

  public static Builder builder() {
    return new Builder();
  }

  public static final class Builder {
    private ApplicationContextModule applicationContextModule;

    private Builder() {
    }

    public Builder applicationContextModule(ApplicationContextModule applicationContextModule) {
      this.applicationContextModule = Preconditions.checkNotNull(applicationContextModule);
      return this;
    }

    public AssistantApplication_HiltComponents.SingletonC build() {
      Preconditions.checkBuilderRequirement(applicationContextModule, ApplicationContextModule.class);
      return new SingletonCImpl(applicationContextModule);
    }
  }

  private static final class ActivityRetainedCBuilder implements AssistantApplication_HiltComponents.ActivityRetainedC.Builder {
    private final SingletonCImpl singletonCImpl;

    private SavedStateHandleHolder savedStateHandleHolder;

    private ActivityRetainedCBuilder(SingletonCImpl singletonCImpl) {
      this.singletonCImpl = singletonCImpl;
    }

    @Override
    public ActivityRetainedCBuilder savedStateHandleHolder(
        SavedStateHandleHolder savedStateHandleHolder) {
      this.savedStateHandleHolder = Preconditions.checkNotNull(savedStateHandleHolder);
      return this;
    }

    @Override
    public AssistantApplication_HiltComponents.ActivityRetainedC build() {
      Preconditions.checkBuilderRequirement(savedStateHandleHolder, SavedStateHandleHolder.class);
      return new ActivityRetainedCImpl(singletonCImpl, savedStateHandleHolder);
    }
  }

  private static final class ActivityCBuilder implements AssistantApplication_HiltComponents.ActivityC.Builder {
    private final SingletonCImpl singletonCImpl;

    private final ActivityRetainedCImpl activityRetainedCImpl;

    private Activity activity;

    private ActivityCBuilder(SingletonCImpl singletonCImpl,
        ActivityRetainedCImpl activityRetainedCImpl) {
      this.singletonCImpl = singletonCImpl;
      this.activityRetainedCImpl = activityRetainedCImpl;
    }

    @Override
    public ActivityCBuilder activity(Activity activity) {
      this.activity = Preconditions.checkNotNull(activity);
      return this;
    }

    @Override
    public AssistantApplication_HiltComponents.ActivityC build() {
      Preconditions.checkBuilderRequirement(activity, Activity.class);
      return new ActivityCImpl(singletonCImpl, activityRetainedCImpl, activity);
    }
  }

  private static final class FragmentCBuilder implements AssistantApplication_HiltComponents.FragmentC.Builder {
    private final SingletonCImpl singletonCImpl;

    private final ActivityRetainedCImpl activityRetainedCImpl;

    private final ActivityCImpl activityCImpl;

    private Fragment fragment;

    private FragmentCBuilder(SingletonCImpl singletonCImpl,
        ActivityRetainedCImpl activityRetainedCImpl, ActivityCImpl activityCImpl) {
      this.singletonCImpl = singletonCImpl;
      this.activityRetainedCImpl = activityRetainedCImpl;
      this.activityCImpl = activityCImpl;
    }

    @Override
    public FragmentCBuilder fragment(Fragment fragment) {
      this.fragment = Preconditions.checkNotNull(fragment);
      return this;
    }

    @Override
    public AssistantApplication_HiltComponents.FragmentC build() {
      Preconditions.checkBuilderRequirement(fragment, Fragment.class);
      return new FragmentCImpl(singletonCImpl, activityRetainedCImpl, activityCImpl, fragment);
    }
  }

  private static final class ViewWithFragmentCBuilder implements AssistantApplication_HiltComponents.ViewWithFragmentC.Builder {
    private final SingletonCImpl singletonCImpl;

    private final ActivityRetainedCImpl activityRetainedCImpl;

    private final ActivityCImpl activityCImpl;

    private final FragmentCImpl fragmentCImpl;

    private View view;

    private ViewWithFragmentCBuilder(SingletonCImpl singletonCImpl,
        ActivityRetainedCImpl activityRetainedCImpl, ActivityCImpl activityCImpl,
        FragmentCImpl fragmentCImpl) {
      this.singletonCImpl = singletonCImpl;
      this.activityRetainedCImpl = activityRetainedCImpl;
      this.activityCImpl = activityCImpl;
      this.fragmentCImpl = fragmentCImpl;
    }

    @Override
    public ViewWithFragmentCBuilder view(View view) {
      this.view = Preconditions.checkNotNull(view);
      return this;
    }

    @Override
    public AssistantApplication_HiltComponents.ViewWithFragmentC build() {
      Preconditions.checkBuilderRequirement(view, View.class);
      return new ViewWithFragmentCImpl(singletonCImpl, activityRetainedCImpl, activityCImpl, fragmentCImpl, view);
    }
  }

  private static final class ViewCBuilder implements AssistantApplication_HiltComponents.ViewC.Builder {
    private final SingletonCImpl singletonCImpl;

    private final ActivityRetainedCImpl activityRetainedCImpl;

    private final ActivityCImpl activityCImpl;

    private View view;

    private ViewCBuilder(SingletonCImpl singletonCImpl, ActivityRetainedCImpl activityRetainedCImpl,
        ActivityCImpl activityCImpl) {
      this.singletonCImpl = singletonCImpl;
      this.activityRetainedCImpl = activityRetainedCImpl;
      this.activityCImpl = activityCImpl;
    }

    @Override
    public ViewCBuilder view(View view) {
      this.view = Preconditions.checkNotNull(view);
      return this;
    }

    @Override
    public AssistantApplication_HiltComponents.ViewC build() {
      Preconditions.checkBuilderRequirement(view, View.class);
      return new ViewCImpl(singletonCImpl, activityRetainedCImpl, activityCImpl, view);
    }
  }

  private static final class ViewModelCBuilder implements AssistantApplication_HiltComponents.ViewModelC.Builder {
    private final SingletonCImpl singletonCImpl;

    private final ActivityRetainedCImpl activityRetainedCImpl;

    private SavedStateHandle savedStateHandle;

    private ViewModelLifecycle viewModelLifecycle;

    private ViewModelCBuilder(SingletonCImpl singletonCImpl,
        ActivityRetainedCImpl activityRetainedCImpl) {
      this.singletonCImpl = singletonCImpl;
      this.activityRetainedCImpl = activityRetainedCImpl;
    }

    @Override
    public ViewModelCBuilder savedStateHandle(SavedStateHandle handle) {
      this.savedStateHandle = Preconditions.checkNotNull(handle);
      return this;
    }

    @Override
    public ViewModelCBuilder viewModelLifecycle(ViewModelLifecycle viewModelLifecycle) {
      this.viewModelLifecycle = Preconditions.checkNotNull(viewModelLifecycle);
      return this;
    }

    @Override
    public AssistantApplication_HiltComponents.ViewModelC build() {
      Preconditions.checkBuilderRequirement(savedStateHandle, SavedStateHandle.class);
      Preconditions.checkBuilderRequirement(viewModelLifecycle, ViewModelLifecycle.class);
      return new ViewModelCImpl(singletonCImpl, activityRetainedCImpl, savedStateHandle, viewModelLifecycle);
    }
  }

  private static final class ServiceCBuilder implements AssistantApplication_HiltComponents.ServiceC.Builder {
    private final SingletonCImpl singletonCImpl;

    private Service service;

    private ServiceCBuilder(SingletonCImpl singletonCImpl) {
      this.singletonCImpl = singletonCImpl;
    }

    @Override
    public ServiceCBuilder service(Service service) {
      this.service = Preconditions.checkNotNull(service);
      return this;
    }

    @Override
    public AssistantApplication_HiltComponents.ServiceC build() {
      Preconditions.checkBuilderRequirement(service, Service.class);
      return new ServiceCImpl(singletonCImpl, service);
    }
  }

  private static final class ViewWithFragmentCImpl extends AssistantApplication_HiltComponents.ViewWithFragmentC {
    private final SingletonCImpl singletonCImpl;

    private final ActivityRetainedCImpl activityRetainedCImpl;

    private final ActivityCImpl activityCImpl;

    private final FragmentCImpl fragmentCImpl;

    private final ViewWithFragmentCImpl viewWithFragmentCImpl = this;

    ViewWithFragmentCImpl(SingletonCImpl singletonCImpl,
        ActivityRetainedCImpl activityRetainedCImpl, ActivityCImpl activityCImpl,
        FragmentCImpl fragmentCImpl, View viewParam) {
      this.singletonCImpl = singletonCImpl;
      this.activityRetainedCImpl = activityRetainedCImpl;
      this.activityCImpl = activityCImpl;
      this.fragmentCImpl = fragmentCImpl;


    }
  }

  private static final class FragmentCImpl extends AssistantApplication_HiltComponents.FragmentC {
    private final SingletonCImpl singletonCImpl;

    private final ActivityRetainedCImpl activityRetainedCImpl;

    private final ActivityCImpl activityCImpl;

    private final FragmentCImpl fragmentCImpl = this;

    FragmentCImpl(SingletonCImpl singletonCImpl, ActivityRetainedCImpl activityRetainedCImpl,
        ActivityCImpl activityCImpl, Fragment fragmentParam) {
      this.singletonCImpl = singletonCImpl;
      this.activityRetainedCImpl = activityRetainedCImpl;
      this.activityCImpl = activityCImpl;


    }

    @Override
    public DefaultViewModelFactories.InternalFactoryFactory getHiltInternalFactoryFactory() {
      return activityCImpl.getHiltInternalFactoryFactory();
    }

    @Override
    public ViewWithFragmentComponentBuilder viewWithFragmentComponentBuilder() {
      return new ViewWithFragmentCBuilder(singletonCImpl, activityRetainedCImpl, activityCImpl, fragmentCImpl);
    }
  }

  private static final class ViewCImpl extends AssistantApplication_HiltComponents.ViewC {
    private final SingletonCImpl singletonCImpl;

    private final ActivityRetainedCImpl activityRetainedCImpl;

    private final ActivityCImpl activityCImpl;

    private final ViewCImpl viewCImpl = this;

    ViewCImpl(SingletonCImpl singletonCImpl, ActivityRetainedCImpl activityRetainedCImpl,
        ActivityCImpl activityCImpl, View viewParam) {
      this.singletonCImpl = singletonCImpl;
      this.activityRetainedCImpl = activityRetainedCImpl;
      this.activityCImpl = activityCImpl;


    }
  }

  private static final class ActivityCImpl extends AssistantApplication_HiltComponents.ActivityC {
    private final SingletonCImpl singletonCImpl;

    private final ActivityRetainedCImpl activityRetainedCImpl;

    private final ActivityCImpl activityCImpl = this;

    ActivityCImpl(SingletonCImpl singletonCImpl, ActivityRetainedCImpl activityRetainedCImpl,
        Activity activityParam) {
      this.singletonCImpl = singletonCImpl;
      this.activityRetainedCImpl = activityRetainedCImpl;


    }

    @Override
    public void injectMainActivity(MainActivity arg0) {
    }

    @Override
    public DefaultViewModelFactories.InternalFactoryFactory getHiltInternalFactoryFactory() {
      return DefaultViewModelFactories_InternalFactoryFactory_Factory.newInstance(getViewModelKeys(), new ViewModelCBuilder(singletonCImpl, activityRetainedCImpl));
    }

    @Override
    public Map<Class<?>, Boolean> getViewModelKeys() {
      return LazyClassKeyMap.<Boolean>of(Collections.<String, Boolean>singletonMap(AssistantViewModel_HiltModules_KeyModule_Provide_LazyMapKey.lazyClassKeyName, AssistantViewModel_HiltModules.KeyModule.provide()));
    }

    @Override
    public ViewModelComponentBuilder getViewModelComponentBuilder() {
      return new ViewModelCBuilder(singletonCImpl, activityRetainedCImpl);
    }

    @Override
    public FragmentComponentBuilder fragmentComponentBuilder() {
      return new FragmentCBuilder(singletonCImpl, activityRetainedCImpl, activityCImpl);
    }

    @Override
    public ViewComponentBuilder viewComponentBuilder() {
      return new ViewCBuilder(singletonCImpl, activityRetainedCImpl, activityCImpl);
    }
  }

  private static final class ViewModelCImpl extends AssistantApplication_HiltComponents.ViewModelC {
    private final SingletonCImpl singletonCImpl;

    private final ActivityRetainedCImpl activityRetainedCImpl;

    private final ViewModelCImpl viewModelCImpl = this;

    Provider<AssistantViewModel> assistantViewModelProvider;

    ViewModelCImpl(SingletonCImpl singletonCImpl, ActivityRetainedCImpl activityRetainedCImpl,
        SavedStateHandle savedStateHandleParam, ViewModelLifecycle viewModelLifecycleParam) {
      this.singletonCImpl = singletonCImpl;
      this.activityRetainedCImpl = activityRetainedCImpl;

      initialize(savedStateHandleParam, viewModelLifecycleParam);

    }

    @SuppressWarnings("unchecked")
    private void initialize(final SavedStateHandle savedStateHandleParam,
        final ViewModelLifecycle viewModelLifecycleParam) {
      this.assistantViewModelProvider = new SwitchingProvider<>(singletonCImpl, activityRetainedCImpl, viewModelCImpl, 0);
    }

    @Override
    public Map<Class<?>, javax.inject.Provider<ViewModel>> getHiltViewModelMap() {
      return LazyClassKeyMap.<javax.inject.Provider<ViewModel>>of(Collections.<String, javax.inject.Provider<ViewModel>>singletonMap(AssistantViewModel_HiltModules_BindsModule_Binds_LazyMapKey.lazyClassKeyName, ((Provider) (assistantViewModelProvider))));
    }

    @Override
    public Map<Class<?>, Object> getHiltViewModelAssistedMap() {
      return Collections.<Class<?>, Object>emptyMap();
    }

    private static final class SwitchingProvider<T> implements Provider<T> {
      private final SingletonCImpl singletonCImpl;

      private final ActivityRetainedCImpl activityRetainedCImpl;

      private final ViewModelCImpl viewModelCImpl;

      private final int id;

      SwitchingProvider(SingletonCImpl singletonCImpl, ActivityRetainedCImpl activityRetainedCImpl,
          ViewModelCImpl viewModelCImpl, int id) {
        this.singletonCImpl = singletonCImpl;
        this.activityRetainedCImpl = activityRetainedCImpl;
        this.viewModelCImpl = viewModelCImpl;
        this.id = id;
      }

      @Override
      @SuppressWarnings("unchecked")
      public T get() {
        switch (id) {
          case 0: // com.assistant.app.ui.AssistantViewModel
          return (T) new AssistantViewModel(ApplicationContextModule_ProvideContextFactory.provideContext(singletonCImpl.applicationContextModule), singletonCImpl.orchestratorEngineProvider.get(), singletonCImpl.approvalServiceProvider.get(), singletonCImpl.taskDao(), singletonCImpl.stepDao(), singletonCImpl.approvalDao(), singletonCImpl.auditDao(), singletonCImpl.auditVerifierProvider.get(), singletonCImpl.killSwitchProvider.get(), singletonCImpl.tinkVaultProvider.get(), singletonCImpl.energyGovernorImplProvider.get(), singletonCImpl.usageStatsCollectorProvider.get(), singletonCImpl.sessioniserProvider.get(), singletonCImpl.dailyReportBuilderProvider.get());

          default: throw new AssertionError(id);
        }
      }
    }
  }

  private static final class ActivityRetainedCImpl extends AssistantApplication_HiltComponents.ActivityRetainedC {
    private final SingletonCImpl singletonCImpl;

    private final ActivityRetainedCImpl activityRetainedCImpl = this;

    Provider<ActivityRetainedLifecycle> provideActivityRetainedLifecycleProvider;

    ActivityRetainedCImpl(SingletonCImpl singletonCImpl,
        SavedStateHandleHolder savedStateHandleHolderParam) {
      this.singletonCImpl = singletonCImpl;

      initialize(savedStateHandleHolderParam);

    }

    @SuppressWarnings("unchecked")
    private void initialize(final SavedStateHandleHolder savedStateHandleHolderParam) {
      this.provideActivityRetainedLifecycleProvider = DoubleCheck.provider(new SwitchingProvider<ActivityRetainedLifecycle>(singletonCImpl, activityRetainedCImpl, 0));
    }

    @Override
    public ActivityComponentBuilder activityComponentBuilder() {
      return new ActivityCBuilder(singletonCImpl, activityRetainedCImpl);
    }

    @Override
    public ActivityRetainedLifecycle getActivityRetainedLifecycle() {
      return provideActivityRetainedLifecycleProvider.get();
    }

    private static final class SwitchingProvider<T> implements Provider<T> {
      private final SingletonCImpl singletonCImpl;

      private final ActivityRetainedCImpl activityRetainedCImpl;

      private final int id;

      SwitchingProvider(SingletonCImpl singletonCImpl, ActivityRetainedCImpl activityRetainedCImpl,
          int id) {
        this.singletonCImpl = singletonCImpl;
        this.activityRetainedCImpl = activityRetainedCImpl;
        this.id = id;
      }

      @Override
      @SuppressWarnings("unchecked")
      public T get() {
        switch (id) {
          case 0: // dagger.hilt.android.ActivityRetainedLifecycle
          return (T) ActivityRetainedComponentManager_LifecycleModule_ProvideActivityRetainedLifecycleFactory.provideActivityRetainedLifecycle();

          default: throw new AssertionError(id);
        }
      }
    }
  }

  private static final class ServiceCImpl extends AssistantApplication_HiltComponents.ServiceC {
    private final SingletonCImpl singletonCImpl;

    private final ServiceCImpl serviceCImpl = this;

    ServiceCImpl(SingletonCImpl singletonCImpl, Service serviceParam) {
      this.singletonCImpl = singletonCImpl;


    }

    @Override
    public void injectAssistantNotificationListener(AssistantNotificationListener arg0) {
      injectAssistantNotificationListener2(arg0);
    }

    @CanIgnoreReturnValue
    private AssistantNotificationListener injectAssistantNotificationListener2(
        AssistantNotificationListener instance) {
      AssistantNotificationListener_MembersInjector.injectEventBus(instance, singletonCImpl.sensorEventBusProvider.get());
      AssistantNotificationListener_MembersInjector.injectKillSwitch(instance, singletonCImpl.killSwitchProvider.get());
      return instance;
    }
  }

  private static final class SingletonCImpl extends AssistantApplication_HiltComponents.SingletonC {
    private final ApplicationContextModule applicationContextModule;

    private final SingletonCImpl singletonCImpl = this;

    Provider<AndroidDeviceTelemetry> androidDeviceTelemetryProvider;

    Provider<TaskRegistry> taskRegistryProvider;

    Provider<KillSwitch> killSwitchProvider;

    Provider<EnergyGovernorImpl> energyGovernorImplProvider;

    Provider<KeystoreKeyManager> keystoreKeyManagerProvider;

    Provider<AssistantDatabase> provideDatabaseProvider;

    Provider<SensorEventBus> sensorEventBusProvider;

    Provider<UsageStatsCollector> usageStatsCollectorProvider;

    Provider<Sessioniser> sessioniserProvider;

    Provider<DailyReportBuilder> dailyReportBuilderProvider;

    Provider<DreamingWorker_AssistedFactory> dreamingWorker_AssistedFactoryProvider;

    Provider<ReminderWorker_AssistedFactory> reminderWorker_AssistedFactoryProvider;

    Provider<SessioniseWorker_AssistedFactory> sessioniseWorker_AssistedFactoryProvider;

    Provider<AuditSigner> auditSignerProvider;

    Provider<AuditAppender> auditAppenderProvider;

    Provider<OkHttpClient> provideOkHttpClientProvider;

    Provider<HttpClient> provideKtorClientProvider;

    Provider<TinkVault> tinkVaultProvider;

    Provider<BudgetTracker> budgetTrackerProvider;

    Provider<CloudModelRouter> cloudModelRouterProvider;

    Provider<Clock> provideClockProvider;

    Provider<RoomMemoryStore> roomMemoryStoreProvider;

    Provider<WorkReminderScheduler> workReminderSchedulerProvider;

    Provider<PlanValidator> planValidatorProvider;

    Provider<Planner> plannerProvider;

    Provider<ValueStore> valueStoreProvider;

    Provider<ArgResolver> argResolverProvider;

    Provider<PolicyGate> policyGateProvider;

    Provider<ApprovalService> approvalServiceProvider;

    Provider<QuarantinedReader> quarantinedReaderProvider;

    Provider<Renderer> rendererProvider;

    Provider<OrchestratorEngine> orchestratorEngineProvider;

    Provider<TaskRecoveryManager> taskRecoveryManagerProvider;

    Provider<GovernorWorkScheduler> governorWorkSchedulerProvider;

    Provider<AuditVerifier> auditVerifierProvider;

    SingletonCImpl(ApplicationContextModule applicationContextModuleParam) {
      this.applicationContextModule = applicationContextModuleParam;
      initialize(applicationContextModuleParam);
      initialize2(applicationContextModuleParam);

    }

    ActivityDao activityDao() {
      return DataModule_ProvideActivityDaoFactory.provideActivityDao(provideDatabaseProvider.get());
    }

    AuditDao auditDao() {
      return DataModule_ProvideAuditDaoFactory.provideAuditDao(provideDatabaseProvider.get());
    }

    ValueDao valueDao() {
      return DataModule_ProvideValueDaoFactory.provideValueDao(provideDatabaseProvider.get());
    }

    ReminderDao reminderDao() {
      return DataModule_ProvideReminderDaoFactory.provideReminderDao(provideDatabaseProvider.get());
    }

    Map mapOfStringAndProviderOfWorkerAssistedFactoryOfBuilder() {
      MapBuilder mapBuilder = MapBuilder.<String, javax.inject.Provider<WorkerAssistedFactory<? extends ListenableWorker>>>newMapBuilder(3);
      mapBuilder.put("com.assistant.app.work.DreamingWorker", ((Provider) (dreamingWorker_AssistedFactoryProvider)));
      mapBuilder.put("com.assistant.app.work.ReminderWorker", ((Provider) (reminderWorker_AssistedFactoryProvider)));
      mapBuilder.put("com.assistant.app.work.SessioniseWorker", ((Provider) (sessioniseWorker_AssistedFactoryProvider)));
      return mapBuilder.build();
    }

    Map<String, javax.inject.Provider<WorkerAssistedFactory<? extends ListenableWorker>>> mapOfStringAndProviderOfWorkerAssistedFactoryOf(
        ) {
      return mapOfStringAndProviderOfWorkerAssistedFactoryOfBuilder();
    }

    HiltWorkerFactory hiltWorkerFactory() {
      return WorkerFactoryModule_ProvideFactoryFactory.provideFactory(mapOfStringAndProviderOfWorkerAssistedFactoryOf());
    }

    TaskDao taskDao() {
      return DataModule_ProvideTaskDaoFactory.provideTaskDao(provideDatabaseProvider.get());
    }

    StepDao stepDao() {
      return DataModule_ProvideStepDaoFactory.provideStepDao(provideDatabaseProvider.get());
    }

    ApprovalDao approvalDao() {
      return DataModule_ProvideApprovalDaoFactory.provideApprovalDao(provideDatabaseProvider.get());
    }

    LlmUsageDao llmUsageDao() {
      return DataModule_ProvideLlmUsageDaoFactory.provideLlmUsageDao(provideDatabaseProvider.get());
    }

    TimeNowTool timeNowTool() {
      return new TimeNowTool(provideClockProvider.get());
    }

    CalendarReadTool calendarReadTool() {
      return new CalendarReadTool(ApplicationContextModule_ProvideContextFactory.provideContext(applicationContextModule));
    }

    WebFetchTool webFetchTool() {
      return new WebFetchTool(provideOkHttpClientProvider.get());
    }

    MemoryDao memoryDao() {
      return DataModule_ProvideMemoryDaoFactory.provideMemoryDao(provideDatabaseProvider.get());
    }

    MemorySaveTool memorySaveTool() {
      return new MemorySaveTool(roomMemoryStoreProvider.get());
    }

    MemorySearchTool memorySearchTool() {
      return new MemorySearchTool(roomMemoryStoreProvider.get());
    }

    ReminderCreateTool reminderCreateTool() {
      return new ReminderCreateTool(reminderDao(), workReminderSchedulerProvider.get());
    }

    Set setOfToolBuilder() {
      SetBuilder setBuilder = SetBuilder.<Tool>newSetBuilder(6);
      setBuilder.add(timeNowTool());
      setBuilder.add(calendarReadTool());
      setBuilder.add(webFetchTool());
      setBuilder.add(memorySaveTool());
      setBuilder.add(memorySearchTool());
      setBuilder.add(reminderCreateTool());
      return setBuilder.build();
    }

    Set<Tool> setOfTool() {
      return setOfToolBuilder();
    }

    @SuppressWarnings("unchecked")
    private void initialize(final ApplicationContextModule applicationContextModuleParam) {
      this.androidDeviceTelemetryProvider = DoubleCheck.provider(new SwitchingProvider<AndroidDeviceTelemetry>(singletonCImpl, 2));
      this.taskRegistryProvider = DoubleCheck.provider(new SwitchingProvider<TaskRegistry>(singletonCImpl, 4));
      this.killSwitchProvider = DoubleCheck.provider(new SwitchingProvider<KillSwitch>(singletonCImpl, 3));
      this.energyGovernorImplProvider = DoubleCheck.provider(new SwitchingProvider<EnergyGovernorImpl>(singletonCImpl, 1));
      this.keystoreKeyManagerProvider = DoubleCheck.provider(new SwitchingProvider<KeystoreKeyManager>(singletonCImpl, 7));
      this.provideDatabaseProvider = DoubleCheck.provider(new SwitchingProvider<AssistantDatabase>(singletonCImpl, 6));
      this.sensorEventBusProvider = DoubleCheck.provider(new SwitchingProvider<SensorEventBus>(singletonCImpl, 8));
      this.usageStatsCollectorProvider = DoubleCheck.provider(new SwitchingProvider<UsageStatsCollector>(singletonCImpl, 5));
      this.sessioniserProvider = DoubleCheck.provider(new SwitchingProvider<Sessioniser>(singletonCImpl, 9));
      this.dailyReportBuilderProvider = DoubleCheck.provider(new SwitchingProvider<DailyReportBuilder>(singletonCImpl, 10));
      this.dreamingWorker_AssistedFactoryProvider = SingleCheck.provider(new SwitchingProvider<DreamingWorker_AssistedFactory>(singletonCImpl, 0));
      this.reminderWorker_AssistedFactoryProvider = SingleCheck.provider(new SwitchingProvider<ReminderWorker_AssistedFactory>(singletonCImpl, 11));
      this.sessioniseWorker_AssistedFactoryProvider = SingleCheck.provider(new SwitchingProvider<SessioniseWorker_AssistedFactory>(singletonCImpl, 12));
      this.auditSignerProvider = DoubleCheck.provider(new SwitchingProvider<AuditSigner>(singletonCImpl, 15));
      this.auditAppenderProvider = DoubleCheck.provider(new SwitchingProvider<AuditAppender>(singletonCImpl, 14));
      this.provideOkHttpClientProvider = DoubleCheck.provider(new SwitchingProvider<OkHttpClient>(singletonCImpl, 20));
      this.provideKtorClientProvider = DoubleCheck.provider(new SwitchingProvider<HttpClient>(singletonCImpl, 19));
      this.tinkVaultProvider = DoubleCheck.provider(new SwitchingProvider<TinkVault>(singletonCImpl, 21));
      this.budgetTrackerProvider = DoubleCheck.provider(new SwitchingProvider<BudgetTracker>(singletonCImpl, 22));
      this.cloudModelRouterProvider = DoubleCheck.provider(new SwitchingProvider<CloudModelRouter>(singletonCImpl, 18));
      this.provideClockProvider = DoubleCheck.provider(new SwitchingProvider<Clock>(singletonCImpl, 23));
      this.roomMemoryStoreProvider = DoubleCheck.provider(new SwitchingProvider<RoomMemoryStore>(singletonCImpl, 24));
      this.workReminderSchedulerProvider = DoubleCheck.provider(new SwitchingProvider<WorkReminderScheduler>(singletonCImpl, 25));
      this.planValidatorProvider = DoubleCheck.provider(new SwitchingProvider<PlanValidator>(singletonCImpl, 26));
      this.plannerProvider = DoubleCheck.provider(new SwitchingProvider<Planner>(singletonCImpl, 17));
    }

    @SuppressWarnings("unchecked")
    private void initialize2(final ApplicationContextModule applicationContextModuleParam) {
      this.valueStoreProvider = DoubleCheck.provider(new SwitchingProvider<ValueStore>(singletonCImpl, 28));
      this.argResolverProvider = DoubleCheck.provider(new SwitchingProvider<ArgResolver>(singletonCImpl, 27));
      this.policyGateProvider = DoubleCheck.provider(new SwitchingProvider<PolicyGate>(singletonCImpl, 29));
      this.approvalServiceProvider = DoubleCheck.provider(new SwitchingProvider<ApprovalService>(singletonCImpl, 30));
      this.quarantinedReaderProvider = DoubleCheck.provider(new SwitchingProvider<QuarantinedReader>(singletonCImpl, 31));
      this.rendererProvider = DoubleCheck.provider(new SwitchingProvider<Renderer>(singletonCImpl, 32));
      this.orchestratorEngineProvider = DoubleCheck.provider(new SwitchingProvider<OrchestratorEngine>(singletonCImpl, 16));
      this.taskRecoveryManagerProvider = DoubleCheck.provider(new SwitchingProvider<TaskRecoveryManager>(singletonCImpl, 13));
      this.governorWorkSchedulerProvider = DoubleCheck.provider(new SwitchingProvider<GovernorWorkScheduler>(singletonCImpl, 33));
      this.auditVerifierProvider = DoubleCheck.provider(new SwitchingProvider<AuditVerifier>(singletonCImpl, 34));
    }

    @Override
    public void injectAssistantApplication(AssistantApplication assistantApplication) {
      injectAssistantApplication2(assistantApplication);
    }

    @Override
    public Set<Boolean> getDisableFragmentGetContextFix() {
      return Collections.<Boolean>emptySet();
    }

    @Override
    public ActivityRetainedComponentBuilder retainedComponentBuilder() {
      return new ActivityRetainedCBuilder(singletonCImpl);
    }

    @Override
    public ServiceComponentBuilder serviceComponentBuilder() {
      return new ServiceCBuilder(singletonCImpl);
    }

    @CanIgnoreReturnValue
    private AssistantApplication injectAssistantApplication2(AssistantApplication instance) {
      AssistantApplication_MembersInjector.injectWorkerFactory(instance, hiltWorkerFactory());
      AssistantApplication_MembersInjector.injectRecoveryManager(instance, taskRecoveryManagerProvider.get());
      AssistantApplication_MembersInjector.injectGovernorWorkScheduler(instance, governorWorkSchedulerProvider.get());
      return instance;
    }

    private static final class SwitchingProvider<T> implements Provider<T> {
      private final SingletonCImpl singletonCImpl;

      private final int id;

      SwitchingProvider(SingletonCImpl singletonCImpl, int id) {
        this.singletonCImpl = singletonCImpl;
        this.id = id;
      }

      @Override
      @SuppressWarnings("unchecked")
      public T get() {
        switch (id) {
          case 0: // com.assistant.app.work.DreamingWorker_AssistedFactory
          return (T) new DreamingWorker_AssistedFactory() {
            @Override
            public DreamingWorker create(Context context, WorkerParameters params) {
              return new DreamingWorker(context, params, singletonCImpl.energyGovernorImplProvider.get(), singletonCImpl.usageStatsCollectorProvider.get(), singletonCImpl.sessioniserProvider.get(), singletonCImpl.dailyReportBuilderProvider.get());
            }
          };

          case 1: // com.assistant.governor.EnergyGovernorImpl
          return (T) new EnergyGovernorImpl(singletonCImpl.androidDeviceTelemetryProvider.get(), singletonCImpl.killSwitchProvider.get());

          case 2: // com.assistant.governor.AndroidDeviceTelemetry
          return (T) new AndroidDeviceTelemetry(ApplicationContextModule_ProvideContextFactory.provideContext(singletonCImpl.applicationContextModule));

          case 3: // com.assistant.core.security.KillSwitch
          return (T) new KillSwitch(singletonCImpl.taskRegistryProvider.get());

          case 4: // com.assistant.core.security.TaskRegistry
          return (T) new TaskRegistry();

          case 5: // com.assistant.senses.UsageStatsCollector
          return (T) new UsageStatsCollector(ApplicationContextModule_ProvideContextFactory.provideContext(singletonCImpl.applicationContextModule), singletonCImpl.activityDao(), singletonCImpl.sensorEventBusProvider.get());

          case 6: // com.assistant.core.data.db.AssistantDatabase
          return (T) DataModule_ProvideDatabaseFactory.provideDatabase(ApplicationContextModule_ProvideContextFactory.provideContext(singletonCImpl.applicationContextModule), singletonCImpl.keystoreKeyManagerProvider.get());

          case 7: // com.assistant.core.security.KeystoreKeyManager
          return (T) new KeystoreKeyManager(ApplicationContextModule_ProvideContextFactory.provideContext(singletonCImpl.applicationContextModule));

          case 8: // com.assistant.senses.SensorEventBus
          return (T) new SensorEventBus(singletonCImpl.activityDao());

          case 9: // com.assistant.reports.Sessioniser
          return (T) new Sessioniser(singletonCImpl.provideDatabaseProvider.get(), singletonCImpl.activityDao());

          case 10: // com.assistant.reports.DailyReportBuilder
          return (T) new DailyReportBuilder(singletonCImpl.activityDao(), singletonCImpl.auditDao(), singletonCImpl.valueDao());

          case 11: // com.assistant.app.work.ReminderWorker_AssistedFactory
          return (T) new ReminderWorker_AssistedFactory() {
            @Override
            public ReminderWorker create(Context context2, WorkerParameters params2) {
              return new ReminderWorker(context2, params2, singletonCImpl.reminderDao());
            }
          };

          case 12: // com.assistant.app.work.SessioniseWorker_AssistedFactory
          return (T) new SessioniseWorker_AssistedFactory() {
            @Override
            public SessioniseWorker create(Context context3, WorkerParameters params3) {
              return new SessioniseWorker(context3, params3, singletonCImpl.energyGovernorImplProvider.get(), singletonCImpl.usageStatsCollectorProvider.get(), singletonCImpl.sessioniserProvider.get(), singletonCImpl.dailyReportBuilderProvider.get());
            }
          };

          case 13: // com.assistant.orchestrator.TaskRecoveryManager
          return (T) new TaskRecoveryManager(singletonCImpl.taskDao(), singletonCImpl.stepDao(), singletonCImpl.approvalDao(), singletonCImpl.auditAppenderProvider.get(), singletonCImpl.orchestratorEngineProvider.get(), singletonCImpl.setOfTool());

          case 14: // com.assistant.core.data.audit.AuditAppender
          return (T) new AuditAppender(singletonCImpl.auditDao(), singletonCImpl.auditSignerProvider.get());

          case 15: // com.assistant.core.security.AuditSigner
          return (T) new AuditSigner(singletonCImpl.keystoreKeyManagerProvider.get());

          case 16: // com.assistant.orchestrator.OrchestratorEngine
          return (T) new OrchestratorEngine(singletonCImpl.provideDatabaseProvider.get(), singletonCImpl.plannerProvider.get(), singletonCImpl.argResolverProvider.get(), singletonCImpl.policyGateProvider.get(), singletonCImpl.approvalServiceProvider.get(), singletonCImpl.valueStoreProvider.get(), singletonCImpl.auditAppenderProvider.get(), singletonCImpl.quarantinedReaderProvider.get(), singletonCImpl.rendererProvider.get(), singletonCImpl.killSwitchProvider.get(), singletonCImpl.taskRegistryProvider.get(), singletonCImpl.tinkVaultProvider.get(), singletonCImpl.setOfTool());

          case 17: // com.assistant.orchestrator.Planner
          return (T) new Planner(singletonCImpl.cloudModelRouterProvider.get(), singletonCImpl.setOfTool(), singletonCImpl.planValidatorProvider.get());

          case 18: // com.assistant.brain.cloud.CloudModelRouter
          return (T) new CloudModelRouter(singletonCImpl.provideKtorClientProvider.get(), singletonCImpl.tinkVaultProvider.get(), singletonCImpl.killSwitchProvider.get(), singletonCImpl.budgetTrackerProvider.get());

          case 19: // io.ktor.client.HttpClient
          return (T) CloudNetworkModule_ProvideKtorClientFactory.provideKtorClient(singletonCImpl.provideOkHttpClientProvider.get());

          case 20: // okhttp3.OkHttpClient
          return (T) CloudNetworkModule_ProvideOkHttpClientFactory.provideOkHttpClient(singletonCImpl.killSwitchProvider.get());

          case 21: // com.assistant.core.security.TinkVault
          return (T) new TinkVault(ApplicationContextModule_ProvideContextFactory.provideContext(singletonCImpl.applicationContextModule));

          case 22: // com.assistant.brain.cloud.BudgetTracker
          return (T) new BudgetTracker(singletonCImpl.llmUsageDao(), singletonCImpl.tinkVaultProvider.get());

          case 23: // java.time.Clock
          return (T) HandsProvidesModule_ProvideClockFactory.provideClock();

          case 24: // com.assistant.core.data.repo.RoomMemoryStore
          return (T) new RoomMemoryStore(singletonCImpl.memoryDao());

          case 25: // com.assistant.app.work.WorkReminderScheduler
          return (T) new WorkReminderScheduler(ApplicationContextModule_ProvideContextFactory.provideContext(singletonCImpl.applicationContextModule));

          case 26: // com.assistant.orchestrator.PlanValidator
          return (T) new PlanValidator(singletonCImpl.setOfTool());

          case 27: // com.assistant.orchestrator.ArgResolver
          return (T) new ArgResolver(singletonCImpl.valueStoreProvider.get());

          case 28: // com.assistant.core.data.repo.ValueStore
          return (T) new ValueStore(singletonCImpl.valueDao());

          case 29: // com.assistant.orchestrator.PolicyGate
          return (T) new PolicyGate();

          case 30: // com.assistant.orchestrator.ApprovalService
          return (T) new ApprovalService(singletonCImpl.approvalDao(), singletonCImpl.stepDao(), singletonCImpl.taskDao(), singletonCImpl.auditAppenderProvider.get(), singletonCImpl.auditSignerProvider.get());

          case 31: // com.assistant.orchestrator.QuarantinedReader
          return (T) new QuarantinedReader(singletonCImpl.cloudModelRouterProvider.get());

          case 32: // com.assistant.orchestrator.Renderer
          return (T) new Renderer(singletonCImpl.cloudModelRouterProvider.get());

          case 33: // com.assistant.app.work.GovernorWorkScheduler
          return (T) new GovernorWorkScheduler(ApplicationContextModule_ProvideContextFactory.provideContext(singletonCImpl.applicationContextModule));

          case 34: // com.assistant.core.data.audit.AuditVerifier
          return (T) new AuditVerifier(singletonCImpl.auditDao(), singletonCImpl.auditSignerProvider.get());

          default: throw new AssertionError(id);
        }
      }
    }
  }
}
