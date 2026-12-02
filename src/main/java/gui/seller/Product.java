package gui.seller;

import java.util.*;

public class Product {

    private String id;
    private String sellerId;
    private String name;
    private String category;
    private double price;
    private int stock;
    private double rating;
    private String description;
    private String imagePath;
    private String colors;

    public Product(String name, String category, double price, int stock, String description, String imagePath, String colors) {
        this("PRD-" + UUID.randomUUID().toString().substring(0, 6).toUpperCase(),
                "", name, category, price, stock, 4.80, description, imagePath, colors);
    }

    public Product(String id, String name, String category, double price, int stock, double rating, String description, String imagePath, String colors) {
        this(id, "", name, category, price, stock, rating > 0 ? rating : 4.80, description, imagePath, colors);
    }

    public Product(String id, String sellerId, String name, String category, double price, int stock, double rating, String description, String imagePath, String colors) {
        this.id = (id == null || id.trim().isEmpty())
                ? "PRD-" + UUID.randomUUID().toString().substring(0, 6).toUpperCase()
                : id.trim();
        this.sellerId = sellerId == null ? "" : sellerId.trim();
        this.name = name;
        this.category = category;
        this.price = price;
        this.stock = stock;
        this.rating = rating > 0 ? rating : 4.80; // Default rating for homepage display
        this.description = description;
        this.imagePath = imagePath != null ? imagePath.trim() : "";
        this.colors = (colors == null || colors.trim().isEmpty()) ? "Black,White" : colors.trim();
    }

    public String getId() { return id; }
    public String getSellerId() { return sellerId; }
    public String getName() { return name; }
    public String getCategory() { return category; }
    public double getPrice() { return price; }
    public int getStock() { return stock; }
    public double getRating() { return rating; }
    public String getDescription() { return description; }
    public String getImagePath() { return imagePath; }
    public String getColors() { return colors; }

    public void setId(String id) { this.id = id; }
    public void setSellerId(String sellerId) { this.sellerId = sellerId; }
    public void setName(String name) { this.name = name; }
    public void setCategory(String category) { this.category = category; }
    public void setPrice(double price) { this.price = price; }
    public void setStock(int stock) { this.stock = stock; }
    public void setRating(double rating) { this.rating = rating; }
    public void setDescription(String description) { this.description = description; }
    public void setImagePath(String imagePath) { this.imagePath = imagePath != null ? imagePath.trim() : ""; }
    public void setColors(String colors) { this.colors = (colors == null || colors.trim().isEmpty()) ? "Black,White" : colors.trim(); }

    public void reduceStock(int quantity) {
        if (quantity <= 0 || quantity > stock) {
            throw new IllegalArgumentException("Invalid quantity or insufficient stock.");
        }
        this.stock -= quantity;
    }

    public static Product binarySearchById(List<Product> products, String productId) {
        return ProductSearch.binarySearchById(products, productId);
    }

    public static void sortByPrice(List<Product> products) {
        ProductSorter.sortByPrice(products);
    }

    public static void sortByRating(List<Product> products) {
        ProductSorter.sortByRating(products);
    }

    @Override
    public String toString() {
        return name + " | " + category + " | ₱" + String.format("%.2f", price)
                + " | Stock: " + stock + " | Colors: " + colors;
    }
}

// Binary search by product ID. The list is sorted by ID before searching.
final class ProductSearch {
    private ProductSearch() { }

    public static Product binarySearchById(List<Product> products, String productId) {
        if (products == null || productId == null) return null;
        Collections.sort(products, new Comparator<Product>() {
            @Override
            public int compare(Product a, Product b) {
                return a.getId().compareToIgnoreCase(b.getId());
            }
        });

        int low = 0, high = products.size() - 1;
        while (low <= high) {
            int mid = low + (high - low) / 2;
            int comparison = products.get(mid).getId().compareToIgnoreCase(productId.trim());
            if (comparison == 0) return products.get(mid);
            if (comparison < 0) low = mid + 1;
            else high = mid - 1;
        }
        return null;
    }
}

// Merge Sort implementations for price and customer rating.
final class ProductSorter {
    private ProductSorter() { }

    public static void sortByPrice(List<Product> products) {
        if (products == null || products.size() <= 1) return;
        mergeSort(products, 0, products.size() - 1, true);
    }

    public static void sortByRating(List<Product> products) {
        if (products == null || products.size() <= 1) return;
        mergeSort(products, 0, products.size() - 1, false);
    }

    private static void mergeSort(List<Product> list, int left, int right, boolean byPrice) {
        if (left >= right) return;
        int middle = left + (right - left) / 2;
        mergeSort(list, left, middle, byPrice);
        mergeSort(list, middle + 1, right, byPrice);
        merge(list, left, middle, right, byPrice);
    }

    private static void merge(List<Product> list, int left, int middle, int right, boolean byPrice) {
        List<Product> temp = new ArrayList<Product>();
        int i = left, j = middle + 1;
        while (i <= middle && j <= right) {
            double a = byPrice ? list.get(i).getPrice() : list.get(i).getRating();
            double b = byPrice ? list.get(j).getPrice() : list.get(j).getRating();
            if (a <= b) temp.add(list.get(i++));
            else temp.add(list.get(j++));
        }
        while (i <= middle) temp.add(list.get(i++));
        while (j <= right) temp.add(list.get(j++));
        for (int k = 0; k < temp.size(); k++) list.set(left + k, temp.get(k));
    }
}