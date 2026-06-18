package com.hyperlocal.app.auth.ui.login;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.navigation.NavDirections;
import androidx.navigation.Navigation;

import com.hyperlocal.app.auth.domain.model.User;
import com.hyperlocal.app.auth.domain.model.UserRole;
import com.hyperlocal.app.common.base.MainActivity;
import com.hyperlocal.app.common.base.Resource;
import com.hyperlocal.app.databinding.FragmentLoginBinding;

import dagger.hilt.android.AndroidEntryPoint;

/**
 * Login screen. The "role" nav arg carried from RoleSelectFragment is only
 * used to pre-fill which role to register as if the user taps "Sign up" —
 * login itself doesn't need a role, since the backend returns the user's
 * actual role in the response (a user shouldn't be able to "log in as
 * customer" if their account is actually a provider).
 */
@AndroidEntryPoint
public class LoginFragment extends Fragment {

    private FragmentLoginBinding binding;
    private LoginViewModel viewModel;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                              @Nullable Bundle savedInstanceState) {
        binding = FragmentLoginBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        viewModel = new ViewModelProvider(this).get(LoginViewModel.class);

        // Nav graph declares "role" as a required, non-nullable argument, so
        // getArguments() is guaranteed non-null when this fragment is reached
        // through the declared nav actions.
        String roleArg = LoginFragmentArgs.fromBundle(getArguments()).getRole();

        binding.btnLogin.setOnClickListener(v -> {
            String email = textOf(binding.etEmail);
            String password = textOf(binding.etPassword);
            viewModel.onLoginClicked(email, password);
        });

        binding.btnGoToRegister.setOnClickListener(v -> {
            NavDirections action = LoginFragmentDirections.actionLoginToRegister(roleArg);
            Navigation.findNavController(view).navigate(action);
        });

        observeViewModel();
    }

    private void observeViewModel() {
        viewModel.getEmailError().observe(getViewLifecycleOwner(), errorRes -> {
            binding.tilEmail.setError(errorRes == null ? null : getString(errorRes));
        });

        viewModel.getPasswordError().observe(getViewLifecycleOwner(), errorRes -> {
            binding.tilPassword.setError(errorRes == null ? null : getString(errorRes));
        });

        viewModel.getLoginResult().observe(getViewLifecycleOwner(), resource -> {
            if (resource == null) return;

            switch (resource.getStatus()) {
                case LOADING:
                    setLoading(true);
                    break;
                case SUCCESS:
                    setLoading(false);
                    onLoginSuccess(resource.getData());
                    break;
                case ERROR:
                    setLoading(false);
                    Toast.makeText(requireContext(), resource.getMessage(), Toast.LENGTH_LONG).show();
                    break;
            }
        });
    }

    private void onLoginSuccess(User user) {
        UserRole role = user.getRole();
        startActivity(MainActivity.newIntent(requireContext(), role));
        requireActivity().finish();
    }

    private void setLoading(boolean loading) {
        binding.progressBar.setVisibility(loading ? View.VISIBLE : View.GONE);
        binding.btnLogin.setEnabled(!loading);
        binding.btnGoToRegister.setEnabled(!loading);
    }

    private String textOf(com.google.android.material.textfield.TextInputEditText editText) {
        return editText.getText() == null ? "" : editText.getText().toString();
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
