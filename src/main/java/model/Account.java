package model;

public class Account {
    private final String userId;
    private String fullName;
    private String email;
    private String role;
    private String phone;
    private String address;
    private String currency;
    private String language;
    private String defaultPayment;
    private String savedNotes;

    public Account(String userId, String fullName, String email, String role, String phone, String address) {
        this(userId, fullName, email, role, phone, address, "PHP", "English", "Cash on Delivery", "");
    }

    public Account(String userId, String fullName, String email, String role, String phone, String address,
                   String currency, String language, String defaultPayment, String savedNotes) {
        this.userId = userId;
        this.fullName = fullName != null ? fullName : "";
        this.email = email != null ? email : "";
        this.role = role != null ? role : "BUYER";
        this.phone = phone != null ? phone : "";
        this.address = address != null ? address : "";
        this.currency = (currency == null || currency.trim().isEmpty()) ? "PHP" : currency.trim().toUpperCase();
        this.language = (language == null || language.trim().isEmpty()) ? "English" : language.trim();
        this.defaultPayment = (defaultPayment == null || defaultPayment.trim().isEmpty())
                ? "Cash on Delivery" : defaultPayment.trim();
        this.savedNotes = savedNotes != null ? savedNotes : "";
    }

    public String getUserId() { return userId; }
    public String getFullName() { return fullName; }
    public String getEmail() { return email; }
    public String getRole() { return role; }
    public String getPhone() { return phone; }
    public String getAddress() { return address; }
    public String getCurrency() { return currency; }
    public String getLanguage() { return language; }
    public String getDefaultPayment() { return defaultPayment; }
    public String getSavedNotes() { return savedNotes; }

    public void setFullName(String fullName) { this.fullName = fullName; }
    public void setRole(String role) { this.role = role; }
    public void setPhone(String phone) { this.phone = phone; }
    public void setAddress(String address) { this.address = address; }
    public void setCurrency(String currency) { this.currency = currency; }
    public void setLanguage(String language) { this.language = language; }
    public void setDefaultPayment(String defaultPayment) { this.defaultPayment = defaultPayment; }
    public void setSavedNotes(String savedNotes) { this.savedNotes = savedNotes; }
}