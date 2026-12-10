package db;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import ds.ProductHashTable;
import model.Account;
import model.CartItems;
import model.Voucher;

public class ShippidieDAO {
    public static ProductHashTable productTable = new ProductHashTable();
    private static final Map<String, UserRecord> USERS = new LinkedHashMap<>();
    private static final Map<Integer, GeneralSettingsRecord> SETTINGS = new LinkedHashMap<>();
    private static final Map<Integer, AddressRecord> ADDRESSES = new LinkedHashMap<>();
    private static final Map<Integer, PaymentRecord> PAYMENTS = new LinkedHashMap<>();

    public static class UserRecord {
        public int userId;
        public String userIdStr = "";
        public String fullName = "";
        public String username = "";
        public String email = "";
        public String password = "";
        public String phone = "";
        public String gender = "";
        public String dob = "";
        public String role = "BUYER";
        public boolean isVerifiedSeller;
        public String shopName = "";
        public String shopCategory = "";
        public boolean twoFactorEnabled;
    }
    public static class ProductRecord {
        public String productId = ""; public int sellerId; public String sellerIdStr = ""; public String sellerName = "";
        public String name = ""; public String category = ""; public String description = "";
        public double pricePhp; public int stock; public double rating; public int ratingCount;
        public List<String> availableColors = new ArrayList<>(); public String mainImagePath = "";
        public String thumb1Path = ""; public String thumb2Path = ""; public String thumb3Path = "";
        public String getId() { return productId; }
        public int getProductId() { try { return Integer.parseInt(productId.replaceAll("[^0-9]", "")); } catch (Exception ex) { return 0; } }
    }
    public static class CartRow {
        public int cartItemId; public String productId = ""; public int sellerId; public String sellerIdStr = ""; public String sellerName = "";
        public String productName = ""; public String category = ""; public double pricePhp; public int stock;
        public String selectedVariation = "Default"; public List<String> availableColors = new ArrayList<>();
        public String mainImagePath = ""; public int quantity = 1; public boolean selected = true;
    }
    public static class VoucherRecord {
        public int voucherId; public String code = ""; public String title = ""; public String category = "Discount";
        public String applicableCategory = "ALL"; public String discountType = "FIXED"; public double discountValue;
        public double maxDiscount; public double minSpend; public int usageLimit; public int usedCount;
        public boolean isActive; public String validUntil = "";
    }
    public static class AddressRecord {
        public String recipientName = ""; public String contactNumber = ""; public String streetBarangay = "";
        public String cityProvince = ""; public String label = "Home";
    }
    public static class PaymentRecord {
        public String defaultMethod = "Cash on Delivery"; public String gcashNumber = "";
        public String cardHolder = ""; public String cardNumber = ""; public String cardExpiry = "";
    }
    public static class GeneralSettingsRecord {
        public String language = "English"; public String region = "Philippines"; public String currency = "₱ PHP (Philippine Peso)";
        public boolean orderUpdates = true; public boolean promoAlerts = true; public boolean cartReminders;
        public boolean emailReceipts = true; public String preferredCourier = "Standard Local (SPX / J&T)";
        public boolean autoVoucher = true; public boolean showOutOfStock = true; public boolean keepLoggedIn = true; public boolean saveHistory = true;
    }

    public static void registerInMemoryUser(String userId, String fullName, String email, String role) {
        if (userId == null || userId.trim().isEmpty()) return;
        String cleanId = userId.trim();
        removeInMemoryUser(cleanId);

        UserRecord record = new UserRecord();
        record.userIdStr = cleanId;
        try { record.userId = Integer.parseInt(cleanId.replaceAll("[^0-9]", "")); } catch (NumberFormatException ex) { record.userId = 0; }
        record.fullName = fullName == null ? "" : fullName;
        record.email = email == null ? "" : email;
        record.role = role == null ? "BUYER" : role;
        USERS.put(record.email.toLowerCase(), record);
    }

    public static void removeInMemoryUser(String userId) {
        if (userId == null || userId.trim().isEmpty()) return;
        String cleanId = userId.trim();
        int numericId = 0;
        try { numericId = Integer.parseInt(cleanId.replaceAll("[^0-9]", "")); } catch (NumberFormatException ignored) { }

        Iterator<Map.Entry<String, UserRecord>> it =
            USERS.entrySet().iterator();
        while (it.hasNext()) {
            UserRecord rec = it.next().getValue();
            if (rec != null && (cleanId.equalsIgnoreCase(rec.userIdStr) || (numericId > 0 && rec.userId == numericId))) {
                it.remove();
            }
        }
        if (numericId > 0) {
            SETTINGS.remove(numericId);
            ADDRESSES.remove(numericId);
            PAYMENTS.remove(numericId);
        }
    }

    public static UserRecord getUserByEmail(String email) {
        return email == null ? null : USERS.get(email.toLowerCase());
    }

    public static UserRecord getUserById(int userId) {
        for (UserRecord user : USERS.values()) if (user.userId == userId) return user;
        String formattedId = String.format("USR-%03d", userId);
        Account acc = DatabaseManager.loadAccountById(formattedId);
        if (acc != null) {
            registerInMemoryUser(acc.getUserId(), acc.getFullName(), acc.getEmail(), acc.getRole());
            return USERS.get(acc.getEmail().toLowerCase());
        }
        return null;
    }

    public static List<ProductRecord> getHomeProducts() { return loadAllProducts(); }

