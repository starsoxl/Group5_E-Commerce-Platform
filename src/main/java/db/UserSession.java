
package db;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

import model.Account;

public class UserSession {

    // Exchange rate: 1 USD = 58.50 PHP
    public static final double PHP_PER_USD = 58.50;

    // ==========================================
    // HASHMAP: USER SESSION MANAGEMENT
    // ==========================================

    // Key: User ID
    // Value: Account information
    private static final HashMap<String, Account> activeSessions = new HashMap<String, Account>();

    // Currently logged-in account
    private static Account currentAccount;

    // ==========================================
    // EXISTING USER SESSION VARIABLES
    // ==========================================

    private static ShippidieDAO.UserRecord currentUser;
    private static ShippidieDAO.GeneralSettingsRecord generalSettings;
    private static ShippidieDAO.ProductRecord selectedProduct;
    private static final List<Runnable> settingsListeners = new ArrayList<Runnable>();

    // ==========================================
    // HASHMAP OPERATIONS
    // ==========================================

    /**
     * Adds an authenticated account to the HashMap.
     */
    public static void login(Account account) {
        if (account == null
                || account.getUserId() == null
                || account.getUserId().trim().isEmpty()) {

            throw new IllegalArgumentException("Invalid user account.");
        }

        String userId = account.getUserId().trim();

        // Insert account into HashMap
        activeSessions.put(userId, account);

        // Set current account
        currentAccount = account;

        // Retrieve corresponding database user
        try {
            String numericId = userId.replaceAll("[^0-9]", "");
            if (!numericId.isEmpty()) {
                int id = Integer.parseInt(numericId);
                currentUser = ShippidieDAO.getUserById(id);
            } else {
                currentUser = null;
            }

        } catch (NumberFormatException e) {
            currentUser = null;
        }
        // Load user settings
        if (currentUser != null) {
            generalSettings = ShippidieDAO.getGeneralSettings(currentUser.userId);
        } else {
            generalSettings = new ShippidieDAO.GeneralSettingsRecord();
        }
        notifySettingsChanged();
    }

    /**
     * Retrieves an account using its User ID.
     */
    public static Account getSession(String userId) {
        if (userId == null) {
            return null;
        } return activeSessions.get(userId.trim());
    }

    /**
     * Gets the currently logged-in account.
     */
    public static Account getCurrentAccount() {
        if (currentAccount == null) {
            return null;
        }
        return activeSessions.get(currentAccount.getUserId());
    }

    /**
     * Checks if a user has an active session.
     */
    public static boolean isLoggedIn(String userId) {
        if (userId == null) {
            return false;
        }
        return activeSessions.containsKey(userId.trim());
    }

    /**
     * Returns the total number of active sessions.
     */
    public static int getActiveSessionCount() {
        return activeSessions.size();
    }

    /**
     * Removes a specific user session.
     */
    public static void removeSession(String userId) {
        if (userId == null) {
            return;
        }
        String key = userId.trim();
        activeSessions.remove(key);

        if (currentAccount != null && key.equals(currentAccount.getUserId())) {
            currentAccount = null;
            currentUser = null;

            generalSettings = new ShippidieDAO.GeneralSettingsRecord();
            selectedProduct = null;
            notifySettingsChanged();
        }
    }

    // ==========================================
    // EXISTING DATABASE USER LOGIN
    // ==========================================

    /**
     * Preserves the original UserRecord login method.
     */
    public static void login(ShippidieDAO.UserRecord user) {
        if (user == null) {
            logout();
            return;
        }

        String userId = user.userIdStr;

        if (userId == null || userId.trim().isEmpty()) {
            userId = String.valueOf(user.userId);
        }

        Account account = new Account(
                userId,
                user.fullName,
                user.email,
                user.role,
                user.phone,
                ""
        );

        activeSessions.put(userId, account);

        currentAccount = account;
        currentUser = user;

        generalSettings = ShippidieDAO.getGeneralSettings(user.userId);

        notifySettingsChanged();
    }

