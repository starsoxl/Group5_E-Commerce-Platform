-- ============================================================
-- SHIPPIDIE E-COMMERCE PLATFORM - CLEAN MYSQL SCHEMA
-- ============================================================

DROP DATABASE IF EXISTS shippidie_db;
DROP DATABASE IF EXISTS shippidie;
CREATE DATABASE shippidie
  CHARACTER SET utf8mb4
  COLLATE utf8mb4_unicode_ci;

DROP USER IF EXISTS 'shippidie_user'@'localhost';
CREATE USER 'shippidie_user'@'localhost' IDENTIFIED BY 'shippidie123';
GRANT ALL PRIVILEGES ON shippidie.* TO 'shippidie_user'@'localhost';
FLUSH PRIVILEGES;

USE shippidie;

-- ------------------------------------------------------------
-- 1. USERS (Buyers, Sellers, Admins)
-- ------------------------------------------------------------
CREATE TABLE users (
    user_id         VARCHAR(20) PRIMARY KEY,
    full_name       VARCHAR(120) NOT NULL,
    username        VARCHAR(60)  NOT NULL UNIQUE,
    email           VARCHAR(120) NOT NULL UNIQUE,
    password        VARCHAR(255) NOT NULL,
    phone           VARCHAR(30)  DEFAULT '',
    gender          VARCHAR(30)  DEFAULT '',
    date_of_birth   VARCHAR(30)  DEFAULT '',
    address         TEXT,
    currency        VARCHAR(10)  NOT NULL DEFAULT 'PHP',
    language        VARCHAR(30)  NOT NULL DEFAULT 'English',
    default_payment VARCHAR(60)  NOT NULL DEFAULT 'Cash on Delivery',
    saved_notes     TEXT,
    role            ENUM('BUYER', 'SELLER', 'ADMIN') NOT NULL DEFAULT 'BUYER',
    created_at      TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB;

-- ------------------------------------------------------------
-- 2. SELLERS (Linked 1-to-1 with a User account)
-- ------------------------------------------------------------
CREATE TABLE sellers (
    seller_id   VARCHAR(20) PRIMARY KEY,
    user_id     VARCHAR(20)  NOT NULL UNIQUE,
    store_name  VARCHAR(120) NOT NULL,
    owner_name  VARCHAR(120) NOT NULL,
    email       VARCHAR(120) NOT NULL,
    phone       VARCHAR(30)  NOT NULL,
    address     TEXT         NOT NULL,
    created_at  TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_sellers_user
        FOREIGN KEY (user_id) REFERENCES users(user_id)
        ON UPDATE CASCADE ON DELETE CASCADE
) ENGINE=InnoDB;

-- ------------------------------------------------------------
-- 3. PRODUCTS
-- ------------------------------------------------------------
CREATE TABLE products (
    product_id   VARCHAR(20) PRIMARY KEY,
    seller_id    VARCHAR(20)   NOT NULL,
    name         VARCHAR(150)  NOT NULL,
    category     VARCHAR(80)   NOT NULL,
    price        DECIMAL(10,2) NOT NULL CHECK (price >= 0),
    stock        INT           NOT NULL DEFAULT 0 CHECK (stock >= 0),
    rating       DECIMAL(3,2)  NOT NULL DEFAULT 0.00,
    rating_count INT           NOT NULL DEFAULT 0,
    description  TEXT,
    image_path   VARCHAR(500)  DEFAULT '',
    colors       VARCHAR(255)  NOT NULL DEFAULT 'Black,White',
    created_at   TIMESTAMP     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_products_seller
        FOREIGN KEY (seller_id) REFERENCES sellers(seller_id)
        ON UPDATE CASCADE ON DELETE CASCADE
) ENGINE=InnoDB;

-- ------------------------------------------------------------
-- 4. CART ITEMS
-- ------------------------------------------------------------
CREATE TABLE cart_items (
    cart_item_id       INT AUTO_INCREMENT PRIMARY KEY,
    user_id            VARCHAR(20)  NOT NULL,
    product_id         VARCHAR(20)  NOT NULL,
    selected_variation VARCHAR(60)  NOT NULL DEFAULT 'Default',
    quantity           INT          NOT NULL DEFAULT 1 CHECK (quantity > 0),
    selected           BOOLEAN      NOT NULL DEFAULT TRUE,
    added_at           TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_cart_user
        FOREIGN KEY (user_id) REFERENCES users(user_id)
        ON UPDATE CASCADE ON DELETE CASCADE,
    CONSTRAINT fk_cart_product
        FOREIGN KEY (product_id) REFERENCES products(product_id)
        ON UPDATE CASCADE ON DELETE CASCADE
) ENGINE=InnoDB;

-- ------------------------------------------------------------
-- 5. VOUCHERS
-- ------------------------------------------------------------
CREATE TABLE vouchers (
    code                VARCHAR(40) PRIMARY KEY,
    description         VARCHAR(255)  NOT NULL,
    discount_type       ENUM('FIXED', 'PERCENT') NOT NULL DEFAULT 'FIXED',
    discount_value      DECIMAL(10,2) NOT NULL CHECK (discount_value > 0),
    min_spend           DECIMAL(10,2) NOT NULL DEFAULT 0.00,
    max_discount        DECIMAL(10,2) NOT NULL DEFAULT 0.00,
    usage_limit         INT           NOT NULL DEFAULT 100,
    used_count          INT           NOT NULL DEFAULT 0,
    applicable_category VARCHAR(80)   NOT NULL DEFAULT 'ALL',
    active              BOOLEAN       NOT NULL DEFAULT TRUE
) ENGINE=InnoDB;

-- ------------------------------------------------------------
-- 6. ORDERS
-- ------------------------------------------------------------
CREATE TABLE orders (
    order_id               VARCHAR(20) PRIMARY KEY,
    user_id                VARCHAR(20)   NOT NULL,
    merchandise_subtotal   DECIMAL(10,2) NOT NULL,
    shipping_fee           DECIMAL(10,2) NOT NULL DEFAULT 59.00,
    voucher_discount       DECIMAL(10,2) NOT NULL DEFAULT 0.00,
    total_price            DECIMAL(10,2) NOT NULL,
    status                 VARCHAR(30)   NOT NULL DEFAULT 'PENDING',
    recipient_name         VARCHAR(120)  DEFAULT '',
    contact_number         VARCHAR(30)   DEFAULT '',
    delivery_address       TEXT,
    courier                VARCHAR(80)   DEFAULT '',
    payment_method         VARCHAR(60)   DEFAULT '',
    payment_account_masked VARCHAR(80)   DEFAULT '',
    voucher_code           VARCHAR(40)   DEFAULT '',
    created_at             TIMESTAMP     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_orders_user
        FOREIGN KEY (user_id) REFERENCES users(user_id)
        ON UPDATE CASCADE ON DELETE CASCADE
) ENGINE=InnoDB;

-- ------------------------------------------------------------
-- 7. ORDER ITEMS (Stores seller_id per line item for reports)
-- ------------------------------------------------------------
CREATE TABLE order_items (
    order_item_id INT AUTO_INCREMENT PRIMARY KEY,
    order_id      VARCHAR(20)   NOT NULL,
    product_id    VARCHAR(20)   NOT NULL,
    seller_id     VARCHAR(20)   NOT NULL,
    product_name  VARCHAR(150)  NOT NULL,
    unit_price    DECIMAL(10,2) NOT NULL,
    quantity      INT           NOT NULL CHECK (quantity > 0),
    CONSTRAINT fk_order_items_order
        FOREIGN KEY (order_id) REFERENCES orders(order_id)
        ON UPDATE CASCADE ON DELETE CASCADE,
    CONSTRAINT fk_order_items_product
        FOREIGN KEY (product_id) REFERENCES products(product_id)
        ON UPDATE CASCADE ON DELETE CASCADE
) ENGINE=InnoDB;

-- ------------------------------------------------------------
-- 8. PRODUCT RATINGS (One verified rating per delivered item)
-- ------------------------------------------------------------
CREATE TABLE product_ratings (
    rating_id  INT AUTO_INCREMENT PRIMARY KEY,
    user_id    VARCHAR(20) NOT NULL,
    order_id   VARCHAR(20) NOT NULL,
    product_id VARCHAR(20) NOT NULL,
    stars      INT         NOT NULL CHECK (stars BETWEEN 1 AND 5),
    created_at TIMESTAMP   NOT NULL DEFAULT CURRENT_TIMESTAMP,
    UNIQUE KEY uq_buyer_order_product (user_id, order_id, product_id),
    CONSTRAINT fk_ratings_user
        FOREIGN KEY (user_id) REFERENCES users(user_id)
        ON UPDATE CASCADE ON DELETE CASCADE,
    CONSTRAINT fk_ratings_order
        FOREIGN KEY (order_id) REFERENCES orders(order_id)
        ON UPDATE CASCADE ON DELETE CASCADE,
    CONSTRAINT fk_ratings_product
        FOREIGN KEY (product_id) REFERENCES products(product_id)
        ON UPDATE CASCADE ON DELETE CASCADE
) ENGINE=InnoDB;

-- ============================================================
-- INITIAL ADMIN ACCOUNT ONLY (USR-001)
-- ============================================================
INSERT INTO users (user_id, full_name, username, email, password, phone, address, role) VALUES
('USR-001', 'Shippidie Admin', 'admin', 'admin@shippidie.com', 'admin123', '', '', 'ADMIN');