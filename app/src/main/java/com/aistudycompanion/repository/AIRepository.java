package com.aistudycompanion.repository;

import android.content.Context;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import com.aistudycompanion.models.AIRequest;
import com.aistudycompanion.models.AIResponse;
import com.aistudycompanion.models.QuizResponse;
import com.aistudycompanion.network.ApiClient;
import com.aistudycompanion.network.ApiService;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class AIRepository {
    private ApiService apiService;

    public AIRepository(Context context) {
        apiService = ApiClient.getApiService(context);
    }

    public LiveData<AIResponse> summarize(String text) {
        MutableLiveData<AIResponse> data = new MutableLiveData<>();
        apiService.summarize(new AIRequest(text)).enqueue(new Callback<AIResponse>() {
            @Override
            public void onResponse(Call<AIResponse> call, Response<AIResponse> response) {
                if (response.isSuccessful()) data.setValue(response.body());
                else data.setValue(null);
            }

            @Override
            public void onFailure(Call<AIResponse> call, Throwable t) {
                data.setValue(null);
            }
        });
        return data;
    }

    public LiveData<QuizResponse> generateQuiz(String text) {
        MutableLiveData<QuizResponse> data = new MutableLiveData<>();
        apiService.generateQuiz(new AIRequest(text)).enqueue(new Callback<QuizResponse>() {
            @Override
            public void onResponse(Call<QuizResponse> call, Response<QuizResponse> response) {
                if (response.isSuccessful()) data.setValue(response.body());
                else data.setValue(null);
            }

            @Override
            public void onFailure(Call<QuizResponse> call, Throwable t) {
                data.setValue(null);
            }
        });
        return data;
    }
}
