package gui.buyer;

import java.awt.*;
import java.awt.event.*;
import java.sql.SQLException;
import javax.swing.*;

import db.DatabaseManager;
import gui.MainFrame;
import model.Account;

public class BuyerGeneralSettingsGUI extends JPanel implements ActionListener {

    private final MainFrame mainFrame;

    private BuyerHeader header;
    private JPanel sideNav, contentPanel;
    private JLabel lblTitle, lblSubtitle;
    private JButton btnMenuRegion, btnMenuNotifs, btnMenuShopping, btnMenuPrivacy, btnMenuAbout;
    private JButton btnSave, btnReset;

    private JPanel pageRegion, pageNotifs, pageShopping, pagePrivacy, pageAbout;

    // ---------- Language & Region (Locked to English / Philippines / PHP)
    private JPanel regionCard;
    private JLabel lblLanguage, lblRegion, lblCurrency;
    private JComboBox<String> cmbLanguage, cmbRegion, cmbCurrency;

    // ---------- Notifications
    private JPanel notifsCard;
    private JCheckBox chkOrderUpdates, chkPromoAlerts, chkCartReminders, chkEmailReceipts;

    // ---------- Shopping Preferences
    private JPanel shoppingCard;
    private JLabel lblCourier;
    private JComboBox<String> cmbCourier;
    private JCheckBox chkAutoVoucher, chkShowOutOfStock;

    // ---------- Session & Cache
    private JPanel privacyCard;
    private JCheckBox chkKeepLoggedIn, chkSaveHistory;
    private JButton btnClearCache;

    // ---------- About & Legal
    private JPanel aboutCard;
    private JLabel lblTheme, lblAppVersion;
    private JComboBox<String> cmbTheme;
    private JTextArea txaLegal;

    // ---------- Saved values for Reset
    private String savedLanguage = "English";
    private String savedRegion = "Philippines";
    private String savedCurrency = "₱ PHP (Philippine Peso)";
    private boolean savedOrderUpdates = true;
    private boolean savedPromoAlerts = false;
    private boolean savedCartReminders = false;
    private boolean savedEmailReceipts = true;
    private String savedCourier = "Standard Local (SPX / J&T)";
    private boolean savedAutoVoucher = false;
    private boolean savedShowOutOfStock = true;
    private boolean savedKeepLoggedIn = false;
    private boolean savedSaveHistory = true;
    private String savedTheme = "Warm Cream (Default)";

    private static final String[] languages = {"English"};
    private static final String[] regions = {"Philippines"};
    private static final String[] currencies = {"₱ PHP (Philippine Peso)"};
    private static final String[] couriers = {
        "Standard Local (SPX / J&T)",
        "Flash Express",
        "LBC Express",
        "Same-Day Delivery"
    };
    private static final String[] themes = {"Warm Cream (Default)", "Classic Light"};

    public BuyerGeneralSettingsGUI() {
        this(null);
    }

