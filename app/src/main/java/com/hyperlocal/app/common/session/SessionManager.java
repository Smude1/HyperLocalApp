package com.hyperlocal.app.common.session;

import android.content.Context;
import android.content.SharedPreferences;
import android.util.Log;

import androidx.security.crypto.EncryptedSharedPreferences;
import androidx.security.crypto.MasterKey;

import com.hyperlocal.app.auth.domain.model.UserRole;

import java.io.IOException;
import java.security.GeneralSecurityException;

/**
 * Wraps EncryptedSharedPreferences (backed by Android Keystore) for storing
 * the JWT access token, refresh token, and minimal user/session info.
 *
 * Why EncryptedSharedPreferences over plain SharedPreferences: tokens are
 * sensitive — if the device is rooted or backed up insecurely, plaintext
 * tokens in shared_prefs.xml are trivially readable. This is the approach
 * called out in the spec's auth module description.
 */
public class SessionManager {

    private static final String TAG = "SessionManager";
    private static final String PREFS_FILE_NAME = "hyperlocal_secure_session";

    private static final String KEY_ACCESS_TOKEN = "access_token";
    private static final String KEY_REFRESH_TOKEN = "refresh_token";
    private static final String KEY_TOKEN_EXPIRY_MILLIS = "token_expiry_millis";
    private static final String KEY_USER_ID = "user_id";
    private static final String KEY_USER_NAME = "user_name";
    private static final String KEY_USER_EMAIL = "user_email";
    private static final String KEY_USER_PHONE = "user_phone";
    private static final String KEY_USER_ROLE = "user_role";
    private static final String KEY_USER_PROFILE_IMAGE = "user_profile_image";
    private static final String KEY_USER_RATING = "user_rating";

    private final SharedPreferences encryptedPrefs;

    // Instantiated only by NetworkModule.provideSessionManager(), which
    // passes the application context via @ApplicationContext. No @Inject
    // here to avoid a Hilt double-binding conflict.
    public SessionManager(Context context) {
        this.encryptedPrefs = createEncryptedPrefs(context);
    }

    private SharedPreferences createEncryptedPrefs(Context context) {
        try {
            MasterKey masterKey = new MasterKey.Builder(context)
                    .setKeyScheme(MasterKey.KeyScheme.AES256_GCM)
                    .build();

            return EncryptedSharedPreferences.create(
                    context,
                    PREFS_FILE_NAME,
                    masterKey,
                    EncryptedSharedPreferences.PrefKeyEncryptionScheme.AES256_SIV,
                    EncryptedSharedPreferences.PrefValueEncryptionScheme.AES256_GCM
            );
        } catch (GeneralSecurityException | IOException e) {
            // Falling back to regular prefs would silently weaken security.
            // Surface loudly during development; in production this should
            // report to crash analytics since it indicates a Keystore issue
            // (e.g. corrupted keystore after OS restore) that needs handling
            // — likely forcing a re-login.
            Log.e(TAG, "Failed to create encrypted session storage", e);
            throw new IllegalStateException("Unable to initialize secure session storage", e);
        }
    }

    public void saveSession(String accessToken, String refreshToken, long expiresInSeconds,
                             String userId, String userName, String userEmail, String userPhone,
                             UserRole role, String profileImageUrl, float rating) {
        long expiryMillis = System.currentTimeMillis() + (expiresInSeconds * 1000L);
        encryptedPrefs.edit()
                .putString(KEY_ACCESS_TOKEN, accessToken)
                .putString(KEY_REFRESH_TOKEN, refreshToken)
                .putLong(KEY_TOKEN_EXPIRY_MILLIS, expiryMillis)
                .putString(KEY_USER_ID, userId)
                .putString(KEY_USER_NAME, userName)
                .putString(KEY_USER_EMAIL, userEmail)
                .putString(KEY_USER_PHONE, userPhone)
                .putString(KEY_USER_ROLE, role.name())
                .putString(KEY_USER_PROFILE_IMAGE, profileImageUrl)
                .putFloat(KEY_USER_RATING, rating)
                .apply();
    }

    /** Updates only the access token + expiry, used after a silent refresh. */
    public void updateAccessToken(String accessToken, long expiresInSeconds) {
        long expiryMillis = System.currentTimeMillis() + (expiresInSeconds * 1000L);
        encryptedPrefs.edit()
                .putString(KEY_ACCESS_TOKEN, accessToken)
                .putLong(KEY_TOKEN_EXPIRY_MILLIS, expiryMillis)
                .apply();
    }

    public String getAccessToken() {
        return encryptedPrefs.getString(KEY_ACCESS_TOKEN, null);
    }

    public String getRefreshToken() {
        return encryptedPrefs.getString(KEY_REFRESH_TOKEN, null);
    }

    public boolean isAccessTokenExpired() {
        long expiryMillis = encryptedPrefs.getLong(KEY_TOKEN_EXPIRY_MILLIS, 0L);
        // 30s buffer so a request doesn't fire right as the token expires mid-flight.
        return System.currentTimeMillis() >= (expiryMillis - 30_000L);
    }

    public boolean isLoggedIn() {
        return getAccessToken() != null && getRefreshToken() != null;
    }

    public String getUserId() {
        return encryptedPrefs.getString(KEY_USER_ID, null);
    }

    public String getUserName() {
        return encryptedPrefs.getString(KEY_USER_NAME, null);
    }

    public String getUserEmail() {
        return encryptedPrefs.getString(KEY_USER_EMAIL, null);
    }

    public String getUserPhone() {
        return encryptedPrefs.getString(KEY_USER_PHONE, null);
    }

    public UserRole getUserRole() {
        String raw = encryptedPrefs.getString(KEY_USER_ROLE, null);
        return raw == null ? null : UserRole.fromString(raw);
    }

    public String getUserProfileImageUrl() {
        return encryptedPrefs.getString(KEY_USER_PROFILE_IMAGE, null);
    }

    public float getUserRating() {
        return encryptedPrefs.getFloat(KEY_USER_RATING, 0f);
    }

    /** Clears all session data — called on logout or unrecoverable refresh failure. */
    public void clearSession() {
        encryptedPrefs.edit().clear().apply();
    }
}
