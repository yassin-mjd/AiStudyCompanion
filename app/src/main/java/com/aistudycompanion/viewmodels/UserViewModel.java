package com.aistudycompanion.viewmodels;

import android.app.Application;
import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import com.aistudycompanion.models.LoginResponse;
import com.aistudycompanion.repository.UserRepository;

public class UserViewModel extends AndroidViewModel {
    private UserRepository userRepository;

    public UserViewModel(@NonNull Application application) {
        super(application);
        userRepository = new UserRepository(application);
    }

    public LiveData<LoginResponse> login(String username, String password) {
        return userRepository.login(username, password);
    }

    public LiveData<String> register(String username, String email, String password) {
        return userRepository.register(username, email, password);
    }
}
