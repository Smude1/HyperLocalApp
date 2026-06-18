package com.hyperlocal.app.common.network;

import androidx.annotation.NonNull;

import com.hyperlocal.app.common.session.SessionManager;

import java.io.IOException;

import javax.inject.Inject;

import okhttp3.Interceptor;
import okhttp3.Request;
import okhttp3.Response;

/**
 * Attaches "Authorization: Bearer <token>" to every request, except the
 * login/register/refresh endpoints themselves (those either don't need a
 * token yet, or are the ones issuing it).
 */
public class AuthInterceptor implements Interceptor {

    private final SessionManager sessionManager;

    @Inject
    public AuthInterceptor(SessionManager sessionManager) {
        this.sessionManager = sessionManager;
    }

    @NonNull
    @Override
    public Response intercept(@NonNull Chain chain) throws IOException {
        Request original = chain.request();

        if (isAuthEndpoint(original)) {
            return chain.proceed(original);
        }

        String accessToken = sessionManager.getAccessToken();
        if (accessToken == null) {
            return chain.proceed(original);
        }

        Request authorized = original.newBuilder()
                .header("Authorization", "Bearer " + accessToken)
                .build();
        return chain.proceed(authorized);
    }

    private boolean isAuthEndpoint(Request request) {
        String path = request.url().encodedPath();
        return path.contains("/auth/login")
                || path.contains("/auth/register")
                || path.contains("/auth/refresh");
    }
}
