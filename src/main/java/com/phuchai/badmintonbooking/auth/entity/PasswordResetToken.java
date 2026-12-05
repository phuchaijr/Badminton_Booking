package com.phuchai.badmintonbooking.auth.entity;

import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;

import java.time.Duration;
import java.time.Instant;

@Entity
@Table(name = "password_reset_tokens")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class PasswordResetToken {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @Column(name = "otp_hash", nullable = false, length = 100)
    private String otpHash;

    @Column(name = "otp_expires_at", nullable = false)
    private Instant otpExpiresAt;

    /**
     * Số lần nhập OTP sai.
     */
    @Column(nullable = false)
    private int attempts;

    @Column(name = "otp_used", nullable = false)
    private boolean otpUsed;

    @Column(name = "reset_token_hash", length = 64, unique = true)
    private String resetTokenHash;

    @Column(name = "reset_token_expires_at")
    private Instant resetTokenExpiresAt;

    @Column(name = "reset_token_used", nullable = false)
    private boolean resetTokenUsed;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    public PasswordResetToken(User user, String otpHash, Instant otpExpiresAt) {
        this.user = user;
        this.otpHash = otpHash;
        this.otpExpiresAt = otpExpiresAt;
    }

    /**
     * OTP còn dùng được: chưa dùng, chưa hết hạn, chưa nhập sai quá số lần cho phép.
     */
    public boolean isOtpUsable(Instant now, int maxAttempts) {
        return !otpUsed && now.isBefore(otpExpiresAt) && attempts < maxAttempts;
    }

    public void registerFailedAttempt() {
        this.attempts++;
    }

    /**
     * OTP đúng: khóa OTP lại (chỉ dùng một lần) và cấp resetToken.
     */
    public void completeOtpVerification(String resetTokenHash, Instant resetTokenExpiresAt) {
        this.otpUsed = true;
        this.resetTokenHash = resetTokenHash;
        this.resetTokenExpiresAt = resetTokenExpiresAt;
    }

    public boolean isResetTokenUsable(Instant now) {
        return resetTokenHash != null
                && !resetTokenUsed
                && resetTokenExpiresAt != null
                && now.isBefore(resetTokenExpiresAt);
    }

    public void markResetTokenUsed() {
        this.resetTokenUsed = true;
    }
    
    public boolean isCreatedWithin(Duration window, Instant now) {
        return createdAt != null && now.isBefore(createdAt.plus(window));
    }
}
