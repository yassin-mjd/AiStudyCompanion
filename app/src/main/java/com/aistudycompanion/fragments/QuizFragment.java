package com.aistudycompanion.fragments;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import com.aistudycompanion.adapters.QuizAdapter;
import com.aistudycompanion.databinding.FragmentQuizBinding;
import com.aistudycompanion.network.ApiClient;
import com.aistudycompanion.models.Quiz;
import java.util.List;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class QuizFragment extends Fragment {
    private FragmentQuizBinding binding;
    private QuizAdapter adapter;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentQuizBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        adapter = new QuizAdapter();
        binding.rvQuizzes.setAdapter(adapter);

        adapter.setOnQuizClickListener(quiz -> {
            // TODO: Start QuizActivity
            Toast.makeText(getContext(), "Starting quiz: " + quiz.getTitle(), Toast.LENGTH_SHORT).show();
        });

        loadQuizzes();
    }

    private void loadQuizzes() {
        binding.progressBar.setVisibility(View.VISIBLE);
        ApiClient.getApiService(getContext()).getQuizzes().enqueue(new Callback<List<Quiz>>() {
            @Override
            public void onResponse(Call<List<Quiz>> call, Response<List<Quiz>> response) {
                binding.progressBar.setVisibility(View.GONE);
                if (response.isSuccessful() && response.body() != null) {
                    adapter.setQuizzes(response.body());
                }
            }

            @Override
            public void onFailure(Call<List<Quiz>> call, Throwable t) {
                binding.progressBar.setVisibility(View.GONE);
            }
        });
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
