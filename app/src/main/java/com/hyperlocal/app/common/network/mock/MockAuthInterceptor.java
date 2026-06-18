package com.hyperlocal.app.common.network.mock;

import androidx.annotation.NonNull;

import com.google.gson.Gson;
import com.google.gson.JsonObject;
import com.google.gson.JsonSyntaxException;
import com.hyperlocal.app.auth.domain.model.UserRole;

import java.io.IOException;
import java.util.UUID;
import java.util.concurrent.TimeUnit;

import javax.inject.Inject;

import okhttp3.Interceptor;
import okhttp3.MediaType;
import okhttp3.Request;
import okhttp3.RequestBody;
import okhttp3.Response;
import okhttp3.ResponseBody;
import okio.Buffer;

/**
 * Intercepts requests to /auth/* and fabricates responses using MockUserStore,
 * instead of hitting the network at all. This lets every other layer of the
 * app (Repository, ViewModel, UI) be built and tested against a realistic
 * contract before a real backend exists.
 *
 * Toggled by BuildConfig.USE_MOCK_API — flip that flag to false and point
 * BASE_URL at the real backend once it's ready; no other code changes
 * needed since AuthApi/DTOs already match the documented contract.
 *
 * Simulates ~400ms latency so loading states are actually visible/testable
 * during development instead of resolving instantly.
 */
public class MockAuthInterceptor implements Interceptor {

    private static final MediaType JSON = MediaType.get("application/json; charset=utf-8");
    private final Gson gson = new Gson();
    private final MockUserStore store = MockUserStore.getInstance();

    @Inject
    public MockAuthInterceptor() {
    }

    @NonNull
    @Override
    public Response intercept(@NonNull Chain chain) throws IOException {
        Request request = chain.request();
        String path = request.url().encodedPath();

        if (!path.contains("/auth/")) {
            return chain.proceed(request);
        }

        simulateNetworkLatency();

        try {
            if (path.endsWith("/auth/login")) {
                return handleLogin(request);
            } else if (path.endsWith("/auth/register")) {
                return handleRegister(request);
            } else if (path.endsWith("/auth/refresh")) {
                return handleRefresh(request);
            }
        } catch (JsonSyntaxException e) {
            return buildErrorResponse(request, 400, "BAD_REQUEST", "Malformed request body");
        }

        return chain.proceed(request);
    }

    private Response handleLogin(Request request) throws IOException {
        JsonObject body = parseBody(request);
        String email = body.has("email") ? body.get("email").getAsString() : "";
        String password = body.has("password") ? body.get("password").getAsString() : "";

        MockUserStore.StoredUser user = store.findByEmail(email);
        if (user == null || !user.password.equals(password)) {
            return buildErrorResponse(request, 401, "INVALID_CREDENTIALS", "Incorrect email or password");
        }

        return buildAuthSuccessResponse(request, user);
    }

    private Response handleRegister(Request request) throws IOException {
        JsonObject body = parseBody(request);
        String name = getOrEmpty(body, "name");
        String email = getOrEmpty(body, "email");
        String phone = getOrEmpty(body, "phone");
        String password = getOrEmpty(body, "password");
        String roleRaw = getOrEmpty(body, "role");

        if (store.emailExists(email)) {
            return buildErrorResponse(request, 409, "EMAIL_TAKEN", "An account with this email already exists");
        }

        UserRole role;
        try {
            role = UserRole.fromString(roleRaw);
        } catch (IllegalArgumentException e) {
            return buildErrorResponse(request, 400, "INVALID_ROLE", "Role must be CUSTOMER or PROVIDER");
        }

        MockUserStore.StoredUser user = store.createUser(name, email, phone, password, role);
        return buildAuthSuccessResponse(request, user);
    }

    private Response handleRefresh(Request request) throws IOException {
        JsonObject body = parseBody(request);
        String refreshToken = getOrEmpty(body, "refreshToken");

        MockUserStore.StoredUser user = store.findByRefreshToken(refreshToken);
        if (user == null) {
            return buildErrorResponse(request, 401, "INVALID_REFRESH_TOKEN", "Session expired, please log in again");
        }

        // Issue a brand new mock access token (a real backend would re-sign a JWT)
        return buildAuthSuccessResponse(request, user);
    }

    private Response buildAuthSuccessResponse(Request request, MockUserStore.StoredUser user) {
        String accessToken = "mock-access-" + UUID.randomUUID();
        String refreshToken = store.issueRefreshToken(user);

        JsonObject userJson = new JsonObject();
        userJson.addProperty("id", user.id);
        userJson.addProperty("name", user.name);
        userJson.addProperty("email", user.email);
        userJson.addProperty("phone", user.phone);
        userJson.addProperty("role", user.role.name());
        userJson.addProperty("profileImageUrl", user.profileImageUrl);
        userJson.addProperty("rating", user.rating);

        JsonObject responseJson = new JsonObject();
        responseJson.addProperty("accessToken", accessToken);
        responseJson.addProperty("refreshToken", refreshToken);
        responseJson.addProperty("expiresInSeconds", TimeUnit.MINUTES.toSeconds(30));
        responseJson.add("user", userJson);

        return buildJsonResponse(request, 200, responseJson.toString());
    }

    private Response buildErrorResponse(Request request, int code, String errorCode, String message) {
        JsonObject errorJson = new JsonObject();
        errorJson.addProperty("errorCode", errorCode);
        errorJson.addProperty("message", message);
        return buildJsonResponse(request, code, errorJson.toString());
    }

    private Response buildJsonResponse(Request request, int code, String json) {
        ResponseBody responseBody = ResponseBody.create(json, JSON);
        return new Response.Builder()
                .request(request)
                .protocol(okhttp3.Protocol.HTTP_1_1)
                .code(code)
                .message(httpMessageFor(code))
                .body(responseBody)
                .build();
    }

    private String httpMessageFor(int code) {
        if (code == 200) return "OK";
        if (code == 400) return "Bad Request";
        if (code == 401) return "Unauthorized";
        if (code == 409) return "Conflict";
        return "Error";
    }

    private JsonObject parseBody(Request request) throws IOException {
        RequestBody requestBody = request.body();
        if (requestBody == null) {
            return new JsonObject();
        }
        Buffer buffer = new Buffer();
        requestBody.writeTo(buffer);
        String bodyString = buffer.readUtf8();
        return gson.fromJson(bodyString, JsonObject.class);
    }

    private String getOrEmpty(JsonObject obj, String key) {
        return obj.has(key) && !obj.get(key).isJsonNull() ? obj.get(key).getAsString() : "";
    }

    private void simulateNetworkLatency() {
        try {
            Thread.sleep(400);
        } catch (InterruptedException ignored) {
            Thread.currentThread().interrupt();
        }
    }
}
