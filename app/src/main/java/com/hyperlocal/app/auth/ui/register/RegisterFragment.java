package com.hyperlocal.app.auth.ui.register;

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

import com.google.android.material.textfield.TextInputEditText;
import com.hyperlocal.app.R;
import com.hyperlocal.app.auth.domain.model.User;
import com.hyperlocal.app.auth.domain.model.UserRole;
import com.hyperlocal.app.common.base.MainActivity;
import com.hyperlocal.app.databinding.FragmentRegisterBinding;

import dagger.hilt.android.AndroidEntryPoint;

@AndroidEntryPoint
public class RegisterFragment extends Fragment {

    private FragmentRegisterBinding binding;
    private RegisterViewModel viewModel;
    private UserRole role;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                              @Nullable Bundle savedInstanceState) {
        binding = FragmentRegisterBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        viewModel = new ViewModelProvider(this).get(RegisterViewModel.class);

        String roleArg = RegisterFragmentArgs.fromBundle(getArguments()).getRole();
        role = UserRole.fromString(roleArg);

        binding.tvSubtitle.setText(role == UserRole.CUSTOMER
                ? R.string.register_subtitle_customer
                : R.string.register_subtitle_provider);

        binding.btnRegister.setOnClickListener(v -> viewModel.onRegisterClicked(
                textOf(binding.etName),
                textOf(binding.etEmail),
                textOf(binding.etPhone),
                textOf(binding.etPassword),
                textOf(binding.etConfirmPassword),
                role
        ));

        binding.btnGoToLogin.setOnClickListener(v -> {
            NavDirections action = RegisterFragmentDirections.actionRegisterToLogin(role.name());
            Navigation.findNavController(view).navigate(action);
        });

        observeViewModel();
    }

    private void observeViewModel() {
        viewModel.getNameError().observe(getViewLifecycleOwner(),
                err -> binding.tilName.setError(err == null ? null : getString(err)));

        viewModel.getEmailError().observe(getViewLifecycleOwner(),
                err -> binding.tilEmail.setError(err == null ? null : getString(err)));

        viewModel.getPhoneError().observe(getViewLifecycleOwner(),
                err -> binding.tilPhone.setError(err == null ? null : getString(err)));

        viewModel.getPasswordError().observe(getViewLifecycleOwner(),
                err -> binding.tilPassword.setError(err == null ? null : getString(err)));

        viewModel.getConfirmPasswordError().observe(getViewLifecycleOwner(),
                err -> binding.tilConfirmPassword.setError(err == null ? null : getString(err)));

        viewModel.getRegisterResult().observe(getViewLifecycleOwner(), resource -> {
            if (resource == null) return;

            switch (resource.getStatus()) {
                case LOADING:
                    setLoading(true);
                    break;
                case SUCCESS:
                    setLoading(false);
                    onRegisterSuccess(resource.getData());
                    break;
                case ERROR:
                    setLoading(false);
                    Toast.makeText(requireContext(), resource.getMessage(), Toast.LENGTH_LONG).show();
                    break;
            }
        });
    }

    private void onRegisterSuccess(User user) {
        startActivity(MainActivity.newIntent(requireContext(), user.getRole()));
        requireActivity().finish();
    }

    private void setLoading(boolean loading) {
        binding.progressBar.setVisibility(loading ? View.VISIBLE : View.GONE);
        binding.btnRegister.setEnabled(!loading);
        binding.btnGoToLogin.setEnabled(!loading);
    }

    private String textOf(TextInputEditText editText) {
        return editText.getText() == null ? "" : editText.getText().toString();
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
