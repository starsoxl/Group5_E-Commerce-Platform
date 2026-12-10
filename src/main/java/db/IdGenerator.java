package db;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

/** Generates the application's readable entity identifiers. */
public final class IdGenerator {
    private static int nextUserNumber = 2; // USR-001 is reserved for the initial Admin.
    private static int nextProductNumber = 1;
    private static int nextOrderNumber = 1;
    private static int nextSellerNumber = 1;

    private IdGenerator() { }

    public static synchronized void syncFromDatabase() {
        try (Connection conn = DatabaseConnection.getConnection()) {
            syncTable(conn, "SELECT user_id FROM users", "USR");
            syncTable(conn, "SELECT seller_id FROM sellers", "SLR");
            syncTable(conn, "SELECT product_id FROM products", "PRD");
            syncTable(conn, "SELECT order_id FROM orders", "ORD");
        } catch (SQLException ignored) {
        }
    }

    private static void syncTable(Connection conn, String sql, String prefix) throws SQLException {
        try (PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                String id = rs.getString(1);
                switch (prefix) {
                    case "USR": observeUserId(id); break;
                    case "SLR": observeSellerId(id); break;
                    case "PRD": observeProductId(id); break;
                    case "ORD": observeOrderId(id); break;
                    default: break;
                }
            }
        }
    }

    public static synchronized String nextUserId() { return format("USR", nextUserNumber++); }
    public static synchronized String nextProductId() { return format("PRD", nextProductNumber++); }
    public static synchronized String nextOrderId() { return format("ORD", nextOrderNumber++); }
    public static synchronized String nextSellerId() { return format("SLR", nextSellerNumber++); }

    public static synchronized void observeUserId(String id) { nextUserNumber = Math.max(nextUserNumber, parse(id, "USR") + 1); }
    public static synchronized void observeSellerId(String id) { nextSellerNumber = Math.max(nextSellerNumber, parse(id, "SLR") + 1); }
    public static synchronized void observeProductId(String id) { nextProductNumber = Math.max(nextProductNumber, parse(id, "PRD") + 1); }
    public static synchronized void observeOrderId(String id) { nextOrderNumber = Math.max(nextOrderNumber, parse(id, "ORD") + 1); }

    private static String format(String prefix, int number) { return prefix + "-00" + number; }
    private static int parse(String id, String prefix) {
        String base = prefix + "-00";
        if (id == null || !id.startsWith(base) || id.length() <= base.length()) return 0;
            String suffix = id.substring(base.length());
        if (!suffix.matches("\\d+")) return 0;

        try {
        return Integer.parseInt(suffix);
        
            } catch (NumberFormatException ex) {

            return 0;
        }
    }
}