package ds;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

import gui.seller.Product;

/**
 * Product sorting and searching methods used by the storefront.
 * Merge sort uses recursive splitting and merging; binary search expects
 * products sorted by product ID in ascending order.
 */
public class ProductAlgorithms {

    public static void mergeSort(List<Product> products, Comparator<Product> comparator) {
        if (products == null || products.size() <= 1 || comparator == null) {
            return;
        }

        Product[] values = new Product[products.size()];
        for (int i = 0; i < products.size(); i++) {
            values[i] = products.get(i);
        }

        mergeSort(values, 0, values.length - 1, comparator);

        products.clear();
        for (int i = 0; i < values.length; i++) {
            products.add(values[i]);
        }
    }

    private static void mergeSort(Product[] values, int left, int right,
            Comparator<Product> comparator) {
        if (left < right) {
            int middle = (left + right) / 2;
            mergeSort(values, left, middle, comparator);
            mergeSort(values, middle + 1, right, comparator);
            merge(values, left, middle, right, comparator);
        }
    }

    private static void merge(Product[] values, int left, int middle, int right,
            Comparator<Product> comparator) {
        Product[] temp = new Product[right - left + 1];
        int i = left;
        int j = middle + 1;
        int k = 0;

        while (i <= middle && j <= right) {
            if (comparator.compare(values[i], values[j]) <= 0) {
                temp[k] = values[i];
                i++;
            } else {
                temp[k] = values[j];
                j++;
            }
            k++;
        }

        while (i <= middle) {
            temp[k] = values[i];
            i++;
            k++;
        }

        while (j <= right) {
            temp[k] = values[j];
            j++;
            k++;
        }

        for (int x = 0; x < temp.length; x++) {
            values[left + x] = temp[x];
        }
    }

    public static Product binarySearchById(List<Product> products, String productId) {
        if (products == null || productId == null || productId.trim().isEmpty()) {
            return null;
        }

        List<Product> sortedProducts = new ArrayList<Product>(products);
        mergeSort(sortedProducts, new Comparator<Product>() {
            public int compare(Product first, Product second) {
                return first.getId().compareToIgnoreCase(second.getId());
            }
        });

        int low = 0;
        int high = sortedProducts.size() - 1;
        String searchId = productId.trim();

        while (low <= high) {
            int middle = (low + high) / 2;
            int result = sortedProducts.get(middle).getId().compareToIgnoreCase(searchId);

            if (result == 0) {
                return sortedProducts.get(middle);
            } else if (result < 0) {
                low = middle + 1;
            } else {
                high = middle - 1;
            }
        }

        return null;
    }
}
