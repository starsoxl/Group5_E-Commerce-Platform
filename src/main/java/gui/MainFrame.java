package gui;

import java.awt.Color;
import java.awt.Component;
import java.awt.Container;
import java.awt.Dimension;
import java.util.ArrayList;
import java.util.List;

import javax.swing.JFrame;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;

import db.DatabaseManager;
import db.UserSession;
import ds.ProductBST;
import ds.ProductHashTable;
import gui.admin.Vouchers;
import gui.auth.CreateAccountGUI;
import gui.auth.LoginGUI;
import gui.buyer.BuyerAccSettingsGUI;
import gui.buyer.BuyerGeneralSettingsGUI;
import gui.buyer.ProductView;
import gui.buyer.cartcode;
import gui.buyer.checkoutCode;
import gui.buyer.homePage;
import gui.seller.OrderService;
import gui.seller.Product;
import gui.seller.ProductListing;
import gui.seller.Seller;
import gui.seller.SellerConfig;
import gui.seller.SellerReports;
import model.Account;
import model.CartItems;
import model.Voucher;

public class MainFrame extends JFrame {

    private final JPanel container;
    private final Color bg = new Color(249, 245, 237);
    private String applicationTheme = "Warm Cream (Default)";

    private final List<Product> productCatalog = new ArrayList<>();
    private final ProductBST productBST = new ProductBST();
    private final ProductHashTable productHashTable = new ProductHashTable();
    private final OrderService orderService = new OrderService();

    // User session object
    private final UserSession userSession = new UserSession();

    private Seller currentSeller;
    private Account currentUser;
    private Product selectedProduct;

