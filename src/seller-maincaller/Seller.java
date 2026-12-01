//Stores the seller's shop and contact information.
public class Seller {
    private String sellerId, storeName, ownerName, email, phone, address;

    public Seller(String sellerId, String storeName, String ownerName,
                  String email, String phone, String address) {
        this.sellerId = required(sellerId, "Seller ID");
        updateProfile(storeName, ownerName, email, phone, address);
    }

    public void updateProfile(String storeName, String ownerName, String email,
                              String phone, String address) {
        this.storeName = required(storeName, "Store name");
        this.ownerName = required(ownerName, "Owner name");
        this.email = required(email, "Email");
        this.phone = required(phone, "Phone");
        this.address = required(address, "Address");
    }

    private String required(String value, String field) {
        if (value == null || value.trim().isEmpty()) throw new IllegalArgumentException(field + " is required.");
        return value.trim();
    }

    public String getSellerId() { return sellerId; }
    public String getStoreName() { return storeName; }
    public String getOwnerName() { return ownerName; }
    public String getEmail() { return email; }
    public String getPhone() { return phone; }
    public String getAddress() { return address; }

    @Override
    public String toString() {
        return storeName + " | " + ownerName + " | " + email + " | " + phone + " | " + address;
    }
}
