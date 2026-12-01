import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.FlowLayout;
import java.awt.Font;
import java.util.List;

import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.border.EmptyBorder;

/** Seller reports panel for sales and inventory. */
public class SellerReports extends JPanel {
    private final JTextArea output = new JTextArea();
    private final List<Product> products;
    private final List<Order> orders;

    public SellerReports(List<Product> products, List<Order> orders) {
        this.products = products; this.orders = orders;
        setLayout(new BorderLayout(10, 10));
        setBackground(new Color(222, 213, 191));
        setBorder(new EmptyBorder(22, 26, 22, 26));
        JLabel title = new JLabel("Sales and Inventory Reports");
        title.setFont(new Font("Arial", Font.BOLD, 24));
        output.setEditable(false); output.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 13));
        JButton inventory = new JButton("Generate Inventory Report");
        JButton sales = new JButton("Generate Sales Report");
        JButton both = new JButton("Generate Both");
        JPanel actions = new JPanel(new FlowLayout(FlowLayout.LEFT));
        actions.setOpaque(false);
        actions.add(inventory); actions.add(sales); actions.add(both);
        add(title, BorderLayout.NORTH); add(new JScrollPane(output), BorderLayout.CENTER);
        add(actions, BorderLayout.SOUTH);
        inventory.addActionListener(e -> output.setText(ReportService.buildInventoryReport(products)));
        sales.addActionListener(e -> output.setText(ReportService.buildSalesReport(orders)));
        both.addActionListener(e -> output.setText(ReportService.buildSalesReport(orders)
                + "\n \n" + ReportService.buildInventoryReport(products)));
        output.setText("Choose a report to generate.");
    }
}
