package com.phuchai.badmintonbooking.auth.service;

import com.phuchai.badmintonbooking.auth.dto.*;

public interface AuthService {

    UserResponse register(RegisterRequest request);

    LoginResponse login(LoginRequest request);

    void forgotPassword(ForgotPasswordRequest request);

    VerifyOtpResponse verifyOtp(VerifyOtpRequest request);

    void resetPassword(ResetPasswordRequest request);

    void changePassword(String email, ChangePasswordRequest request);

    UserResponse getCurrentUser(String email);
}