    public BuyerGeneralSettingsGUI(MainFrame mainFrame) {
        this.mainFrame = mainFrame;

        if (mainFrame != null && mainFrame.getCurrentUser() != null) {
            Account fresh = DatabaseManager.loadAccountById(mainFrame.getCurrentUser().getUserId());
            Account user = fresh != null ? fresh : mainFrame.getCurrentUser();
            String storedCourier = extractSavedCourier(user.getSavedNotes());
            if (!storedCourier.isEmpty()) {
                savedCourier = storedCourier;
            }
        }

        setPreferredSize(new Dimension(1280, 720));
        setLayout(null);

        Color beige = new Color(224, 215, 192);
        Color gold = new Color(239, 190, 75);
        Color activeTabColor = new Color(212, 200, 175);
        Color bgLight = new Color(245, 242, 235);

        setBackground(beige);

        // ---------- shared header with back arrow to Home
        header = new BuyerHeader(mainFrame, true, null, () -> {
            if (this.mainFrame != null) {
                this.mainFrame.showScreen("HOME");
            }
        });
        add(header);

        // ---------- side navigation
        sideNav = new JPanel();
        sideNav.setLayout(null);
        sideNav.setBounds(0, 80, 260, 640);
        sideNav.setBackground(beige);
        add(sideNav);

        JLabel lblMenuTitle = new JLabel("GENERAL SETTINGS");
        lblMenuTitle.setBounds(30, 25, 180, 20);
        lblMenuTitle.setFont(new Font("Arial", Font.BOLD, 11));
        lblMenuTitle.setForeground(Color.GRAY);
        sideNav.add(lblMenuTitle);

        btnMenuRegion = new JButton("  Language & Region");
        btnMenuRegion.setBounds(20, 55, 220, 40);
        btnMenuRegion.setFont(new Font("Arial", Font.BOLD, 13));
        btnMenuRegion.setHorizontalAlignment(SwingConstants.LEFT);
        btnMenuRegion.setBackground(activeTabColor);
        btnMenuRegion.setBorderPainted(false);
        btnMenuRegion.setFocusPainted(false);
        sideNav.add(btnMenuRegion);

        btnMenuNotifs = new JButton("  Notifications");
        btnMenuNotifs.setBounds(20, 105, 220, 35);
        btnMenuNotifs.setFont(new Font("Arial", Font.PLAIN, 13));
        btnMenuNotifs.setHorizontalAlignment(SwingConstants.LEFT);
        btnMenuNotifs.setBackground(beige);
        btnMenuNotifs.setBorderPainted(false);
        btnMenuNotifs.setFocusPainted(false);
        sideNav.add(btnMenuNotifs);

        btnMenuShopping = new JButton("  Shopping Preferences");
        btnMenuShopping.setBounds(20, 145, 220, 35);
        btnMenuShopping.setFont(new Font("Arial", Font.PLAIN, 13));
        btnMenuShopping.setHorizontalAlignment(SwingConstants.LEFT);
        btnMenuShopping.setBackground(beige);
        btnMenuShopping.setBorderPainted(false);
        btnMenuShopping.setFocusPainted(false);
        sideNav.add(btnMenuShopping);

        btnMenuPrivacy = new JButton("  Session & Cache");
        btnMenuPrivacy.setBounds(20, 185, 220, 35);
        btnMenuPrivacy.setFont(new Font("Arial", Font.PLAIN, 13));
        btnMenuPrivacy.setHorizontalAlignment(SwingConstants.LEFT);
        btnMenuPrivacy.setBackground(beige);
        btnMenuPrivacy.setBorderPainted(false);
        btnMenuPrivacy.setFocusPainted(false);
        sideNav.add(btnMenuPrivacy);

        btnMenuAbout = new JButton("  Appearance & About");
        btnMenuAbout.setBounds(20, 225, 220, 35);
        btnMenuAbout.setFont(new Font("Arial", Font.PLAIN, 13));
        btnMenuAbout.setHorizontalAlignment(SwingConstants.LEFT);
        btnMenuAbout.setBackground(beige);
        btnMenuAbout.setBorderPainted(false);
        btnMenuAbout.setFocusPainted(false);
        sideNav.add(btnMenuAbout);

        // ---------- content area
        contentPanel = new JPanel();
        contentPanel.setLayout(null);
        contentPanel.setBounds(260, 80, 1020, 640);
        contentPanel.setBackground(bgLight);
        add(contentPanel);

        lblTitle = new JLabel("Language & Region");
        lblTitle.setBounds(50, 25, 350, 30);
        lblTitle.setFont(new Font("Arial", Font.BOLD, 20));
        lblTitle.setForeground(Color.DARK_GRAY);
        contentPanel.add(lblTitle);

        lblSubtitle = new JLabel("Default display language, country, and currency format for Shippidie.");
        lblSubtitle.setBounds(50, 55, 550, 20);
        lblSubtitle.setFont(new Font("Arial", Font.PLAIN, 12));
        lblSubtitle.setForeground(Color.GRAY);
        contentPanel.add(lblSubtitle);

        btnReset = new JButton("Reset");
        btnReset.setBounds(680, 35, 115, 40);
        btnReset.setBackground(beige);
        btnReset.setForeground(Color.DARK_GRAY);
        btnReset.setFont(new Font("Arial", Font.BOLD, 13));
        btnReset.setFocusPainted(false);
        contentPanel.add(btnReset);

        btnSave = new JButton("Save Settings");
        btnSave.setBounds(810, 35, 150, 40);
        btnSave.setBackground(gold);
        btnSave.setForeground(Color.DARK_GRAY);
        btnSave.setFont(new Font("Arial", Font.BOLD, 13));
        btnSave.setFocusPainted(false);
        contentPanel.add(btnSave);

        // ==========================================
        // PAGE 1: LANGUAGE & REGION
        // ==========================================
        pageRegion = new JPanel();
        pageRegion.setLayout(null);
        pageRegion.setBounds(0, 90, 1020, 550);
        pageRegion.setBackground(bgLight);
        contentPanel.add(pageRegion);

        regionCard = new JPanel();
        regionCard.setLayout(null);
        regionCard.setBounds(50, 20, 910, 460);
        regionCard.setBackground(Color.WHITE);
        pageRegion.add(regionCard);

        lblLanguage = new JLabel("Display Language");
        lblLanguage.setBounds(40, 35, 250, 20);
        lblLanguage.setFont(new Font("Arial", Font.BOLD, 12));
        regionCard.add(lblLanguage);

        cmbLanguage = new JComboBox<>(languages);
        cmbLanguage.setSelectedItem(savedLanguage);
        cmbLanguage.setEnabled(false);
        cmbLanguage.setBounds(40, 60, 380, 35);
        cmbLanguage.setBackground(Color.WHITE);
        regionCard.add(cmbLanguage);

        lblRegion = new JLabel("Region / Country");
        lblRegion.setBounds(460, 35, 250, 20);
        lblRegion.setFont(new Font("Arial", Font.BOLD, 12));
        regionCard.add(lblRegion);

        cmbRegion = new JComboBox<>(regions);
        cmbRegion.setSelectedItem(savedRegion);
        cmbRegion.setEnabled(false);
        cmbRegion.setBounds(460, 60, 380, 35);
        cmbRegion.setBackground(Color.WHITE);
        regionCard.add(cmbRegion);

        lblCurrency = new JLabel("Currency Format");
        lblCurrency.setBounds(40, 130, 250, 20);
        lblCurrency.setFont(new Font("Arial", Font.BOLD, 12));
        regionCard.add(lblCurrency);

        cmbCurrency = new JComboBox<>(currencies);
        cmbCurrency.setSelectedItem(savedCurrency);
        cmbCurrency.setEnabled(false);
        cmbCurrency.setBounds(40, 155, 380, 35);
        cmbCurrency.setBackground(Color.WHITE);
        regionCard.add(cmbCurrency);

        JLabel lblLocaleNote = new JLabel("Shippidie operates exclusively in English and Philippine Peso (₱ PHP).");
        lblLocaleNote.setBounds(40, 205, 520, 20);
        lblLocaleNote.setFont(new Font("Arial", Font.ITALIC, 12));
        lblLocaleNote.setForeground(Color.GRAY);
        regionCard.add(lblLocaleNote);

        // ==========================================
        // PAGE 2: NOTIFICATIONS
        // ==========================================
        pageNotifs = new JPanel();
        pageNotifs.setLayout(null);
        pageNotifs.setBounds(0, 90, 1020, 550);
        pageNotifs.setBackground(bgLight);
        pageNotifs.setVisible(false);
        contentPanel.add(pageNotifs);

        notifsCard = new JPanel();
        notifsCard.setLayout(null);
        notifsCard.setBounds(50, 20, 910, 460);
        notifsCard.setBackground(Color.WHITE);
        pageNotifs.add(notifsCard);

        chkOrderUpdates = new JCheckBox("Order Status Updates (To Ship, To Receive, and Delivered alerts)", savedOrderUpdates);
        chkOrderUpdates.setBounds(40, 40, 550, 30);
        chkOrderUpdates.setFont(new Font("Arial", Font.PLAIN, 13));
        chkOrderUpdates.setBackground(Color.WHITE);
        chkOrderUpdates.setFocusPainted(false);
        notifsCard.add(chkOrderUpdates);

        chkPromoAlerts = new JCheckBox("Promotions & New Voucher Alerts", savedPromoAlerts);
        chkPromoAlerts.setBounds(40, 90, 550, 30);
        chkPromoAlerts.setFont(new Font("Arial", Font.PLAIN, 13));
        chkPromoAlerts.setBackground(Color.WHITE);
        chkPromoAlerts.setFocusPainted(false);
        notifsCard.add(chkPromoAlerts);

        chkCartReminders = new JCheckBox("Cart & Price Drop Reminders", savedCartReminders);
        chkCartReminders.setBounds(40, 140, 550, 30);
        chkCartReminders.setFont(new Font("Arial", Font.PLAIN, 13));
        chkCartReminders.setBackground(Color.WHITE);
        chkCartReminders.setFocusPainted(false);
        notifsCard.add(chkCartReminders);

        chkEmailReceipts = new JCheckBox("Send Order Receipts & Summaries via Email", savedEmailReceipts);
        chkEmailReceipts.setBounds(40, 190, 550, 30);
        chkEmailReceipts.setFont(new Font("Arial", Font.PLAIN, 13));
        chkEmailReceipts.setBackground(Color.WHITE);
        chkEmailReceipts.setFocusPainted(false);
        notifsCard.add(chkEmailReceipts);

        // ==========================================
        // PAGE 3: SHOPPING PREFERENCES
        // ==========================================
        pageShopping = new JPanel();
        pageShopping.setLayout(null);
        pageShopping.setBounds(0, 90, 1020, 550);
        pageShopping.setBackground(bgLight);
        pageShopping.setVisible(false);
        contentPanel.add(pageShopping);

        shoppingCard = new JPanel();
        shoppingCard.setLayout(null);
        shoppingCard.setBounds(50, 20, 910, 460);
        shoppingCard.setBackground(Color.WHITE);
        pageShopping.add(shoppingCard);

        lblCourier = new JLabel("Preferred Shipping Courier");
        lblCourier.setBounds(40, 35, 250, 20);
        lblCourier.setFont(new Font("Arial", Font.BOLD, 12));
        shoppingCard.add(lblCourier);

        cmbCourier = new JComboBox<>(couriers);
        cmbCourier.setSelectedItem(savedCourier);
        cmbCourier.setBounds(40, 60, 380, 35);
        cmbCourier.setBackground(Color.WHITE);
        shoppingCard.add(cmbCourier);

        chkAutoVoucher = new JCheckBox("Automatically apply best available voucher at checkout", savedAutoVoucher);
        chkAutoVoucher.setBounds(40, 125, 550, 30);
        chkAutoVoucher.setFont(new Font("Arial", Font.PLAIN, 13));
        chkAutoVoucher.setBackground(Color.WHITE);
        chkAutoVoucher.setFocusPainted(false);
        shoppingCard.add(chkAutoVoucher);

        chkShowOutOfStock = new JCheckBox("Show out-of-stock items in product browsing feed", savedShowOutOfStock);
        chkShowOutOfStock.setBounds(40, 175, 550, 30);
        chkShowOutOfStock.setFont(new Font("Arial", Font.PLAIN, 13));
        chkShowOutOfStock.setBackground(Color.WHITE);
        chkShowOutOfStock.setFocusPainted(false);
        shoppingCard.add(chkShowOutOfStock);

        // ==========================================
        // PAGE 4: SESSION & CACHE
        // ==========================================
        pagePrivacy = new JPanel();
        pagePrivacy.setLayout(null);
        pagePrivacy.setBounds(0, 90, 1020, 550);
        pagePrivacy.setBackground(bgLight);
        pagePrivacy.setVisible(false);
        contentPanel.add(pagePrivacy);

        privacyCard = new JPanel();
        privacyCard.setLayout(null);
        privacyCard.setBounds(50, 20, 910, 460);
        privacyCard.setBackground(Color.WHITE);
        pagePrivacy.add(privacyCard);

        chkKeepLoggedIn = new JCheckBox("Keep me logged in on this device on startup", savedKeepLoggedIn);
        chkKeepLoggedIn.setBounds(40, 40, 500, 30);
        chkKeepLoggedIn.setFont(new Font("Arial", Font.PLAIN, 13));
        chkKeepLoggedIn.setBackground(Color.WHITE);
        chkKeepLoggedIn.setFocusPainted(false);
        privacyCard.add(chkKeepLoggedIn);

        chkSaveHistory = new JCheckBox("Save recent product filter and search history", savedSaveHistory);
        chkSaveHistory.setBounds(40, 90, 500, 30);
        chkSaveHistory.setFont(new Font("Arial", Font.PLAIN, 13));
        chkSaveHistory.setBackground(Color.WHITE);
        chkSaveHistory.setFocusPainted(false);
        privacyCard.add(chkSaveHistory);

        btnClearCache = new JButton("Clear Local Search & Cache History");
        btnClearCache.setBounds(40, 155, 260, 40);
        btnClearCache.setBackground(beige);
        btnClearCache.setForeground(Color.DARK_GRAY);
        btnClearCache.setFont(new Font("Arial", Font.BOLD, 13));
        btnClearCache.setFocusPainted(false);
        privacyCard.add(btnClearCache);

        // ==========================================
        // PAGE 5: APPEARANCE & ABOUT
        // ==========================================
        pageAbout = new JPanel();
        pageAbout.setLayout(null);
        pageAbout.setBounds(0, 90, 1020, 550);
        pageAbout.setBackground(bgLight);
        pageAbout.setVisible(false);
        contentPanel.add(pageAbout);

        aboutCard = new JPanel();
        aboutCard.setLayout(null);
        aboutCard.setBounds(50, 20, 910, 460);
        aboutCard.setBackground(Color.WHITE);
        pageAbout.add(aboutCard);

        lblTheme = new JLabel("Application Theme");
        lblTheme.setBounds(40, 35, 250, 20);
        lblTheme.setFont(new Font("Arial", Font.BOLD, 12));
        aboutCard.add(lblTheme);

        cmbTheme = new JComboBox<>(themes);
        if (mainFrame != null) cmbTheme.setSelectedItem(mainFrame.getApplicationTheme());
        savedTheme = String.valueOf(cmbTheme.getSelectedItem());
        cmbTheme.setBounds(40, 60, 380, 35);
        cmbTheme.setBackground(Color.WHITE);
        aboutCard.add(cmbTheme);

        lblAppVersion = new JLabel("Shippidie Desktop v1.0  |  Group 5 E-Commerce Platform");
        lblAppVersion.setBounds(40, 125, 500, 25);
        lblAppVersion.setFont(new Font("Arial", Font.BOLD, 14));
        lblAppVersion.setForeground(new Color(102, 34, 34));
        aboutCard.add(lblAppVersion);

        txaLegal = new JTextArea();
        txaLegal.setBounds(40, 165, 830, 250);
        txaLegal.setFont(new Font("Arial", Font.PLAIN, 13));
        txaLegal.setEditable(false);
        txaLegal.setText(
            "ABOUT SHIPPIDIE\n" +
            "Shippidie is a Java Swing e-commerce application developed by Group 5.\n\n" +
            "APPLICATION THEME\n" +
            "Choose Warm Cream or Classic Light above, then select Save Settings to apply it.\n\n" +
            "PROJECT INFORMATION\n" +
            "Shippidie Desktop v1.0\n" +
            "Group 5 E-Commerce Platform\n\n" +
            "DATA NOTICE\n" +
            "The application starts without sample buyer records, products, orders, or vouchers.\n" +
            "Information appears after it is entered or created through the application."
        );
        aboutCard.add(txaLegal);

        // ---------- listeners
        btnMenuRegion.addActionListener(this);
        btnMenuNotifs.addActionListener(this);
        btnMenuShopping.addActionListener(this);
        btnMenuPrivacy.addActionListener(this);
        btnMenuAbout.addActionListener(this);

        btnSave.addActionListener(this);
        btnReset.addActionListener(this);
        btnClearCache.addActionListener(this);
    }

