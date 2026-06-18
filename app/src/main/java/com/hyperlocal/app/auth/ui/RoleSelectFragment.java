package com.hyperlocal.app.auth.ui;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.navigation.NavDirections;
import androidx.navigation.Navigation;

import com.hyperlocal.app.auth.domain.model.UserRole;
import com.hyperlocal.app.databinding.FragmentRoleSelectBinding;

import dagger.hilt.android.AndroidEntryPoint;

/**
 * First screen of the auth flow. The chosen role is passed as a nav arg to
 * LoginFragment (defaulting the user into "I already have an account" since
 * that's the more common path) — RegisterFragment is reached from there via
 * the "Sign up" link, carrying the same role forward.
 */
@AndroidEntryPoint
public class RoleSelectFragment extends Fragment {

    private FragmentRoleSelectBinding binding;
    private UserRole selectedRole = null;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                              @Nullable Bundle savedInstanceState) {
        binding = FragmentRoleSelectBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        binding.cardCustomer.setOnClickListener(v -> selectRole(UserRole.CUSTOMER));
        binding.cardProvider.setOnClickListener(v -> selectRole(UserRole.PROVIDER));

        binding.btnContinue.setOnClickListener(v -> {
            if (selectedRole == null) return;
            NavDirections action = RoleSelectFragmentDirections
                    .actionRoleSelectToLogin(selectedRole.name());
            Navigation.findNavController(view).navigate(action);
        });
    }

    private void selectRole(UserRole role) {
        selectedRole = role;
        binding.cardCustomer.setChecked(role == UserRole.CUSTOMER);
        binding.cardProvider.setChecked(role == UserRole.PROVIDER);
        binding.btnContinue.setEnabled(true);
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
