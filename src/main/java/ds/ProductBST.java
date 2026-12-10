package ds;

import java.util.ArrayList;
import java.util.List;
import gui.seller.Product;

public class ProductBST {

    private static class Node {
        Product product;
        Node left;
        Node right;

        Node(Product product) {
            this.product = product;
        }
    }

    private Node root;

    public void buildFromList(List<Product> products) {
        root = null;
        if (products == null) return;
        for (Product p : products) {
            insert(p);
        }
    }

    public void insert(Product product) {
        if (product == null || product.getName() == null) return;
        root = insertRec(root, product);
    }

    private Node insertRec(Node current, Product product) {
        if (current == null) {
            return new Node(product);
        }
        int cmp = product.getName().compareToIgnoreCase(current.product.getName());
        if (cmp < 0) {
            current.left = insertRec(current.left, product);
        } else if (cmp > 0) {
            current.right = insertRec(current.right, product);
        } else {
            current.product = product;
        }
        return current;
    }

    /** In-order traversal returning products matching a name/ID query. */
    public List<Product> searchByQuery(String query) {
        List<Product> results = new ArrayList<>();
        if (query == null || query.trim().isEmpty()) {
            inOrder(root, results);
            return results;
        }
        String key = query.trim().toLowerCase();
        searchRec(root, key, results);
        return results;
    }

    private void searchRec(Node node, String key, List<Product> results) {
        if (node == null) return;
        searchRec(node.left, key, results);
        String name = node.product.getName() != null ? node.product.getName().toLowerCase() : "";
        String id = node.product.getId() != null ? node.product.getId().toLowerCase() : "";
        if (name.contains(key) || id.equals(key)) {
            results.add(node.product);
        }
        searchRec(node.right, key, results);
    }

    private void inOrder(Node node, List<Product> results) {
        if (node == null) return;
        inOrder(node.left, results);
        results.add(node.product);
        inOrder(node.right, results);
    }
}