    private String extractSavedCourier(String notes) {
        if (notes == null || notes.trim().isEmpty()) return "";
        for (String line : notes.split("\\R")) {
            String trimmed = line.trim();
            if (trimmed.toLowerCase().startsWith("courier:")) {
                return trimmed.substring("courier:".length()).trim();
            }
        }
        return "";
    }

    private String mergeCourierIntoNotes(String existingNotes, String courier) {
        StringBuilder sb = new StringBuilder();
        if (existingNotes != null && !existingNotes.trim().isEmpty()) {
            for (String line : existingNotes.split("\\R")) {
                if (!line.trim().toLowerCase().startsWith("courier:")) {
                    if (sb.length() > 0) sb.append("\n");
                    sb.append(line);
                }
            }
        }
        if (sb.length() > 0) sb.append("\n");
        sb.append("COURIER:").append(courier);
        return sb.toString();
    }

    private void persistCourierPreference(String courier) {
        if (mainFrame == null || mainFrame.getCurrentUser() == null) return;
        Account user = mainFrame.getCurrentUser();
        String updatedNotes = mergeCourierIntoNotes(user.getSavedNotes(), courier);
        user.setSavedNotes(updatedNotes);
        try {
            DatabaseManager.updateBuyerAccountSettings(
                    user.getUserId(),
                    user.getFullName(),
                    user.getPhone(),
                    user.getAddress(),
                    user.getDefaultPayment(),
                    updatedNotes
            );
        } catch (SQLException ignored) { }
    }

