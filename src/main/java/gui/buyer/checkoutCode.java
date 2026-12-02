package gui.buyer;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Insets;
import java.awt.Window;
import java.lang.reflect.Field;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.ButtonGroup;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JRadioButton;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;
import javax.swing.border.EmptyBorder;

import db.DatabaseManager;
import gui.MainFrame;
import model.Account;
import model.CartItems;
import model.Voucher;

public class checkoutCode extends JPanel {

    public static final double FLAT_SHIPPING_FEE_PHP = 59.00;

    private final MainFrame mainFrame;
    private final List<CartItems> checkoutItems;
    private final Voucher appliedVoucher;

    private final Color bgBeige = new Color(249, 245, 237);
    private final Color cardWhite = Color.WHITE;
    private final Color maroon = new Color(125, 39, 55);
    private final Color gold = new Color(239, 190, 75);
    private final Color borderGray = new Color(220, 214, 200);

    private JTextField txtRecipientName;
    private JTextField txtPhone;
    private JTextArea txtAddress;
    private JComboBox<String> cmbCourier;
    private JRadioButton rbCod;
    private JRadioButton rbGcash;
    private JRadioButton rbCard;
    private JLabel lblLinkedAccount;
    private JButton btnLinkAccount;

    private String linkedGcashMasked = "";
    private String linkedCardMasked = "";

    public checkoutCode(MainFrame mainFrame) {
        this(mainFrame, (List<CartItems>) null, null);
    }

    public checkoutCode(MainFrame mainFrame, Object cartSource, List<?> pickedItems, Object voucherObj) {
        this(mainFrame, convertLegacyItems(mainFrame, pickedItems), convertLegacyVoucher(voucherObj));
    }

    public checkoutCode(MainFrame mainFrame, List<CartItems> selectedItems, Voucher appliedVoucher) {
        this.mainFrame = mainFrame;
        this.appliedVoucher = appliedVoucher;

        if (selectedItems != null && !selectedItems.isEmpty()) {
            this.checkoutItems = new ArrayList<>(selectedItems);
        } else if (mainFrame != null && mainFrame.getCurrentUser() != null) {
            this.checkoutItems = DatabaseManager.loadCartItems(mainFrame.getCurrentUser().getUserId());
        } else {
            this.checkoutItems = new ArrayList<>();
        }

        setLayout(new BorderLayout());
        setBackground(bgBeige);

        add(new BuyerHeader(mainFrame), BorderLayout.NORTH);

        JPanel body = new JPanel(new BorderLayout(20, 16));
        body.setBackground(bgBeige);
        body.setBorder(new EmptyBorder(18, 32, 24, 32));

        JPanel topBar = new JPanel(new BorderLayout());
        topBar.setOpaque(false);

        JLabel lblTitle = new JLabel("Checkout & Payment");
        lblTitle.setFont(new Font("Arial", Font.BOLD, 24));
        lblTitle.setForeground(maroon);

        JButton btnBack = new JButton("← Back to Cart");
        btnBack.setFont(new Font("Arial", Font.BOLD, 13));
        btnBack.setBackground(Color.WHITE);
        btnBack.setForeground(maroon);
        btnBack.setFocusPainted(false);
        btnBack.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btnBack.addActionListener(e -> {
            if (mainFrame != null) {
                mainFrame.showScreen("CART");
            }
        });

        topBar.add(lblTitle, BorderLayout.WEST);
        topBar.add(btnBack, BorderLayout.EAST);
        body.add(topBar, BorderLayout.NORTH);

        JPanel contentGrid = new JPanel(new GridLayout(1, 2, 22, 0));
        contentGrid.setOpaque(false);

        contentGrid.add(buildLeftFormPanel());
        contentGrid.add(buildRightSummaryPanel());

        body.add(contentGrid, BorderLayout.CENTER);
        add(body, BorderLayout.CENTER);

        loadUserDefaults();
    }