    public static List<ProductRecord> loadAllProducts() {
        List<ProductRecord> list = new ArrayList<>();
        for (gui.seller.Product source : DatabaseManager.loadAllProducts()) {
            ProductRecord record = new ProductRecord();
            record.productId = source.getId();
            record.sellerIdStr = source.getSellerId();
            record.name = source.getName();
            record.category = source.getCategory();
            record.description = source.getDescription();
            record.pricePhp = source.getPrice();
            record.stock = source.getStock();
            record.rating = source.getRating();
            record.mainImagePath = source.getImagePath();
            String colors = source.getColors();
            if (colors != null) {
                for (String color : colors.split(",")) {
                    if (!color.trim().isEmpty()) record.availableColors.add(color.trim());
                }
            }
            list.add(record);
        }
        return list;
    }

    public static String getProductImagePath(String productId) {
        return DatabaseManager.getProductImagePath(productId);
    }

    public static List<CartRow> getCartItems(String userId) {
        List<CartRow> rows = new ArrayList<>();
        for (CartItems item : DatabaseManager.loadCartItems(userId)) {
            CartRow row = new CartRow();
            row.cartItemId = item.getCartItemId();
            row.productId = item.getProductId();
            row.sellerIdStr = item.getSellerId();
            row.productName = item.getProductName();
            row.category = item.getCategory();
            row.pricePhp = item.getUnitPrice();
            row.stock = item.getStock();
            row.selectedVariation = item.getSelectedColor();
            row.quantity = item.getQuantity();
            row.mainImagePath = item.getImagePath();
            row.selected = DatabaseManager.isCartItemSelected(item.getCartItemId());
            if (item.getAvailableColors() != null) {
                row.availableColors = new ArrayList<>(Arrays.asList(item.getAvailableColors().split(",")));
            }
            rows.add(row);
        }
        return rows;
    }

    public static void addToCart(String userId, String productId, String selectedColor, int quantity) {
        try {
            DatabaseManager.addToCart(userId, productId, selectedColor, quantity);
        } catch (SQLException ex) {
            ex.printStackTrace();
        }
    }

    public static boolean addToCart(int userId, int productIdInt, String variation, int quantity) {
        addToCart(String.format("USR-%03d", userId), String.format("PRD-%03d", productIdInt), variation, quantity);
        return true;
    }

    public static void updateCartItemQuantity(int cartItemId, int quantity) {
        try {
            DatabaseManager.updateCartQuantity(cartItemId, quantity);
        } catch (SQLException ex) {
            ex.printStackTrace();
        }
    }

    public static void updateCartItemSelected(int cartItemId, boolean selected) {
        DatabaseManager.updateCartSelected(cartItemId, selected);
    }

    public static void updateCartItemVariation(int cartItemId, String variation) {
        DatabaseManager.updateCartVariation(cartItemId, variation);
    }

    public static void deleteCartItem(int cartItemId) {
        try {
            DatabaseManager.removeCartItem(cartItemId);
        } catch (SQLException ex) {
            ex.printStackTrace();
        }
    }

    public static void clearUserCart(String userId) {
        try {
            DatabaseManager.clearUserCart(userId);
        } catch (SQLException ex) {
            ex.printStackTrace();
        }
    }

    public static void removeCartItems(String userId, Map<Integer, String> purchasedItemsById) {
        if (userId == null || purchasedItemsById == null) return;
        for (Integer cartItemId : purchasedItemsById.keySet()) {
            deleteCartItem(cartItemId);
        }
    }

    public static List<VoucherRecord> getAvailableVouchers() {
        List<VoucherRecord> list = new ArrayList<>();
        for (Voucher v : DatabaseManager.loadActiveVouchers()) {
            list.add(toRecord(v));
        }
        return list;
    }

    public static VoucherRecord findVoucherByCode(String code) {
        Voucher v = DatabaseManager.findVoucherByCode(code);
        return v == null ? null : toRecord(v);
    }

    private static VoucherRecord toRecord(Voucher v) {
        VoucherRecord rec = new VoucherRecord();
        rec.code = v.getCode();
        rec.title = v.getDescription();
        rec.applicableCategory = v.getApplicableCategory();
        rec.discountType = v.getDiscountType();
        rec.discountValue = v.getDiscountValue();
        rec.maxDiscount = v.getMaxDiscount();
        rec.minSpend = v.getMinSpend();
        rec.usageLimit = v.getUsageLimit();
        rec.usedCount = v.getUsedCount();
        rec.isActive = v.isActive();
        return rec;
    }

    public static AddressRecord getBuyerAddress(int userId) { return ADDRESSES.getOrDefault(userId, new AddressRecord()); }
    public static boolean saveBuyerAddress(int userId, String recipient, String contact, String street, String city) {
        AddressRecord a = new AddressRecord(); a.recipientName = recipient; a.contactNumber = contact; a.streetBarangay = street; a.cityProvince = city; ADDRESSES.put(userId, a); return true;
    }
    public static PaymentRecord getBuyerPayment(int userId) { return PAYMENTS.getOrDefault(userId, new PaymentRecord()); }
    public static boolean saveBuyerPayment(int userId, PaymentRecord payment) { PAYMENTS.put(userId, payment); return true; }
    public static String getBuyerOrdersSummaryText(int userId) { return "View your order history in Buyer Account Settings."; }
    public static GeneralSettingsRecord getGeneralSettings(int userId) { return SETTINGS.computeIfAbsent(userId, key -> new GeneralSettingsRecord()); }
    public static boolean saveGeneralSettings(int userId, GeneralSettingsRecord settings) { SETTINGS.put(userId, settings); return true; }
}