package model;

public class CartItems {
    private final int cartItemId;
    private final String userId;
    private final String productId;
    private final String productName;
    private final String sellerId;
    private final String category;
    private final double unitPrice;
    private final int stock;
    private final String imagePath;
    private final String selectedColor;
    private final String availableColors;
    private int quantity;

    public CartItems(int cartItemId, String userId, String productId, String productName,
                     String sellerId, String category, double unitPrice, int stock,
                     String imagePath, String selectedColor, String availableColors, int quantity) {
        this.cartItemId = cartItemId;
        this.userId = userId;
        this.productId = productId;
        this.productName = productName;
        this.sellerId = sellerId;
        this.category = category;
        this.unitPrice = unitPrice;
        this.stock = stock;
        this.imagePath = imagePath != null ? imagePath : "";
        this.selectedColor = (selectedColor == null || selectedColor.trim().isEmpty()) ? "Default" : selectedColor;
        this.availableColors = (availableColors == null || availableColors.trim().isEmpty()) ? "Black,White" : availableColors;
        this.quantity = quantity;
    }

    public int getCartItemId() { return cartItemId; }
    public String getUserId() { return userId; }
    public String getProductId() { return productId; }
    public String getProductName() { return productName; }
    public String getSellerId() { return sellerId; }
    public String getCategory() { return category; }
    public double getUnitPrice() { return unitPrice; }
    public int getStock() { return stock; }
    public String getImagePath() { return imagePath; }
    public String getSelectedColor() { return selectedColor; }
    public String getAvailableColors() { return availableColors; }
    public int getQuantity() { return quantity; }
    public void setQuantity(int quantity) { this.quantity = quantity; }
}