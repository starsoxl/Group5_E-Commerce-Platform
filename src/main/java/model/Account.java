package model;

public class Account {
    private final String userId;
    private String fullName;
    private String username;
    private String email;
    private String role;
    private String phone;
    private String gender;
    private String dateOfBirth;
    private String address;
    private String currency;
    private String language;
    private String defaultPayment;
    private String savedNotes;

    public Account(String userId, String fullName, String email, String role, String phone, String address) {
        this(userId, fullName, "", email, role, phone, address, "PHP", "English", "", "");
    }

    public Account(String userId, String fullName, String username, String email, String role, String phone, String address) {
        this(userId, fullName, username, email, role, phone, address, "PHP", "English", "", "");
    }

    public Account(String userId, String fullName, String email, String role, String phone, String address,
                   String currency, String language, String defaultPayment, String savedNotes) {
        this(userId, fullName, "", email, role, phone, address, currency, language, defaultPayment, savedNotes);
    }

    public Account(String userId, String fullName, String username, String email, String role, String phone, String address,
                   String currency, String language, String defaultPayment, String savedNotes) {
        if (userId == null || !userId.trim().matches("USR-\\d{3,}")) {
            throw new IllegalArgumentException("User ID must use USR-### format.");
        }
        this.userId = userId.trim();
        db.IdGenerator.observeUserId(this.userId);
        this.fullName = fullName != null ? fullName : "";
        this.username = username != null ? username : "";
        this.email = email != null ? email : "";
        this.role = role != null ? role : "BUYER";
        this.phone = phone != null ? phone : "";
        this.gender = "";
        this.dateOfBirth = "";
        this.address = address != null ? address : "";
        this.currency = (currency == null || currency.trim().isEmpty()) ? "PHP" : currency.trim().toUpperCase();
        this.language = (language == null || language.trim().isEmpty()) ? "English" : language.trim();
        this.defaultPayment = (defaultPayment == null || defaultPayment.trim().isEmpty())
                ? "Cash on Delivery" : defaultPayment.trim();
        this.savedNotes = savedNotes != null ? savedNotes : "";
    }

    public String getUserId() { return userId; }
    public String getFullName() { return fullName; }
    public String getUsername() { return username; }
    public String getEmail() { return email; }
    public String getRole() { return role; }
    public String getPhone() { return phone; }
    public String getGender() { return gender; }
    public String getDateOfBirth() { return dateOfBirth; }
    public String getAddress() { return address; }
    public String getCurrency() { return currency; }
    public String getLanguage() { return language; }
    public String getDefaultPayment() { return defaultPayment; }
    public String getSavedNotes() { return savedNotes; }

    public void setFullName(String fullName) { this.fullName = fullName; }
    public void setUsername(String username) { this.username = username; }
    public void setEmail(String email) { this.email = email; }
    public void setRole(String role) { this.role = role; }
    public void setPhone(String phone) { this.phone = phone; }
    public void setGender(String gender) { this.gender = gender; }
    public void setDateOfBirth(String dateOfBirth) { this.dateOfBirth = dateOfBirth; }
    public void setAddress(String address) { this.address = address; }
    public void setCurrency(String currency) { this.currency = currency; }
    public void setLanguage(String language) { this.language = language; }
    public void setDefaultPayment(String defaultPayment) { this.defaultPayment = defaultPayment; }
    public void setSavedNotes(String savedNotes) { this.savedNotes = savedNotes; }
}