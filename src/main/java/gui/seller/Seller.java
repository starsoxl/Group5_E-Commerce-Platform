package gui.seller;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/** Stores the seller's shop, contact information, and session state. */
public class Seller {
    private static final SessionManager SHARED_SESSIONS = new SessionManager();

    private String sellerId;
    private String storeName;
    private String ownerName;
    private String email;
    private String phone;
    private String address;
    private final List<Order> orderHistory = new ArrayList<Order>();

    public Seller(String sellerId, String storeName, String ownerName,
                  String email, String phone, String address) {
        this.sellerId = required(sellerId, "Seller ID");
        updateProfile(storeName, ownerName, email, phone, address);
    }

    public void updateProfile(String storeName, String ownerName, String email,
                              String phone, String address) {
        this.storeName = required(storeName, "Store name");
        this.ownerName = required(ownerName, "Owner name");
        this.email = required(email, "Email");
        this.phone = required(phone, "Phone");
        this.address = required(address, "Address");
    }

    private String required(String value, String field) {
        if (value == null || value.trim().isEmpty()) throw new IllegalArgumentException(field + " is required.");
        return value.trim();
    }

    public void addOrder(Order order) {
        if (order != null) orderHistory.add(order);
    }

    public String getSellerId() { return sellerId; }
    public String getStoreName() { return storeName; }
    public String getOwnerName() { return ownerName; }
    public String getEmail() { return email; }
    public String getPhone() { return phone; }
    public String getAddress() { return address; }
    public List<Order> getOrderHistory() { return Collections.unmodifiableList(orderHistory); }

    @Override
    public String toString() {
        return storeName + " | " + ownerName + " | " + email + " | " + phone + " | " + address;
    }

    // Cross-package session helpers backed by SessionManager
    public static void loginSession(Seller seller) {
        SHARED_SESSIONS.login(seller);
    }

    public static Seller getSessionSeller(String sellerId) {
        return SHARED_SESSIONS.getSeller(sellerId);
    }

    public static boolean isSessionLoggedIn(String sellerId) {
        return SHARED_SESSIONS.isLoggedIn(sellerId);
    }

    public static void logoutSession(String sellerId) {
        SHARED_SESSIONS.logout(sellerId);
    }

    public static int getActiveSessionCount() {
        return SHARED_SESSIONS.getActiveSessionCount();
    }
}

/** Customer account model retained for OrderService compatibility. */
class User {
    private final String userId;
    private String name;
    private String email;
    private final List<Order> orderHistory = new ArrayList<Order>();

    public User(String userId, String name, String email) {
        if (userId == null || !userId.trim().matches("USR-\\d{3,}")) throw new IllegalArgumentException("User ID must use USR-### format.");
        this.userId = userId.trim();
        updateProfile(name, email);
    }

    public void updateProfile(String name, String email) {
        if (name == null || name.trim().isEmpty()) throw new IllegalArgumentException("Name is required.");
        if (email == null || !email.contains("@")) throw new IllegalArgumentException("A valid email is required.");
        this.name = name.trim();
        this.email = email.trim();
    }

    public void addOrder(Order order) {
        if (order != null) orderHistory.add(order);
    }

    public String getId() { return userId; }
    public String getUserId() { return userId; }
    public String getName() { return name; }
    public String getEmail() { return email; }
    public List<Order> getOrderHistory() { return Collections.unmodifiableList(orderHistory); }
}

/**
 * HashMap-based session store.
 * Average lookup, insertion, and removal are O(1).
 */
class SessionManager {
    private final Map<String, Seller> activeSessions = new HashMap<String, Seller>();

    public void login(Seller seller) {
        if (seller == null) throw new IllegalArgumentException("Seller is required.");
        activeSessions.put(seller.getSellerId(), seller);
    }

    public Seller getSeller(String sellerId) {
        return activeSessions.get(sellerId);
    }

    public boolean isLoggedIn(String sellerId) {
        return activeSessions.containsKey(sellerId);
    }

    public void logout(String sellerId) {
        activeSessions.remove(sellerId);
    }

    public int getActiveSessionCount() {
        return activeSessions.size();
    }
}