package com.hyperlocal.app;

import android.app.Application;

import dagger.hilt.android.HiltAndroidApp;

/**
 * @HiltAndroidApp triggers Hilt's code generation and creates the
 * application-level dependency container that all other Hilt entry points
 * (Activities, Fragments, ViewModels) hang off of.
 */
@HiltAndroidApp
public class HyperlocalApplication extends Application {

    @Override
    public void onCreate() {
        super.onCreate();
    }
}
