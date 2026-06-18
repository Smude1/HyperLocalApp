package com.hyperlocal.app.auth.ui.register;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.hyperlocal.app.R;
import com.hyperlocal.app.auth.data.repository.AuthRepository;
import com.hyperlocal.app.auth.domain.model.User;
import com.hyperlocal.app.auth.domain.model.UserRole;
import com.hyperlocal.app.common.base.Callback;
import com.hyperlocal.app.common.base.Resource;
import com.hyperlocal.app.common.network.ApiException;
import com.hyperlocal.app.common.util.ValidationUtils;

import java.util.concurrent.ExecutorService;

import javax.inject.Inject;

import dagger.hilt.android.lifecycle.HiltViewModel;

@HiltViewModel
public class RegisterViewModel extends ViewModel {

    private final AuthRepository authRepository;
    private final ExecutorService executorService;

    private final MutableLiveData<Resource<User>> registerResult = new MutableLiveData<>();
    private final MutableLiveData<Integer> nameError = new MutableLiveData<>();
    private final MutableLiveData<Integer> emailError = new MutableLiveData<>();
    private final MutableLiveData<Integer> phoneError = new MutableLiveData<>();
    private final MutableLiveData<Integer> passwordError = new MutableLiveData<>();
    private final MutableLiveData<Integer> confirmPasswordError = new MutableLiveData<>();

    @Inject
    public RegisterViewModel(AuthRepository authRepository, ExecutorService executorService) {
        this.authRepository = authRepository;
        this.executorService = executorService;
    }

    public LiveData<Resource<User>> getRegisterResult() {
        return registerResult;
    }

    public LiveData<Integer> getNameError() {
        return nameError;
    }

    public LiveData<Integer> getEmailError() {
        return emailError;
    }

    public LiveData<Integer> getPhoneError() {
        return phoneError;
    }

    public LiveData<Integer> getPasswordError() {
        return passwordError;
    }

    public LiveData<Integer> getConfirmPasswordError() {
        return confirmPasswordError;
    }

    public void onRegisterClicked(String name, String email, String phone, String password,
                                   String confirmPassword, UserRole role) {
        nameError.setValue(null);
        emailError.setValue(null);
        phoneError.setValue(null);
        passwordError.setValue(null);
        confirmPasswordError.setValue(null);

        boolean valid = true;

        if (!ValidationUtils.isNonEmpty(name)) {
            nameError.setValue(R.string.error_name_required);
            valid = false;
        }

        if (!ValidationUtils.isNonEmpty(email)) {
            emailError.setValue(R.string.error_email_required);
            valid = false;
        } else if (!ValidationUtils.isValidEmail(email)) {
            emailError.setValue(R.string.error_email_invalid);
            valid = false;
        }

        if (!ValidationUtils.isNonEmpty(phone)) {
            phoneError.setValue(R.string.error_phone_required);
            valid = false;
        } else if (!ValidationUtils.isValidPhone(phone)) {
            phoneError.setValue(R.string.error_phone_invalid);
            valid = false;
        }

        if (!ValidationUtils.isNonEmpty(password)) {
            passwordError.setValue(R.string.error_password_required);
            valid = false;
        } else if (!ValidationUtils.isValidPassword(password)) {
            passwordError.setValue(R.string.error_password_short);
            valid = false;
        }

        if (valid && !password.equals(confirmPassword)) {
            confirmPasswordError.setValue(R.string.error_password_mismatch);
            valid = false;
        }

        if (!valid) {
            return;
        }

        registerResult.setValue(Resource.loading());

        executorService.execute(() -> authRepository.register(
                name.trim(), email.trim(), phone.trim(), password, role,
                new Callback<User>() {
                    @Override
                    public void onSuccess(User result) {
                        registerResult.postValue(Resource.success(result));
                    }

                    @Override
                    public void onError(Throwable error) {
                        String message = error instanceof ApiException
                                ? error.getMessage()
                                : "Something went wrong. Please try again.";
                        registerResult.postValue(Resource.error(message));
                    }
                }));
    }
}