    private static List<CartItems> convertLegacyItems(MainFrame mainFrame, List<?> rawItems) {
        List<CartItems> list = new ArrayList<>();
        if (rawItems == null) {
            return list;
        }
        String userId = (mainFrame != null && mainFrame.getCurrentUser() != null)
                ? mainFrame.getCurrentUser().getUserId()
                : "USR-001";

        for (Object obj : rawItems) {
            if (obj instanceof CartItems) {
                list.add((CartItems) obj);
            } else if (obj != null) {
                String prodId = readStringField(obj, "productId", "id");
                String name = readStringField(obj, "name", "productName", "title");
                String category = readStringField(obj, "category");
                String color = readStringField(obj, "color", "selectedColor", "variant");
                double price = readDoubleField(obj, "price", "unitPrice");
                int qty = readIntField(obj, "qty", "quantity");
                int cartItemId = readIntField(obj, "cartItemId");
                if (qty <= 0) qty = 1;
                if (name.isEmpty()) name = "Item";
                if (category.isEmpty()) category = "General";
                if (color.isEmpty()) color = "Default";

                list.add(new CartItems(
                        cartItemId, userId,
                        prodId.isEmpty() ? "PRD-001" : prodId,
                        name, "SLR-001", category, price, 99, "", color, "Black,White", qty
                ));
            }
        }
        return list;
    }

    private static Voucher convertLegacyVoucher(Object voucherObj) {
        if (voucherObj == null) {
            return null;
        }
        if (voucherObj instanceof Voucher) {
            return (Voucher) voucherObj;
        }
        String code = readStringField(voucherObj, "code", "voucherCode");
        if (code.isEmpty()) {
            return null;
        }
        for (Voucher v : DatabaseManager.loadAllVouchers()) {
            if (v.getCode().equalsIgnoreCase(code)) {
                return v;
            }
        }
        double discount = readDoubleField(voucherObj, "discount", "discountValue", "amount");
        double minSpend = readDoubleField(voucherObj, "minSpend");
        boolean isPercent = readBooleanField(voucherObj, "isPercent", "percent");
        return new Voucher(
                code,
                readStringField(voucherObj, "description", "title"),
                isPercent ? "PERCENT" : "FIXED",
                discount,
                minSpend,
                0.0,
                100,
                0,
                "ALL",
                true
        );
    }

    private static String readStringField(Object obj, String... names) {
        for (String name : names) {
            try {
                Field f = obj.getClass().getDeclaredField(name);
                f.setAccessible(true);
                Object val = f.get(obj);
                if (val != null) return val.toString();
            } catch (Exception ignored) { }
        }
        return "";
    }

    private static double readDoubleField(Object obj, String... names) {
        for (String name : names) {
            try {
                Field f = obj.getClass().getDeclaredField(name);
                f.setAccessible(true);
                Object val = f.get(obj);
                if (val instanceof Number) return ((Number) val).doubleValue();
            } catch (Exception ignored) { }
        }
        return 0.0;
    }

    private static int readIntField(Object obj, String... names) {
        for (String name : names) {
            try {
                Field f = obj.getClass().getDeclaredField(name);
                f.setAccessible(true);
                Object val = f.get(obj);
                if (val instanceof Number) return ((Number) val).intValue();
            } catch (Exception ignored) { }
        }
        return 0;
    }

    private static boolean readBooleanField(Object obj, String... names) {
        for (String name : names) {
            try {
                Field f = obj.getClass().getDeclaredField(name);
                f.setAccessible(true);
                Object val = f.get(obj);
                if (val instanceof Boolean) return (Boolean) val;
            } catch (Exception ignored) { }
        }
        return false;
    }

