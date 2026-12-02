package gui.seller;

import java.util.*;

public class Order {
    private String orderId;
    private String userId;
    private List<OrderItem> productList;
    private double totalPrice;
    private Date createdAt;
    private String status;

    public Order(String orderId, String userId, List<OrderItem> productList, double totalPrice) {
        if (orderId == null || orderId.trim().isEmpty()) throw new IllegalArgumentException("Order ID is required.");
        if (userId == null || userId.trim().isEmpty()) throw new IllegalArgumentException("User ID is required.");
        if (productList == null || productList.isEmpty()) throw new IllegalArgumentException("An order needs at least one item.");
        if (totalPrice < 0) throw new IllegalArgumentException("Total cannot be negative.");
        this.orderId = orderId;
        this.userId = userId;
        this.productList = new ArrayList<OrderItem>(productList);
        this.totalPrice = totalPrice;
        this.createdAt = new Date();
        this.status = "PAID";
    }

    private Order(String orderId, String userId, double totalPrice, Date createdAt, String status) {
        this.orderId = orderId;
        this.userId = userId;
        this.productList = new ArrayList<OrderItem>();
        this.totalPrice = totalPrice;
        this.createdAt = createdAt != null ? new Date(createdAt.getTime()) : new Date();
        this.status = (status == null || status.trim().isEmpty()) ? "PAID" : status.trim();
    }

    public static Order fromDatabase(String orderId, String userId, double totalPrice, Date createdAt, String status) {
        return new Order(orderId, userId, totalPrice, createdAt, status);
    }

    public void addDatabaseItem(String productId, String productName, double unitPrice, int quantity) {
        this.productList.add(new OrderItem(productId, productName, unitPrice, quantity));
    }

    public String getOrderId() { return orderId; }
    public String getUserId() { return userId; }
    public List<OrderItem> getProductList() { return Collections.unmodifiableList(productList); }
    public double getTotalPrice() { return totalPrice; }
    public Date getCreatedAt() { return new Date(createdAt.getTime()); }
    public String getStatus() { return status; }

    public void setStatus(String status) {
        if (status == null || status.trim().isEmpty()) throw new IllegalArgumentException("Status is required.");
        this.status = status.trim();
    }
}

class OrderItem {
    private final String productId;
    private final String productName;
    private final double unitPrice;
    private final int quantity;

    public OrderItem(Product product, int quantity) {
        if (product == null) throw new IllegalArgumentException("Product is required.");
        if (quantity <= 0) throw new IllegalArgumentException("Quantity must be positive.");
        this.productId = product.getId();
        this.productName = product.getName();
        this.unitPrice = product.getPrice();
        this.quantity = quantity;
    }

    OrderItem(String productId, String productName, double unitPrice, int quantity) {
        this.productId = productId;
        this.productName = productName;
        this.unitPrice = unitPrice;
        this.quantity = quantity;
    }

    public String getProductId() { return productId; }
    public String getProductName() { return productName; }
    public double getUnitPrice() { return unitPrice; }
    public int getQuantity() { return quantity; }
    public double getSubtotal() { return unitPrice * quantity; }
}