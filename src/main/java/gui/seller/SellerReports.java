package gui.seller;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.FlowLayout;
import java.awt.Font;
import java.util.ArrayList;
import java.util.List;

import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.border.EmptyBorder;

import gui.MainFrame;

/** Seller reports panel for sales and inventory. */
public class SellerReports extends JPanel {
    private final MainFrame mainFrame;
    private final JTextArea output = new JTextArea();
    private final List<Product> products;
    private final List<Order> orders;

    public SellerReports() {
        this((MainFrame) null);
    }

    public SellerReports(MainFrame mainFrame) {
        this(mainFrame, null, null);
    }

    public SellerReports(List<Product> products, List<Order> orders) {
        this(null, products, orders);
    }

    private SellerReports(MainFrame mainFrame, List<Product> products, List<Order> orders) {
        this.mainFrame = mainFrame;
        this.products = products;
        this.orders = orders;

        setLayout(new BorderLayout(10, 10));
        setBackground(new Color(222, 213, 191));
        setBorder(new EmptyBorder(22, 26, 22, 26));

        JLabel title = new JLabel("Sales and Inventory Reports");
        title.setFont(new Font("Arial", Font.BOLD, 24));

        output.setEditable(false);
        output.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 13));

        JButton inventory = new JButton("Generate Inventory Report");
        JButton sales = new JButton("Generate Sales Report");
        JButton both = new JButton("Generate Both");

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.LEFT));
        actions.setOpaque(false);
        actions.add(inventory);
        actions.add(sales);
        actions.add(both);

        add(title, BorderLayout.NORTH);
        add(new JScrollPane(output), BorderLayout.CENTER);
        add(actions, BorderLayout.SOUTH);

        inventory.addActionListener(e -> output.setText(ReportService.buildInventoryReport(resolveProducts())));
        sales.addActionListener(e -> output.setText(ReportService.buildSalesReport(resolveOrders())));
        both.addActionListener(e -> output.setText(ReportService.buildSalesReport(resolveOrders())
                + "\n\n" + ReportService.buildInventoryReport(resolveProducts())));

        output.setText("Choose a report to generate.");
    }

    private List<Product> resolveProducts() {
        if (mainFrame != null) {
            return mainFrame.getProductCatalog();
        }
        return products != null ? products : new ArrayList<>();
    }

    private List<Order> resolveOrders() {
        if (mainFrame != null && mainFrame.getOrderService() != null) {
            mainFrame.getOrderService().reloadOrdersFromDatabase();
            return mainFrame.getOrderService().getAllOrders();
        }
        return orders != null ? orders : new ArrayList<>();
    }
}

/** Generates seller-facing sales and inventory summaries. */
final class ReportService {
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
        StringBuilder report = new StringBuilder("INVENTORY REPORT (LIVE DATABASE STOCK)\n");
        report.append("==================================================\n");
        if (products == null || products.isEmpty()) return report.append("No products listed.").toString();
        for (Product p : products) {
            report.append(p.getId()).append(" | ").append(p.getName())
                  .append(" | Stock Left: ").append(p.getStock())
                  .append(" | Price: PHP ").append(String.format("%.2f", p.getPrice()))
                  .append(" | Colors: ").append(p.getColors()).append('\n');
        }
        report.append("\nTotal units in stock: ").append(calculateTotalUnitsInStock(products));
        report.append("\nLow-stock products (5 or fewer): ").append(countLowStock(products, 5));
        return report.toString();
    }

    public static String buildSalesReport(List<Order> orders) {
        StringBuilder report = new StringBuilder("SALES REPORT (SAVED DATABASE ORDERS)\n");
        report.append("==================================================\n");
        int count = orders == null ? 0 : orders.size();
        report.append("Completed Orders Count: ").append(count).append('\n');
        report.append("Actual Total Revenue: PHP ").append(String.format("%.2f", calculateTotalSales(orders)));
        if (orders != null) {
            for (Order o : orders) {
                report.append("\n - Order ID: ").append(o.getOrderId())
                      .append(" | User: ").append(o.getUserId())
                      .append(" | Total: PHP ").append(String.format("%.2f", o.getTotalPrice()))
                      .append(" | Status: ").append(o.getStatus());
            }
        }
        if (count == 0) report.append("\nNo completed orders yet.");
        return report.toString();
    }
}