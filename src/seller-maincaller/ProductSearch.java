import java.util.*;

//Binary search by product ID. The list is sorted by ID before searching.
public final class ProductSearch {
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
