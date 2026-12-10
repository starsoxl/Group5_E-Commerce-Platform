package gui.seller;

import java.util.*;
import db.IdGenerator;

public class Order {
    private String orderId;
    private String userId;
    private List<OrderItem> productList;
    private double totalPrice;
    private Date createdAt;
    private String status;
    private double merchandiseSubtotal;
    private double shippingFee;
    private double voucherDiscount;
    private String recipientName = "";
    private String contactNumber = "";
    private String deliveryAddress = "";
    private String courier = "";
    private String paymentMethod = "";
    private String paymentAccountMasked = "";
    private String voucherCode = "";

    public Order(String orderId, String userId, List<OrderItem> productList, double totalPrice) {
        if (orderId == null || !orderId.trim().matches("ORD-\\d{3,}")) throw new IllegalArgumentException("Order ID must use ORD-### format.");
        if (userId == null || !userId.trim().matches("USR-\\d{3,}")) throw new IllegalArgumentException("User ID must use USR-### format.");
        IdGenerator.observeOrderId(orderId);
        if (productList == null || productList.isEmpty()) throw new IllegalArgumentException("An order needs at least one item.");
        if (totalPrice < 0) throw new IllegalArgumentException("Total cannot be negative.");
        this.orderId = orderId;
        this.userId = userId;
        this.productList = new ArrayList<OrderItem>(productList);
        this.totalPrice = totalPrice;
        this.createdAt = new Date();
        this.status = "PENDING";
    }

    private Order(String orderId, String userId, double totalPrice, Date createdAt, String status) {
        if (orderId == null || !orderId.trim().matches("ORD-\\d{3,}")) throw new IllegalArgumentException("Order ID must use ORD-### format.");
        if (userId == null || !userId.trim().matches("USR-\\d{3,}")) throw new IllegalArgumentException("User ID must use USR-### format.");
        IdGenerator.observeOrderId(orderId);
        this.orderId = orderId;
        this.userId = userId;
        this.productList = new ArrayList<OrderItem>();
        this.totalPrice = totalPrice;
        this.createdAt = createdAt != null ? new Date(createdAt.getTime()) : new Date();
        this.status = (status == null || status.trim().isEmpty()) ? "PENDING" : status.trim();
    }

    public static Order fromDatabase(String orderId, String userId, double totalPrice, Date createdAt, String status) {
        return new Order(orderId, userId, totalPrice, createdAt, status);
    }

    public void addDatabaseItem(String productId, String productName, double unitPrice, int quantity) {
        this.addDatabaseItem(productId, "", productName, unitPrice, quantity);
    }

    public void addDatabaseItem(String productId, String sellerId, String productName,
            double unitPrice, int quantity) {
        this.productList.add(new OrderItem(productId, sellerId, productName, unitPrice, quantity));
    }

    public void setCheckoutDetails(double merchandiseSubtotal, double shippingFee, double voucherDiscount,
            String recipientName, String contactNumber, String deliveryAddress, String courier,
            String paymentMethod, String paymentAccountMasked, String voucherCode) {
        this.merchandiseSubtotal = merchandiseSubtotal;
        this.shippingFee = shippingFee;
        this.voucherDiscount = voucherDiscount;
        this.recipientName = safe(recipientName);
        this.contactNumber = safe(contactNumber);
        this.deliveryAddress = safe(deliveryAddress);
        this.courier = safe(courier);
        this.paymentMethod = safe(paymentMethod);
        this.paymentAccountMasked = safe(paymentAccountMasked);
        this.voucherCode = safe(voucherCode);
    }

    private String safe(String value) { return value == null ? "" : value.trim(); }

    public String getOrderId() { return orderId; }
    public String getUserId() { return userId; }
    public List<OrderItem> getProductList() { return Collections.unmodifiableList(productList); }
    public double getTotalPrice() { return totalPrice; }
    public Date getCreatedAt() { return new Date(createdAt.getTime()); }
    public String getStatus() { return status; }
    public boolean isDelivered() {
        return "DELIVERED".equalsIgnoreCase(status) || "COMPLETED".equalsIgnoreCase(status);
    }
    public double getMerchandiseSubtotal() { return merchandiseSubtotal; }
    public double getShippingFee() { return shippingFee; }
    public double getVoucherDiscount() { return voucherDiscount; }
    public String getRecipientName() { return recipientName; }
    public String getContactNumber() { return contactNumber; }
    public String getDeliveryAddress() { return deliveryAddress; }
    public String getCourier() { return courier; }
    public String getPaymentMethod() { return paymentMethod; }
    public String getPaymentAccountMasked() { return paymentAccountMasked; }
    public String getVoucherCode() { return voucherCode; }
    public String getItemsSummary() {
        StringBuilder summary = new StringBuilder();
        for (OrderItem item : productList) {
            summary.append("  ").append(item.getProductName()).append(" (x")
                    .append(item.getQuantity()).append(") - PHP ")
                    .append(String.format("%.2f", item.getSubtotal())).append("\n");
        }
        return summary.toString();
    }

    public void setStatus(String status) {
        if (status == null || status.trim().isEmpty()) throw new IllegalArgumentException("Status is required.");
        this.status = status.trim();
    }

    public static class OrderItem {
        private final String productId;
        private final String productName;
        private final String sellerId;
        private final double unitPrice;
        private final int quantity;

        public OrderItem(Product product, int quantity) {
            if (product == null) throw new IllegalArgumentException("Product is required.");
            if (quantity <= 0) throw new IllegalArgumentException("Quantity must be positive.");
            this.productId = product.getId();
            this.sellerId = product.getSellerId();
            this.productName = product.getName();
            this.unitPrice = product.getPrice();
            this.quantity = quantity;
        }

        public OrderItem(String productId, String productName, double unitPrice, int quantity) {
            this(productId, "", productName, unitPrice, quantity);
        }

        public OrderItem(String productId, String sellerId, String productName, double unitPrice, int quantity) {
            this.productId = productId;
            this.sellerId = sellerId == null ? "" : sellerId;
            this.productName = productName;
            this.unitPrice = unitPrice;
            this.quantity = quantity;
        }

        public String getProductId() { return productId; }
        public String getSellerId() { return sellerId; }
        public String getProductName() { return productName; }
        public double getUnitPrice() { return unitPrice; }
        public int getQuantity() { return quantity; }
        public double getSubtotal() { return unitPrice * quantity; }
    }
}