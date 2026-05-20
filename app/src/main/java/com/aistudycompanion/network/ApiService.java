package com.aistudycompanion.network;

import com.aistudycompanion.models.*;
import java.util.List;
import okhttp3.MultipartBody;
import okhttp3.RequestBody;
import retrofit2.Call;
import retrofit2.http.*;

public interface ApiService {
    @POST("auth/register")
    Call<Void> register(@Body RegisterRequest request);

    @POST("auth/login")
    Call<LoginResponse> login(@Body LoginRequest request);

    @POST("ai/summarize")
    Call<AIResponse> summarize(@Body AIRequest request);

    @POST("ai/generate-quiz")
    Call<QuizResponse> generateQuiz(@Body AIRequest request);

    @Multipart
    @POST("upload/image")
    Call<AIResponse> uploadImage(@Part MultipartBody.Part file);

    @GET("courses/")
    Call<List<Course>> getCourses();

    @GET("quizzes/")
    Call<List<Quiz>> getQuizzes();

    @GET("flashcards/")
    Call<List<Flashcard>> getFlashcards();
}
