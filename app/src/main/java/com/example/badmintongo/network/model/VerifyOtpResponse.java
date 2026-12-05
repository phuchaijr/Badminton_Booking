package com.example.badmintongo.network.model;

public class VerifyOtpResponse {
    private String resetToken;
    private boolean verified;

    public String getResetToken() {
        return resetToken;
    }

    public boolean isVerified() {
        return verified || (resetToken != null && !resetToken.isEmpty());
    }
}
