package gui;

import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.util.ArrayList;
import java.util.List;

import javax.swing.JFrame;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;

import db.DatabaseManager;
import db.UserSession;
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

    public static final double PHP_PER_USD = 58.0;

    private final CardLayout cardLayout;
    private final JPanel container;
    private final Color bg = new Color(249, 245, 237);

    private final List<Product> productCatalog = new ArrayList<>();
    private final OrderService orderService = new OrderService();

    // User session object
    private final UserSession userSession = new UserSession();
    
    private Seller currentSeller;
    private Account currentUser;
    private Product selectedProduct;

    public MainFrame() {
        setTitle("Shippiedie");
        getContentPane().setPreferredSize(new Dimension(1280, 720));
        getContentPane().setBackground(bg);
        setLayout(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setResizable(false);

        reloadProductCatalog();

        cardLayout = new CardLayout();
        container = new JPanel(cardLayout);
        container.setBounds(0, 0, 1280, 720);
        container.setBackground(bg);

        container.add(new LoginGUI(this), "LOGIN");
        container.add(new CreateAccountGUI(this), "REGISTER");
        container.add(new homePage(this), "HOME");
        container.add(new ProductView(this), "PRODUCT_VIEW");
        container.add(new cartcode(this), "CART");
        container.add(new checkoutCode(this), "CHECKOUT");
        container.add(new BuyerAccSettingsGUI(this), "BUYER_SETTINGS");
        container.add(new BuyerGeneralSettingsGUI(this), "GENERAL_SETTINGS");
        container.add(new SellerConfig(this), "SELLER_CENTER");
        container.add(new ProductListing(this), "PRODUCT_LISTING");
        container.add(new SellerReports(this), "SELLER_REPORTS");
        container.add(new Vouchers(this), "ADMIN");

        add(container);
        pack();
        setLocationRelativeTo(null);

        cardLayout.show(container, "LOGIN");
    }

    public void reloadProductCatalog() {
        productCatalog.clear();
        List<Product> defaultSellerProducts = DatabaseManager.loadProductsBySellerEmail("seller@shippidie.com");
        if (!defaultSellerProducts.isEmpty()) {
            productCatalog.addAll(defaultSellerProducts);
        } else {
            productCatalog.addAll(DatabaseManager.loadAllProducts());
        }
    }

    public List<Product> getProductCatalog() {return productCatalog;}
    public OrderService getOrderService() {return orderService;}
    public Seller getCurrentSeller() {return currentSeller;}

    public UserSession getUserSession() {return userSession;}
    
    public void setCurrentSeller(Seller seller) {
        this.currentSeller = seller;
        if (seller != null) {
            Seller.loginSession(seller);
        }
    }

    public Account getCurrentUser() {return currentUser;}
    public Product getSelectedProduct() {return selectedProduct;}

    public void setSelectedProduct(Product selectedProduct) {
        this.selectedProduct = selectedProduct;
    }

    public boolean isUsd() {
        return currentUser != null && "USD".equalsIgnoreCase(currentUser.getCurrency());
    }

    public double convertPrice(double phpAmount) {
        return isUsd() ? (phpAmount / PHP_PER_USD) : phpAmount;
    }

    public String formatPrice(double phpAmount) {
        if (isUsd()) {
            return String.format("$%.2f", phpAmount / PHP_PER_USD);
        }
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
        container.add(new homePage(this), "HOME");
        container.add(new cartcode(this), "CART");
        container.add(new BuyerAccSettingsGUI(this), "BUYER_SETTINGS");
        container.add(new BuyerGeneralSettingsGUI(this), "GENERAL_SETTINGS");
        container.revalidate();
        container.repaint();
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
        cardLayout.show(container, "HOME");
    }
}

    public void logout() {
    // Remove account from HashMap
    userSession.logout();
    // Remove seller session if applicable
    if (currentSeller != null) {
        Seller.logoutSession(currentSeller.getSellerId());
    }
    this.currentUser = null;
    this.currentSeller = null;
    this.selectedProduct = null;
    cardLayout.show(container, "LOGIN");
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
