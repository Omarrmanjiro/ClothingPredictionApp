package com.emsi.clothing_prediction_app;

import android.app.Application;

/**
 * Application class that serves as the app-level singleton.
 * Initialises the API client eagerly so the OkHttp connection pool
 * is ready before the first network call.
 */
public class App extends Application {

    private static App instance;

    @Override
    public void onCreate() {
        super.onCreate();
        instance = this;
        // Eagerly initialise the Retrofit / OkHttp singleton
        com.emsi.clothing_prediction_app.data.remote.ApiClient.getInstance();

        // OsmDroid Configuration
        org.osmdroid.config.Configuration.getInstance().setUserAgentValue(getPackageName());
    }

    /** Returns the application singleton (safe to call from any thread). */
    public static App getInstance() {
        return instance;
    }
}
