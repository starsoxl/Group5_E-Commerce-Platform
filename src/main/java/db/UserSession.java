package db;

import java.util.ArrayList;
import java.util.List;

public class UserSession {

    // Exchange rate: 1 USD = 58.50 PHP
    public static final double PHP_PER_USD = 58.50;

    private static ShippidieDAO.UserRecord currentUser;
    private static ShippidieDAO.GeneralSettingsRecord generalSettings;
    private static ShippidieDAO.ProductRecord selectedProduct;
    private static final List<Runnable> settingsListeners = new ArrayList<>();

    public static void login(ShippidieDAO.UserRecord user) {
        currentUser = user;
        if (user != null) {
            generalSettings = ShippidieDAO.getGeneralSettings(user.userId);
        } else {
            generalSettings = new ShippidieDAO.GeneralSettingsRecord();
        }
        notifySettingsChanged();
    }

    public static void logout() {
        currentUser = null;
        generalSettings = new ShippidieDAO.GeneralSettingsRecord();
        selectedProduct = null;
    }

    public static ShippidieDAO.UserRecord getCurrentUser() {
        if (currentUser == null) {
            // Fallback to buyer@shippidie.com if opened directly without login screen
            currentUser = ShippidieDAO.getUserByEmail("buyer@shippidie.com");
            if (currentUser != null) {
                generalSettings = ShippidieDAO.getGeneralSettings(currentUser.userId);
            }
        }
        return currentUser;
    }

    public static void refreshCurrentUser() {
        if (currentUser != null) {
            ShippidieDAO.UserRecord fresh = ShippidieDAO.getUserById(currentUser.userId);
            if (fresh != null) {
                currentUser = fresh;
            }
        }
    }

    public static int getCurrentUserId() {
        ShippidieDAO.UserRecord u = getCurrentUser();
        return (u != null) ? u.userId : 2;
    }

    /**
     * Returns the string-based user ID (e.g. "USR-001") matching the database schema.
     */
    public static String getCurrentUserStringId() {
        ShippidieDAO.UserRecord u = getCurrentUser();
        if (u != null && u.userIdStr != null && !u.userIdStr.isEmpty()) {
            return u.userIdStr;
        }
        return "USR-001";
    }

    public static ShippidieDAO.GeneralSettingsRecord getGeneralSettings() {
        if (generalSettings == null) {
            generalSettings = ShippidieDAO.getGeneralSettings(getCurrentUserId());
        }
        return generalSettings;
    }

    public static void setGeneralSettings(ShippidieDAO.GeneralSettingsRecord settings) {
        generalSettings = settings;
        notifySettingsChanged();
    }

    public static boolean isUsd() {
        ShippidieDAO.GeneralSettingsRecord gs = getGeneralSettings();
        return gs != null && gs.currency != null && gs.currency.contains("USD");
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

    public static ShippidieDAO.ProductRecord getSelectedProduct() {
        return selectedProduct;
    }

    public static void setSelectedProduct(ShippidieDAO.ProductRecord product) {
        selectedProduct = product;
    }

    public static void addSettingsListener(Runnable r) {
        if (r != null && !settingsListeners.contains(r)) {
            settingsListeners.add(r);
        }
    }

    public static void notifySettingsChanged() {
        for (Runnable r : new ArrayList<>(settingsListeners)) {
            r.run();
        }
    }
}