    public MainFrame() {
        setTitle("Shippidie");
        getContentPane().setPreferredSize(new Dimension(1280, 720));
        getContentPane().setBackground(bg);
        setLayout(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setResizable(false);

        reloadProductCatalog();

        container = new JPanel(null);
        container.setBounds(0, 0, 1280, 720);
        container.setBackground(bg);

        addInitialScreen("LOGIN", new LoginGUI(this));
        addInitialScreen("REGISTER", new CreateAccountGUI(this));
        addInitialScreen("HOME", new homePage(this));
        addInitialScreen("PRODUCT_VIEW", new ProductView(this));
        addInitialScreen("CART", new cartcode(this));
        addInitialScreen("CHECKOUT", new checkoutCode(this));
        addInitialScreen("BUYER_SETTINGS", new BuyerAccSettingsGUI(this));
        addInitialScreen("GENERAL_SETTINGS", new BuyerGeneralSettingsGUI(this));
        addInitialScreen("SELLER_CENTER", new SellerConfig(this));
        addInitialScreen("PRODUCT_LISTING", new ProductListing(this));
        addInitialScreen("SELLER_REPORTS", new SellerReports(this));
        addInitialScreen("ADMIN", new Vouchers(this));

        add(container);
        pack();
        setLocationRelativeTo(null);

        showScreenComponent("LOGIN");
    }

    private void addInitialScreen(String screenName, JPanel panel) {
        panel.setName(screenName);
        panel.setBounds(0, 0, 1280, 720);
        panel.setVisible(false);
        container.add(panel);
    }

    private void showScreenComponent(String screenName) {
        for (Component component : container.getComponents()) {
            component.setVisible(screenName.equals(component.getName()));
        }
        container.revalidate();
        container.repaint();
    }

    public void reloadProductCatalog() {
        productCatalog.clear();
        productCatalog.addAll(DatabaseManager.loadAllProducts());
        productBST.buildFromList(productCatalog);
        for (Product product : productCatalog) {
            productHashTable.insert(product);
        }
    }

    public List<Product> getProductCatalog() { return productCatalog; }
    public ProductBST getProductBST() { return productBST; }
    public ProductHashTable getProductHashTable() { return productHashTable; }
    public OrderService getOrderService() { return orderService; }
    public Seller getCurrentSeller() { return currentSeller; }
    public UserSession getUserSession() { return userSession; }
    public String getApplicationTheme() { return applicationTheme; }

    public void setApplicationTheme(String theme) {
        if (theme == null || theme.trim().isEmpty()) return;
        applicationTheme = theme.trim();
        applyThemeToTree(container);
        container.revalidate();
        container.repaint();
        getContentPane().repaint();
    }

    private void applyThemeToTree(Component component) {
        Color cream = new Color(224, 215, 192);
        Color activeCream = new Color(212, 200, 175);
        Color lightCream = new Color(245, 242, 235);
        Color appCream = new Color(249, 245, 237);
        Color sellerCream = new Color(222, 213, 191);
        boolean classic = "Classic Light".equalsIgnoreCase(applicationTheme);
        if (component.getBackground() != null) {
            Color current = component.getBackground();
            if (current.equals(cream) || current.equals(new Color(232, 236, 242)))
                component.setBackground(classic ? new Color(232, 236, 242) : cream);
            else if (current.equals(activeCream) || current.equals(new Color(210, 222, 238)))
                component.setBackground(classic ? new Color(210, 222, 238) : activeCream);
            else if (current.equals(lightCream) || current.equals(new Color(246, 248, 251)))
                component.setBackground(classic ? new Color(246, 248, 251) : lightCream);
            else if (current.equals(appCream) || current.equals(new Color(240, 244, 249)))
                component.setBackground(classic ? new Color(240, 244, 249) : appCream);
            else if (current.equals(sellerCream) || current.equals(new Color(233, 237, 243)))
                component.setBackground(classic ? new Color(233, 237, 243) : sellerCream);
            else if (current.equals(Color.WHITE) && component instanceof JPanel)
                component.setBackground(Color.WHITE);
        }
        if (component instanceof Container) {
            for (Component child : ((Container) component).getComponents()) {
                applyThemeToTree(child);
            }
        }
    }

    public void setCurrentSeller(Seller seller) {
        this.currentSeller = seller;
        if (seller != null) {
            Seller.loginSession(seller);
        }
    }

    public Account getCurrentUser() { return currentUser; }
    public Product getSelectedProduct() { return selectedProduct; }

    public void setSelectedProduct(Product selectedProduct) {
        this.selectedProduct = selectedProduct;
    }

    public String formatPrice(double phpAmount) {
        return String.format("PHP %.2f", phpAmount);
    }

    public void openProductView(Product product) {
        this.selectedProduct = product;
        showDynamicScreen("PRODUCT_VIEW", new ProductView(this, product));
    }

    public void openCheckout(List<CartItems> selectedItems, Voucher appliedVoucher) {
        showDynamicScreen("CHECKOUT", new checkoutCode(this, selectedItems, appliedVoucher));
    }

    public void refreshBuyerViews() {
        reloadProductCatalog();
    }

    
    public void onLoginSuccess(Account account) {
        this.currentUser = account;
        if (account == null) {
            return;
        }

        // Store authenticated account in HashMap
        userSession.login(account);
        reloadProductCatalog();
        String role = account.getRole().toUpperCase();

        if ("SELLER".equals(role)) {
            Seller seller = DatabaseManager.loadSellerByUser(account);
            setCurrentSeller(seller);
            showDynamicScreen("SELLER_CENTER", new SellerConfig(this));
        } else if ("ADMIN".equals(role)) {
            showDynamicScreen("ADMIN", new Vouchers(this));
        } else {
            refreshBuyerViews();
            showDynamicScreen("HOME", new homePage(this));
        }
    }

    public void logout() {
        userSession.logout();
        if (currentSeller != null) {
            Seller.logoutSession(currentSeller.getSellerId());
        }
        this.currentUser = null;
        this.currentSeller = null;
        this.selectedProduct = null;
        showScreenComponent("LOGIN");
    }

    public void showScreen(String screenName) {
        if ("HOME".equals(screenName)) {
            reloadProductCatalog();
            showDynamicScreen("HOME", new homePage(this));
            return;
        }
        if ("CART".equals(screenName)) {
            showDynamicScreen("CART", new cartcode(this));
            return;
        }
        if ("BUYER_SETTINGS".equals(screenName)) {
            showDynamicScreen("BUYER_SETTINGS", new BuyerAccSettingsGUI(this));
            return;
        }
        if ("GENERAL_SETTINGS".equals(screenName)) {
            showDynamicScreen("GENERAL_SETTINGS", new BuyerGeneralSettingsGUI(this));
            return;
        }
        if ("ADMIN".equals(screenName)) {
            showDynamicScreen("ADMIN", new Vouchers(this));
            return;
        }
        if ("SELLER_CENTER".equals(screenName)) {
            showDynamicScreen("SELLER_CENTER", new SellerConfig(this));
            return;
        }
        if ("PRODUCT_LISTING".equals(screenName)) {
            showDynamicScreen("PRODUCT_LISTING", new ProductListing(this));
            return;
        }
        if ("SELLER_REPORTS".equals(screenName)) {
            showDynamicScreen("SELLER_REPORTS", new SellerReports(this));
            return;
        }
        showScreenComponent(screenName);
    }

    public void showDynamicScreen(String screenName, JPanel updatedPanel) {
        for (Component component : container.getComponents()) {
            if (screenName.equals(component.getName())) {
                container.remove(component);
            } else {
                component.setVisible(false);
            }
        }
        updatedPanel.setName(screenName);
        updatedPanel.setBounds(0, 0, 1280, 720);
        container.add(updatedPanel);
        applyThemeToTree(updatedPanel);
        updatedPanel.setVisible(true);
        container.revalidate();
        container.repaint();
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            new MainFrame().setVisible(true);
        });
    }
}
