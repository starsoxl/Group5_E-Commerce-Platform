import java.util.*;

//Merge Sort implementations for price and customer rating.
public final class ProductSorter {
    private ProductSorter() { }

    public static void sortByPrice(List<Product> products) {
        mergeSort(products, 0, products.size() - 1, true);
    }

    public static void sortByRating(List<Product> products) {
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
