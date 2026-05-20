package com.aistudycompanion.activities;

import android.os.Bundle;
import androidx.appcompat.app.AppCompatActivity;
import com.aistudycompanion.databinding.ActivityNotificationsBinding;

public class NotificationsActivity extends AppCompatActivity {
    private ActivityNotificationsBinding binding;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityNotificationsBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        setSupportActionBar(binding.toolbar);
        binding.toolbar.setNavigationOnClickListener(v -> finish());
        
        // Load notifications from backend in a real app
    }
}
