package com.example.badmintongo.network;

import com.example.badmintongo.network.model.ApiResponse;
import com.example.badmintongo.network.model.ChangePasswordRequest;
import com.example.badmintongo.network.model.ForgotPasswordRequest;
import com.example.badmintongo.network.model.LoginRequest;
import com.example.badmintongo.network.model.LoginResponse;
import com.example.badmintongo.network.model.RegisterRequest;
import com.example.badmintongo.network.model.ResetPasswordRequest;
import com.example.badmintongo.network.model.UserResponse;
import com.example.badmintongo.network.model.VerifyOtpRequest;
import com.example.badmintongo.network.model.VerifyOtpResponse;
import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.GET;
import retrofit2.http.POST;
import retrofit2.http.PUT;

public interface AuthApiService {
    @POST("api/auth/register")
    Call<ApiResponse<UserResponse>> register(@Body RegisterRequest request);

    @POST("api/auth/login")
    Call<ApiResponse<LoginResponse>> login(@Body LoginRequest request);

    @POST("api/auth/forgot-password")
    Call<ApiResponse<Void>> forgotPassword(@Body ForgotPasswordRequest request);

    @POST("api/auth/verify-otp")
    Call<ApiResponse<VerifyOtpResponse>> verifyOtp(@Body VerifyOtpRequest request);

    @POST("api/auth/reset-password")
    Call<ApiResponse<Void>> resetPassword(@Body ResetPasswordRequest request);

    @PUT("api/auth/change-password")
    Call<ApiResponse<Void>> changePassword(@Body ChangePasswordRequest request);

    @GET("api/auth/me")
    Call<ApiResponse<UserResponse>> getCurrentUser();

    @POST("api/auth/logout")
    Call<ApiResponse<Void>> logout();
}
