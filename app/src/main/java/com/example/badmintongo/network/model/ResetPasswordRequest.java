package com.example.badmintongo.network.model;

public class ResetPasswordRequest {
    private String resetToken;
    private String newPassword;
    private String confirmPassword;

    public ResetPasswordRequest(String resetToken, String newPassword, String confirmPassword) {
        this.resetToken = resetToken;
        this.newPassword = newPassword;
        this.confirmPassword = confirmPassword;
    }

    public ResetPasswordRequest(String email, String otp, String resetToken, String newPassword) {
        this.resetToken = resetToken;
        this.newPassword = newPassword;
        this.confirmPassword = newPassword;
    }
}