    private JPanel buildLeftFormPanel() {
        JPanel card = new JPanel();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBackground(cardWhite);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(borderGray, 1),
                new EmptyBorder(20, 22, 20, 22)
        ));

        JLabel lblDelivery = new JLabel("1. Delivery Address & Courier");
        lblDelivery.setFont(new Font("Arial", Font.BOLD, 16));
        lblDelivery.setForeground(maroon);
        lblDelivery.setAlignmentX(LEFT_ALIGNMENT);
        card.add(lblDelivery);
        card.add(Box.createVerticalStrut(10));

        txtRecipientName = new JTextField();
        txtRecipientName.setMaximumSize(new Dimension(Integer.MAX_VALUE, 34));
        card.add(createLabeledField("Recipient Full Name:", txtRecipientName));
        card.add(Box.createVerticalStrut(8));

        txtPhone = new JTextField();
        txtPhone.setMaximumSize(new Dimension(Integer.MAX_VALUE, 34));
        card.add(createLabeledField("Contact Number:", txtPhone));
        card.add(Box.createVerticalStrut(8));

        txtAddress = new JTextArea(3, 25);
        txtAddress.setLineWrap(true);
        txtAddress.setWrapStyleWord(true);
        JScrollPane addrScroll = new JScrollPane(txtAddress);
        addrScroll.setMaximumSize(new Dimension(Integer.MAX_VALUE, 68));
        card.add(createLabeledField("Complete Shipping Address:", addrScroll));
        card.add(Box.createVerticalStrut(10));

        String[] couriers = {
            "J&T Express (Standard Shipping)",
            "LBC Express",
            "Flash Express",
            "Ninja Van Philippines",
            "SPX Express"
        };
        cmbCourier = new JComboBox<>(couriers);
        cmbCourier.setBackground(Color.WHITE);
        cmbCourier.setMaximumSize(new Dimension(Integer.MAX_VALUE, 34));
        card.add(createLabeledField("Select Courier (Flat Fee: " + formatMoney(FLAT_SHIPPING_FEE_PHP) + "):", cmbCourier));

        card.add(Box.createVerticalStrut(18));

        JLabel lblPayment = new JLabel("2. Payment Method");
        lblPayment.setFont(new Font("Arial", Font.BOLD, 16));
        lblPayment.setForeground(maroon);
        lblPayment.setAlignmentX(LEFT_ALIGNMENT);
        card.add(lblPayment);
        card.add(Box.createVerticalStrut(8));

        rbCod = new JRadioButton("Cash on Delivery (COD)");
        rbGcash = new JRadioButton("GCash E-Wallet");
        rbCard = new JRadioButton("Credit / Debit Card");

        for (JRadioButton rb : new JRadioButton[]{rbCod, rbGcash, rbCard}) {
            rb.setBackground(cardWhite);
            rb.setFont(new Font("Arial", Font.PLAIN, 13));
            rb.setAlignmentX(LEFT_ALIGNMENT);
        }

        ButtonGroup group = new ButtonGroup();
        group.add(rbCod);
        group.add(rbGcash);
        group.add(rbCard);
        rbCod.setSelected(true);

        card.add(rbCod);
        card.add(rbGcash);
        card.add(rbCard);
        card.add(Box.createVerticalStrut(10));

        JPanel linkRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        linkRow.setBackground(new Color(248, 246, 240));
        linkRow.setBorder(BorderFactory.createLineBorder(borderGray));
        linkRow.setMaximumSize(new Dimension(Integer.MAX_VALUE, 44));
        linkRow.setAlignmentX(LEFT_ALIGNMENT);

        btnLinkAccount = new JButton("Link GCash / Card Account");
        btnLinkAccount.setFont(new Font("Arial", Font.BOLD, 12));
        btnLinkAccount.setBackground(maroon);
        btnLinkAccount.setForeground(Color.WHITE);
        btnLinkAccount.setFocusPainted(false);
        btnLinkAccount.setEnabled(false);

        lblLinkedAccount = new JLabel("No digital account required for COD.");
        lblLinkedAccount.setFont(new Font("Arial", Font.ITALIC, 12));
        lblLinkedAccount.setForeground(new Color(85, 85, 85));

        linkRow.add(btnLinkAccount);
        linkRow.add(lblLinkedAccount);
        card.add(linkRow);

        rbCod.addActionListener(e -> updatePaymentLinkState(false));
        rbGcash.addActionListener(e -> updatePaymentLinkState(true));
        rbCard.addActionListener(e -> updatePaymentLinkState(true));
        btnLinkAccount.addActionListener(e -> openAccountLinkDialog());

        return card;
    }

    private JPanel buildRightSummaryPanel() {
        JPanel card = new JPanel(new BorderLayout(10, 12));
        card.setBackground(cardWhite);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(borderGray, 1),
                new EmptyBorder(20, 22, 20, 22)
        ));

        JLabel lblOrderHeader = new JLabel("Order Summary (" + checkoutItems.size() + " item/s)");
        lblOrderHeader.setFont(new Font("Arial", Font.BOLD, 16));
        lblOrderHeader.setForeground(maroon);
        card.add(lblOrderHeader, BorderLayout.NORTH);

        JPanel itemsContainer = new JPanel();
        itemsContainer.setLayout(new BoxLayout(itemsContainer, BoxLayout.Y_AXIS));
        itemsContainer.setBackground(cardWhite);

        double subtotalPhp = 0.0;
        for (CartItems item : checkoutItems) {
            double lineTotalPhp = item.getUnitPrice() * item.getQuantity();
            subtotalPhp += lineTotalPhp;

            JPanel row = new JPanel(new BorderLayout(8, 2));
            row.setBackground(new Color(252, 250, 246));
            row.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(new Color(235, 230, 220)),
                    new EmptyBorder(8, 10, 8, 10)
            ));
            row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 56));

            JLabel lblName = new JLabel(item.getProductName() + " (" + item.getSelectedColor() + ")  x" + item.getQuantity());
            lblName.setFont(new Font("Arial", Font.BOLD, 13));

            JLabel lblCat = new JLabel("Category: " + item.getCategory());
            lblCat.setFont(new Font("Arial", Font.PLAIN, 11));
            lblCat.setForeground(Color.GRAY);

            JPanel leftInfo = new JPanel(new GridLayout(2, 1));
            leftInfo.setOpaque(false);
            leftInfo.add(lblName);
            leftInfo.add(lblCat);

            JLabel lblLinePrice = new JLabel(formatMoney(lineTotalPhp));
            lblLinePrice.setFont(new Font("Arial", Font.BOLD, 13));
            lblLinePrice.setForeground(maroon);

            row.add(leftInfo, BorderLayout.CENTER);
            row.add(lblLinePrice, BorderLayout.EAST);
            itemsContainer.add(row);
            itemsContainer.add(Box.createVerticalStrut(6));
        }

        JScrollPane itemsScroll = new JScrollPane(itemsContainer);
        itemsScroll.setBorder(BorderFactory.createLineBorder(borderGray));
        card.add(itemsScroll, BorderLayout.CENTER);

        double eligibleSubtotalPhp = calculateVoucherEligibleSubtotal(subtotalPhp);
        double discountPhp = (appliedVoucher != null) ? appliedVoucher.calculateDiscount(eligibleSubtotalPhp) : 0.0;
        double shippingPhp = FLAT_SHIPPING_FEE_PHP;
        double grandTotalPhp = Math.max(0.0, subtotalPhp - discountPhp) + shippingPhp;

        JPanel footer = new JPanel(new GridLayout(5, 2, 6, 6));
        footer.setOpaque(false);
        footer.setBorder(new EmptyBorder(10, 0, 0, 0));

        footer.add(new JLabel("Merchandise Subtotal:"));
        footer.add(rightAlignedLabel(formatMoney(subtotalPhp), false));

        footer.add(new JLabel("Flat Shipping Fee:"));
        footer.add(rightAlignedLabel(formatMoney(shippingPhp), false));

        String voucherLabel = (appliedVoucher != null)
                ? "Voucher (" + appliedVoucher.getCode() + "):"
                : "Voucher Discount:";
        footer.add(new JLabel(voucherLabel));
        footer.add(rightAlignedLabel("- " + formatMoney(discountPhp), false));

        JLabel lblTotalText = new JLabel("Total Payment:");
        lblTotalText.setFont(new Font("Arial", Font.BOLD, 16));
        lblTotalText.setForeground(maroon);
        footer.add(lblTotalText);
        footer.add(rightAlignedLabel(formatMoney(grandTotalPhp), true));

        JButton btnPlaceOrder = new JButton("Place Order");
        btnPlaceOrder.setFont(new Font("Arial", Font.BOLD, 15));
        btnPlaceOrder.setBackground(gold);
        btnPlaceOrder.setForeground(Color.BLACK);
        btnPlaceOrder.setFocusPainted(false);
        btnPlaceOrder.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

        final double finalSubtotal = subtotalPhp;
        final double finalDiscount = discountPhp;
        final double finalTotal = grandTotalPhp;
        btnPlaceOrder.addActionListener(e -> handlePlaceOrder(finalSubtotal, shippingPhp, finalDiscount, finalTotal));

        JPanel southWrapper = new JPanel(new BorderLayout(0, 12));
        southWrapper.setOpaque(false);
        southWrapper.add(footer, BorderLayout.CENTER);
        southWrapper.add(btnPlaceOrder, BorderLayout.SOUTH);

        card.add(southWrapper, BorderLayout.SOUTH);
        return card;
    }

    private double calculateVoucherEligibleSubtotal(double fullSubtotal) {
        if (appliedVoucher == null || "ALL".equalsIgnoreCase(appliedVoucher.getApplicableCategory())) {
            return fullSubtotal;
        }
        double eligible = 0.0;
        for (CartItems item : checkoutItems) {
            if (appliedVoucher.getApplicableCategory().equalsIgnoreCase(item.getCategory())) {
                eligible += item.getUnitPrice() * item.getQuantity();
            }
        }
        return eligible;
    }

    private void loadUserDefaults() {
        if (mainFrame == null || mainFrame.getCurrentUser() == null) {
            return;
        }
        Account user = mainFrame.getCurrentUser();
        txtRecipientName.setText(user.getFullName());
        txtPhone.setText(user.getPhone());
        txtAddress.setText(user.getAddress());

        String prefPay = user.getDefaultPayment();
        if ("GCash".equalsIgnoreCase(prefPay)) {
            rbGcash.setSelected(true);
            updatePaymentLinkState(false);
        } else if (prefPay != null && prefPay.toLowerCase().contains("card")) {
            rbCard.setSelected(true);
            updatePaymentLinkState(false);
        } else {
            rbCod.setSelected(true);
            updatePaymentLinkState(false);
        }
    }

    private void updatePaymentLinkState(boolean promptImmediately) {
        if (rbCod.isSelected()) {
            btnLinkAccount.setEnabled(false);
            lblLinkedAccount.setText("No digital account required for COD.");
        } else if (rbGcash.isSelected()) {
            btnLinkAccount.setEnabled(true);
            if (!linkedGcashMasked.isEmpty()) {
                lblLinkedAccount.setText("Linked: " + linkedGcashMasked);
            } else {
                lblLinkedAccount.setText("GCash account not linked yet.");
                if (promptImmediately) {
                    openAccountLinkDialog();
                }
            }
        } else if (rbCard.isSelected()) {
            btnLinkAccount.setEnabled(true);
            if (!linkedCardMasked.isEmpty()) {
                lblLinkedAccount.setText("Linked: " + linkedCardMasked);
            } else {
                lblLinkedAccount.setText("Card not linked yet.");
                if (promptImmediately) {
                    openAccountLinkDialog();
                }
            }
        }
    }

    private void openAccountLinkDialog() {
        Window owner = SwingUtilities.getWindowAncestor(this);
        JDialog dialog = new JDialog(owner,
                rbGcash.isSelected() ? "Link GCash Account" : "Link Credit / Debit Card",
                JDialog.ModalityType.APPLICATION_MODAL);
        dialog.setSize(420, rbGcash.isSelected() ? 240 : 300);
        dialog.setLocationRelativeTo(this);
        dialog.setResizable(false);

        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBackground(Color.WHITE);
        panel.setBorder(new EmptyBorder(18, 20, 18, 20));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 6, 6, 6);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1.0;

        if (rbGcash.isSelected()) {
            JTextField txtGcashName = new JTextField(txtRecipientName.getText().trim());
            JTextField txtGcashNumber = new JTextField();

            gbc.gridx = 0; gbc.gridy = 0;
            panel.add(new JLabel("GCash Account Name:"), gbc);
            gbc.gridy = 1;
            panel.add(txtGcashName, gbc);

            gbc.gridy = 2;
            panel.add(new JLabel("GCash Mobile Number (11 digits, e.g., 09171234567):"), gbc);
            gbc.gridy = 3;
            panel.add(txtGcashNumber, gbc);

            JButton btnConfirm = new JButton("Link GCash Account");
            btnConfirm.setBackground(gold);
            btnConfirm.setFont(new Font("Arial", Font.BOLD, 13));
            btnConfirm.addActionListener(ev -> {
                String name = txtGcashName.getText().trim();
                String num = txtGcashNumber.getText().replaceAll("[\\s-]", "");
                if (name.isEmpty()) {
                    JOptionPane.showMessageDialog(dialog, "Please enter the GCash account name.", "Validation", JOptionPane.WARNING_MESSAGE);
                    return;
                }
                if (!num.matches("^09\\d{9}$")) {
                    JOptionPane.showMessageDialog(dialog,
                            "GCash number must follow the standard 11-digit format starting with 09 (e.g., 09171234567).",
                            "Invalid Length", JOptionPane.WARNING_MESSAGE);
                    return;
                }
                linkedGcashMasked = "GCash (" + num.substring(0, 4) + "****" + num.substring(8) + ")";
                lblLinkedAccount.setText("Linked: " + linkedGcashMasked);
                dialog.dispose();
            });

            gbc.gridy = 4;
            panel.add(btnConfirm, gbc);
        } else {
            JTextField txtCardHolder = new JTextField(txtRecipientName.getText().trim());
            JTextField txtCardNumber = new JTextField();
            JTextField txtExpiry = new JTextField();
            JTextField txtCvv = new JTextField();

            gbc.gridx = 0; gbc.gridy = 0; gbc.gridwidth = 2;
            panel.add(new JLabel("Cardholder Name:"), gbc);
            gbc.gridy = 1;
            panel.add(txtCardHolder, gbc);

            gbc.gridy = 2;
            panel.add(new JLabel("Card Number (Global Standard 16 Digits):"), gbc);
            gbc.gridy = 3;
            panel.add(txtCardNumber, gbc);

            gbc.gridy = 4; gbc.gridwidth = 1;
            panel.add(new JLabel("Expiry (MM/YY - 5 chars):"), gbc);
            gbc.gridx = 1;
            panel.add(new JLabel("CVV (3 digits):"), gbc);

            gbc.gridx = 0; gbc.gridy = 5;
            panel.add(txtExpiry, gbc);
            gbc.gridx = 1;
            panel.add(txtCvv, gbc);

            JButton btnConfirm = new JButton("Link Card");
            btnConfirm.setBackground(gold);
            btnConfirm.setFont(new Font("Arial", Font.BOLD, 13));
            btnConfirm.addActionListener(ev -> {
                String holder = txtCardHolder.getText().trim();
                String digits = txtCardNumber.getText().replaceAll("[\\s-]", "");
                String exp = txtExpiry.getText().trim();
                String cvv = txtCvv.getText().trim();

                if (holder.isEmpty()) {
                    JOptionPane.showMessageDialog(dialog, "Please enter the cardholder name.", "Validation", JOptionPane.WARNING_MESSAGE);
                    return;
                }
                if (!digits.matches("^\\d{16}$")) {
                    JOptionPane.showMessageDialog(dialog,
                            "Card number must be exactly 16 digits (global ISO card standard).",
                            "Invalid Card Length", JOptionPane.WARNING_MESSAGE);
                    return;
                }
                if (!exp.matches("^(0[1-9]|1[0-2])/\\d{2}$")) {
                    JOptionPane.showMessageDialog(dialog,
                            "Expiry date must be 5 characters in MM/YY format (e.g., 08/28).",
                            "Invalid Expiry", JOptionPane.WARNING_MESSAGE);
                    return;
                }
                if (!cvv.matches("^\\d{3}$")) {
                    JOptionPane.showMessageDialog(dialog,
                            "CVV must be exactly 3 digits.",
                            "Invalid CVV", JOptionPane.WARNING_MESSAGE);
                    return;
                }
                linkedCardMasked = "Card (**** **** **** " + digits.substring(12) + ")";
                lblLinkedAccount.setText("Linked: " + linkedCardMasked);
                dialog.dispose();
            });

            gbc.gridx = 0; gbc.gridy = 6; gbc.gridwidth = 2;
            panel.add(btnConfirm, gbc);
        }

        dialog.setContentPane(panel);
        dialog.setVisible(true);
    }

    private void handlePlaceOrder(double subtotalPhp, double shippingPhp, double discountPhp, double totalPhp) {
        if (checkoutItems.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Your checkout list is empty.", "Empty Checkout", JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (txtRecipientName.getText().trim().isEmpty()
                || txtPhone.getText().trim().isEmpty()
                || txtAddress.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please complete your delivery name, contact number, and address.",
                    "Missing Delivery Details", JOptionPane.WARNING_MESSAGE);
            return;
        }

        String paymentMethod;
        String paymentAccount;
        if (rbGcash.isSelected()) {
            if (linkedGcashMasked.isEmpty()) {
                openAccountLinkDialog();
                if (linkedGcashMasked.isEmpty()) {
                    return;
                }
            }
            paymentMethod = "GCash";
            paymentAccount = linkedGcashMasked;
        } else if (rbCard.isSelected()) {
            if (linkedCardMasked.isEmpty()) {
                openAccountLinkDialog();
                if (linkedCardMasked.isEmpty()) {
                    return;
                }
            }
            paymentMethod = "Credit / Debit Card";
            paymentAccount = linkedCardMasked;
        } else {
            paymentMethod = "Cash on Delivery";
            paymentAccount = "COD";
        }

        String userId = (mainFrame != null && mainFrame.getCurrentUser() != null)
                ? mainFrame.getCurrentUser().getUserId()
                : "USR-001";
        String courier = (String) cmbCourier.getSelectedItem();
        String voucherCode = (appliedVoucher != null) ? appliedVoucher.getCode() : "";

        try {
            String orderId = DatabaseManager.saveCheckoutOrder(
                    userId, checkoutItems, subtotalPhp, shippingPhp, discountPhp, totalPhp,
                    courier, paymentMethod, paymentAccount, voucherCode
            );

            if (mainFrame != null) {
                mainFrame.reloadProductCatalog();
                mainFrame.getOrderService().reloadOrdersFromDatabase();
            }

            JOptionPane.showMessageDialog(this,
                    "Order Placed Successfully!\n"
                    + "Order ID: " + orderId + "\n"
                    + "Courier: " + courier + " (Flat Fee: " + formatMoney(shippingPhp) + ")\n"
                    + "Payment: " + paymentMethod + " (" + paymentAccount + ")\n"
                    + "Total Paid: " + formatMoney(totalPhp),
                    "Order Confirmed",
                    JOptionPane.INFORMATION_MESSAGE);

            if (mainFrame != null) {
                mainFrame.showScreen("HOME");
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Checkout error: " + ex.getMessage(),
                    "Database Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private JPanel createLabeledField(String labelText, java.awt.Component comp) {
        JPanel box = new JPanel(new BorderLayout(0, 4));
        box.setOpaque(false);
        box.setAlignmentX(LEFT_ALIGNMENT);
        JLabel lbl = new JLabel(labelText);
        lbl.setFont(new Font("Arial", Font.BOLD, 12));
        box.add(lbl, BorderLayout.NORTH);
        box.add(comp, BorderLayout.CENTER);
        return box;
    }

    private JLabel rightAlignedLabel(String text, boolean highlight) {
        JLabel lbl = new JLabel(text, JLabel.RIGHT);
        lbl.setFont(new Font("Arial", highlight ? Font.BOLD : Font.PLAIN, highlight ? 16 : 13));
        if (highlight) {
            lbl.setForeground(maroon);
        }
        return lbl;
    }

    private String formatMoney(double phpAmount) {
        if (mainFrame != null) {
            return mainFrame.formatPrice(phpAmount);
        }
        return String.format("PHP %.2f", phpAmount);
    }
}