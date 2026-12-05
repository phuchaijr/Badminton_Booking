CREATE TABLE price_rules (
    id              BIGINT      NOT NULL AUTO_INCREMENT,
    venue_id        BIGINT      NOT NULL,
    day_type        VARCHAR(10) NOT NULL,
    start_hour      INT         NOT NULL,
    end_hour        INT         NOT NULL,
    price_per_hour  BIGINT      NOT NULL,
    created_at      DATETIME(6) NOT NULL,
    updated_at      DATETIME(6) NOT NULL,
    PRIMARY KEY (id),
    KEY idx_price_rules_venue (venue_id, day_type),
    CONSTRAINT fk_price_rules_venue FOREIGN KEY (venue_id) REFERENCES venues (id) ON DELETE CASCADE
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci;

CREATE TABLE bookings (
    id               BIGINT       NOT NULL AUTO_INCREMENT,
    code             VARCHAR(20)  NOT NULL,
    user_id          BIGINT       NOT NULL,
    court_id         BIGINT       NOT NULL,
    booking_date     DATE         NOT NULL,
    start_hour       INT          NOT NULL,
    end_hour         INT          NOT NULL,
    total_price      BIGINT       NOT NULL,
    status           VARCHAR(20)  NOT NULL,
    hold_expires_at  DATETIME(6)  NULL,
    reminder_sent    BIT(1)       NOT NULL DEFAULT b'0',
    cancel_reason    VARCHAR(255) NULL,
    created_at       DATETIME(6)  NOT NULL,
    updated_at       DATETIME(6)  NOT NULL,
    PRIMARY KEY (id),
    UNIQUE KEY uk_bookings_code (code),
    KEY idx_bookings_user (user_id),

    KEY idx_bookings_court_date (court_id, booking_date),
    KEY idx_bookings_status_hold (status, hold_expires_at),
    CONSTRAINT fk_bookings_user FOREIGN KEY (user_id) REFERENCES users (id),
    CONSTRAINT fk_bookings_court FOREIGN KEY (court_id) REFERENCES courts (id)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci;

CREATE TABLE booking_slots (
    id          BIGINT NOT NULL AUTO_INCREMENT,
    booking_id  BIGINT NOT NULL,
    court_id    BIGINT NOT NULL,
    slot_date   DATE   NOT NULL,
    slot_hour   INT    NOT NULL,
    PRIMARY KEY (id),
    UNIQUE KEY uk_booking_slots_court_time (court_id, slot_date, slot_hour),
    KEY idx_booking_slots_booking (booking_id),
    CONSTRAINT fk_booking_slots_booking FOREIGN KEY (booking_id) REFERENCES bookings (id) ON DELETE CASCADE,
    CONSTRAINT fk_booking_slots_court FOREIGN KEY (court_id) REFERENCES courts (id)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci;

CREATE TABLE payments (
    id               BIGINT       NOT NULL AUTO_INCREMENT,
    booking_id       BIGINT       NOT NULL,
    amount           BIGINT       NOT NULL,
    method           VARCHAR(20)  NOT NULL,
    status           VARCHAR(20)  NOT NULL,
    transaction_ref  VARCHAR(100) NULL,
    note             VARCHAR(255) NULL,
    confirmed_by     BIGINT       NULL,
    paid_at          DATETIME(6)  NULL,
    created_at       DATETIME(6)  NOT NULL,
    updated_at       DATETIME(6)  NOT NULL,
    PRIMARY KEY (id),

    KEY idx_payments_booking (booking_id, status),
    CONSTRAINT fk_payments_booking FOREIGN KEY (booking_id) REFERENCES bookings (id)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci;

CREATE TABLE reviews (
    id          BIGINT        NOT NULL AUTO_INCREMENT,
    booking_id  BIGINT        NOT NULL,
    user_id     BIGINT        NOT NULL,
    venue_id    BIGINT        NOT NULL,
    rating      INT           NOT NULL,
    content     VARCHAR(1000) NULL,
    created_at  DATETIME(6)   NOT NULL,
    PRIMARY KEY (id),
    UNIQUE KEY uk_reviews_booking (booking_id),
    KEY idx_reviews_venue (venue_id),
    CONSTRAINT fk_reviews_booking FOREIGN KEY (booking_id) REFERENCES bookings (id),
    CONSTRAINT fk_reviews_user FOREIGN KEY (user_id) REFERENCES users (id),
    CONSTRAINT fk_reviews_venue FOREIGN KEY (venue_id) REFERENCES venues (id)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci;