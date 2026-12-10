package gui.seller;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import db.DatabaseManager;
import gui.seller.Order.OrderItem;

public class OrderService {

    private final List<Order> orders = new ArrayList<>();

    public OrderService() {
        reloadOrdersFromDatabase();
    }

    public void reloadOrdersFromDatabase() {
        orders.clear();
        orders.addAll(DatabaseManager.loadAllOrders());
    }

    public void addOrder(Order order) {
        if (order != null) {
            orders.add(order);
        }
    }

    public List<Order> getAllOrders() {
        return Collections.unmodifiableList(orders);
    }

    public List<Order> getOrdersForSeller(String sellerId) {
        if (sellerId == null || sellerId.trim().isEmpty()) {
            return getAllOrders();
        }

        List<Order> matching = new ArrayList<>();
        for (Order order : orders) {
            for (OrderItem item : order.getProductList()) {
                if (sellerId.equals(resolveSellerId(item))) {
                    matching.add(order);
                    break;
                }
            }
        }
        return matching;
    }

    public double getOrderRevenueForSeller(Order order, String sellerId) {
        if (order == null) {
            return 0.0;
        }
        if (sellerId == null || sellerId.trim().isEmpty()) {
            return order.getTotalPrice();
        }

        double total = 0.0;
        for (OrderItem item : order.getProductList()) {
            if (sellerId.equals(resolveSellerId(item))) {
                total += item.getSubtotal();
            }
        }
        return total;
    }

    public double getRevenueForSeller(String sellerId) {
        if (sellerId == null || sellerId.trim().isEmpty()) {
            return getTotalRevenue();
        }

        double total = 0.0;
        for (Order order : orders) {
            for (OrderItem item : order.getProductList()) {
                if (sellerId.equals(resolveSellerId(item))) {
                    total += item.getSubtotal();
                }
            }
        }
        return total;
    }

    private String resolveSellerId(OrderItem item) {
        if (item == null) return "";
        Product currentProduct = DatabaseManager.loadProductById(item.getProductId());
        if (currentProduct != null && currentProduct.getSellerId() != null
                && !currentProduct.getSellerId().trim().isEmpty()) {
            return currentProduct.getSellerId().trim();
        }
        return item.getSellerId() == null ? "" : item.getSellerId().trim();
    }

    public double getTotalRevenue() {
        double total = 0.0;
        for (Order o : orders) {
            total += o.getTotalPrice();
        }
        return total;
    }
}