package gui.seller;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import db.DatabaseManager;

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
        for (Order o : orders) {
            matching.add(o);
        }
        return matching;
    }

    public double getTotalRevenue() {
        double total = 0.0;
        for (Order o : orders) {
            total += o.getTotalPrice();
        }
        return total;
    }
}