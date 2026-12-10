package service;

import java.sql.SQLException;
import java.util.List;
import db.DatabaseManager;
import gui.seller.Product;

public class ProductService {

    public List<Product> getAllProducts() {
        return DatabaseManager.loadAllProducts();
    }

    public Product getProductById(String productId) {
        return DatabaseManager.loadProductById(productId);
    }

    public List<Product> getProductsBySeller(String sellerId) {
        return DatabaseManager.loadProductsBySellerId(sellerId);
    }

    public void saveProduct(Product product) throws SQLException {
        DatabaseManager.saveProduct(product);
    }

    public void deleteProduct(String productId) throws SQLException {
        DatabaseManager.deleteProduct(productId);
    }

    public void rateProduct(String userId, String orderId, String productId, int stars) throws SQLException {
        DatabaseManager.submitProductRating(userId, orderId, productId, stars);
    }
}