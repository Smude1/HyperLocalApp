package com.hyperlocal.app.common.base;

import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.hyperlocal.app.R;
import com.hyperlocal.app.auth.data.repository.AuthRepository;
import com.hyperlocal.app.auth.domain.model.User;
import com.hyperlocal.app.auth.domain.model.UserRole;
import com.hyperlocal.app.auth.ui.AuthActivity;

import javax.inject.Inject;

import dagger.hilt.android.AndroidEntryPoint;

/**
 * Phase 1 placeholder: confirms login/registration worked end-to-end and
 * lets the user log out (clearing the session and returning to AuthActivity).
 *
 * From Phase 2 onward this becomes two real entry points — a customer
 * bottom-nav graph (Home / Bookings / Chat / Profile) and a provider
 * bottom-nav graph (Jobs / Earnings / Chat / Profile) — selected by the
 * same `role` extra this Activity already receives, so SplashActivity,
 * LoginFragment, and RegisterFragment won't need changes when that swap
 * happens; only the body of this class will.
 */
@AndroidEntryPoint
public class MainActivity extends AppCompatActivity {

    private static final String EXTRA_ROLE = "extra_role";

    public static Intent newIntent(Context context, UserRole role) {
        Intent intent = new Intent(context, MainActivity.class);
        intent.putExtra(EXTRA_ROLE, role.name());
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        return intent;
    }

    @Inject
    AuthRepository authRepository;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        User user = authRepository.getCachedUser();
        TextView tvWelcome = findViewById(R.id.tvWelcome);
        TextView tvRole = findViewById(R.id.tvRole);
        Button btnLogout = findViewById(R.id.btnLogout);

        if (user != null) {
            tvWelcome.setText(getString(R.string.main_placeholder_welcome, user.getName()));
            tvRole.setText(getString(R.string.main_placeholder_role, user.getRole().name()));
        }

        btnLogout.setOnClickListener(v -> {
            authRepository.logout();
            startActivity(AuthActivity.newIntent(this, AuthActivity.AuthMode.ROLE_SELECT));
            finish();
        });
    }
}