    // ==========================================
    // LOGOUT
    // ==========================================

    /**
     * Logs out the current account and removes
     * its session from the HashMap.
     */
    public static void logout() {
        if (currentAccount != null) {
            String userId = currentAccount.getUserId();
            activeSessions.remove(userId);
        }

        currentAccount = null;
        currentUser = null;

        generalSettings = new ShippidieDAO.GeneralSettingsRecord();
        selectedProduct = null;

        notifySettingsChanged();
    }

    // ==========================================
    // CURRENT USER INFORMATION
    // ==========================================

    public static Account getCurrentAccount() {
        if (currentAccount == null) {
            return null;
        }

        return activeSessions.get( currentAccount.getUserId());
    }

    public static ShippidieDAO.UserRecord getCurrentUser() {
        return currentUser;
    }

    public static void refreshCurrentUser() {
        if (currentUser != null) {

            ShippidieDAO.UserRecord fresh =ShippidieDAO.getUserById(currentUser.userId);

            if (fresh != null) {
                currentUser = fresh;
            }
        }
    }

    public static int getCurrentUserId() {
        ShippidieDAO.UserRecord user = getCurrentUser();
        return (user != null) ? user.userId : -1;
    }

    public static String getCurrentUserStringId() {
        ShippidieDAO.UserRecord user = getCurrentUser();
        if (user != null && user.userIdStr != null && !user.userIdStr.isEmpty()) {

            return user.userIdStr;
        }

        return "";
    }

    // ==========================================
    // GENERAL SETTINGS
    // ==========================================

    public static ShippidieDAO.GeneralSettingsRecord getGeneralSettings() {
        if (generalSettings == null) {
            if (currentUser != null) {
                generalSettings = ShippidieDAO.getGeneralSettings(currentUser.userId);
            } else {
                generalSettings = new ShippidieDAO.GeneralSettingsRecord();
            }
        }

        return generalSettings;
    }

    public static void setGeneralSettings(ShippidieDAO.GeneralSettingsRecord settings) {
        generalSettings = settings;

        notifySettingsChanged();
    }

    // ==========================================
    // CURRENCY SETTINGS
    // ==========================================

    public static boolean isUsd() {

        ShippidieDAO.GeneralSettingsRecord gs =
                getGeneralSettings();

        return gs != null
                && gs.currency != null
                && gs.currency.contains("USD");
    }

    public static double convertFromPhp(double phpAmount) {
        if (isUsd()) {
            return Math.round((phpAmount / PHP_PER_USD) * 100.0) / 100.0;
        }

        return phpAmount;
    }

    public static double convertToPhp(double displayAmount) {
        if (isUsd()) {
            return displayAmount * PHP_PER_USD;
        }

        return displayAmount;
    }

    public static String getCurrencySymbol() {
        return isUsd() ? "$" : "₱";
    }

    public static String formatPrice(double phpAmount) {
        if (isUsd()) {
            double usd = phpAmount / PHP_PER_USD;
            return String.format("$%,.2f", usd);
        }

        if (phpAmount == Math.floor(phpAmount)) {
            return String.format("₱%,.0f", phpAmount);
        }

        return String.format("₱%,.2f", phpAmount);
    }

    // ==========================================
    // SELECTED PRODUCT
    // ==========================================

    public static ShippidieDAO.ProductRecord getSelectedProduct() {
        return selectedProduct;
    }

    public static void setSelectedProduct(ShippidieDAO.ProductRecord product) {
        selectedProduct = product;
    }

    // ==========================================
    // SETTINGS LISTENERS
    // ==========================================

    public static void addSettingsListener(Runnable r) {
        if (r != null && !settingsListeners.contains(r)) {
            settingsListeners.add(r);
        }
    }

    public static void notifySettingsChanged() {
        for (Runnable r : new ArrayList<Runnable>(settingsListeners)) {
            r.run();
        }
    }
}
