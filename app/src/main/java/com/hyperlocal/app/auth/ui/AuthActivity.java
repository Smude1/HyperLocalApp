package com.hyperlocal.app.auth.ui;

import android.content.Context;
import android.content.Intent;
import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;

import com.hyperlocal.app.R;

import dagger.hilt.android.AndroidEntryPoint;

/**
 * Hosts the auth nav graph (RoleSelect -> Login / Register). A single
 * Activity for the whole auth flow keeps shared chrome (e.g. a future
 * top app bar / back handling) in one place while each step is its own
 * Fragment, matching how the rest of the app (post-login) is structured.
 */
@AndroidEntryPoint
public class AuthActivity extends AppCompatActivity {

    public enum AuthMode {
        ROLE_SELECT
        // Extend later if a deep-link flow needs to land directly on
        // Login or Register (e.g. "forgot password" email link).
    }

    private static final String EXTRA_MODE = "extra_auth_mode";

    public static Intent newIntent(Context context, AuthMode mode) {
        Intent intent = new Intent(context, AuthActivity.class);
        intent.putExtra(EXTRA_MODE, mode.name());
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        return intent;
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_auth);
        // Start destination is always roleSelectFragment per the nav graph;
        // AuthMode is reserved for future entry points and intentionally
        // unused for now.
    }
}
