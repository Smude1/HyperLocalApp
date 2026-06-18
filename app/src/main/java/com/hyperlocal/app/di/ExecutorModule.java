package com.hyperlocal.app.di;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import javax.inject.Singleton;

import dagger.Module;
import dagger.Provides;
import dagger.hilt.InstallIn;
import dagger.hilt.components.SingletonComponent;

@Module
@InstallIn(SingletonComponent.class)
public class ExecutorModule {

    /**
     * Shared background pool for repository network calls. Using
     * Call.execute() (blocking) inside repositories keeps that layer simple
     * and synchronous/unit-test-friendly; ViewModels are responsible for
     * offloading onto this executor and posting results back via
     * LiveData.postValue (which is thread-safe).
     */
    @Provides
    @Singleton
    public ExecutorService provideBackgroundExecutor() {
        return Executors.newFixedThreadPool(4);
    }
}
