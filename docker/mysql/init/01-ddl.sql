use booking_ticket_db;

-- =========================================
-- Migration V1: Final schema (đã review đủ field + relation)
-- =========================================

-- ---------- USER (gộp Customer + Operator qua role) ----------
CREATE TABLE users (
    id          BIGINT UNSIGNED AUTO_INCREMENT PRIMARY KEY,
    name        VARCHAR(255) NOT NULL,
    email       VARCHAR(255) NOT NULL,
    role        ENUM('CUSTOMER','OPERATOR') NOT NULL DEFAULT 'CUSTOMER',
    created_at  DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    UNIQUE KEY uk_users_email (email),
    KEY idx_users_role (role)
) ENGINE=InnoDB;

-- ---------- CONCERT ----------
CREATE TABLE concerts (
    id          BIGINT UNSIGNED AUTO_INCREMENT PRIMARY KEY,
    name        VARCHAR(255) NOT NULL,
    event_time  DATETIME NOT NULL,
    status      ENUM('DRAFT','PUBLISHED','CANCELLED') NOT NULL DEFAULT 'PUBLISHED',
    created_at  DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    KEY idx_concerts_event_time (event_time),
    KEY idx_concerts_status (status)
) ENGINE=InnoDB;

-- ---------- TICKET CATEGORY (source of truth tồn kho) ----------
CREATE TABLE ticket_categories (
    id                  BIGINT UNSIGNED AUTO_INCREMENT PRIMARY KEY,
    concert_id          BIGINT UNSIGNED NOT NULL,
    name                VARCHAR(100) NOT NULL,
    price               DECIMAL(12,2) NOT NULL,
    total_quantity      INT NOT NULL,
    held_quantity       INT NOT NULL DEFAULT 0,
    confirmed_quantity  INT NOT NULL DEFAULT 0,
    updated_at          DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    CONSTRAINT fk_category_concert
        FOREIGN KEY (concert_id) REFERENCES concerts(id),
    CONSTRAINT chk_category_qty_nonneg
        CHECK (held_quantity >= 0 AND confirmed_quantity >= 0
               AND held_quantity + confirmed_quantity <= total_quantity),
    KEY idx_category_concert_id (concert_id)
) ENGINE=InnoDB;

-- ---------- VOUCHER ----------
CREATE TABLE vouchers (
    id                  BIGINT UNSIGNED AUTO_INCREMENT PRIMARY KEY,
    code                VARCHAR(50) NOT NULL,
    discount_percent    DECIMAL(5,2) NOT NULL,
    max_discount_amount DECIMAL(12,2) NOT NULL,
    used_count          INT NOT NULL DEFAULT 0,
    total_usage_limit   INT NOT NULL,
    start_date          DATETIME NOT NULL,
    end_date            DATETIME NOT NULL,
    UNIQUE KEY uk_vouchers_code (code),
    CONSTRAINT chk_voucher_used_nonneg
        CHECK (used_count >= 0 AND used_count <= total_usage_limit)
) ENGINE=InnoDB;

-- ---------- BOOKING ----------
CREATE TABLE bookings (
    id               BIGINT UNSIGNED AUTO_INCREMENT PRIMARY KEY,
    user_id          BIGINT UNSIGNED NOT NULL,
    voucher_id       BIGINT UNSIGNED NULL,
    status           ENUM('RECEIVED','WAITING_FOR_PAYMENT','COMPLETED',
                          'EXPIRED','CANCELLED','REFUND_PENDING','REFUNDED')
                     NOT NULL DEFAULT 'RECEIVED',
    total_amount     DECIMAL(12,2) NOT NULL,
    hold_expires_at  DATETIME NOT NULL,
    created_at       DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at       DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    CONSTRAINT fk_booking_user FOREIGN KEY (user_id) REFERENCES users(id),
    CONSTRAINT fk_booking_voucher FOREIGN KEY (voucher_id) REFERENCES vouchers(id),
    KEY idx_booking_status (status),
    KEY idx_booking_user_id (user_id),
    KEY idx_booking_voucher_id (voucher_id),
    KEY idx_booking_hold_expires (status, hold_expires_at)
) ENGINE=InnoDB;

-- ---------- BOOKING ITEM ----------
CREATE TABLE booking_items (
    id                  BIGINT UNSIGNED AUTO_INCREMENT PRIMARY KEY,
    booking_id          BIGINT UNSIGNED NOT NULL,
    ticket_category_id  BIGINT UNSIGNED NOT NULL,
    quantity            INT NOT NULL,
    unit_price          DECIMAL(12,2) NOT NULL,
    CONSTRAINT fk_item_booking
        FOREIGN KEY (booking_id) REFERENCES bookings(id),
    CONSTRAINT fk_item_category
        FOREIGN KEY (ticket_category_id) REFERENCES ticket_categories(id),
    CONSTRAINT chk_item_qty_positive CHECK (quantity > 0),
    KEY idx_item_booking_id (booking_id),
    KEY idx_item_category_id (ticket_category_id)
) ENGINE=InnoDB;

-- ---------- VOUCHER USAGE ----------
CREATE TABLE voucher_usages (
    id          BIGINT UNSIGNED AUTO_INCREMENT PRIMARY KEY,
    voucher_id  BIGINT UNSIGNED NOT NULL,
    user_id     BIGINT UNSIGNED NOT NULL,
    booking_id  BIGINT UNSIGNED NOT NULL,
    CONSTRAINT fk_usage_voucher
        FOREIGN KEY (voucher_id) REFERENCES vouchers(id),
    CONSTRAINT fk_usage_user
        FOREIGN KEY (user_id) REFERENCES users(id),
    CONSTRAINT fk_usage_booking
        FOREIGN KEY (booking_id) REFERENCES bookings(id),
    UNIQUE KEY uk_usage_voucher_user (voucher_id, user_id),
    KEY idx_usage_booking_id (booking_id)
) ENGINE=InnoDB;

-- ---------- IDEMPOTENCY KEY ----------
CREATE TABLE idempotency_keys (
    id                BIGINT UNSIGNED AUTO_INCREMENT PRIMARY KEY,
    idempotency_key   VARCHAR(100) NOT NULL,
    status            ENUM('PROCESSING','COMPLETED','FAILED') NOT NULL DEFAULT 'PROCESSING',
    booking_id        BIGINT UNSIGNED NULL,
    UNIQUE KEY uk_idempotency_key (idempotency_key),
    UNIQUE KEY uk_idempotency_booking (booking_id),
    CONSTRAINT fk_idempotency_booking
        FOREIGN KEY (booking_id) REFERENCES bookings(id)
) ENGINE=InnoDB;
