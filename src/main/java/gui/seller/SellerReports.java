package gui.seller;

import db.DatabaseManager;
import gui.MainFrame;
import java.awt.Color;
import java.awt.Font;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;

/** Sales and inventory reports based on products and orders in the current session. */
public class SellerReports extends JPanel {
    private final MainFrame mainFrame;
    private final OrderService orderService;
    private final JTextArea txtReport = new JTextArea();
    private final JComboBox<String> cmbOrderId = new JComboBox<>();
    private final JComboBox<String> cmbOrderStatus = new JComboBox<>(
            new String[]{"PENDING", "PROCESSING", "SHIPPED", "DELIVERED", "CANCELLED"});
    private final JButton btnUpdateStatus = new JButton("Update Order Status");

    public SellerReports() {
        this(null);
    }

    public SellerReports(MainFrame mainFrame) {
        this.mainFrame = mainFrame;
        this.orderService = mainFrame != null ? mainFrame.getOrderService() : new OrderService();

        setLayout(null);
        setBackground(new Color(222, 213, 191));

        JLabel lblTitle = new JLabel("Sales & Inventory Reports");
        lblTitle.setFont(new Font("Arial", Font.BOLD, 25));
        lblTitle.setForeground(new Color(114, 42, 53));
        lblTitle.setBounds(25, 20, 500, 35);
        add(lblTitle);

        JLabel lblDescription = new JLabel("Review sales activity, update order delivery status, and monitor product inventory.");
        lblDescription.setBounds(25, 58, 700, 25);
        add(lblDescription);

        // Order Fulfillment / Status Controls
        JLabel lblOrderSelect = new JLabel("Order:");
        lblOrderSelect.setFont(new Font("Arial", Font.BOLD, 13));
        lblOrderSelect.setBounds(25, 95, 50, 28);
        add(lblOrderSelect);

        cmbOrderId.setBounds(75, 95, 260, 28);
        add(cmbOrderId);

        JLabel lblNewStatus = new JLabel("Status:");
        lblNewStatus.setFont(new Font("Arial", Font.BOLD, 13));
        lblNewStatus.setBounds(350, 95, 55, 28);
        add(lblNewStatus);

        cmbOrderStatus.setBounds(405, 95, 160, 28);
        add(cmbOrderStatus);

        btnUpdateStatus.setBounds(580, 95, 180, 28);
        btnUpdateStatus.setBackground(new Color(114, 42, 53));
        btnUpdateStatus.setForeground(Color.WHITE);
        btnUpdateStatus.setFocusPainted(false);
        add(btnUpdateStatus);

        btnUpdateStatus.addActionListener(e -> handleStatusUpdate());

        txtReport.setEditable(false);
        txtReport.setFont(new Font("Monospaced", Font.PLAIN, 13));
        txtReport.setLineWrap(false);
        JScrollPane scrollPane = new JScrollPane(txtReport);
        scrollPane.setBounds(25, 138, 850, 445);
        add(scrollPane);

        refreshReport();
    }

    private void handleStatusUpdate() {
        Object selected = cmbOrderId.getSelectedItem();
        if (selected == null) {
            JOptionPane.showMessageDialog(this, "No order selected.");
            return;
        }
        String raw = selected.toString();
        String orderId = raw.split(" ")[0].trim();
        String newStatus = String.valueOf(cmbOrderStatus.getSelectedItem());
        try {
            DatabaseManager.updateOrderStatus(orderId, newStatus);
            refreshReport();
            JOptionPane.showMessageDialog(this, "Order " + orderId + " updated to " + newStatus + ".");
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Unable to Update Status", JOptionPane.ERROR_MESSAGE);
        }
    }

    public void refreshReport() {
        orderService.reloadOrdersFromDatabase();

        String sellerId = null;
        if (mainFrame != null && mainFrame.getCurrentSeller() != null) {
            sellerId = mainFrame.getCurrentSeller().getSellerId();
        }

        List<Order> orders = sellerId == null
                ? orderService.getAllOrders() : orderService.getOrdersForSeller(sellerId);
        double salesTotal = sellerId == null
                ? orderService.getTotalRevenue() : orderService.getRevenueForSeller(sellerId);

        Object prevSelection = cmbOrderId.getSelectedItem();
        cmbOrderId.removeAllItems();
        for (Order order : orders) {
            cmbOrderId.addItem(order.getOrderId() + " (" + order.getStatus() + ")");
        }
        if (prevSelection != null) {
            cmbOrderId.setSelectedItem(prevSelection);
        }

        List<Product> products = new ArrayList<Product>();
        for (Product product : DatabaseManager.loadAllProducts()) {
            if (sellerId == null || sellerId.equals(product.getSellerId())) {
                products.add(product);
            }
        }

        int totalUnits = 0;
        int lowStockCount = 0;
        int outOfStockCount = 0;
        double inventoryValue = 0.0;

        for (Product product : products) {
            totalUnits += product.getStock();
            inventoryValue += product.getPrice() * product.getStock();
            if (product.getStock() == 0) {
                outOfStockCount++;
            } else if (product.getStock() <= 5) {
                lowStockCount++;
            }
        }

        StringBuilder report = new StringBuilder();
        report.append("SALES REPORT\n");
        report.append("===============================================\n");
        report.append("TOTAL ORDERS: ").append(orders.size()).append('\n');
        report.append("TOTAL SALES: PHP ").append(String.format("%.2f", salesTotal)).append("\n\n");
        report.append("ORDER DETAILS\n");
        report.append("-----------------------------------------------\n");

        for (Order order : orders) {
            report.append(order.getOrderId())
                    .append(" | Buyer: ").append(order.getUserId())
                    .append(" | PHP ").append(String.format("%.2f",
                            orderService.getOrderRevenueForSeller(order, sellerId)))
                    .append(" | ").append(order.getStatus()).append('\n');
        }
        if (orders.isEmpty()) {
            report.append("No orders recorded yet.\n");
        }

        report.append("\n\nINVENTORY REPORT\n");
        report.append("===============================================\n");
        report.append("TOTAL PRODUCT TYPES: ").append(products.size()).append('\n');
        report.append("TOTAL UNITS IN STOCK: ").append(totalUnits).append('\n');
        report.append("LOW-STOCK PRODUCTS (1-5): ").append(lowStockCount).append('\n');
        report.append("OUT-OF-STOCK PRODUCTS: ").append(outOfStockCount).append('\n');
        report.append("TOTAL INVENTORY VALUE: PHP ")
                .append(String.format("%.2f", inventoryValue)).append("\n\n");
        report.append("PRODUCT INVENTORY DETAILS\n");
        report.append("-----------------------------------------------\n");

        for (Product product : products) {
            String stockStatus = product.getStock() == 0 ? "OUT OF STOCK"
                    : (product.getStock() <= 5 ? "LOW STOCK" : "AVAILABLE");
            report.append(product.getId()).append(" | ")
                    .append(product.getName()).append(" | Stock: ")
                    .append(product.getStock()).append(" | Price: PHP ")
                    .append(String.format("%.2f", product.getPrice()))
                    .append(" | Rating: ").append(product.getFormattedRating())
                    .append(" | ").append(stockStatus).append('\n');
        }
        if (products.isEmpty()) {
            report.append("No products have been added through Product Listing yet.\n");
        }

        txtReport.setText(report.toString());
        txtReport.setCaretPosition(0);
    }
}