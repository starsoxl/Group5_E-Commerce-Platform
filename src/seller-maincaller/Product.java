import java.util.Objects;

public class Product {
    private String id, name, category, description;
    private double price, rating;
    private int stock;

    public Product(String id, String name, double price, String category,
                   int stock, double rating, String description) {
        setId(id);
        setName(name);
        setPrice(price);
        setCategory(category);
        setStock(stock);
        setRating(rating);
        setDescription(description);
    }

    // Compatibility constructor for the original seller Product class. 
    public Product(String name, String category, double price, int stock, String description) {
        this("P-" + System.nanoTime(), name, price, category, stock, 0.0, description);
    }

    public String getId() { return id; }
    public String getName() { return name; }
    public double getPrice() { return price; }
    public String getCategory() { return category; }
    public int getStock() { return stock; }
    public double getRating() { return rating; }
    public String getDescription() { return description; }

    public void setId(String id) {
        if (id == null || id.trim().isEmpty()) throw new IllegalArgumentException("Product ID is required.");
        this.id = id.trim();
    }
    public void setName(String name) {
        if (name == null || name.trim().isEmpty()) throw new IllegalArgumentException("Product name is required.");
        this.name = name.trim();
    }
    public void setPrice(double price) {
        if (price < 0 || Double.isNaN(price) || Double.isInfinite(price))
            throw new IllegalArgumentException("Price must be a valid non-negative amount.");
        this.price = price;
    }
    public void setCategory(String category) {
        if (category == null || category.trim().isEmpty()) throw new IllegalArgumentException("Category is required.");
        this.category = category.trim();
    }
    public void setStock(int stock) {
        if (stock < 0) throw new IllegalArgumentException("Stock cannot be negative.");
        this.stock = stock;
    }
    public void setRating(double rating) {
        if (rating < 0 || rating > 5 || Double.isNaN(rating))
            throw new IllegalArgumentException("Rating must be between 0 and 5.");
        this.rating = rating;
    }
    public void setDescription(String description) {
        this.description = description == null ? "" : description.trim();
    }

    public void reduceStock(int quantity) {
        if (quantity <= 0 || quantity > stock) throw new IllegalArgumentException("Invalid stock quantity.");
        stock -= quantity;
    }

    @Override
    public String toString() {
        return id + " | " + name + " | " + category + " | PHP "
                + String.format("%.2f", price) + " | Stock: " + stock
                + " | Rating: " + String.format("%.1f", rating) + "/5";
    }

    @Override
    public boolean equals(Object other) {
        if (this == other) return true;
        if (!(other instanceof Product)) return false;
        Product product = (Product) other;
        return id.equalsIgnoreCase(product.id);
    }

    @Override
    public int hashCode() { return Objects.hash(id.toLowerCase()); }
}
