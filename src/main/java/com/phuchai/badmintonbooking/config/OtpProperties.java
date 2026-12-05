package com.phuchai.badmintonbooking.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

/** Cấu hình OTP quên mật khẩu, prefix "app.otp". */
@ConfigurationProperties(prefix = "app.otp")
public record OtpProperties(int expirationMinutes,
                            int maxAttempts,
                            int resendCooldownSeconds,
                            int resetTokenExpirationMinutes) {
}
