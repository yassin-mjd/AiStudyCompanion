package com.aistudycompanion.repository;

import android.content.Context;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import com.aistudycompanion.models.Course;
import com.aistudycompanion.network.ApiClient;
import com.aistudycompanion.network.ApiService;
import java.util.List;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class CourseRepository {
    private ApiService apiService;

    public CourseRepository(Context context) {
        apiService = ApiClient.getApiService(context);
    }

    public LiveData<List<Course>> getCourses() {
        MutableLiveData<List<Course>> coursesData = new MutableLiveData<>();
        apiService.getCourses().enqueue(new Callback<List<Course>>() {
            @Override
            public void onResponse(Call<List<Course>> call, Response<List<Course>> response) {
                if (response.isSuccessful()) {
                    coursesData.setValue(response.body());
                } else {
                    coursesData.setValue(null);
                }
            }

            @Override
            public void onFailure(Call<List<Course>> call, Throwable t) {
                coursesData.setValue(null);
            }
        });
        return coursesData;
    }
}
