package com.nabta.app.network;

import com.nabta.app.model.AuthRequests;
import com.nabta.app.model.AuthResponse;
import com.nabta.app.model.DashboardResponse;
import com.nabta.app.model.Goal;
import com.nabta.app.model.ProgressPoint;
import com.nabta.app.model.Settings;
import com.nabta.app.model.Stats;
import com.nabta.app.model.User;

import java.util.List;
import java.util.Map;

import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.DELETE;
import retrofit2.http.GET;
import retrofit2.http.PATCH;
import retrofit2.http.POST;
import retrofit2.http.PUT;
import retrofit2.http.Path;
import retrofit2.http.Query;

public interface ApiService {

    // ---------- Auth ----------
    @POST("auth/register")
    Call<AuthResponse> register(@Body AuthRequests.RegisterBody body);

    @POST("auth/login")
    Call<AuthResponse> login(@Body AuthRequests.LoginBody body);

    @GET("auth/me")
    Call<User> getMe();

    @POST("auth/forgot-password")
    Call<Map<String, String>> forgotPassword(@Body AuthRequests.ForgotPasswordBody body);

    @PUT("auth/reset-password/{token}")
    Call<Map<String, String>> resetPassword(
            @Path("token") String token,
            @Body AuthRequests.ResetPasswordBody body
    );

    // ---------- Users ----------
    @GET("users/profile")
    Call<User> getProfile();

    @PUT("users/profile")
    Call<User> updateProfile(@Body Map<String, String> body);

    @PUT("users/settings")
    Call<Settings> updateSettings(@Body Map<String, Boolean> body);

    @GET("users/stats")
    Call<Stats> getStats();

    // ---------- Goals ----------
    @GET("goals")
    Call<List<Goal>> getGoals(@Query("category") String category);

    @POST("goals")
    Call<Goal> createGoal(@Body Goal.Body body);

    @PUT("goals/{id}")
    Call<Goal> updateGoal(@Path("id") String id, @Body Goal.Body body);

    @DELETE("goals/{id}")
    Call<Map<String, String>> deleteGoal(@Path("id") String id);

    @PATCH("goals/{id}/checkin")
    Call<Goal> checkInGoal(@Path("id") String id);

    // ---------- Progress ----------
    @GET("progress/weekly")
    Call<List<ProgressPoint>> getWeeklyProgress();

    // ---------- Dashboard ----------
    @GET("dashboard")
    Call<DashboardResponse> getDashboard();
}
