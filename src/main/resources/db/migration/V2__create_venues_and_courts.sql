-- Đổi số V2 cho khớp với migration kế tiếp trong project của bạn.
CREATE TABLE venues (
    id           BIGINT        NOT NULL AUTO_INCREMENT,
    owner_id     BIGINT        NOT NULL,
    name         VARCHAR(150)  NOT NULL,
    address      VARCHAR(255)  NOT NULL,
    district     VARCHAR(100)  NULL,
    city         VARCHAR(100)  NOT NULL,
    phone        VARCHAR(20)   NOT NULL,
    description  VARCHAR(1000) NULL,
    open_time    TIME          NOT NULL,
    close_time   TIME          NOT NULL,
    active       BIT(1)        NOT NULL DEFAULT b'1',
    created_at   DATETIME(6)   NOT NULL,
    updated_at   DATETIME(6)   NOT NULL,
    PRIMARY KEY (id),
    KEY idx_venues_owner (owner_id),
    KEY idx_venues_city (city),
    CONSTRAINT fk_venues_owner FOREIGN KEY (owner_id) REFERENCES users (id)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci;

CREATE TABLE courts (
    id          BIGINT       NOT NULL AUTO_INCREMENT,
    venue_id    BIGINT       NOT NULL,
    name        VARCHAR(100) NOT NULL,
    status      VARCHAR(20)  NOT NULL,   -- ACTIVE | MAINTENANCE | INACTIVE
    created_at  DATETIME(6)  NOT NULL,
    updated_at  DATETIME(6)  NOT NULL,
    PRIMARY KEY (id),
    UNIQUE KEY uk_courts_venue_name (venue_id, name),
    CONSTRAINT fk_courts_venue FOREIGN KEY (venue_id) REFERENCES venues (id) ON DELETE CASCADE
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci;
