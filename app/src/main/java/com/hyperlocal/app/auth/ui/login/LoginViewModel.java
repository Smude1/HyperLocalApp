package com.hyperlocal.app.auth.ui.login;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.hyperlocal.app.R;
import com.hyperlocal.app.auth.data.repository.AuthRepository;
import com.hyperlocal.app.auth.domain.model.User;
import com.hyperlocal.app.common.base.Callback;
import com.hyperlocal.app.common.base.Resource;
import com.hyperlocal.app.common.network.ApiException;
import com.hyperlocal.app.common.util.ValidationUtils;

import java.util.concurrent.ExecutorService;

import javax.inject.Inject;

import dagger.hilt.android.lifecycle.HiltViewModel;

@HiltViewModel
public class LoginViewModel extends ViewModel {

    private final AuthRepository authRepository;
    private final ExecutorService executorService;

    private final MutableLiveData<Resource<User>> loginResult = new MutableLiveData<>();
    private final MutableLiveData<Integer> emailError = new MutableLiveData<>();
    private final MutableLiveData<Integer> passwordError = new MutableLiveData<>();

    @Inject
    public LoginViewModel(AuthRepository authRepository, ExecutorService executorService) {
        this.authRepository = authRepository;
        this.executorService = executorService;
    }

    public LiveData<Resource<User>> getLoginResult() {
        return loginResult;
    }

    public LiveData<Integer> getEmailError() {
        return emailError;
    }

    public LiveData<Integer> getPasswordError() {
        return passwordError;
    }

    public void onLoginClicked(String email, String password) {
        emailError.setValue(null);
        passwordError.setValue(null);

        boolean valid = true;

        if (!ValidationUtils.isNonEmpty(email)) {
            emailError.setValue(R.string.error_email_required);
            valid = false;
        } else if (!ValidationUtils.isValidEmail(email)) {
            emailError.setValue(R.string.error_email_invalid);
            valid = false;
        }

        if (!ValidationUtils.isNonEmpty(password)) {
            passwordError.setValue(R.string.error_password_required);
            valid = false;
        }

        if (!valid) {
            return;
        }

        loginResult.setValue(Resource.loading());

        executorService.execute(() -> authRepository.login(email.trim(), password, new Callback<User>() {
            @Override
            public void onSuccess(User result) {
                loginResult.postValue(Resource.success(result));
            }

            @Override
            public void onError(Throwable error) {
                String message = error instanceof ApiException
                        ? error.getMessage()
                        : "Something went wrong. Please try again.";
                loginResult.postValue(Resource.error(message));
            }
        }));
    }
}
