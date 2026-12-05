-- Đổi số V4 cho khớp với migration kế tiếp trong project của bạn.
CREATE TABLE password_reset_tokens (
    id                      BIGINT       NOT NULL AUTO_INCREMENT,
    user_id                 BIGINT       NOT NULL,
    otp_hash                VARCHAR(100) NOT NULL,     -- BCrypt của OTP 6 số
    otp_expires_at          DATETIME(6)  NOT NULL,
    attempts                INT          NOT NULL DEFAULT 0,
    otp_used                BIT(1)       NOT NULL DEFAULT b'0',
    reset_token_hash        VARCHAR(64)  NULL,         -- SHA-256 của resetToken
    reset_token_expires_at  DATETIME(6)  NULL,
    reset_token_used        BIT(1)       NOT NULL DEFAULT b'0',
    created_at              DATETIME(6)  NOT NULL,
    PRIMARY KEY (id),
    UNIQUE KEY uk_prt_reset_token (reset_token_hash),
    KEY idx_prt_user_created (user_id, created_at),
    CONSTRAINT fk_prt_user FOREIGN KEY (user_id) REFERENCES users (id) ON DELETE CASCADE
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci;
