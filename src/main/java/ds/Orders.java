package ds;

import java.util.ArrayList;
import java.util.List;

import db.ShippidieDAO;

public class Orders {
    private String orderId;
    private String userId;
    private List<ShippidieDAO.CartRow> productList;
    private double totalPrice;
    private String status;
    private String paymentMethod;

    public Orders(String orderId, String userId, List<ShippidieDAO.CartRow> productList, double totalPrice, String status, String paymentMethod) {
        this.orderId = orderId;
        this.userId = userId;
        this.productList = productList != null ? productList : new ArrayList<>();
        this.totalPrice = totalPrice;
        this.status = status;
        this.paymentMethod = paymentMethod;
    }

    public String getOrderId() { return orderId; }
    public String getUserId() { return userId; }
    public List<ShippidieDAO.CartRow> getProductList() { return productList; }
    public double getTotalPrice() { return totalPrice; }
    public String getStatus() { return status; }
    public String getPaymentMethod() { return paymentMethod; }
    public void setStatus(String status) { this.status = status; }
}