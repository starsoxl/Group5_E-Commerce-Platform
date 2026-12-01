//One product and quantity within an order.
public class OrderItem {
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

    public String getProductId() { return productId; }
    public String getProductName() { return productName; }
    public double getUnitPrice() { return unitPrice; }
    public int getQuantity() { return quantity; }
    public double getSubtotal() { return unitPrice * quantity; }
}
