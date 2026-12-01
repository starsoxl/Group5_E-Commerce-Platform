import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;

//Main seller center window.
public class SellerConfig extends JFrame {
    private final List<Product> products = new ArrayList<Product>();
    private final List<Order> orders = new ArrayList<Order>();

    public SellerConfig() {
        setTitle("Shippiedie | Seller Center");
        setSize(1280, 720);
        setMinimumSize(new Dimension(900, 620));
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        JPanel mainPanel = new JPanel(new BorderLayout());
        mainPanel.setBackground(Color.WHITE);
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(new Color(207, 174, 96));
        header.setBorder(new EmptyBorder(18, 28, 18, 28));
        JLabel brand = new JLabel("Shippiedie");
        brand.setFont(new Font("Arial", Font.BOLD, 27));
        brand.setForeground(new Color(114, 42, 53));
        JLabel tagline = new JLabel("SELLER CENTER");
        tagline.setFont(new Font("Arial", Font.BOLD, 12));
        tagline.setForeground(new Color(114, 42, 53));
        header.add(brand, BorderLayout.WEST);
        header.add(tagline, BorderLayout.EAST);
        mainPanel.add(header, BorderLayout.NORTH);

        JTabbedPane tabs = new JTabbedPane();
        tabs.setFont(new Font("Arial", Font.BOLD, 13));
        tabs.addTab("Seller Account", new SellerAccountConfig());
        tabs.addTab("Product Listing", new ProductListing(products));
        tabs.addTab("Reports", new SellerReports(products, orders));
        mainPanel.add(tabs, BorderLayout.CENTER);
        add(mainPanel);
    }
}
