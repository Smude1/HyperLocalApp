package com.hyperlocal.app.auth.ui.splash;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;

import androidx.appcompat.app.AppCompatActivity;

import com.hyperlocal.app.auth.domain.model.UserRole;
import com.hyperlocal.app.auth.ui.AuthActivity;
import com.hyperlocal.app.auth.ui.AuthActivity.AuthMode;
import com.hyperlocal.app.common.base.MainActivity;
import com.hyperlocal.app.common.session.SessionManager;

import javax.inject.Inject;

import dagger.hilt.android.AndroidEntryPoint;

/**
 * Entry point of the app. Holds briefly on a branded screen while deciding
 * where to route the user:
 *   - No valid session -> AuthActivity (role selection / login / register)
 *   - Valid session, role CUSTOMER -> MainActivity in customer mode
 *   - Valid session, role PROVIDER -> MainActivity in provider mode
 *
 * The minimum-display-time delay is purely cosmetic (avoids a jarring
 * flash); the actual session check itself is synchronous/instant since it's
 * just reading EncryptedSharedPreferences, no network call needed here —
 * token validity is enforced lazily by the TokenAuthenticator on first
 * real API call.
 */
@AndroidEntryPoint
public class SplashActivity extends AppCompatActivity {

    private static final long MIN_DISPLAY_MILLIS = 600L;

    @Inject
    SessionManager sessionManager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(com.hyperlocal.app.R.layout.activity_splash);

        new Handler(Looper.getMainLooper()).postDelayed(this::routeNext, MIN_DISPLAY_MILLIS);
    }

    private void routeNext() {
        Intent intent;

        if (sessionManager.isLoggedIn()) {
            UserRole role = sessionManager.getUserRole();
            intent = MainActivity.newIntent(this, role);
        } else {
            intent = AuthActivity.newIntent(this, AuthMode.ROLE_SELECT);
        }

        startActivity(intent);
        finish();
    }
}
