package gui.seller;

import gui.MainFrame;
import java.awt.Color;
import java.awt.Font;
import java.awt.event.ComponentAdapter;
import java.awt.event.ComponentEvent;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTabbedPane;

/** Main seller workspace. */
public class SellerConfig extends JPanel {
    private final MainFrame mainFrame;

    public SellerConfig() { this(null); }

    public SellerConfig(MainFrame mainFrame) {
        this.mainFrame = mainFrame;
        setLayout(null);
        setBackground(Color.WHITE);

        JPanel header = new JPanel(null);
        header.setBackground(new Color(207, 174, 96));
        header.setBounds(0, 0, 1280, 72);
        add(header);

        JLabel lblBrand = new JLabel("Shippidie | Seller Center");
        lblBrand.setFont(new Font("Arial", Font.BOLD, 25));
        lblBrand.setForeground(new Color(114, 42, 53));
        lblBrand.setBounds(25, 18, 420, 38);
        header.add(lblBrand);

        JButton btnBuyerView = new JButton("Buyer Home");
        btnBuyerView.setBounds(960, 18, 130, 36);
        header.add(btnBuyerView);

        JButton btnLogout = new JButton("Log Out");
        btnLogout.setBounds(1100, 18, 130, 36);
        header.add(btnLogout);

        btnBuyerView.addActionListener(e -> {
            if (this.mainFrame != null) this.mainFrame.showScreen("HOME");
        });
        btnLogout.addActionListener(e -> {
            if (this.mainFrame != null) {
                if (this.mainFrame.getCurrentSeller() != null) {
                    Seller.logoutSession(this.mainFrame.getCurrentSeller().getSellerId());
                }
                this.mainFrame.setCurrentSeller(null);
                this.mainFrame.showScreen("LOGIN");
            }
        });

        JTabbedPane tabs = new JTabbedPane();
        tabs.setBounds(0, 72, 1280, 648);

        SellerAccountConfig accountTab = new SellerAccountConfig(mainFrame);
        ProductListing listingTab = new ProductListing(mainFrame);
        SellerReports reportsTab = new SellerReports(mainFrame);

        tabs.addTab("Seller Account Config", accountTab);
        tabs.addTab("Product Listing", listingTab);
        tabs.addTab("Sales & Reports", reportsTab);

        Runnable refreshActiveTab = () -> {
            int idx = tabs.getSelectedIndex();
            if (idx == 0) accountTab.loadCurrentSeller();
            else if (idx == 1) listingTab.loadProducts();
            else if (idx == 2) reportsTab.refreshReport();
        };

        tabs.addChangeListener(e -> refreshActiveTab.run());
        addComponentListener(new ComponentAdapter() {
            @Override
            public void componentShown(ComponentEvent event) {
                accountTab.loadCurrentSeller();
                listingTab.loadProducts();
                reportsTab.refreshReport();
            }
        });
        add(tabs);
    }
}