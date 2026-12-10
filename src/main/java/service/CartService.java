package service;

import java.sql.SQLException;
import java.util.List;
import db.DatabaseManager;
import model.CartItems;

public class CartService {

    public List<CartItems> getCartItems(String userId) {
        return DatabaseManager.loadCartItems(userId);
    }

    public List<CartItems> getSelectedCartItems(String userId) {
        return DatabaseManager.loadSelectedCartItems(userId);
    }

    public void addItem(String userId, String productId, String color, int quantity) throws SQLException {
        DatabaseManager.addToCart(userId, productId, color, quantity);
    }

    public void updateQuantity(int cartItemId, int quantity) throws SQLException {
        DatabaseManager.updateCartQuantity(cartItemId, quantity);
    }

    public void removeItem(int cartItemId) throws SQLException {
        DatabaseManager.removeCartItem(cartItemId);
    }

    public void clearCart(String userId) throws SQLException {
        DatabaseManager.clearUserCart(userId);
    }
}