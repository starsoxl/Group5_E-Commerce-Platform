import java.util.List;

//Generates seller-facing sales and inventory summaries.
public final class ReportService {
    private ReportService() { }

    public static double calculateTotalSales(List<Order> orders) {
        double total = 0;
        if (orders != null) {
            for (Order order : orders) {
                if ("PAID".equalsIgnoreCase(order.getStatus())) total += order.getTotalPrice();
            }
        }
        return total;
    }

    public static int calculateTotalUnitsInStock(List<Product> products) {
        int total = 0;
        if (products != null) for (Product product : products) total += product.getStock();
        return total;
    }

    public static int countLowStock(List<Product> products, int threshold) {
        int count = 0;
        if (products != null) {
            for (Product product : products) if (product.getStock() <= threshold) count++;
        }
        return count;
    }

    public static String buildInventoryReport(List<Product> products) {
        StringBuilder report = new StringBuilder("INVENTORY REPORT\n");
        report.append("==============================\n");
        if (products == null || products.isEmpty()) return report.append("No products listed.").toString();
        for (Product p : products) {
            report.append(p.getId()).append(" | ").append(p.getName())
                  .append(" | Stock: ").append(p.getStock())
                  .append(" | Price: PHP ").append(String.format("%.2f", p.getPrice())).append('\n');
        }
        report.append("\nTotal units: ").append(calculateTotalUnitsInStock(products));
        report.append("\nLow-stock products (5 or fewer): ").append(countLowStock(products, 5));
        return report.toString();
    }

    public static String buildSalesReport(List<Order> orders) {
        StringBuilder report = new StringBuilder("SALES REPORT\n");
        report.append("==============================\n");
        int count = orders == null ? 0 : orders.size();
        report.append("Orders: ").append(count).append('\n');
        report.append("Total sales: PHP ").append(String.format("%.2f", calculateTotalSales(orders)));
        if (count == 0) report.append("\nNo completed orders yet.");
        return report.toString();
    }
}
