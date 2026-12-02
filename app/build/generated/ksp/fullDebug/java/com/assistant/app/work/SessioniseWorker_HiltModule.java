package com.assistant.app.work;

import androidx.hilt.work.WorkerAssistedFactory;
import androidx.work.ListenableWorker;
import dagger.Binds;
import dagger.Module;
import dagger.hilt.InstallIn;
import dagger.hilt.codegen.OriginatingElement;
import dagger.hilt.components.SingletonComponent;
import dagger.multibindings.IntoMap;
import dagger.multibindings.StringKey;
import javax.annotation.processing.Generated;

@Generated("androidx.hilt.AndroidXHiltProcessor")
@Module
@InstallIn(SingletonComponent.class)
@OriginatingElement(
    topLevelClass = SessioniseWorker.class
)
public interface SessioniseWorker_HiltModule {
  @Binds
  @IntoMap
  @StringKey("com.assistant.app.work.SessioniseWorker")
  WorkerAssistedFactory<? extends ListenableWorker> bind(SessioniseWorker_AssistedFactory factory);
}
