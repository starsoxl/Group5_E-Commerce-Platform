package db;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.Date;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import gui.seller.Order;
import gui.seller.Product;
import gui.seller.Seller;
import model.Account;
import model.CartItems;
import model.Voucher;

public final class DatabaseManager {
    public static final String[] SHOPPING_CATEGORIES = {
        "Electronics & Gadgets", "Fashion & Apparel", "Home & Living",
        "Beauty & Personal Care", "Sports & Outdoors", "Books & Stationery",
        "Toys & Collectibles", "Food & Beverages"
    };

    private static boolean ratingSchemaChecked = false;

    private DatabaseManager() { }

    public static synchronized void ensureRatingSchema() {
        if (ratingSchemaChecked) return;
        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement()) {
            try {
                stmt.executeUpdate("ALTER TABLE products ADD COLUMN rating_count INT NOT NULL DEFAULT 0");
            } catch (SQLException ignored) {
                // Column already exists
            }
            stmt.executeUpdate(
                "CREATE TABLE IF NOT EXISTS product_ratings ("
                + "rating_id INT AUTO_INCREMENT PRIMARY KEY, "
                + "user_id VARCHAR(20) NOT NULL, "
                + "order_id VARCHAR(20) NOT NULL, "
                + "product_id VARCHAR(20) NOT NULL, "
                + "stars INT NOT NULL, "
                + "created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP, "
                + "UNIQUE KEY uq_user_order_product (user_id, order_id, product_id))"
            );
            ratingSchemaChecked = true;
        } catch (SQLException ex) {
            ex.printStackTrace();
        }
    }

    // --- PRODUCTS ---

    public static List<Product> loadAllProducts() {
        ensureRatingSchema();
        return queryProducts("SELECT * FROM products ORDER BY product_id ASC", null);
    }

    public static Product loadProductById(String productId) {
        if (productId == null || productId.trim().isEmpty()) return null;
        ensureRatingSchema();
        List<Product> list = queryProducts("SELECT * FROM products WHERE product_id = ?", productId.trim());
        return list.isEmpty() ? null : list.get(0);
    }

    public static List<Product> loadProductsBySellerId(String sellerId) {
        if (sellerId == null || sellerId.trim().isEmpty()) return new ArrayList<>();
        ensureRatingSchema();
        return queryProducts("SELECT * FROM products WHERE seller_id = ? ORDER BY product_id ASC", sellerId.trim());
    }

    public static List<Product> loadProductsBySellerEmail(String email) {
        if (email == null || email.trim().isEmpty()) return new ArrayList<>();
        ensureRatingSchema();
        String sql = "SELECT p.* FROM products p JOIN sellers s ON p.seller_id = s.seller_id "
                   + "WHERE LOWER(s.email) = LOWER(?) ORDER BY p.product_id ASC";
        return queryProducts(sql, email.trim());
    }

    private static List<Product> queryProducts(String sql, String param) {
        List<Product> list = new ArrayList<>();
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            if (param != null) ps.setString(1, param);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    int ratingCount = 0;
                    try {
                        ratingCount = rs.getInt("rating_count");
                    } catch (SQLException ignored) { }

                    double rating = rs.getDouble("rating");
                    if (ratingCount <= 0) {
                        rating = 0.0;
                    }

                    Product p = new Product(
                            rs.getString("product_id"), rs.getString("seller_id"),
                            rs.getString("name"), rs.getString("category"),
                            rs.getDouble("price"), rs.getInt("stock"),
                            rating, ratingCount, rs.getString("description"),
                            rs.getString("image_path"), rs.getString("colors"));
                    IdGenerator.observeProductId(p.getId());
                    list.add(p);
                }
            }
        } catch (SQLException ex) { ex.printStackTrace(); }
        return list;
    }

    public static void saveProduct(Product p) throws SQLException {
        if (p == null || p.getId() == null || !p.getId().matches("PRD-\\d{3,}"))
            throw new SQLException("Product ID must use PRD-### format.");
        ensureRatingSchema();
        IdGenerator.observeProductId(p.getId());
        String sql = "INSERT INTO products (product_id, seller_id, name, category, price, stock, rating, rating_count, description, image_path, colors) "
                   + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?) ON DUPLICATE KEY UPDATE "
                   + "seller_id=VALUES(seller_id), name=VALUES(name), category=VALUES(category), price=VALUES(price), "
                   + "stock=VALUES(stock), description=VALUES(description), image_path=VALUES(image_path), colors=VALUES(colors)";
        try (Connection conn = DatabaseConnection.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, p.getId()); ps.setString(2, p.getSellerId()); ps.setString(3, p.getName());
            ps.setString(4, p.getCategory()); ps.setDouble(5, p.getPrice()); ps.setInt(6, p.getStock());
            ps.setDouble(7, p.getRatingCount() > 0 ? p.getRating() : 0.0);
            ps.setInt(8, Math.max(0, p.getRatingCount()));
            ps.setString(9, p.getDescription());
            ps.setString(10, p.getImagePath()); ps.setString(11, p.getColors());
            ps.executeUpdate();
        }
    }

    public static boolean hasBuyerRatedProduct(String userId, String orderId, String productId) {
        if (userId == null || orderId == null || productId == null) return false;
        ensureRatingSchema();
        String sql = "SELECT 1 FROM product_ratings WHERE user_id=? AND order_id=? AND product_id=? LIMIT 1";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, userId.trim());
            ps.setString(2, orderId.trim());
            ps.setString(3, productId.trim());
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        } catch (SQLException ex) {
            return false;
        }
    }

    public static void submitProductRating(String userId, String orderId, String productId, int stars) throws SQLException {
        if (userId == null || userId.trim().isEmpty()) throw new SQLException("User ID is required.");
        if (orderId == null || orderId.trim().isEmpty()) throw new SQLException("Order ID is required.");
        if (productId == null || productId.trim().isEmpty()) throw new SQLException("Product ID is required.");
        if (stars < 1 || stars > 5) throw new SQLException("Rating must be between 1 and 5 stars.");

        ensureRatingSchema();
        try (Connection conn = DatabaseConnection.getConnection()) {
            conn.setAutoCommit(false);
            try {
                String ordCheck = "SELECT status FROM orders WHERE order_id=? AND user_id=? LIMIT 1";
                try (PreparedStatement ps = conn.prepareStatement(ordCheck)) {
                    ps.setString(1, orderId.trim());
                    ps.setString(2, userId.trim());
                    try (ResultSet rs = ps.executeQuery()) {
                        if (!rs.next()) throw new SQLException("Order not found for this buyer.");
                        String st = rs.getString("status");
                        if (st == null || (!"DELIVERED".equalsIgnoreCase(st.trim()) && !"COMPLETED".equalsIgnoreCase(st.trim()))) {
                            throw new SQLException("You can only rate items after the order is Delivered.");
                        }
                    }
                }

                String upsertRating = "INSERT INTO product_ratings (user_id, order_id, product_id, stars) "
                                    + "VALUES (?, ?, ?, ?) ON DUPLICATE KEY UPDATE stars=VALUES(stars)";
                try (PreparedStatement ps = conn.prepareStatement(upsertRating)) {
                    ps.setString(1, userId.trim());
                    ps.setString(2, orderId.trim());
                    ps.setString(3, productId.trim());
                    ps.setInt(4, stars);
                    ps.executeUpdate();
                }

                double avg = 0.0;
                int count = 0;
                String aggSql = "SELECT COALESCE(AVG(stars), 0) AS avg_rating, COUNT(*) AS cnt FROM product_ratings WHERE product_id=?";
                try (PreparedStatement ps = conn.prepareStatement(aggSql)) {
                    ps.setString(1, productId.trim());
                    try (ResultSet rs = ps.executeQuery()) {
                        if (rs.next()) {
                            avg = Math.round(rs.getDouble("avg_rating") * 10.0) / 10.0;
                            count = rs.getInt("cnt");
                        }
                    }
                }

                try (PreparedStatement ps = conn.prepareStatement("UPDATE products SET rating=?, rating_count=? WHERE product_id=?")) {
                    ps.setDouble(1, avg);
                    ps.setInt(2, count);
                    ps.setString(3, productId.trim());
                    ps.executeUpdate();
                }

                conn.commit();
            } catch (SQLException ex) {
                conn.rollback();
                throw ex;
            } finally {
                conn.setAutoCommit(true);
            }
        }
    }

    public static String getProductImagePath(String id) { Product p = loadProductById(id); return p == null ? "" : p.getImagePath(); }
    public static String getProductColors(String id) { Product p = loadProductById(id); return p == null ? "" : p.getColors(); }

    public static void deleteProduct(String id) throws SQLException {
        if (id == null || id.trim().isEmpty()) throw new SQLException("Product ID is required.");
        String cleanId = id.trim();
        try (Connection conn = DatabaseConnection.getConnection()) {
            conn.setAutoCommit(false);
            try {
                try (PreparedStatement psItems = conn.prepareStatement("DELETE FROM order_items WHERE product_id = ?")) {
                    psItems.setString(1, cleanId);
                    psItems.executeUpdate();
                }
                try (PreparedStatement ps = conn.prepareStatement("DELETE FROM products WHERE product_id = ?")) {
                    ps.setString(1, cleanId);
                    if (ps.executeUpdate() == 0) throw new SQLException("Product not found.");
                }
                conn.commit();
            } catch (SQLException ex) {
                conn.rollback();
                throw ex;
            } finally {
                conn.setAutoCommit(true);
            }
        }
    }

    public static void clearAllProducts() throws SQLException {
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement("DELETE FROM products")) { ps.executeUpdate(); }
    }

    // --- USERS & AUTH ---

    public static boolean emailExists(String email) {
        return existsQuery("SELECT 1 FROM users WHERE LOWER(email) = LOWER(?) LIMIT 1", email);
    }

    public static boolean usernameExists(String username) {
        return existsQuery("SELECT 1 FROM users WHERE LOWER(username) = LOWER(?) LIMIT 1", username);
    }

    private static boolean existsQuery(String sql, String val) {
        if (val == null || val.trim().isEmpty()) return false;
        try (Connection conn = DatabaseConnection.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, val.trim());
            try (ResultSet rs = ps.executeQuery()) { return rs.next(); }
        } catch (SQLException ex) { return false; }
    }

    public static Account registerUser(String fullName, String email, String password, String role) throws SQLException {
        return registerUser(fullName, "", email, "", password, role);
    }

    public static Account registerUser(String fullName, String username, String email, String phone,
            String password, String role) throws SQLException {
        if (fullName == null || fullName.trim().isEmpty() || email == null || email.trim().isEmpty() || password == null || password.isEmpty())
            throw new SQLException("Name, email, and password are required.");
        IdGenerator.syncFromDatabase();
        String cleanEmail = email.trim();
        String cleanUser = (username == null || username.trim().isEmpty()) ? cleanEmail.split("@")[0] : username.trim();
        if (emailExists(cleanEmail)) throw new SQLException("An account with this email already exists.");
        if (usernameExists(cleanUser)) throw new SQLException("That username is already taken.");

        String userId = IdGenerator.nextUserId();
        String cleanRole = (role == null || role.trim().isEmpty()) ? "BUYER" : role.trim().toUpperCase();
        String cleanPhone = phone == null ? "" : phone.trim();
        String sql = "INSERT INTO users (user_id, full_name, username, email, password, phone, address, currency, language, default_payment, saved_notes, role) "
                   + "VALUES (?, ?, ?, ?, ?, ?, '', 'PHP', 'English', 'Cash on Delivery', '', ?)";
        try (Connection conn = DatabaseConnection.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, userId); ps.setString(2, fullName.trim()); ps.setString(3, cleanUser);
            ps.setString(4, cleanEmail); ps.setString(5, password); ps.setString(6, cleanPhone); ps.setString(7, cleanRole);
            ps.executeUpdate();
        }
        Account acc = new Account(userId, fullName.trim(), cleanUser, cleanEmail, cleanRole, cleanPhone, "");
        ShippidieDAO.INSTANCE.registerInMemoryUser(userId, acc.getFullName(), acc.getEmail(), acc.getRole());
        return acc;
    }

    public static Account authenticateUser(String emailOrUsername, String password) throws SQLException {
        if (emailOrUsername == null || password == null) return null;
        IdGenerator.syncFromDatabase();
        String sql = "SELECT * FROM users WHERE (LOWER(email) = LOWER(?) OR LOWER(username) = LOWER(?)) AND password = ? LIMIT 1";
        try (Connection conn = DatabaseConnection.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, emailOrUsername.trim()); ps.setString(2, emailOrUsername.trim()); ps.setString(3, password);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    Account acc = mapAccount(rs);
                    ShippidieDAO.INSTANCE.registerInMemoryUser(acc.getUserId(), acc.getFullName(), acc.getEmail(), acc.getRole());
                    return acc;
                }
            }
        }
        return null;
    }

    public static Account loadAccountById(String userId) {
        if (userId == null || userId.trim().isEmpty()) return null;
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement("SELECT * FROM users WHERE user_id = ?")) {
            ps.setString(1, userId.trim());
            try (ResultSet rs = ps.executeQuery()) { if (rs.next()) return mapAccount(rs); }
        } catch (SQLException ex) { ex.printStackTrace(); }
        return null;
    }

    private static Account mapAccount(ResultSet rs) throws SQLException {
        Account acc = new Account(
                rs.getString("user_id"), rs.getString("full_name"), rs.getString("username"),
                rs.getString("email"), rs.getString("role"), rs.getString("phone"),
                rs.getString("address"), rs.getString("currency"), rs.getString("language"),
                rs.getString("default_payment"), rs.getString("saved_notes"));
        acc.setGender(rs.getString("gender"));
        acc.setDateOfBirth(rs.getString("date_of_birth"));
        return acc;
    }

    public static void updateBuyerProfile(String userId, String fullName, String username,
            String email, String phone, String gender, String dateOfBirth) throws SQLException {
        String check = "SELECT 1 FROM users WHERE user_id <> ? AND (LOWER(email)=LOWER(?) OR (TRIM(?)<>'' AND LOWER(username)=LOWER(?))) LIMIT 1";
        try (Connection conn = DatabaseConnection.getConnection()) {
            try (PreparedStatement ps = conn.prepareStatement(check)) {
                ps.setString(1, userId); ps.setString(2, email == null ? "" : email.trim());
                ps.setString(3, username == null ? "" : username.trim()); ps.setString(4, username == null ? "" : username.trim());
                try (ResultSet rs = ps.executeQuery()) { if (rs.next()) throw new SQLException("Email or username is already in use."); }
            }
            String sql = "UPDATE users SET full_name=?, username=?, email=?, phone=?, gender=?, date_of_birth=? WHERE user_id=?";
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setString(1, fullName); ps.setString(2, username); ps.setString(3, email);
                ps.setString(4, phone); ps.setString(5, gender); ps.setString(6, dateOfBirth); ps.setString(7, userId);
                if (ps.executeUpdate() == 0) throw new SQLException("Account was not found.");
            }
        }
    }

    public static boolean updateUserPassword(String userId, String oldPassword, String newPassword) {
        if (userId == null || oldPassword == null || newPassword == null || newPassword.isEmpty()) return false;
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement("UPDATE users SET password=? WHERE user_id=? AND password=?")) {
            ps.setString(1, newPassword); ps.setString(2, userId); ps.setString(3, oldPassword);
            return ps.executeUpdate() > 0;
        } catch (SQLException ex) { return false; }
    }

    public static boolean verifyUserPassword(String userId, String password) throws SQLException {
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement("SELECT 1 FROM users WHERE user_id=? AND password=? LIMIT 1")) {
            ps.setString(1, userId); ps.setString(2, password);
            try (ResultSet rs = ps.executeQuery()) { return rs.next(); }
        }
    }

    public static void updateBuyerAccountSettings(String userId, String fullName, String phone, String address,
            String defaultPayment, String savedNotes) throws SQLException {
        String sql = "UPDATE users SET full_name=?, phone=?, address=?, default_payment=?, saved_notes=? WHERE user_id=?";
        try (Connection conn = DatabaseConnection.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, fullName); ps.setString(2, phone); ps.setString(3, address);
            ps.setString(4, defaultPayment); ps.setString(5, savedNotes); ps.setString(6, userId);
            ps.executeUpdate();
        }
    }

    public static void updateBuyerGeneralSettings(String userId, String currency, String language) throws SQLException {
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement("UPDATE users SET currency=?, language=? WHERE user_id=?")) {
            ps.setString(1, currency); ps.setString(2, language); ps.setString(3, userId);
            ps.executeUpdate();
        }
    }

    // --- SELLERS ---

    public static Seller upgradeUserToSeller(String userId, String storeName, String ownerName,
            String email, String phone, String address) throws SQLException {
        IdGenerator.syncFromDatabase();
        Account acc = loadAccountById(userId);
        if (acc == null) throw new SQLException("The buyer account could not be found.");
        Seller existing = loadSellerByUser(acc);
        if (existing != null) {
            saveSellerForUser(existing.getSellerId(), userId, storeName, ownerName, email, phone, address);
            return loadSeller(existing.getSellerId());
        }
        String sellerId = IdGenerator.nextSellerId();
        saveSellerForUser(sellerId, userId, storeName, ownerName, email, phone, address);
        if (!"ADMIN".equalsIgnoreCase(acc.getRole())) {
            try (Connection conn = DatabaseConnection.getConnection();
                 PreparedStatement ps = conn.prepareStatement("UPDATE users SET role='SELLER' WHERE user_id=?")) {
                ps.setString(1, userId); ps.executeUpdate();
            }
        }
        return new Seller(sellerId, storeName, ownerName, email, phone, address);
    }

    public static Seller loadSeller(String sellerId) {
        if (sellerId == null || sellerId.trim().isEmpty()) return null;
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement("SELECT * FROM sellers WHERE seller_id=?")) {
            ps.setString(1, sellerId.trim());
            try (ResultSet rs = ps.executeQuery()) { if (rs.next()) return mapSeller(rs); }
        } catch (SQLException ex) { ex.printStackTrace(); }
        return null;
    }

    public static Seller loadSellerByUser(Account account) {
        if (account == null) return null;
        String sql = "SELECT * FROM sellers WHERE user_id=? OR LOWER(email)=LOWER(?) LIMIT 1";
        try (Connection conn = DatabaseConnection.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, account.getUserId()); ps.setString(2, account.getEmail());
            try (ResultSet rs = ps.executeQuery()) { if (rs.next()) return mapSeller(rs); }
        } catch (SQLException ex) { ex.printStackTrace(); }
        return null;
    }

    public static List<Seller> loadAllSellers() {
        List<Seller> list = new ArrayList<>();
        String sql = "SELECT * FROM sellers ORDER BY seller_id ASC";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(mapSeller(rs));
            }
        } catch (SQLException ex) {
            ex.printStackTrace();
        }
        return list;
    }

    public static void saveSellerForUser(String sellerId, String userId, String storeName, String ownerName,
            String email, String phone, String address) throws SQLException {
        IdGenerator.syncFromDatabase();
        if (sellerId == null || !sellerId.matches("SLR-\\d{3,}")) sellerId = IdGenerator.nextSellerId();
        IdGenerator.observeSellerId(sellerId);
        String sql = "INSERT INTO sellers (seller_id, user_id, store_name, owner_name, email, phone, address) "
                   + "VALUES (?, ?, ?, ?, ?, ?, ?) ON DUPLICATE KEY UPDATE "
                   + "store_name=VALUES(store_name), owner_name=VALUES(owner_name), email=VALUES(email), phone=VALUES(phone), address=VALUES(address)";
        try (Connection conn = DatabaseConnection.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, sellerId); ps.setString(2, userId); ps.setString(3, storeName);
            ps.setString(4, ownerName); ps.setString(5, email); ps.setString(6, phone); ps.setString(7, address);
            ps.executeUpdate();
        }
    }

    private static Seller mapSeller(ResultSet rs) throws SQLException {
        Seller s = new Seller(rs.getString("seller_id"), rs.getString("store_name"), rs.getString("owner_name"),
                rs.getString("email"), rs.getString("phone"), rs.getString("address"));
        IdGenerator.observeSellerId(s.getSellerId());
        return s;
    }

    // --- CART ITEMS ---

    public static int getCartQuantityForProduct(String userId, String productId) {
        if (userId == null || userId.trim().isEmpty() || productId == null || productId.trim().isEmpty()) {
            return 0;
        }
        String sql = "SELECT COALESCE(SUM(quantity), 0) AS total_qty FROM cart_items WHERE user_id=? AND product_id=?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, userId.trim());
            ps.setString(2, productId.trim());
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt("total_qty");
                }
            }
        } catch (SQLException ex) {
            ex.printStackTrace();
        }
        return 0;
    }

    public static List<CartItems> loadCartItems(String userId) {
        return queryCart(userId, false);
    }

    public static List<CartItems> loadSelectedCartItems(String userId) {
        return queryCart(userId, true);
    }

    private static List<CartItems> queryCart(String userId, boolean onlySelected) {
        List<CartItems> list = new ArrayList<>();
        if (userId == null || userId.trim().isEmpty()) return list;
        String sql = "SELECT c.cart_item_id, c.user_id, c.product_id, c.selected_variation, c.quantity, "
                   + "p.name, p.seller_id, p.category, p.price, p.stock, p.image_path, p.colors "
                   + "FROM cart_items c JOIN products p ON c.product_id = p.product_id "
                   + "WHERE c.user_id = ?" + (onlySelected ? " AND c.selected = TRUE" : "") + " ORDER BY c.cart_item_id ASC";
        try (Connection conn = DatabaseConnection.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, userId.trim());
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(new CartItems(
                            rs.getInt("cart_item_id"), rs.getString("user_id"), rs.getString("product_id"),
                            rs.getString("name"), rs.getString("seller_id"), rs.getString("category"),
                            rs.getDouble("price"), rs.getInt("stock"), rs.getString("image_path"),
                            rs.getString("selected_variation"), rs.getString("colors"), rs.getInt("quantity")));
                }
            }
        } catch (SQLException ex) { ex.printStackTrace(); }
        return list;
    }

    public static boolean isCartItemSelected(int cartItemId) {
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement("SELECT selected FROM cart_items WHERE cart_item_id=?")) {
            ps.setInt(1, cartItemId);
            try (ResultSet rs = ps.executeQuery()) { return !rs.next() || rs.getBoolean("selected"); }
        } catch (SQLException ex) { return true; }
    }

    public static void addToCart(String userId, String productId, String selectedColor, int quantity) throws SQLException {
        if (userId == null || productId == null || quantity <= 0) return;
        String variation = (selectedColor == null || selectedColor.trim().isEmpty()) ? "Default" : selectedColor.trim();
        Product product = loadProductById(productId);
        if (product == null) throw new SQLException("Product not found.");
        if (product.getStock() <= 0) {
            throw new SQLException("This item is currently out of stock.");
        }

        try (Connection conn = DatabaseConnection.getConnection()) {
            int alreadyInCart = 0;
            try (PreparedStatement sumPs = conn.prepareStatement(
                    "SELECT COALESCE(SUM(quantity), 0) AS total_qty FROM cart_items WHERE user_id=? AND product_id=?")) {
                sumPs.setString(1, userId);
                sumPs.setString(2, productId);
                try (ResultSet rs = sumPs.executeQuery()) {
                    if (rs.next()) {
                        alreadyInCart = rs.getInt("total_qty");
                    }
                }
            }

            if (alreadyInCart + quantity > product.getStock()) {
                int remaining = Math.max(0, product.getStock() - alreadyInCart);
                if (remaining == 0) {
                    throw new SQLException("You already have all available stock (" + product.getStock() + ") in your cart.");
                } else {
                    throw new SQLException("Only " + remaining + " more unit(s) can be added (Stock: " + product.getStock() + ").");
                }
            }

            String find = "SELECT cart_item_id, quantity FROM cart_items WHERE user_id=? AND product_id=? AND selected_variation=? LIMIT 1";
            try (PreparedStatement ps = conn.prepareStatement(find)) {
                ps.setString(1, userId);
                ps.setString(2, productId);
                ps.setString(3, variation);
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        int newQty = rs.getInt("quantity") + quantity;
                        try (PreparedStatement upd = conn.prepareStatement(
                                "UPDATE cart_items SET quantity=?, selected=TRUE WHERE cart_item_id=?")) {
                            upd.setInt(1, newQty);
                            upd.setInt(2, rs.getInt("cart_item_id"));
                            upd.executeUpdate();
                        }
                        return;
                    }
                }
            }

            String ins = "INSERT INTO cart_items (user_id, product_id, selected_variation, quantity, selected) VALUES (?, ?, ?, ?, TRUE)";
            try (PreparedStatement ps = conn.prepareStatement(ins)) {
                ps.setString(1, userId);
                ps.setString(2, productId);
                ps.setString(3, variation);
                ps.setInt(4, quantity);
                ps.executeUpdate();
            }
        }
    }

    public static void updateCartQuantity(int id, int qty) throws SQLException {
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement("UPDATE cart_items SET quantity=? WHERE cart_item_id=?")) {
            ps.setInt(1, Math.max(1, qty)); ps.setInt(2, id); ps.executeUpdate();
        }
    }

    public static void updateCartSelected(int id, boolean selected) {
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement("UPDATE cart_items SET selected=? WHERE cart_item_id=?")) {
            ps.setBoolean(1, selected); ps.setInt(2, id); ps.executeUpdate();
        } catch (SQLException ex) { ex.printStackTrace(); }
    }

    public static void updateCartVariation(int id, String variation) {
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement("UPDATE cart_items SET selected_variation=? WHERE cart_item_id=?")) {
            ps.setString(1, variation); ps.setInt(2, id); ps.executeUpdate();
        } catch (SQLException ex) { ex.printStackTrace(); }
    }

    public static void removeCartItem(int id) throws SQLException {
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement("DELETE FROM cart_items WHERE cart_item_id=?")) {
            ps.setInt(1, id); ps.executeUpdate();
        }
    }

    public static void clearUserCart(String userId) throws SQLException {
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement("DELETE FROM cart_items WHERE user_id=?")) {
            ps.setString(1, userId); ps.executeUpdate();
        }
    }

    public static void removePurchasedCartItems(String userId, List<CartItems> items) {
        if (userId == null || items == null || items.isEmpty()) return;
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement("DELETE FROM cart_items WHERE user_id=? AND cart_item_id=?")) {
            for (CartItems item : items) {
                if (item != null && item.getCartItemId() > 0) {
                    ps.setString(1, userId); ps.setInt(2, item.getCartItemId()); ps.addBatch();
                }
            }
            ps.executeBatch();
        } catch (SQLException ex) { ex.printStackTrace(); }
    }

    // --- VOUCHERS ---

    public static List<Voucher> loadAllVouchers() { return queryVouchers("SELECT * FROM vouchers ORDER BY code ASC", null); }
    public static List<Voucher> loadActiveVouchers() { return queryVouchers("SELECT * FROM vouchers WHERE active=TRUE AND used_count<usage_limit ORDER BY code ASC", null); }
    public static Voucher findVoucherByCode(String code) {
        if (code == null || code.trim().isEmpty()) return null;
        List<Voucher> list = queryVouchers("SELECT * FROM vouchers WHERE UPPER(code)=UPPER(?) LIMIT 1", code.trim());
        return list.isEmpty() ? null : list.get(0);
    }

    private static List<Voucher> queryVouchers(String sql, String param) {
        List<Voucher> list = new ArrayList<>();
        try (Connection conn = DatabaseConnection.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            if (param != null) ps.setString(1, param);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(new Voucher(rs.getString("code"), rs.getString("description"), rs.getString("discount_type"),
                            rs.getDouble("discount_value"), rs.getDouble("min_spend"), rs.getDouble("max_discount"),
                            rs.getInt("usage_limit"), rs.getInt("used_count"), rs.getString("applicable_category"), rs.getBoolean("active")));
                }
            }
        } catch (SQLException ex) { ex.printStackTrace(); }
        return list;
    }

    public static void saveVoucher(Voucher v) throws SQLException {
        if (v == null) return;
        String sql = "INSERT INTO vouchers (code, description, discount_type, discount_value, min_spend, max_discount, usage_limit, used_count, applicable_category, active) "
                   + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?) ON DUPLICATE KEY UPDATE "
                   + "description=VALUES(description), discount_type=VALUES(discount_type), discount_value=VALUES(discount_value), "
                   + "min_spend=VALUES(min_spend), max_discount=VALUES(max_discount), usage_limit=VALUES(usage_limit), "
                   + "applicable_category=VALUES(applicable_category), active=VALUES(active)";
        try (Connection conn = DatabaseConnection.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, v.getCode()); ps.setString(2, v.getDescription()); ps.setString(3, v.getDiscountType());
            ps.setDouble(4, v.getDiscountValue()); ps.setDouble(5, v.getMinSpend()); ps.setDouble(6, v.getMaxDiscount());
            ps.setInt(7, v.getUsageLimit()); ps.setInt(8, v.getUsedCount()); ps.setString(9, v.getApplicableCategory()); ps.setBoolean(10, v.isActive());
            ps.executeUpdate();
        }
    }

    public static void toggleVoucherActive(String code, boolean active) throws SQLException {
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement("UPDATE vouchers SET active=? WHERE code=?")) {
            ps.setBoolean(1, active); ps.setString(2, code); ps.executeUpdate();
        }
    }

    public static void deleteVoucher(String code) throws SQLException {
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement("DELETE FROM vouchers WHERE code=?")) {
            ps.setString(1, code); ps.executeUpdate();
        }
    }

    // --- CHECKOUT & ORDERS ---

    public static String saveCheckoutOrder(String userId, List<CartItems> items, double subtotalPhp,
            double shippingPhp, double discountPhp, double totalPhp, String courier, String paymentMethod,
            String paymentAccount, String voucherCode) throws SQLException {
        return saveCheckoutOrder(userId, items, subtotalPhp, shippingPhp, discountPhp, totalPhp,
                courier, paymentMethod, paymentAccount, voucherCode, "", "", "");
    }

    public static String saveCheckoutOrder(String userId, List<CartItems> items, double subtotalPhp,
            double shippingPhp, double discountPhp, double totalPhp, String courier, String paymentMethod,
            String paymentAccount, String voucherCode, String recipientName, String contactNumber,
            String deliveryAddress) throws SQLException {
        if (userId == null || !userId.trim().matches("USR-\\d{3,}")) throw new SQLException("A valid USR-### account is required.");
        if (items == null || items.isEmpty()) throw new SQLException("There are no items to order.");

        double verifiedSubtotal = 0.0;
        Map<String, Integer> qtyMap = new LinkedHashMap<>();
        for (CartItems item : items) {
            if (item == null || item.getProductId() == null || item.getQuantity() <= 0 || item.getUnitPrice() < 0)
                throw new SQLException("Invalid product or quantity in checkout.");
            qtyMap.merge(item.getProductId(), item.getQuantity(), Integer::sum);
            verifiedSubtotal += item.getUnitPrice() * item.getQuantity();
        }
        if (Math.abs(verifiedSubtotal - subtotalPhp) > 0.01) throw new SQLException("Order subtotal changed. Please review your cart.");
        if (shippingPhp < 0 || discountPhp < 0 || totalPhp < 0 || Math.abs((verifiedSubtotal - discountPhp + shippingPhp) - totalPhp) > 0.01)
            throw new SQLException("Checkout total is inconsistent.");

        IdGenerator.syncFromDatabase();
        String orderId = IdGenerator.nextOrderId();

        try (Connection conn = DatabaseConnection.getConnection()) {
            conn.setAutoCommit(false);
            try {
                for (Map.Entry<String, Integer> e : qtyMap.entrySet()) {
                    try (PreparedStatement lock = conn.prepareStatement("SELECT name, stock FROM products WHERE product_id=? FOR UPDATE")) {
                        lock.setString(1, e.getKey());
                        try (ResultSet rs = lock.executeQuery()) {
                            if (!rs.next()) throw new SQLException("Product " + e.getKey() + " no longer exists.");
                            if (rs.getInt("stock") < e.getValue())
                                throw new SQLException("Not enough stock for " + rs.getString("name") + ".");
                        }
                    }
                    try (PreparedStatement dec = conn.prepareStatement("UPDATE products SET stock = stock - ? WHERE product_id=?")) {
                        dec.setInt(1, e.getValue()); dec.setString(2, e.getKey()); dec.executeUpdate();
                    }
                }

                String ordSql = "INSERT INTO orders (order_id, user_id, merchandise_subtotal, shipping_fee, voucher_discount, "
                              + "total_price, status, recipient_name, contact_number, delivery_address, courier, payment_method, payment_account_masked, voucher_code) "
                              + "VALUES (?, ?, ?, ?, ?, ?, 'PENDING', ?, ?, ?, ?, ?, ?, ?)";
                try (PreparedStatement ps = conn.prepareStatement(ordSql)) {
                    ps.setString(1, orderId); ps.setString(2, userId.trim()); ps.setDouble(3, subtotalPhp);
                    ps.setDouble(4, shippingPhp); ps.setDouble(5, discountPhp); ps.setDouble(6, totalPhp);
                    ps.setString(7, recipientName != null ? recipientName : ""); ps.setString(8, contactNumber != null ? contactNumber : "");
                    ps.setString(9, deliveryAddress != null ? deliveryAddress : ""); ps.setString(10, courier != null ? courier : "");
                    ps.setString(11, paymentMethod != null ? paymentMethod : ""); ps.setString(12, paymentAccount != null ? paymentAccount : "");
                    ps.setString(13, voucherCode != null ? voucherCode : "");
                    ps.executeUpdate();
                }

                String itemSql = "INSERT INTO order_items (order_id, product_id, seller_id, product_name, unit_price, quantity) VALUES (?, ?, ?, ?, ?, ?)";
                try (PreparedStatement ps = conn.prepareStatement(itemSql)) {
                    for (CartItems item : items) {
                        String sId = item.getSellerId();
                        if (sId == null || sId.trim().isEmpty()) {
                            Product p = loadProductById(item.getProductId());
                            sId = p != null ? p.getSellerId() : "";
                        }
                        ps.setString(1, orderId); ps.setString(2, item.getProductId()); ps.setString(3, sId);
                        ps.setString(4, item.getProductName()); ps.setDouble(5, item.getUnitPrice()); ps.setInt(6, item.getQuantity());
                        ps.addBatch();
                    }
                    ps.executeBatch();
                }

                if (voucherCode != null && !voucherCode.trim().isEmpty()) {
                    try (PreparedStatement ps = conn.prepareStatement("UPDATE vouchers SET used_count = used_count + 1 WHERE UPPER(code)=UPPER(?)")) {
                        ps.setString(1, voucherCode.trim()); ps.executeUpdate();
                    }
                }

                try (PreparedStatement ps = conn.prepareStatement("DELETE FROM cart_items WHERE user_id=? AND cart_item_id=?")) {
                    for (CartItems item : items) {
                        if (item.getCartItemId() > 0) { ps.setString(1, userId.trim()); ps.setInt(2, item.getCartItemId()); ps.addBatch(); }
                    }
                    ps.executeBatch();
                }

                conn.commit();
                return orderId;
            } catch (SQLException ex) {
                conn.rollback();
                throw ex;
            } finally {
                conn.setAutoCommit(true);
            }
        }
    }

    public static void updateOrderStatus(String orderId, String status) throws SQLException {
        if (orderId == null || orderId.trim().isEmpty()) throw new SQLException("Order ID is required.");
        if (status == null || status.trim().isEmpty()) throw new SQLException("Status is required.");
        String cleanOrderId = orderId.trim();
        String targetStatus = status.trim().toUpperCase();

        try (Connection conn = DatabaseConnection.getConnection()) {
            String currentStatus = "";
            try (PreparedStatement chk = conn.prepareStatement("SELECT status FROM orders WHERE order_id=? LIMIT 1")) {
                chk.setString(1, cleanOrderId);
                try (ResultSet rs = chk.executeQuery()) {
                    if (!rs.next()) {
                        throw new SQLException("Order " + cleanOrderId + " was not found.");
                    }
                    currentStatus = rs.getString("status") == null ? "" : rs.getString("status").trim().toUpperCase();
                }
            }

            if ("DELIVERED".equals(targetStatus) || "COMPLETED".equals(targetStatus)) {
                boolean isShipped = "SHIPPED".equals(currentStatus)
                        || "OUT FOR DELIVERY".equals(currentStatus)
                        || "IN TRANSIT".equals(currentStatus);
                if (!isShipped) {
                    throw new SQLException("Order " + cleanOrderId + " cannot be marked as received while its status is "
                            + currentStatus + ". It must be SHIPPED first.");
                }
            }

            try (PreparedStatement ps = conn.prepareStatement("UPDATE orders SET status=? WHERE order_id=?")) {
                ps.setString(1, targetStatus);
                ps.setString(2, cleanOrderId);
                ps.executeUpdate();
            }
        }
    }

    public static void requestOrderRefund(String orderId, String userId, String reason) throws SQLException {
        if (orderId == null || orderId.trim().isEmpty()) throw new SQLException("Order ID is required.");
        if (userId == null || userId.trim().isEmpty()) throw new SQLException("User ID is required.");
        if (reason == null || reason.trim().isEmpty()) throw new SQLException("Please provide a reason for your refund request.");

        String cleanOrderId = orderId.trim();
        String cleanUserId = userId.trim();

        try (Connection conn = DatabaseConnection.getConnection()) {
            String currentStatus = "";
            try (PreparedStatement chk = conn.prepareStatement(
                    "SELECT status FROM orders WHERE order_id=? AND user_id=? LIMIT 1")) {
                chk.setString(1, cleanOrderId);
                chk.setString(2, cleanUserId);
                try (ResultSet rs = chk.executeQuery()) {
                    if (!rs.next()) {
                        throw new SQLException("Order " + cleanOrderId + " was not found for your account.");
                    }
                    currentStatus = rs.getString("status") == null ? "" : rs.getString("status").trim().toUpperCase();
                }
            }

            if ("CANCELLED".equals(currentStatus) || "REFUNDED".equals(currentStatus)
                    || currentStatus.startsWith("REFUND_REQUESTED")) {
                throw new SQLException("Order " + cleanOrderId + " already has status: " + currentStatus + ".");
            }

            try (PreparedStatement ps = conn.prepareStatement("UPDATE orders SET status='REFUND_REQUESTED' WHERE order_id=?")) {
                ps.setString(1, cleanOrderId);
                ps.executeUpdate();
            }
        }
    }

    public static void processOrderRefund(String orderId, boolean approve, String fallbackRestoreStatus) throws SQLException {
        if (orderId == null || orderId.trim().isEmpty()) throw new SQLException("Order ID is required.");
        String cleanOrderId = orderId.trim();

        try (Connection conn = DatabaseConnection.getConnection()) {
            conn.setAutoCommit(false);
            try {
                String currentStatus = "";
                String voucherCode = "";
                try (PreparedStatement lock = conn.prepareStatement(
                        "SELECT status, voucher_code FROM orders WHERE order_id=? FOR UPDATE")) {
                    lock.setString(1, cleanOrderId);
                    try (ResultSet rs = lock.executeQuery()) {
                        if (!rs.next()) throw new SQLException("Order " + cleanOrderId + " was not found.");
                        currentStatus = rs.getString("status") == null ? "" : rs.getString("status").trim().toUpperCase();
                        voucherCode = rs.getString("voucher_code") == null ? "" : rs.getString("voucher_code").trim();
                    }
                }

                if (!currentStatus.startsWith("REFUND_REQUESTED")) {
                    throw new SQLException("Order " + cleanOrderId + " does not have a pending refund request.");
                }

                if (!approve) {
                    String restored = (fallbackRestoreStatus == null || fallbackRestoreStatus.trim().isEmpty())
                            ? "DELIVERED" : fallbackRestoreStatus.trim().toUpperCase();
                    try (PreparedStatement ps = conn.prepareStatement("UPDATE orders SET status=? WHERE order_id=?")) {
                        ps.setString(1, restored);
                        ps.setString(2, cleanOrderId);
                        ps.executeUpdate();
                    }
                    conn.commit();
                    return;
                }

                String itemsSql = "SELECT product_id, quantity FROM order_items WHERE order_id=?";
                try (PreparedStatement psItems = conn.prepareStatement(itemsSql)) {
                    psItems.setString(1, cleanOrderId);
                    try (ResultSet rs = psItems.executeQuery()) {
                        try (PreparedStatement restock = conn.prepareStatement(
                                "UPDATE products SET stock = stock + ? WHERE product_id=?")) {
                            while (rs.next()) {
                                restock.setInt(1, rs.getInt("quantity"));
                                restock.setString(2, rs.getString("product_id"));
                                restock.addBatch();
                            }
                            restock.executeBatch();
                        }
                    }
                }

                if (!voucherCode.isEmpty()) {
                    try (PreparedStatement vPs = conn.prepareStatement(
                            "UPDATE vouchers SET used_count = GREATEST(0, used_count - 1) WHERE UPPER(code)=UPPER(?)")) {
                        vPs.setString(1, voucherCode);
                        vPs.executeUpdate();
                    }
                }

                try (PreparedStatement upd = conn.prepareStatement("UPDATE orders SET status='REFUNDED' WHERE order_id=?")) {
                    upd.setString(1, cleanOrderId);
                    upd.executeUpdate();
                }

                conn.commit();
            } catch (SQLException ex) {
                conn.rollback();
                throw ex;
            } finally {
                conn.setAutoCommit(true);
            }
        }
    }

    public static List<Order> loadAllOrders() { return loadOrdersInternal(null); }
    public static List<Order> loadOrdersByUser(String userId) { return userId == null ? new ArrayList<>() : loadOrdersInternal(userId.trim()); }

    private static List<Order> loadOrdersInternal(String userIdFilter) {
        Map<String, Order> map = new LinkedHashMap<>();
        String sql = "SELECT o.*, oi.product_id, oi.seller_id, oi.product_name, oi.unit_price, oi.quantity "
                   + "FROM orders o LEFT JOIN order_items oi ON o.order_id = oi.order_id "
                   + (userIdFilter != null ? "WHERE o.user_id = ? " : "") + "ORDER BY o.created_at DESC, oi.order_item_id ASC";
        try (Connection conn = DatabaseConnection.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            if (userIdFilter != null) ps.setString(1, userIdFilter);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    String orderId = rs.getString("order_id");
                    Order order = map.get(orderId);
                    if (order == null) {
                        Timestamp ts = rs.getTimestamp("created_at");
                        order = Order.fromDatabase(orderId, rs.getString("user_id"), rs.getDouble("total_price"),
                                ts != null ? new Date(ts.getTime()) : new Date(), rs.getString("status"));
                        order.setCheckoutDetails(rs.getDouble("merchandise_subtotal"), rs.getDouble("shipping_fee"),
                                rs.getDouble("voucher_discount"), rs.getString("recipient_name"), rs.getString("contact_number"),
                                rs.getString("delivery_address"), rs.getString("courier"), rs.getString("payment_method"),
                                rs.getString("payment_account_masked"), rs.getString("voucher_code"));
                        IdGenerator.observeOrderId(orderId);
                        map.put(orderId, order);
                    }
                    String prodId = rs.getString("product_id");
                    if (prodId != null) {
                        order.addDatabaseItem(prodId, rs.getString("seller_id"), rs.getString("product_name"),
                                rs.getDouble("unit_price"), rs.getInt("quantity"));
                    }
                }
            }
        } catch (SQLException ex) { ex.printStackTrace(); }
        return new ArrayList<>(map.values());
    }

    // --- ADMIN MODERATION ---

    public static List<Account> loadAllUsers() {
        List<Account> list = new ArrayList<>();
        String sql = "SELECT * FROM users ORDER BY user_id ASC";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(mapAccount(rs));
            }
        } catch (SQLException ex) {
            ex.printStackTrace();
        }
        return list;
    }

    public static void updateUsernameByAdmin(String userId, String newUsername) throws SQLException {
        if (userId == null || userId.trim().isEmpty()) throw new SQLException("User ID is required.");
        if (newUsername == null || newUsername.trim().isEmpty()) throw new SQLException("New username cannot be empty.");
        String cleanUserId = userId.trim();
        String cleanNewUser = newUsername.trim();

        try (Connection conn = DatabaseConnection.getConnection()) {
            conn.setAutoCommit(false);
            try {
                String oldUsername = "";
                String oldFullName = "";
                String email = "";
                String role = "BUYER";
                try (PreparedStatement cur = conn.prepareStatement(
                        "SELECT username, full_name, email, role FROM users WHERE user_id = ? LIMIT 1")) {
                    cur.setString(1, cleanUserId);
                    try (ResultSet rs = cur.executeQuery()) {
                        if (!rs.next()) throw new SQLException("Account not found.");
                        oldUsername = rs.getString("username") == null ? "" : rs.getString("username").trim();
                        oldFullName = rs.getString("full_name") == null ? "" : rs.getString("full_name").trim();
                        email = rs.getString("email") == null ? "" : rs.getString("email").trim();
                        role = rs.getString("role") == null ? "BUYER" : rs.getString("role").trim();
                    }
                }

                try (PreparedStatement chk = conn.prepareStatement(
                        "SELECT 1 FROM users WHERE user_id <> ? AND LOWER(username) = LOWER(?) LIMIT 1")) {
                    chk.setString(1, cleanUserId);
                    chk.setString(2, cleanNewUser);
                    try (ResultSet rs = chk.executeQuery()) {
                        if (rs.next()) throw new SQLException("That username is already taken by another account.");
                    }
                }

                boolean syncFullName = oldFullName.isEmpty() || oldFullName.equalsIgnoreCase(oldUsername);
                String updatedFullName = syncFullName ? cleanNewUser : oldFullName;
                String updUserSql = syncFullName
                        ? "UPDATE users SET username = ?, full_name = ? WHERE user_id = ?"
                        : "UPDATE users SET username = ? WHERE user_id = ?";
                try (PreparedStatement ps = conn.prepareStatement(updUserSql)) {
                    ps.setString(1, cleanNewUser);
                    if (syncFullName) {
                        ps.setString(2, cleanNewUser);
                        ps.setString(3, cleanUserId);
                    } else {
                        ps.setString(2, cleanUserId);
                    }
                    ps.executeUpdate();
                }

                try (PreparedStatement psSeller = conn.prepareStatement(
                        "UPDATE sellers SET owner_name = ? WHERE user_id = ? AND (TRIM(owner_name) = '' OR LOWER(owner_name) = LOWER(?))")) {
                    psSeller.setString(1, cleanNewUser);
                    psSeller.setString(2, cleanUserId);
                    psSeller.setString(3, oldUsername);
                    psSeller.executeUpdate();
                }

                conn.commit();
                ShippidieDAO.INSTANCE.registerInMemoryUser(cleanUserId, updatedFullName, email, role);
            } catch (SQLException ex) {
                conn.rollback();
                throw ex;
            } finally {
                conn.setAutoCommit(true);
            }
        }
    }

    public static void renameSellerStoreByAdmin(String sellerId, String newStoreName) throws SQLException {
        if (sellerId == null || sellerId.trim().isEmpty()) throw new SQLException("Seller ID is required.");
        if (newStoreName == null || newStoreName.trim().isEmpty()) throw new SQLException("New store name cannot be empty.");
        String cleanSellerId = sellerId.trim();
        String cleanStoreName = newStoreName.trim();

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement("UPDATE sellers SET store_name = ? WHERE seller_id = ?")) {
            ps.setString(1, cleanStoreName);
            ps.setString(2, cleanSellerId);
            if (ps.executeUpdate() == 0) throw new SQLException("Seller account " + cleanSellerId + " was not found.");
        }
    }

    public static void deleteSellerByAdmin(String sellerId) throws SQLException {
        if (sellerId == null || sellerId.trim().isEmpty()) throw new SQLException("Seller ID is required.");
        String cleanSellerId = sellerId.trim();

        try (Connection conn = DatabaseConnection.getConnection()) {
            conn.setAutoCommit(false);
            try {
                String linkedUserId = null;
                try (PreparedStatement find = conn.prepareStatement(
                        "SELECT user_id FROM sellers WHERE seller_id = ? LIMIT 1")) {
                    find.setString(1, cleanSellerId);
                    try (ResultSet rs = find.executeQuery()) {
                        if (!rs.next()) throw new SQLException("Seller account " + cleanSellerId + " was not found.");
                        linkedUserId = rs.getString("user_id");
                    }
                }

                String delOrderItems = "DELETE oi FROM order_items oi "
                        + "JOIN products p ON oi.product_id = p.product_id "
                        + "WHERE p.seller_id = ?";
                try (PreparedStatement ps = conn.prepareStatement(delOrderItems)) {
                    ps.setString(1, cleanSellerId);
                    ps.executeUpdate();
                }

                try (PreparedStatement psProd = conn.prepareStatement("DELETE FROM products WHERE seller_id = ?")) {
                    psProd.setString(1, cleanSellerId);
                    psProd.executeUpdate();
                }

                try (PreparedStatement psSeller = conn.prepareStatement("DELETE FROM sellers WHERE seller_id = ?")) {
                    psSeller.setString(1, cleanSellerId);
                    psSeller.executeUpdate();
                }

                if (linkedUserId != null && !linkedUserId.trim().isEmpty()) {
                    try (PreparedStatement psRole = conn.prepareStatement(
                            "UPDATE users SET role = 'BUYER' WHERE user_id = ? AND UPPER(role) <> 'ADMIN'")) {
                        psRole.setString(1, linkedUserId.trim());
                        psRole.executeUpdate();
                    }
                }

                conn.commit();
                if (linkedUserId != null && !linkedUserId.trim().isEmpty()) {
                    Account updated = loadAccountById(linkedUserId.trim());
                    if (updated != null) {
                        ShippidieDAO.INSTANCE.registerInMemoryUser(updated.getUserId(), updated.getFullName(), updated.getEmail(), updated.getRole());
                    }
                }
            } catch (SQLException ex) {
                conn.rollback();
                throw ex;
            } finally {
                conn.setAutoCommit(true);
            }
        }
    }

    public static void deleteUserByAdmin(String userId) throws SQLException {
        if (userId == null || userId.trim().isEmpty()) throw new SQLException("User ID is required.");
        String cleanUserId = userId.trim();
        if ("USR-001".equalsIgnoreCase(cleanUserId)) {
            throw new SQLException("The primary Admin account (USR-001) cannot be deleted.");
        }
        try (Connection conn = DatabaseConnection.getConnection()) {
            conn.setAutoCommit(false);
            try {
                String delSellerOrderItems = "DELETE oi FROM order_items oi "
                        + "JOIN products p ON oi.product_id = p.product_id "
                        + "JOIN sellers s ON p.seller_id = s.seller_id "
                        + "WHERE s.user_id = ?";
                try (PreparedStatement ps = conn.prepareStatement(delSellerOrderItems)) {
                    ps.setString(1, cleanUserId);
                    ps.executeUpdate();
                }

                try (PreparedStatement psOrders = conn.prepareStatement("DELETE FROM orders WHERE user_id = ?")) {
                    psOrders.setString(1, cleanUserId);
                    psOrders.executeUpdate();
                }

                try (PreparedStatement psUser = conn.prepareStatement("DELETE FROM users WHERE user_id = ?")) {
                    psUser.setString(1, cleanUserId);
                    if (psUser.executeUpdate() == 0) throw new SQLException("Account not found.");
                }

                conn.commit();
                ShippidieDAO.INSTANCE.removeInMemoryUser(cleanUserId);
            } catch (SQLException ex) {
                conn.rollback();
                throw ex;
            } finally {
                conn.setAutoCommit(true);
            }
        }
    }
}