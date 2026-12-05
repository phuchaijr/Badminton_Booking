package com.phuchai.badmintonbooking.mail;

public interface EmailService {
    void sendOtpEmail(String to, String fullName, String otp, int expirationMinutes);

    void sendPasswordChangedEmail(String to, String fullName);

    void sendHtml(String to, String subject, String htmlBody);

}
