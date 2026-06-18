package com.hyperlocal.app.auth.data.remote;

import com.hyperlocal.app.auth.data.remote.dto.AuthResponse;
import com.hyperlocal.app.auth.data.remote.dto.LoginRequest;
import com.hyperlocal.app.auth.data.remote.dto.RefreshTokenRequest;
import com.hyperlocal.app.auth.data.remote.dto.RegisterRequest;

import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.POST;

/**
 * Auth endpoints the Android app depends on. This is the contract referenced
 * in the spec (section 8): POST /auth/register, /auth/login, /auth/refresh.
 *
 * Kept as plain Retrofit Call (not suspend/RxJava) since the project is Java
 * — repositories execute these on a background executor and post results
 * back via LiveData/callback.
 */
public interface AuthApi {

    @POST("auth/login")
    Call<AuthResponse> login(@Body LoginRequest request);

    @POST("auth/register")
    Call<AuthResponse> register(@Body RegisterRequest request);

    @POST("auth/refresh")
    Call<AuthResponse> refresh(@Body RefreshTokenRequest request);
}