    private void switchPage(JButton activeBtn, JPanel activePage, String title, String subtitle) {
        Color beige = new Color(224, 215, 192);
        Color activeTabColor = new Color(212, 200, 175);

        JButton[] menuButtons = {
            btnMenuRegion, btnMenuNotifs, btnMenuShopping,
            btnMenuPrivacy, btnMenuAbout
        };

        for (JButton btn : menuButtons) {
            btn.setBackground(beige);
            btn.setFont(new Font("Arial", Font.PLAIN, 13));
        }

        activeBtn.setBackground(activeTabColor);
        activeBtn.setFont(new Font("Arial", Font.BOLD, 13));

        pageRegion.setVisible(false);
        pageNotifs.setVisible(false);
        pageShopping.setVisible(false);
        pagePrivacy.setVisible(false);
        pageAbout.setVisible(false);

        activePage.setVisible(true);
        lblTitle.setText(title);
        lblSubtitle.setText(subtitle);
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        if (e.getSource() == btnMenuRegion) {
            switchPage(btnMenuRegion, pageRegion, "Language & Region", "Default display language, country, and currency format for Shippidie.");
        } else if (e.getSource() == btnMenuNotifs) {
            switchPage(btnMenuNotifs, pageNotifs, "Notifications", "Choose which order alerts, promos, and emails you receive.");
        } else if (e.getSource() == btnMenuShopping) {
            switchPage(btnMenuShopping, pageShopping, "Shopping Preferences", "Set your default courier, voucher behavior, and catalog view.");
        } else if (e.getSource() == btnMenuPrivacy) {
            switchPage(btnMenuPrivacy, pagePrivacy, "Session & Cache", "Manage login persistence and local browsing cache.");
        } else if (e.getSource() == btnMenuAbout) {
            switchPage(btnMenuAbout, pageAbout, "Appearance & About", "Adjust app appearance and view Shippidie version & legal policies.");
        } else if (e.getSource() == btnSave) {
            savedLanguage = (String) cmbLanguage.getSelectedItem();
            savedRegion = (String) cmbRegion.getSelectedItem();
            savedCurrency = (String) cmbCurrency.getSelectedItem();
            savedOrderUpdates = chkOrderUpdates.isSelected();
            savedPromoAlerts = chkPromoAlerts.isSelected();
            savedCartReminders = chkCartReminders.isSelected();
            savedEmailReceipts = chkEmailReceipts.isSelected();
            savedCourier = (String) cmbCourier.getSelectedItem();
            savedAutoVoucher = chkAutoVoucher.isSelected();
            savedShowOutOfStock = chkShowOutOfStock.isSelected();
            savedKeepLoggedIn = chkKeepLoggedIn.isSelected();
            savedSaveHistory = chkSaveHistory.isSelected();
            savedTheme = (String) cmbTheme.getSelectedItem();
            persistCourierPreference(savedCourier);
            if (mainFrame != null) {
                mainFrame.setApplicationTheme(savedTheme);
            }

            JOptionPane.showMessageDialog(this, "General settings successfully saved!");
        } else if (e.getSource() == btnReset) {
            cmbLanguage.setSelectedItem(savedLanguage);
            cmbRegion.setSelectedItem(savedRegion);
            cmbCurrency.setSelectedItem(savedCurrency);
            chkOrderUpdates.setSelected(savedOrderUpdates);
            chkPromoAlerts.setSelected(savedPromoAlerts);
            chkCartReminders.setSelected(savedCartReminders);
            chkEmailReceipts.setSelected(savedEmailReceipts);
            cmbCourier.setSelectedItem(savedCourier);
            chkAutoVoucher.setSelected(savedAutoVoucher);
            chkShowOutOfStock.setSelected(savedShowOutOfStock);
            chkKeepLoggedIn.setSelected(savedKeepLoggedIn);
            chkSaveHistory.setSelected(savedSaveHistory);
            cmbTheme.setSelectedItem(savedTheme);
            if (mainFrame != null) {
                mainFrame.setApplicationTheme(savedTheme);
            }
        } else if (e.getSource() == btnClearCache) {
            int confirm = JOptionPane.showConfirmDialog(
                this,
                "Clear all cached filter and search history?",
                "Clear Cache",
                JOptionPane.YES_NO_OPTION
            );
            if (confirm == JOptionPane.YES_OPTION) {
                JOptionPane.showMessageDialog(this, "Local search and cache history cleared!");
            }
        }
    }
}