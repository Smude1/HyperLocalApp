package com.hyperlocal.app.common.network;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.hyperlocal.app.auth.data.remote.AuthApi;
import com.hyperlocal.app.auth.data.remote.dto.AuthResponse;
import com.hyperlocal.app.auth.data.remote.dto.RefreshTokenRequest;
import com.hyperlocal.app.common.session.SessionManager;

import javax.inject.Inject;
import javax.inject.Provider;

import okhttp3.Authenticator;
import okhttp3.Request;
import okhttp3.Response;
import okhttp3.Route;
import retrofit2.Call;

/**
 * OkHttp Authenticator: fires automatically when any request gets a 401.
 * Attempts exactly one synchronous refresh call using the stored refresh
 * token, then retries the original request with the new access token.
 *
 * AuthApi is injected via Provider<AuthApi> (not AuthApi directly) to break
 * a circular dependency: the Retrofit instance that builds AuthApi needs an
 * OkHttpClient, and that OkHttpClient needs this Authenticator. Provider
 * defers the lookup until authenticate() actually runs, by which time the
 * graph is fully constructed.
 *
 * synchronized so that if multiple requests 401 at once, only the first
 * triggers a network refresh call; the rest block briefly then proceed with
 * the token the first call obtained.
 */
public class TokenAuthenticator implements Authenticator {

    private static final int MAX_RETRY_COUNT = 1;

    private final SessionManager sessionManager;
    private final Provider<AuthApi> authApiProvider;

    @Inject
    public TokenAuthenticator(SessionManager sessionManager, Provider<AuthApi> authApiProvider) {
        this.sessionManager = sessionManager;
        this.authApiProvider = authApiProvider;
    }

    @Nullable
    @Override
    public synchronized Request authenticate(@Nullable Route route, @NonNull Response response) {
        if (responseCount(response) > MAX_RETRY_COUNT) {
            // Already retried once and still failing — refresh token itself
            // is likely invalid/expired. Force logout rather than looping.
            sessionManager.clearSession();
            return null;
        }

        String refreshToken = sessionManager.getRefreshToken();
        if (refreshToken == null) {
            return null; // No refresh token to use — let the 401 propagate, caller handles logout.
        }

        // Another thread may have already refreshed while we were waiting
        // for the lock. If the access token used on the failed request
        // differs from what's currently stored, just retry with the
        // current one instead of hitting the network again.
        String tokenUsedOnFailedRequest = stripBearerPrefix(response.request().header("Authorization"));
        String currentAccessToken = sessionManager.getAccessToken();
        if (currentAccessToken != null && !currentAccessToken.equals(tokenUsedOnFailedRequest)) {
            return buildRequestWithToken(response.request(), currentAccessToken);
        }

        try {
            Call<AuthResponse> call = authApiProvider.get().refresh(new RefreshTokenRequest(refreshToken));
            retrofit2.Response<AuthResponse> refreshResponse = call.execute();

            if (!refreshResponse.isSuccessful() || refreshResponse.body() == null) {
                sessionManager.clearSession();
                return null;
            }

            AuthResponse body = refreshResponse.body();
            sessionManager.updateAccessToken(body.getAccessToken(), body.getExpiresInSeconds());

            return buildRequestWithToken(response.request(), body.getAccessToken());

        } catch (Exception e) {
            // Network failure during refresh — don't clear session here;
            // could be a transient connectivity blip rather than an invalid
            // token. Let the original 401 surface so the caller can retry later.
            return null;
        }
    }

    private Request buildRequestWithToken(Request original, String accessToken) {
        return original.newBuilder()
                .header("Authorization", "Bearer " + accessToken)
                .build();
    }

    @Nullable
    private String stripBearerPrefix(@Nullable String header) {
        if (header == null) return null;
        return header.replaceFirst("(?i)^Bearer\\s+", "");
    }

    private int responseCount(Response response) {
        int result = 1;
        Response priorResponse = response.priorResponse();
        while (priorResponse != null) {
            result++;
            priorResponse = priorResponse.priorResponse();
        }
        return result;
    }
}
