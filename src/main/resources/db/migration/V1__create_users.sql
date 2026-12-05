CREATE TABLE users (
    id                      BIGINT       NOT NULL AUTO_INCREMENT,
    full_name               VARCHAR(100) NOT NULL,
    email                   VARCHAR(150) NOT NULL,
    phone                   VARCHAR(20)  NOT NULL,
    password                VARCHAR(100) NOT NULL,
    role                    VARCHAR(20)  NOT NULL,
    enabled                 BIT(1)       NOT NULL DEFAULT b'1',
    last_password_reset_at  DATETIME(6)  NULL,
    created_at              DATETIME(6)  NOT NULL,
    updated_at              DATETIME(6)  NOT NULL,
    PRIMARY KEY (id),
    UNIQUE KEY uk_users_email (email)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci;