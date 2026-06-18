package com.hyperlocal.app.di;

import android.content.Context;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.hyperlocal.app.BuildConfig;
import com.hyperlocal.app.auth.data.remote.AuthApi;
import com.hyperlocal.app.common.network.AuthInterceptor;
import com.hyperlocal.app.common.network.TokenAuthenticator;
import com.hyperlocal.app.common.network.mock.MockAuthInterceptor;
import com.hyperlocal.app.common.session.SessionManager;

import java.util.concurrent.TimeUnit;

import javax.inject.Singleton;

import dagger.Module;
import dagger.Provides;
import dagger.hilt.InstallIn;
import dagger.hilt.android.qualifiers.ApplicationContext;
import dagger.hilt.components.SingletonComponent;
import okhttp3.OkHttpClient;
import okhttp3.logging.HttpLoggingInterceptor;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

@Module
@InstallIn(SingletonComponent.class)
public class NetworkModule {

    @Provides
    @Singleton
    public Gson provideGson() {
        return new GsonBuilder().setLenient().create();
    }

    @Provides
    @Singleton
    public SessionManager provideSessionManager(@ApplicationContext Context context) {
        return new SessionManager(context);
    }

    @Provides
    @Singleton
    public HttpLoggingInterceptor provideLoggingInterceptor() {
        HttpLoggingInterceptor logging = new HttpLoggingInterceptor();
        logging.setLevel(BuildConfig.DEBUG
                ? HttpLoggingInterceptor.Level.BODY
                : HttpLoggingInterceptor.Level.NONE);
        return logging;
    }

    @Provides
    @Singleton
    public OkHttpClient provideOkHttpClient(AuthInterceptor authInterceptor,
                                             TokenAuthenticator tokenAuthenticator,
                                             MockAuthInterceptor mockAuthInterceptor,
                                             HttpLoggingInterceptor loggingInterceptor) {
        OkHttpClient.Builder builder = new OkHttpClient.Builder()
                .connectTimeout(15, TimeUnit.SECONDS)
                .readTimeout(15, TimeUnit.SECONDS)
                .writeTimeout(15, TimeUnit.SECONDS);

        if (BuildConfig.USE_MOCK_API) {
            // Mock interceptor goes FIRST so it can short-circuit /auth/*
            // calls before they ever try to hit the network. Once a real
            // backend exists, flip USE_MOCK_API to false in build.gradle —
            // this interceptor is simply skipped, no code path changes.
            builder.addInterceptor(mockAuthInterceptor);
        }

        builder.addInterceptor(authInterceptor)
                .authenticator(tokenAuthenticator)
                .addInterceptor(loggingInterceptor);

        return builder.build();
    }

    @Provides
    @Singleton
    public Retrofit provideRetrofit(OkHttpClient client, Gson gson) {
        return new Retrofit.Builder()
                .baseUrl(BuildConfig.BASE_URL)
                .client(client)
                .addConverterFactory(GsonConverterFactory.create(gson))
                .build();
    }

    @Provides
    @Singleton
    public AuthApi provideAuthApi(Retrofit retrofit) {
        return retrofit.create(AuthApi.class);
    }
}
