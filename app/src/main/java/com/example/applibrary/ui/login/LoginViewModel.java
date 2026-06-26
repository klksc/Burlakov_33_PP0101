package com.example.applibrary.ui.login;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.example.applibrary.LibraryApplication;
import com.example.applibrary.R;
import com.example.applibrary.data.remote.dto.AuthDtos;
import com.example.applibrary.data.repository.ApiResult;
import com.example.applibrary.util.ServerUrlStorage;

public class LoginViewModel extends AndroidViewModel {

    private final MutableLiveData<Boolean> loading = new MutableLiveData<>(false);
    private final MutableLiveData<String> error = new MutableLiveData<>();
    private final MutableLiveData<AuthDtos.LoginResponse> success = new MutableLiveData<>();
    private final MutableLiveData<String> status = new MutableLiveData<>();

    public LoginViewModel(@NonNull Application application) {
        super(application);
    }

    public LiveData<Boolean> getLoading() {
        return loading;
    }

    public LiveData<String> getError() {
        return error;
    }

    public LiveData<AuthDtos.LoginResponse> getSuccess() {
        return success;
    }

    public LiveData<String> getStatus() {
        return status;
    }

    public void login(String login, String password) {
        loading.postValue(true);
        error.postValue(null);
        new Thread(() -> {
            var app = (LibraryApplication) getApplication();
            var container = app.getAppContainer();
            String baseUrl = container.getServerUrlStorage().getEffectiveBaseUrl();

            if (ServerUrlStorage.isCloudUrl(baseUrl)) {
                status.postValue(getApplication().getString(R.string.login_cloud_connecting));
                container.getHealthRepository().warmUpBlocking();
            } else {
                status.postValue(getApplication().getString(R.string.login_in_progress));
            }

            var auth = container.getAuthRepository();
            ApiResult<AuthDtos.LoginResponse> result = auth.login(login, password);

            if (result instanceof ApiResult.Error
                    && ServerUrlStorage.isCloudUrl(baseUrl)
                    && isTimeoutLike(((ApiResult.Error<AuthDtos.LoginResponse>) result).getMessage())) {
                status.postValue(getApplication().getString(R.string.login_retrying));
                result = auth.login(login, password);
            }

            if (result instanceof ApiResult.Success) {
                success.postValue(((ApiResult.Success<AuthDtos.LoginResponse>) result).getData());
            } else if (result instanceof ApiResult.Error) {
                error.postValue(((ApiResult.Error<AuthDtos.LoginResponse>) result).getMessage());
            }
            status.postValue(null);
            loading.postValue(false);
        }).start();
    }

    private static boolean isTimeoutLike(String message) {
        if (message == null) {
            return false;
        }
        String lower = message.toLowerCase();
        return lower.contains("не ответил")
                || lower.contains("нет связи")
                || lower.contains("timeout")
                || lower.contains("failed to connect");
    }
}
