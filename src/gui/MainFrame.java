package gui;

import gui.auth.CreateAccountGUI;
import gui.auth.LoginGUI;
import gui.buyer.BuyerAccSettingsGUI;
import gui.buyer.BuyerGeneralSettingsGUI;
import gui.buyer.ProductView;
import gui.buyer.cartcode;
import gui.buyer.homePage;
import gui.seller.SellerConfig;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Dimension;
import javax.swing.JFrame;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;

public class MainFrame extends JFrame {

    private final CardLayout cardLayout;
    private final JPanel container;
    private final Color bg = new Color(249, 245, 237);

    public MainFrame() {
        setTitle("Shippiedie");
        getContentPane().setPreferredSize(new Dimension(1280, 720));
        getContentPane().setBackground(bg);
        setLayout(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setResizable(false);

        cardLayout = new CardLayout();
        container = new JPanel(cardLayout);
        container.setBounds(0, 0, 1280, 720);
        container.setBackground(bg);

        // Register screens
        container.add(new LoginGUI(this), "LOGIN");
        container.add(new CreateAccountGUI(this), "REGISTER");
        container.add(new homePage(this), "HOME");
        container.add(new ProductView(this), "PRODUCT_VIEW");
        container.add(new cartcode(this), "CART");
        container.add(new BuyerAccSettingsGUI(this), "BUYER_SETTINGS");
        container.add(new BuyerGeneralSettingsGUI(this), "GENERAL_SETTINGS");
        container.add(new SellerConfig(this), "SELLER_CENTER");

        add(container);
        pack();
        setLocationRelativeTo(null);

        cardLayout.show(container, "LOGIN");
    }

    public void showScreen(String screenName) {
        cardLayout.show(container, screenName);
    }

    public void showDynamicScreen(String screenName, JPanel updatedPanel) {
        container.add(updatedPanel, screenName);
        cardLayout.show(container, screenName);
        container.revalidate();
        container.repaint();
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            new MainFrame().setVisible(true);
        });
    }
}