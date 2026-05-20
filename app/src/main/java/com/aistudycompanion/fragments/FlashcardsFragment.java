package com.aistudycompanion.fragments;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import com.aistudycompanion.adapters.FlashcardAdapter;
import com.aistudycompanion.databinding.FragmentFlashcardsBinding;
import com.aistudycompanion.network.ApiClient;
import com.aistudycompanion.models.Flashcard;
import java.util.List;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class FlashcardsFragment extends Fragment {
    private FragmentFlashcardsBinding binding;
    private FlashcardAdapter adapter;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentFlashcardsBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        adapter = new FlashcardAdapter();
        binding.viewPagerFlashcards.setAdapter(adapter);
        loadFlashcards();
    }

    private void loadFlashcards() {
        ApiClient.getApiService(getContext()).getFlashcards().enqueue(new Callback<List<Flashcard>>() {
            @Override
            public void onResponse(Call<List<Flashcard>> call, Response<List<Flashcard>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    adapter.setFlashcards(response.body());
                }
            }

            @Override
            public void onFailure(Call<List<Flashcard>> call, Throwable t) {
                // Handle error
            }
        });
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
