package com.aistudycompanion.repository;

import android.content.Context;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import com.aistudycompanion.models.LoginRequest;
import com.aistudycompanion.models.LoginResponse;
import com.aistudycompanion.models.RegisterRequest;
import com.aistudycompanion.network.ApiClient;
import com.aistudycompanion.network.ApiService;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class UserRepository {
    private ApiService apiService;

    public UserRepository(Context context) {
        apiService = ApiClient.getApiService(context);
    }

    public LiveData<LoginResponse> login(String username, String password) {
        MutableLiveData<LoginResponse> loginData = new MutableLiveData<>();
        apiService.login(new LoginRequest(username, password)).enqueue(new Callback<LoginResponse>() {
            @Override
            public void onResponse(Call<LoginResponse> call, Response<LoginResponse> response) {
                if (response.isSuccessful() && response.body() != null) {
                    loginData.setValue(response.body());
                } else {
                    loginData.setValue(null);
                }
            }

            @Override
            public void onFailure(Call<LoginResponse> call, Throwable t) {
                loginData.setValue(null);
            }
        });
        return loginData;
    }

    public LiveData<String> register(String username, String email, String password) {
        MutableLiveData<String> registerStatus = new MutableLiveData<>();
        apiService.register(new RegisterRequest(username, email, password)).enqueue(new Callback<Void>() {
            @Override
            public void onResponse(Call<Void> call, Response<Void> response) {
                if (response.isSuccessful()) {
                    registerStatus.setValue("SUCCESS");
                } else {
                    registerStatus.setValue("Error: " + response.code());
                }
            }

            @Override
            public void onFailure(Call<Void> call, Throwable t) {
                registerStatus.setValue("Connection Failed: " + t.getMessage());
            }
        });
        return registerStatus;
    }
}
