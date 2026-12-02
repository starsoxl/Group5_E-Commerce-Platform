package ds;

import java.util.HashMap;

import gui.seller.Product;

public class ProductHashTable {
    private HashMap<String, Product> table = new HashMap<>();

    public void insert(Product p) {
        if (p != null && p.getId() != null) {
            table.put(p.getId(), p);
        }
    }

    public Product search(String productId) {
        return table.get(productId);
    }
}