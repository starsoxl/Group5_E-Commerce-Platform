CREATE DATABASE IF NOT EXISTS shippidie_db
  CHARACTER SET utf8mb4
  COLLATE utf8mb4_unicode_ci;

CREATE USER IF NOT EXISTS 'shippidie_user'@'localhost' IDENTIFIED BY 'shippidie123';
GRANT ALL PRIVILEGES ON shippidie_db.* TO 'shippidie_user'@'localhost';
FLUSH PRIVILEGES;

USE shippidie_db;

SET FOREIGN_KEY_CHECKS = 0;
DROP TABLE IF EXISTS order_items;
DROP TABLE IF EXISTS orders;
DROP TABLE IF EXISTS cart_items;
DROP TABLE IF EXISTS vouchers;
DROP TABLE IF EXISTS products;
DROP TABLE IF EXISTS sellers;
DROP TABLE IF EXISTS users;
SET FOREIGN_KEY_CHECKS = 1;

-- ==================== USERS ====================
CREATE TABLE users (
    user_id VARCHAR(50) PRIMARY KEY,
    full_name VARCHAR(150) NOT NULL,
    email VARCHAR(150) NOT NULL UNIQUE,
    password VARCHAR(255) NOT NULL,
    role ENUM('BUYER', 'SELLER', 'ADMIN') NOT NULL DEFAULT 'BUYER',
    phone VARCHAR(50) DEFAULT '',
    address TEXT,
    currency VARCHAR(10) NOT NULL DEFAULT 'PHP',
    language VARCHAR(50) NOT NULL DEFAULT 'English',
    default_payment VARCHAR(50) NOT NULL DEFAULT 'Cash on Delivery',
    saved_notes TEXT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- ==================== SELLERS ====================
CREATE TABLE sellers (
    seller_id VARCHAR(50) PRIMARY KEY,
    user_id VARCHAR(50),
    store_name VARCHAR(150) NOT NULL,
    owner_name VARCHAR(150) NOT NULL,
    email VARCHAR(150) NOT NULL,
    phone VARCHAR(50),
    address TEXT,
    is_verified BOOLEAN NOT NULL DEFAULT TRUE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_seller_user FOREIGN KEY (user_id) REFERENCES users(user_id) ON DELETE SET NULL
);

-- ==================== PRODUCTS ====================
CREATE TABLE products (
    product_id VARCHAR(50) PRIMARY KEY,
    seller_id VARCHAR(50) NOT NULL,
    name VARCHAR(255) NOT NULL,
    category VARCHAR(100) NOT NULL,
    price DECIMAL(10, 2) NOT NULL,
    stock INT NOT NULL DEFAULT 0,
    rating DECIMAL(3, 2) NOT NULL DEFAULT 0.00,
    description TEXT,
    image_path VARCHAR(500) DEFAULT '',
    colors VARCHAR(255) DEFAULT 'Black,White',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_product_seller FOREIGN KEY (seller_id) REFERENCES sellers(seller_id) ON DELETE CASCADE
);

-- ==================== CART ITEMS ====================
CREATE TABLE cart_items (
    cart_item_id INT AUTO_INCREMENT PRIMARY KEY,
    user_id VARCHAR(50) NOT NULL,
    product_id VARCHAR(50) NOT NULL,
    selected_color VARCHAR(100) NOT NULL DEFAULT 'Default',
    quantity INT NOT NULL DEFAULT 1,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    UNIQUE KEY uq_user_product_color (user_id, product_id, selected_color),
    CONSTRAINT fk_cart_user FOREIGN KEY (user_id) REFERENCES users(user_id) ON DELETE CASCADE,
    CONSTRAINT fk_cart_product FOREIGN KEY (product_id) REFERENCES products(product_id) ON DELETE CASCADE
);

-- ==================== ORDERS & ORDER ITEMS ====================
CREATE TABLE orders (
    order_id VARCHAR(50) PRIMARY KEY,
    user_id VARCHAR(50) NOT NULL,
    subtotal DECIMAL(10, 2) NOT NULL DEFAULT 0.00,
    shipping_fee DECIMAL(10, 2) NOT NULL DEFAULT 59.00,
    discount_amount DECIMAL(10, 2) NOT NULL DEFAULT 0.00,
    total_price DECIMAL(10, 2) NOT NULL,
    courier VARCHAR(100) NOT NULL DEFAULT 'J&T Express',
    payment_method VARCHAR(50) NOT NULL DEFAULT 'Cash on Delivery',
    payment_account VARCHAR(100) DEFAULT '',
    voucher_code VARCHAR(50) DEFAULT '',
    status VARCHAR(50) NOT NULL DEFAULT 'PAID',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE order_items (
    item_id INT AUTO_INCREMENT PRIMARY KEY,
    order_id VARCHAR(50) NOT NULL,
    product_id VARCHAR(50) NOT NULL,
    product_name VARCHAR(255) NOT NULL,
    selected_color VARCHAR(100) DEFAULT 'Default',
    unit_price DECIMAL(10, 2) NOT NULL,
    quantity INT NOT NULL,
    CONSTRAINT fk_item_order FOREIGN KEY (order_id) REFERENCES orders(order_id) ON DELETE CASCADE
);

-- ==================== VOUCHERS ====================
CREATE TABLE vouchers (
    voucher_code VARCHAR(50) PRIMARY KEY,
    description VARCHAR(255) NOT NULL DEFAULT '',
    discount_type ENUM('FIXED', 'PERCENT') NOT NULL DEFAULT 'FIXED',
    discount_value DECIMAL(10, 2) NOT NULL,
    min_spend DECIMAL(10, 2) NOT NULL DEFAULT 0.00,
    max_discount DECIMAL(10, 2) NOT NULL DEFAULT 0.00,
    usage_limit INT NOT NULL DEFAULT 100,
    used_count INT NOT NULL DEFAULT 0,
    applicable_category VARCHAR(100) NOT NULL DEFAULT 'ALL',
    is_active BOOLEAN NOT NULL DEFAULT TRUE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- ==================== BUYER SETTINGS TABLES (Added for Java DAO compatibility) ====================
CREATE TABLE IF NOT EXISTS buyer_addresses (
    user_id VARCHAR(50) PRIMARY KEY,
    recipient_name VARCHAR(150) NOT NULL,
    contact_number VARCHAR(50) NOT NULL,
    street_barangay VARCHAR(255) NOT NULL,
    city_province VARCHAR(255) NOT NULL,
    label VARCHAR(50) DEFAULT 'Home',
    CONSTRAINT fk_address_user FOREIGN KEY (user_id) REFERENCES users(user_id) ON DELETE CASCADE
);

CREATE TABLE IF NOT EXISTS buyer_payment_methods (
    user_id VARCHAR(50) PRIMARY KEY,
    default_method VARCHAR(50) NOT NULL DEFAULT 'Cash on Delivery',
    gcash_number VARCHAR(50) DEFAULT '',
    card_holder VARCHAR(150) DEFAULT '',
    card_number VARCHAR(50) DEFAULT '',
    card_expiry VARCHAR(20) DEFAULT '',
    CONSTRAINT fk_payment_user FOREIGN KEY (user_id) REFERENCES users(user_id) ON DELETE CASCADE
);

CREATE TABLE IF NOT EXISTS buyer_general_settings (
    user_id VARCHAR(50) PRIMARY KEY,
    language VARCHAR(50) NOT NULL DEFAULT 'English',
    region VARCHAR(100) NOT NULL DEFAULT 'Philippines',
    currency VARCHAR(50) NOT NULL DEFAULT '₱ PHP (Philippine Peso)',
    order_updates BOOLEAN NOT NULL DEFAULT TRUE,
    promo_alerts BOOLEAN NOT NULL DEFAULT TRUE,
    cart_reminders BOOLEAN NOT NULL DEFAULT FALSE,
    email_receipts BOOLEAN NOT NULL DEFAULT TRUE,
    preferred_courier VARCHAR(100) NOT NULL DEFAULT 'Standard Local (SPX / J&T)',
    auto_voucher BOOLEAN NOT NULL DEFAULT TRUE,
    show_out_of_stock BOOLEAN NOT NULL DEFAULT TRUE,
    keep_logged_in BOOLEAN NOT NULL DEFAULT TRUE,
    save_history BOOLEAN NOT NULL DEFAULT TRUE,
    CONSTRAINT fk_gen_settings_user FOREIGN KEY (user_id) REFERENCES users(user_id) ON DELETE CASCADE
);

-- ==================== STARTER ACCOUNTS ====================
INSERT INTO users (user_id, full_name, email, password, role, phone, address, currency, language, default_payment, saved_notes) VALUES
('ADM-001', 'Shippidie Admin', 'admin@shippidie.ph', 'admin123', 'ADMIN', '09170000001', 'Biñan, Laguna', 'PHP', 'English', 'Cash on Delivery', ''),
('USR-001', 'Sample Buyer', 'buyer@shippidie.com', 'buyer123', 'BUYER', '09170000002', 'Biñan, Laguna', 'PHP', 'English', 'GCash', 'Leave package at front gate'),
('USR-002', 'Sample Seller', 'seller@shippidie.com', 'seller123', 'SELLER', '09170000003', 'Biñan, Laguna', 'PHP', 'English', 'Cash on Delivery', '');

INSERT INTO sellers (seller_id, user_id, store_name, owner_name, email, phone, address, is_verified) VALUES
('SLR-001', 'USR-002', 'Shippidie Official Store', 'Sample Seller', 'seller@shippidie.com', '09170000003', 'Biñan, Laguna', TRUE);

-- ==================== DEFAULT PRODUCTS UNDER seller@shippidie.com ====================
INSERT INTO products (product_id, seller_id, name, category, price, stock, rating, description, image_path, colors) VALUES
('PRD-001', 'SLR-001', 'Wireless Mechanical Keyboard', 'Electronics & Gadgets', 2499.00, 15, 4.80, 'Compact 75% hot-swappable mechanical keyboard with RGB backlight and dual-mode wireless connectivity.', '', 'Black,White'),
('PRD-002', 'SLR-001', 'Heavyweight Canvas Tote Bag', 'Fashion & Apparel', 349.00, 40, 4.60, 'Durable everyday canvas tote bag with reinforced straps and inner organizer pocket.', '', 'Black,White,Beige'),
('PRD-003', 'SLR-001', 'Insulated Stainless Tumbler 32oz', 'Home & Living', 599.00, 25, 4.90, 'Double-wall vacuum insulated stainless tumbler that keeps beverages cold for 24 hours.', '', 'Black,Blue,Pink');

-- ==================== PRE-SET CART FOR buyer@shippidie.com ONLY ====================
INSERT INTO cart_items (user_id, product_id, selected_color, quantity) VALUES
('USR-001', 'PRD-001', 'Black', 1),
('USR-001', 'PRD-002', 'White', 2),
('USR-001', 'PRD-003', 'Black', 1);

-- ==================== STARTER VOUCHERS ====================
INSERT INTO vouchers (voucher_code, description, discount_type, discount_value, min_spend, max_discount, usage_limit, used_count, applicable_category, is_active) VALUES
('WELCOME50', 'PHP 50 off for orders PHP 300 and above', 'FIXED', 50.00, 300.00, 50.00, 100, 0, 'ALL', TRUE),
('SHIPPIDIE10', '10% off sitewide (capped at PHP 250)', 'PERCENT', 10.00, 500.00, 250.00, 50, 0, 'ALL', TRUE),
('TECH150', 'PHP 150 off Electronics & Gadgets', 'FIXED', 150.00, 1000.00, 150.00, 30, 0, 'Electronics & Gadgets', TRUE);