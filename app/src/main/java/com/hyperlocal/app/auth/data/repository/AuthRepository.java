package com.hyperlocal.app.auth.data.repository;

import com.google.gson.Gson;
import com.hyperlocal.app.auth.data.remote.AuthApi;
import com.hyperlocal.app.auth.data.remote.dto.AuthResponse;
import com.hyperlocal.app.auth.data.remote.dto.LoginRequest;
import com.hyperlocal.app.auth.data.remote.dto.RegisterRequest;
import com.hyperlocal.app.auth.domain.model.User;
import com.hyperlocal.app.auth.domain.model.UserRole;
import com.hyperlocal.app.common.base.Callback;
import com.hyperlocal.app.common.network.ApiErrorBody;
import com.hyperlocal.app.common.network.ApiException;
import com.hyperlocal.app.common.session.SessionManager;

import java.io.IOException;

import javax.inject.Inject;
import javax.inject.Singleton;

import retrofit2.Call;
import retrofit2.Response;

/**
 * Single source of truth for auth operations. ViewModels never call AuthApi
 * directly — they go through this repository, which:
 *   1. Executes the Retrofit call on the calling thread (caller must invoke
 *      from a background executor — see AuthViewModel)
 *   2. Maps success responses into domain models + persists the session
 *   3. Maps failures (HTTP error body, or IOException for no connectivity)
 *      into a single ApiException type the UI layer knows how to handle
 */
@Singleton
public class AuthRepository {

    private final AuthApi authApi;
    private final SessionManager sessionManager;
    private final Gson gson;

    @Inject
    public AuthRepository(AuthApi authApi, SessionManager sessionManager, Gson gson) {
        this.authApi = authApi;
        this.sessionManager = sessionManager;
        this.gson = gson;
    }

    /** Synchronous-style call meant to be invoked from a background thread by the ViewModel. */
    public void login(String email, String password, Callback<User> callback) {
        executeAuthCall(authApi.login(new LoginRequest(email, password)), callback);
    }

    public void register(String name, String email, String phone, String password,
                          UserRole role, Callback<User> callback) {
        RegisterRequest request = new RegisterRequest(name, email, phone, password, role.name());
        executeAuthCall(authApi.register(request), callback);
    }

    public boolean isLoggedIn() {
        return sessionManager.isLoggedIn();
    }

    public UserRole getCachedUserRole() {
        return sessionManager.getUserRole();
    }

    public User getCachedUser() {
        if (!sessionManager.isLoggedIn()) {
            return null;
        }
        return new User(
                sessionManager.getUserId(),
                sessionManager.getUserName(),
                sessionManager.getUserEmail(),
                sessionManager.getUserPhone(),
                sessionManager.getUserRole(),
                sessionManager.getUserProfileImageUrl(),
                sessionManager.getUserRating()
        );
    }

    public void logout() {
        sessionManager.clearSession();
    }

    private void executeAuthCall(Call<AuthResponse> call, Callback<User> callback) {
        try {
            Response<AuthResponse> response = call.execute();

            if (response.isSuccessful() && response.body() != null) {
                AuthResponse body = response.body();
                User user = persistSessionAndMapUser(body);
                callback.onSuccess(user);
            } else {
                callback.onError(parseErrorResponse(response));
            }
        } catch (IOException e) {
            // No connectivity, timeout, DNS failure, etc.
            callback.onError(new ApiException("Couldn't reach the server. Check your connection.", e));
        } catch (Exception e) {
            callback.onError(new ApiException("Something went wrong. Please try again.", e));
        }
    }

    private User persistSessionAndMapUser(AuthResponse body) {
        User user = UserMapper.toDomain(body.getUser());
        sessionManager.saveSession(
                body.getAccessToken(),
                body.getRefreshToken(),
                body.getExpiresInSeconds(),
                user.getId(),
                user.getName(),
                user.getEmail(),
                user.getPhone(),
                user.getRole(),
                user.getProfileImageUrl(),
                user.getRating()
        );
        return user;
    }

    private ApiException parseErrorResponse(Response<AuthResponse> response) {
        int code = response.code();
        try {
            if (response.errorBody() != null) {
                String errorJson = response.errorBody().string();
                ApiErrorBody errorBody = gson.fromJson(errorJson, ApiErrorBody.class);
                if (errorBody != null && errorBody.getMessage() != null) {
                    return new ApiException(errorBody.getMessage(), code, errorBody.getErrorCode());
                }
            }
        } catch (IOException ignored) {
            // Fall through to generic message below.
        }
        return new ApiException(genericMessageForCode(code), code, null);
    }

    private String genericMessageForCode(int code) {
        switch (code) {
            case 401:
                return "Incorrect email or password";
            case 409:
                return "An account with this email already exists";
            case 400:
                return "Please check your details and try again";
            default:
                return "Something went wrong. Please try again.";
        }
    }
}
