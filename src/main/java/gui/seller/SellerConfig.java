package gui.seller;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;

import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTabbedPane;
import javax.swing.border.EmptyBorder;

import gui.MainFrame;

public class SellerConfig extends JPanel {

    private final MainFrame mainFrame;

    public SellerConfig() {
        this(null);
    }

    public SellerConfig(MainFrame mainFrame) {
        this.mainFrame = mainFrame;

        setPreferredSize(new Dimension(1280, 720));
        setLayout(new BorderLayout());
        setBackground(Color.WHITE);

        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(new Color(207, 174, 96));
        header.setBorder(new EmptyBorder(18, 28, 18, 28));

        JLabel lblBrand = new JLabel("Shippidie | Seller Center");
        lblBrand.setFont(new Font("Arial", Font.BOLD, 27));
        lblBrand.setForeground(new Color(114, 42, 53));
        header.add(lblBrand, BorderLayout.WEST);

        JPanel navActions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        navActions.setOpaque(false);

        JButton btnBuyerView = new JButton("Buyer Home");
        styleHeaderButton(btnBuyerView, Color.WHITE, new Color(114, 42, 53));
        btnBuyerView.addActionListener(e -> {
            if (this.mainFrame != null) {
                this.mainFrame.showScreen("HOME");
            }
        });

        JButton btnLogout = new JButton("Log Out");
        styleHeaderButton(btnLogout, new Color(114, 42, 53), Color.WHITE);
        btnLogout.addActionListener(e -> {
            if (this.mainFrame != null) {
                if (this.mainFrame.getCurrentSeller() != null) {
                    Seller.logoutSession(this.mainFrame.getCurrentSeller().getSellerId());
                    this.mainFrame.setCurrentSeller(null);
                }
                this.mainFrame.showScreen("LOGIN");
            }
        });

        navActions.add(btnBuyerView);
        navActions.add(btnLogout);
        header.add(navActions, BorderLayout.EAST);

        add(header, BorderLayout.NORTH);

        JTabbedPane tabs = new JTabbedPane();
        tabs.setFont(new Font("Arial", Font.BOLD, 14));
        tabs.addTab("Seller Account Config", new SellerAccountConfig(this.mainFrame));
        tabs.addTab("Product Listing", new ProductListing(this.mainFrame));
        tabs.addTab("Sales & Reports", new SellerReports(this.mainFrame));
        add(tabs, BorderLayout.CENTER);
    }

    private void styleHeaderButton(JButton button, Color background, Color foreground) {
        button.setFont(new Font("Arial", Font.BOLD, 13));
        button.setBackground(background);
        button.setForeground(foreground);
        button.setFocusPainted(false);
        button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        button.setBorder(new EmptyBorder(8, 16, 8, 16));
    }
}