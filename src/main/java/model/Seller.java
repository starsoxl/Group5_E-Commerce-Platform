package model;
public class Seller {
    private String sellerId;
    private String storeName;
    public Seller(String sellerId, String storeName) {
        this.sellerId = sellerId;
        this.storeName = storeName;
    }
    public String getSellerId() { return sellerId; }
    public String getStoreName() { return storeName; }
}