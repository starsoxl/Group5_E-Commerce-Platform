import java.util.*;
//Completed or pending customer order.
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
