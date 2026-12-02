package db;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.Date;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;

import gui.seller.Order;
import gui.seller.Product;
import gui.seller.Seller;
import model.Account;
import model.CartItems;
import model.Voucher;

public final class DatabaseManager {

    private static final String DB_URL =
            "jdbc:mysql://localhost:3306/shippidie_db?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=Asia/Manila";
    private static final String DB_USER = "shippidie_user";
    private static final String DB_PASSWORD = "shippidie123";

    public static final String[] SHOPPING_CATEGORIES = {
        "Electronics & Gadgets",
        "Fashion & Apparel",
        "Home & Living",
        "Beauty & Personal Care",
        "Sports & Outdoors",
        "Books & Stationery",
        "Toys & Collectibles",
        "Food & Beverages"
    };

    private DatabaseManager() { }

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(DB_URL, DB_USER, DB_PASSWORD);
    }

    // ==================== PRODUCTS ====================

    public static List<Product> loadAllProducts() {
        List<Product> products = new ArrayList<>();
        String sql = "SELECT product_id, seller_id, name, category, price, stock, rating, description, image_path, colors "
                   + "FROM products ORDER BY created_at ASC";

        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                products.add(new Product(
                        rs.getString("product_id"),
                        rs.getString("seller_id"),
                        rs.getString("name"),
                        rs.getString("category"),
                        rs.getDouble("price"),
                        rs.getInt("stock"),
                        rs.getDouble("rating"),
                        rs.getString("description"),
                        rs.getString("image_path"),
                        rs.getString("colors")
                ));
            }
        } catch (SQLException e) {
            System.err.println("[DB] Could not load products: " + e.getMessage());
        }
        return products;
    }

    public static List<Product> loadProductsBySellerEmail(String sellerEmail) {
        List<Product> products = new ArrayList<>();
        String sql = "SELECT p.product_id, p.seller_id, p.name, p.category, p.price, p.stock, p.rating, p.description, p.image_path, p.colors "
                   + "FROM products p "
                   + "JOIN sellers s ON p.seller_id = s.seller_id "
                   + "WHERE s.email = ? ORDER BY p.created_at ASC";

        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, sellerEmail.trim().toLowerCase());
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    products.add(new Product(
                            rs.getString("product_id"),
                            rs.getString("seller_id"),
                            rs.getString("name"),
                            rs.getString("category"),
                            rs.getDouble("price"),
                            rs.getInt("stock"),
                            rs.getDouble("rating"),
                            rs.getString("description"),
                            rs.getString("image_path"),
                            rs.getString("colors")
                    ));
                }
            }
        } catch (SQLException e) {
            System.err.println("[DB] Could not load seller products: " + e.getMessage());
        }
        return products;
    }

    public static void saveProduct(Product p) throws SQLException {
        String sql = "INSERT INTO products (product_id, seller_id, name, category, price, stock, rating, description, image_path, colors) "
                   + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?) "
                   + "ON DUPLICATE KEY UPDATE name = VALUES(name), category = VALUES(category), price = VALUES(price), "
                   + "stock = VALUES(stock), rating = VALUES(rating), description = VALUES(description), image_path = VALUES(image_path), colors = VALUES(colors)";

        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, p.getId());
            ps.setString(2, p.getSellerId() != null && !p.getSellerId().isEmpty() ? p.getSellerId() : "SLR-001");
            ps.setString(3, p.getName());
            ps.setString(4, p.getCategory());
            ps.setDouble(5, p.getPrice());
            ps.setInt(6, p.getStock());
            ps.setDouble(7, p.getRating() > 0 ? p.getRating() : 4.80);
            ps.setString(8, p.getDescription());
            ps.setString(9, p.getImagePath());
            ps.setString(10, p.getColors());
            ps.executeUpdate();
        }
    }

    public static String getProductImagePath(String productId) {
        String sql = "SELECT image_path FROM products WHERE product_id = ?";
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, productId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    String path = rs.getString("image_path");
                    return path != null ? path : "";
                }
            }
        } catch (SQLException ignored) { }
        return "";
    }

    public static String getProductColors(String productId) {
        String sql = "SELECT colors FROM products WHERE product_id = ?";
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, productId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    String c = rs.getString("colors");
                    return (c != null && !c.trim().isEmpty()) ? c : "Black,White";
                }
            }
        } catch (SQLException ignored) { }
        return "Black,White";
    }

    public static void deleteProduct(String productId) throws SQLException {
        String sql = "DELETE FROM products WHERE product_id = ?";
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, productId);
            ps.executeUpdate();
        }
    }

    public static void clearAllProducts() throws SQLException {
        String sql = "DELETE FROM products";
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.executeUpdate();
        }
    }

    // ==================== USERS, AUTH & SETTINGS ====================

    public static boolean emailExists(String email) throws SQLException {
        String sql = "SELECT 1 FROM users WHERE email = ?";
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, email.trim().toLowerCase());
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    public static Account registerUser(String fullName, String email, String password, String role)
            throws SQLException {
        String cleanEmail = email.trim().toLowerCase();
        String cleanName = (fullName == null || fullName.trim().isEmpty())
                ? cleanEmail.split("@")[0]
                : fullName.trim();
        String cleanRole = (role == null || role.trim().isEmpty())
                ? "BUYER"
                : role.trim().toUpperCase();
        String userId = "USR-" + (100 + new Random().nextInt(900))
                      + (System.currentTimeMillis() % 1000);

        String sql = "INSERT INTO users (user_id, full_name, email, password, role) VALUES (?, ?, ?, ?, ?)";
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, userId);
            ps.setString(2, cleanName);
            ps.setString(3, cleanEmail);
            ps.setString(4, password);
            ps.setString(5, cleanRole);
            ps.executeUpdate();
        }
        return new Account(userId, cleanName, cleanEmail, cleanRole, "", "");
    }

    public static Account authenticateUser(String email, String password) throws SQLException {
        String sql = "SELECT user_id, full_name, email, role, phone, address, currency, language, default_payment, saved_notes "
                   + "FROM users WHERE email = ? AND password = ?";

        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, email.trim().toLowerCase());
            ps.setString(2, password);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return new Account(
                            rs.getString("user_id"),
                            rs.getString("full_name"),
                            rs.getString("email"),
                            rs.getString("role"),
                            rs.getString("phone"),
                            rs.getString("address"),
                            rs.getString("currency"),
                            rs.getString("language"),
                            rs.getString("default_payment"),
                            rs.getString("saved_notes")
                    );
                }
            }
        }
        return null;
    }

    public static boolean verifyUserPassword(String userId, String password) throws SQLException {
        String sql = "SELECT 1 FROM users WHERE user_id = ? AND password = ?";
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, userId);
            ps.setString(2, password);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    public static void updateBuyerAccountSettings(String userId, String fullName, String phone,
                                                  String address, String defaultPayment, String savedNotes)
            throws SQLException {
        String sql = "UPDATE users SET full_name = ?, phone = ?, address = ?, default_payment = ?, saved_notes = ? "
                   + "WHERE user_id = ?";
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, fullName);
            ps.setString(2, phone);
            ps.setString(3, address);
            ps.setString(4, defaultPayment);
            ps.setString(5, savedNotes);
            ps.setString(6, userId);
            ps.executeUpdate();
        }
    }

    public static void updateBuyerGeneralSettings(String userId, String currency, String language)
            throws SQLException {
        String sql = "UPDATE users SET currency = ?, language = ? WHERE user_id = ?";
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, currency);
            ps.setString(2, language);
            ps.setString(3, userId);
            ps.executeUpdate();
        }
    }

    public static Seller upgradeUserToSeller(String userId, String storeName, String ownerName,
                                             String email, String phone, String address)
            throws SQLException {
        String sellerId = "SLR-" + (100 + new Random().nextInt(900))
                        + (System.currentTimeMillis() % 1000);
        try (Connection conn = getConnection()) {
            conn.setAutoCommit(false);
            try {
                try (PreparedStatement upUser = conn.prepareStatement("UPDATE users SET role = 'SELLER' WHERE user_id = ?")) {
                    upUser.setString(1, userId);
                    upUser.executeUpdate();
                }
                String insertSeller = "INSERT INTO sellers (seller_id, user_id, store_name, owner_name, email, phone, address, is_verified) "
                                    + "VALUES (?, ?, ?, ?, ?, ?, ?, TRUE)";
                try (PreparedStatement insSeller = conn.prepareStatement(insertSeller)) {
                    insSeller.setString(1, sellerId);
                    insSeller.setString(2, userId);
                    insSeller.setString(3, storeName);
                    insSeller.setString(4, ownerName);
                    insSeller.setString(5, email);
                    insSeller.setString(6, phone);
                    insSeller.setString(7, address);
                    insSeller.executeUpdate();
                }
                conn.commit();
            } catch (SQLException ex) {
                conn.rollback();
                throw ex;
            } finally {
                conn.setAutoCommit(true);
            }
        }
        return loadSeller(sellerId);
    }

    // ==================== SELLERS ====================

    public static Seller loadSeller(String sellerId) {
        if (sellerId == null || sellerId.trim().isEmpty()) {
            return null;
        }
        String sql = "SELECT seller_id, store_name, owner_name, email, phone, address "
                   + "FROM sellers WHERE seller_id = ? LIMIT 1";
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, sellerId.trim());
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    String phone = rs.getString("phone");
                    String address = rs.getString("address");
                    return new Seller(
                            rs.getString("seller_id"),
                            rs.getString("store_name"),
                            rs.getString("owner_name"),
                            rs.getString("email"),
                            (phone == null || phone.trim().isEmpty()) ? "N/A" : phone,
                            (address == null || address.trim().isEmpty()) ? "N/A" : address
                    );
                }
            }
        } catch (SQLException e) {
            System.err.println("[DB] Could not load seller: " + e.getMessage());
        }
        return null;
    }

    public static Seller loadSellerByUser(Account account) {
        if (account == null) {
            return null;
        }
        String sql = "SELECT seller_id, store_name, owner_name, email, phone, address "
                   + "FROM sellers WHERE user_id = ? OR email = ? LIMIT 1";
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, account.getUserId());
            ps.setString(2, account.getEmail());
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    String phone = rs.getString("phone");
                    String address = rs.getString("address");
                    return new Seller(
                            rs.getString("seller_id"),
                            rs.getString("store_name"),
                            rs.getString("owner_name"),
                            rs.getString("email"),
                            (phone == null || phone.trim().isEmpty()) ? "N/A" : phone,
                            (address == null || address.trim().isEmpty()) ? "N/A" : address
                    );
                }
            }
        } catch (SQLException e) {
            System.err.println("[DB] Could not load seller for user: " + e.getMessage());
        }
        return null;
    }

    public static void saveSellerForUser(String sellerId, String userId, String storeName,
                                         String ownerName, String email, String phone, String address)
            throws SQLException {
        String sql = "INSERT INTO sellers (seller_id, user_id, store_name, owner_name, email, phone, address) "
                   + "VALUES (?, ?, ?, ?, ?, ?, ?) "
                   + "ON DUPLICATE KEY UPDATE "
                   + "user_id = VALUES(user_id), store_name = VALUES(store_name), owner_name = VALUES(owner_name), "
                   + "email = VALUES(email), phone = VALUES(phone), address = VALUES(address)";
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, sellerId);
            ps.setString(2, userId);
            ps.setString(3, storeName);
            ps.setString(4, ownerName);
            ps.setString(5, email);
            ps.setString(6, phone);
            ps.setString(7, address);
            ps.executeUpdate();
        }
    }

    // ==================== CART ITEMS ====================

    public static List<CartItems> loadCartItems(String userId) {
        List<CartItems> items = new ArrayList<>();
        if (userId == null || userId.trim().isEmpty()) {
            return items;
        }
        String sql = "SELECT c.cart_item_id, c.user_id, c.product_id, c.selected_color, c.quantity, "
                   + "p.name, p.seller_id, p.category, p.price, p.stock, p.image_path, p.colors "
                   + "FROM cart_items c "
                   + "JOIN products p ON c.product_id = p.product_id "
                   + "WHERE c.user_id = ? ORDER BY c.created_at ASC";

        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    items.add(new CartItems(
                            rs.getInt("cart_item_id"),
                            rs.getString("user_id"),
                            rs.getString("product_id"),
                            rs.getString("name"),
                            rs.getString("seller_id"),
                            rs.getString("category"),
                            rs.getDouble("price"),
                            rs.getInt("stock"),
                            rs.getString("image_path"),
                            rs.getString("selected_color"),
                            rs.getString("colors"),
                            rs.getInt("quantity")
                    ));
                }
            }
        } catch (SQLException e) {
            System.err.println("[DB] Could not load cart items: " + e.getMessage());
        }
        return items;
    }

    public static void addToCart(String userId, String productId, String selectedColor, int quantity)
            throws SQLException {
        String color = (selectedColor == null || selectedColor.trim().isEmpty()) ? "Default" : selectedColor.trim();
        String sql = "INSERT INTO cart_items (user_id, product_id, selected_color, quantity) "
                   + "VALUES (?, ?, ?, ?) "
                   + "ON DUPLICATE KEY UPDATE quantity = quantity + VALUES(quantity)";
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, userId);
            ps.setString(2, productId);
            ps.setString(3, color);
            ps.setInt(4, Math.max(1, quantity));
            ps.executeUpdate();
        }
    }

    public static void updateCartQuantity(int cartItemId, int quantity) throws SQLException {
        if (quantity <= 0) {
            removeCartItem(cartItemId);
            return;
        }
        String sql = "UPDATE cart_items SET quantity = ? WHERE cart_item_id = ?";
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, quantity);
            ps.setInt(2, cartItemId);
            ps.executeUpdate();
        }
    }

    public static void removeCartItem(int cartItemId) throws SQLException {
        String sql = "DELETE FROM cart_items WHERE cart_item_id = ?";
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, cartItemId);
            ps.executeUpdate();
        }
    }

    public static void clearUserCart(String userId) throws SQLException {
        String sql = "DELETE FROM cart_items WHERE user_id = ?";
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, userId);
            ps.executeUpdate();
        }
    }

    // ==================== VOUCHERS ====================

    public static List<Voucher> loadAllVouchers() {
        List<Voucher> vouchers = new ArrayList<>();
        String sql = "SELECT voucher_code, description, discount_type, discount_value, min_spend, "
                   + "max_discount, usage_limit, used_count, applicable_category, is_active "
                   + "FROM vouchers ORDER BY created_at DESC";
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                vouchers.add(new Voucher(
                        rs.getString("voucher_code"),
                        rs.getString("description"),
                        rs.getString("discount_type"),
                        rs.getDouble("discount_value"),
                        rs.getDouble("min_spend"),
                        rs.getDouble("max_discount"),
                        rs.getInt("usage_limit"),
                        rs.getInt("used_count"),
                        rs.getString("applicable_category"),
                        rs.getBoolean("is_active")
                ));
            }
        } catch (SQLException e) {
            System.err.println("[DB] Could not load vouchers: " + e.getMessage());
        }
        return vouchers;
    }

    public static List<Voucher> loadActiveVouchers() {
        List<Voucher> active = new ArrayList<>();
        for (Voucher v : loadAllVouchers()) {
            if (v.isAvailable()) {
                active.add(v);
            }
        }
        return active;
    }

    public static void saveVoucher(Voucher v) throws SQLException {
        String sql = "INSERT INTO vouchers (voucher_code, description, discount_type, discount_value, "
                   + "min_spend, max_discount, usage_limit, used_count, applicable_category, is_active) "
                   + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?) "
                   + "ON DUPLICATE KEY UPDATE "
                   + "description = VALUES(description), discount_type = VALUES(discount_type), "
                   + "discount_value = VALUES(discount_value), min_spend = VALUES(min_spend), "
                   + "max_discount = VALUES(max_discount), usage_limit = VALUES(usage_limit), "
                   + "applicable_category = VALUES(applicable_category), is_active = VALUES(is_active)";
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, v.getCode());
            ps.setString(2, v.getDescription());
            ps.setString(3, v.getDiscountType());
            ps.setDouble(4, v.getDiscountValue());
            ps.setDouble(5, v.getMinSpend());
            ps.setDouble(6, v.getMaxDiscount());
            ps.setInt(7, v.getUsageLimit());
            ps.setInt(8, v.getUsedCount());
            ps.setString(9, v.getApplicableCategory());
            ps.setBoolean(10, v.isActive());
            ps.executeUpdate();
        }
    }

    public static void toggleVoucherActive(String code, boolean active) throws SQLException {
        String sql = "UPDATE vouchers SET is_active = ? WHERE voucher_code = ?";
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setBoolean(1, active);
            ps.setString(2, code);
            ps.executeUpdate();
        }
    }

    public static void deleteVoucher(String code) throws SQLException {
        String sql = "DELETE FROM vouchers WHERE voucher_code = ?";
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, code);
            ps.executeUpdate();
        }
    }

    // ==================== ORDERS & CHECKOUT TRANSACTION ====================

    public static String saveCheckoutOrder(String userId, List<CartItems> items, double subtotalPhp,
                                           double shippingFeePhp, double discountPhp, double totalPhp,
                                           String courier, String paymentMethod, String paymentAccount,
                                           String voucherCode) throws SQLException {
        String orderId = "ORD-" + (1000 + new Random().nextInt(9000)) + (System.currentTimeMillis() % 1000);
        String insertOrderSql = "INSERT INTO orders (order_id, user_id, subtotal, shipping_fee, discount_amount, "
                              + "total_price, courier, payment_method, payment_account, voucher_code, status, created_at) "
                              + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, 'PAID', ?)";
        String insertItemSql = "INSERT INTO order_items (order_id, product_id, product_name, selected_color, unit_price, quantity) "
                             + "VALUES (?, ?, ?, ?, ?, ?)";
        String deductStockSql = "UPDATE products SET stock = stock - ? WHERE product_id = ? AND stock >= ?";
        String deleteCartSql = "DELETE FROM cart_items WHERE cart_item_id = ?";
        String bumpVoucherSql = "UPDATE vouchers SET used_count = used_count + 1 WHERE voucher_code = ?";

        Connection conn = null;
        try {
            conn = getConnection();
            conn.setAutoCommit(false);

            try (PreparedStatement orderPs = conn.prepareStatement(insertOrderSql)) {
                orderPs.setString(1, orderId);
                orderPs.setString(2, userId);
                orderPs.setDouble(3, subtotalPhp);
                orderPs.setDouble(4, shippingFeePhp);
                orderPs.setDouble(5, discountPhp);
                orderPs.setDouble(6, totalPhp);
                orderPs.setString(7, courier);
                orderPs.setString(8, paymentMethod);
                orderPs.setString(9, paymentAccount != null ? paymentAccount : "");
                orderPs.setString(10, voucherCode != null ? voucherCode : "");
                orderPs.setTimestamp(11, new Timestamp(System.currentTimeMillis()));
                orderPs.executeUpdate();
            }

            try (PreparedStatement itemPs = conn.prepareStatement(insertItemSql);
                 PreparedStatement stockPs = conn.prepareStatement(deductStockSql);
                 PreparedStatement cartPs = conn.prepareStatement(deleteCartSql)) {

                for (CartItems item : items) {
                    stockPs.setInt(1, item.getQuantity());
                    stockPs.setString(2, item.getProductId());
                    stockPs.setInt(3, item.getQuantity());
                    if (stockPs.executeUpdate() == 0) {
                        throw new SQLException("Insufficient stock for: " + item.getProductName());
                    }

                    itemPs.setString(1, orderId);
                    itemPs.setString(2, item.getProductId());
                    itemPs.setString(3, item.getProductName());
                    itemPs.setString(4, item.getSelectedColor());
                    itemPs.setDouble(5, item.getUnitPrice());
                    itemPs.setInt(6, item.getQuantity());
                    itemPs.addBatch();

                    if (item.getCartItemId() > 0) {
                        cartPs.setInt(1, item.getCartItemId());
                        cartPs.addBatch();
                    }
                }
                itemPs.executeBatch();
                cartPs.executeBatch();
            }

            if (voucherCode != null && !voucherCode.trim().isEmpty()) {
                try (PreparedStatement vPs = conn.prepareStatement(bumpVoucherSql)) {
                    vPs.setString(1, voucherCode.trim().toUpperCase());
                    vPs.executeUpdate();
                }
            }

            conn.commit();
            return orderId;
        } catch (SQLException ex) {
            if (conn != null) {
                try {
                    conn.rollback();
                } catch (SQLException ignored) { }
            }
            throw ex;
        } finally {
            if (conn != null) {
                try {
                    conn.setAutoCommit(true);
                    conn.close();
                } catch (SQLException ignored) { }
            }
        }
    }

    public static List<Order> loadAllOrders() {
        Map<String, Order> orderMap = new LinkedHashMap<>();
        String sql = "SELECT o.order_id, o.user_id, o.total_price, o.status, o.created_at, "
                   + "oi.product_id, oi.product_name, oi.unit_price, oi.quantity "
                   + "FROM orders o "
                   + "LEFT JOIN order_items oi ON o.order_id = oi.order_id "
                   + "ORDER BY o.created_at DESC";

        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                String orderId = rs.getString("order_id");
                Order order = orderMap.get(orderId);
                if (order == null) {
                    Timestamp ts = rs.getTimestamp("created_at");
                    Date createdAt = ts != null ? new Date(ts.getTime()) : new Date();
                    order = Order.fromDatabase(
                            orderId,
                            rs.getString("user_id"),
                            rs.getDouble("total_price"),
                            createdAt,
                            rs.getString("status")
                    );
                    orderMap.put(orderId, order);
                }

                String prodId = rs.getString("product_id");
                if (prodId != null) {
                    order.addDatabaseItem(
                            prodId,
                            rs.getString("product_name"),
                            rs.getDouble("unit_price"),
                            rs.getInt("quantity")
                    );
                }
            }
        } catch (SQLException e) {
            System.err.println("[DB] Could not load orders: " + e.getMessage());
        }
        return new ArrayList<>(orderMap.values());
    }
}