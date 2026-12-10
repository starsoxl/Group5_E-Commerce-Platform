package gui.buyer;

import java.awt.Color;
import java.awt.Cursor;
import java.awt.Font;
import java.awt.Window;
import java.lang.reflect.Field;
import java.sql.SQLException;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.List;

import javax.swing.BorderFactory;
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
    private JLabel lblSummaryPayment;
    private JButton btnLinkAccount;

    private String linkedGcashMasked = "";
    private String linkedCardMasked = "";

    private String savedAccountPaymentMethod = "";
    private String savedAccountHolder = "";
    private String savedAccountNumber = "";
    private String savedAccountExpiry = "";
    private String savedAccountCvv = "";

    public checkoutCode(MainFrame mainFrame) {
        this(mainFrame, (List<CartItems>) null, null);
    }

    public checkoutCode(MainFrame mainFrame, Object cartSource, List<?> pickedItems, Object voucherObj) {
        this(mainFrame, convertLegacyItems(mainFrame, pickedItems), convertLegacyVoucher(voucherObj));
    }

    public checkoutCode(MainFrame mainFrame, List<CartItems> selectedItems, Voucher appliedVoucher) {
        this.mainFrame = mainFrame;

        if (selectedItems != null && !selectedItems.isEmpty()) {
            this.checkoutItems = new ArrayList<>(selectedItems);
        } else if (mainFrame != null && mainFrame.getCurrentUser() != null) {
            this.checkoutItems = DatabaseManager.loadCartItems(mainFrame.getCurrentUser().getUserId());
        } else {
            this.checkoutItems = new ArrayList<>();
        }

        if (appliedVoucher != null) {
            double sub = 0.0;
            for (CartItems item : this.checkoutItems) {
                sub += item.getUnitPrice() * item.getQuantity();
            }
            double eligible = 0.0;
            if ("ALL".equalsIgnoreCase(appliedVoucher.getApplicableCategory())) {
                eligible = sub;
            } else {
                for (CartItems item : this.checkoutItems) {
                    if (appliedVoucher.getApplicableCategory().equalsIgnoreCase(item.getCategory())) {
                        eligible += item.getUnitPrice() * item.getQuantity();
                    }
                }
            }
            this.appliedVoucher = (eligible > 0.0 && eligible >= appliedVoucher.getMinSpend())
                    ? appliedVoucher : null;
        } else {
            this.appliedVoucher = null;
        }

        setLayout(null);
        setBackground(bgBeige);

        BuyerHeader buyerHeader = new BuyerHeader(mainFrame);
        buyerHeader.setBounds(0, 0, 1280, 72);
        add(buyerHeader);

        JPanel body = new JPanel(null);
        body.setBackground(bgBeige);
        body.setBounds(0, 72, 1280, 648);
        add(body);

        JPanel topBar = new JPanel(null);
        topBar.setOpaque(false);
        topBar.setBounds(28, 12, 1216, 42);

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

        lblTitle.setBounds(0, 0, 650, 38);
        btnBack.setBounds(1000, 2, 216, 36);
        topBar.add(lblTitle);
        topBar.add(btnBack);
        body.add(topBar);

        JPanel contentGrid = new JPanel(null);
        contentGrid.setOpaque(false);
        contentGrid.setBounds(28, 65, 1216, 555);
        JPanel leftPanel = buildLeftFormPanel();
        JPanel rightPanel = buildRightSummaryPanel();
        leftPanel.setBounds(0, 0, 590, 555);
        rightPanel.setBounds(610, 0, 606, 555);
        contentGrid.add(leftPanel);
        contentGrid.add(rightPanel);
        body.add(contentGrid);

        loadUserDefaults();
    }

    private static List<CartItems> convertLegacyItems(MainFrame mainFrame, List<?> rawItems) {
        List<CartItems> list = new ArrayList<>();
        if (rawItems == null) {
            return list;
        }
        String userId = (mainFrame != null && mainFrame.getCurrentUser() != null)
                ? mainFrame.getCurrentUser().getUserId()
                : "";

        for (Object obj : rawItems) {
            if (obj instanceof CartItems) {
                list.add((CartItems) obj);
            } else if (obj != null) {
                String prodId = readStringField(obj, "productId", "id");
                String name = readStringField(obj, "name", "productName", "title");
                String category = readStringField(obj, "category");
                String color = readStringField(obj, "color", "selectedColor", "variant", "variation");
                double price = readDoubleField(obj, "price", "unitPrice", "pricePhp");
                int qty = readIntField(obj, "qty", "quantity");
                int cartItemId = readIntField(obj, "cartItemId");
                int stock = readIntField(obj, "stock", "availableStock");
                String sellerId = readStringField(obj, "sellerId");
                String imagePath = readStringField(obj, "imagePath", "mainImagePath");
                String colors = readStringField(obj, "availableColors", "colors");
                if (qty <= 0) qty = 1;
                if (name.isEmpty()) name = "Item";
                if (category.isEmpty()) category = "General";
                if (color.isEmpty()) color = "Default";
                if (sellerId.isEmpty()) sellerId = "";
                if (colors.isEmpty()) colors = color;

                list.add(new CartItems(
                        cartItemId, userId,
                        prodId,
                        name, sellerId, category, price, stock, imagePath, color, colors, qty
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
        JPanel card = new JPanel(null);
        card.setBackground(cardWhite);
        card.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(borderGray, 1), new EmptyBorder(16, 18, 16, 18)));
        JLabel lblDelivery = new JLabel("1. Delivery Address & Courier");
        lblDelivery.setFont(new Font("Arial", Font.BOLD, 16)); lblDelivery.setForeground(maroon); lblDelivery.setBounds(18, 14, 500, 25); card.add(lblDelivery);
        txtRecipientName = new JTextField(); addCheckoutField(card, "Recipient Full Name:", txtRecipientName, 18, 48, 540, 52);
        txtPhone = new JTextField(); addCheckoutField(card, "Contact Number:", txtPhone, 18, 108, 540, 52);
        txtAddress = new JTextArea(); txtAddress.setLineWrap(true); txtAddress.setWrapStyleWord(true);
        JScrollPane addressScroll = new JScrollPane(txtAddress); addCheckoutField(card, "Complete Shipping Address:", addressScroll, 18, 168, 540, 78);
        cmbCourier = new JComboBox<>(new String[]{"J&T Express (Standard Shipping)", "LBC Express", "Flash Express", "Ninja Van Philippines", "SPX Express"});
        addCheckoutField(card, "Select Courier (Flat Fee: " + formatMoney(FLAT_SHIPPING_FEE_PHP) + "):", cmbCourier, 18, 252, 540, 52);
        JLabel lblPayment = new JLabel("2. Payment Method"); lblPayment.setFont(new Font("Arial", Font.BOLD, 16)); lblPayment.setForeground(maroon); lblPayment.setBounds(18, 315, 500, 25); card.add(lblPayment);
        rbCod = new JRadioButton("Cash on Delivery (COD)"); rbGcash = new JRadioButton("GCash E-Wallet"); rbCard = new JRadioButton("Credit / Debit Card");
        JRadioButton[] paymentButtons = {rbCod, rbGcash, rbCard};
        ButtonGroup group = new ButtonGroup();
        int y = 350;
        for (JRadioButton radioButton : paymentButtons) { radioButton.setBackground(cardWhite); radioButton.setBounds(18, y, 220, 25); card.add(radioButton); group.add(radioButton); y += 30; }
        rbCod.setSelected(true);
        btnLinkAccount = new JButton("Link GCash / Card Account"); btnLinkAccount.setBounds(18, 450, 205, 34); btnLinkAccount.setFont(new Font("Arial", Font.BOLD, 12)); btnLinkAccount.setBackground(maroon); btnLinkAccount.setForeground(Color.WHITE); btnLinkAccount.setEnabled(false); card.add(btnLinkAccount);
        lblLinkedAccount = new JLabel("No digital account required for COD."); lblLinkedAccount.setBounds(235, 450, 320, 34); lblLinkedAccount.setFont(new Font("Arial", Font.ITALIC, 12)); card.add(lblLinkedAccount);

        rbCod.addActionListener(e -> updatePaymentLinkState(false));
        rbGcash.addActionListener(e -> updatePaymentLinkState(linkedGcashMasked.isEmpty()));
        rbCard.addActionListener(e -> updatePaymentLinkState(linkedCardMasked.isEmpty()));
        btnLinkAccount.addActionListener(e -> openAccountLinkDialog());
        return card;
    }

    private void addCheckoutField(JPanel panel, String labelText, java.awt.Component component, int x, int y, int width, int height) {
        JLabel label = new JLabel(labelText); label.setFont(new Font("Arial", Font.BOLD, 12)); label.setBounds(x, y, width, 20); panel.add(label);
        component.setBounds(x, y + 22, width, height - 22); panel.add(component);
    }

    private JPanel buildRightSummaryPanel() {
        JPanel card = new JPanel(null);
        card.setBackground(cardWhite);
        card.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(borderGray, 1), new EmptyBorder(16, 18, 16, 18)));
        JLabel header = new JLabel("Order Summary (" + checkoutItems.size() + " item/s)"); header.setFont(new Font("Arial", Font.BOLD, 16)); header.setForeground(maroon); header.setBounds(18, 14, 540, 25); card.add(header);
        JTextArea itemSummary = new JTextArea(); itemSummary.setEditable(false); itemSummary.setBackground(cardWhite); itemSummary.setFont(new Font("Arial", Font.PLAIN, 12));
        double subtotalPhp = 0.0;
        StringBuilder itemText = new StringBuilder();
        for (CartItems item : checkoutItems) {
            double lineTotalPhp = item.getUnitPrice() * item.getQuantity(); subtotalPhp += lineTotalPhp;
            itemText.append(item.getProductName()).append(" ( ").append(item.getSelectedColor()).append(" ) x").append(item.getQuantity())
                    .append("     ").append(formatMoney(lineTotalPhp)).append("\n");
        }
        if (checkoutItems.isEmpty()) itemText.append("No items selected.");
        itemSummary.setText(itemText.toString());
        JScrollPane itemsScroll = new JScrollPane(itemSummary); itemsScroll.setBounds(18, 48, 550, 235); itemsScroll.setBorder(BorderFactory.createLineBorder(borderGray)); card.add(itemsScroll);
        double eligibleSubtotalPhp = calculateVoucherEligibleSubtotal(subtotalPhp);
        double discountPhp = appliedVoucher != null ? appliedVoucher.calculateDiscount(eligibleSubtotalPhp) : 0.0;
        double shippingPhp = FLAT_SHIPPING_FEE_PHP;
        double grandTotalPhp = Math.max(0.0, subtotalPhp - discountPhp) + shippingPhp;
        addSummaryLine(card, "Merchandise Subtotal:", formatMoney(subtotalPhp), 296, false);
        addSummaryLine(card, "Flat Shipping Fee:", formatMoney(shippingPhp), 330, false);
        addSummaryLine(card, appliedVoucher == null ? "Voucher Discount:" : "Voucher (" + appliedVoucher.getCode() + "):", "- " + formatMoney(discountPhp), 364, false);
        lblSummaryPayment = new JLabel("Payment Method: Cash on Delivery");
        lblSummaryPayment.setFont(new Font("Arial", Font.PLAIN, 12));
        lblSummaryPayment.setBounds(18, 402, 550, 25);
        card.add(lblSummaryPayment);
        addSummaryLine(card, "Total Payment:", formatMoney(grandTotalPhp), 438, true);
        JButton btnPlaceOrder = new JButton("Place Order"); btnPlaceOrder.setFont(new Font("Arial", Font.BOLD, 15)); btnPlaceOrder.setBackground(gold); btnPlaceOrder.setBounds(18, 488, 550, 42); card.add(btnPlaceOrder);
        final double finalSubtotal = subtotalPhp; final double finalDiscount = discountPhp; final double finalTotal = grandTotalPhp;
        btnPlaceOrder.addActionListener(e -> handlePlaceOrder(finalSubtotal, shippingPhp, finalDiscount, finalTotal));
        return card;
    }

    private void addSummaryLine(JPanel panel, String title, String value, int y, boolean highlight) {
        JLabel label = new JLabel(title); JLabel amount = new JLabel(value, JLabel.RIGHT);
        label.setBounds(18, y, 350, 28); amount.setBounds(370, y, 198, 28);
        if (highlight) { label.setFont(new Font("Arial", Font.BOLD, 16)); amount.setFont(new Font("Arial", Font.BOLD, 16)); label.setForeground(maroon); amount.setForeground(maroon); }
        panel.add(label); panel.add(amount);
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
        Account fresh = DatabaseManager.loadAccountById(mainFrame.getCurrentUser().getUserId());
        Account user = fresh != null ? fresh : mainFrame.getCurrentUser();
        txtRecipientName.setText(user.getFullName());
        txtPhone.setText(user.getPhone());
        txtAddress.setText(user.getAddress());

        String preferredCourier = resolvePreferredCourier(user);
        if (!preferredCourier.isEmpty()) {
            selectCourierByPreference(preferredCourier);
        }

        parseSavedAccountPayment(user.getDefaultPayment(), user.getSavedNotes());

        String prefPay = user.getDefaultPayment();
        if ("GCash".equalsIgnoreCase(prefPay)) {
            if (savedAccountNumber.matches("^09\\d{9}$")) {
                linkedGcashMasked = "GCash (" + savedAccountNumber.substring(0, 4) + "****" + savedAccountNumber.substring(8) + ")";
            }
            rbGcash.setSelected(true);
            updatePaymentLinkState(false);
        } else if (prefPay != null && prefPay.toLowerCase().contains("card")) {
            if (savedAccountNumber.matches("^\\d{16}$")) {
                linkedCardMasked = "Card (**** **** **** " + savedAccountNumber.substring(12) + ")";
            }
            rbCard.setSelected(true);
            updatePaymentLinkState(false);
        } else {
            rbCod.setSelected(true);
            updatePaymentLinkState(false);
        }
    }

    private void parseSavedAccountPayment(String defaultMethod, String notes) {
        savedAccountPaymentMethod = defaultMethod != null ? defaultMethod.trim() : "";
        savedAccountHolder = "";
        savedAccountNumber = "";
        savedAccountExpiry = "";
        savedAccountCvv = "";
        if (notes == null || notes.trim().isEmpty()) return;

        for (String line : notes.split("\\R")) {
            String trimmed = line.trim();
            if (trimmed.toUpperCase().startsWith("PAYMENT:")) {
                String payload = trimmed.substring("PAYMENT:".length());
                String[] parts = payload.split("\\|", -1);
                if (parts.length >= 1) savedAccountHolder = parts[0].trim();
                if (parts.length >= 2) savedAccountNumber = parts[1].replaceAll("[\\s-]", "").trim();
                if (parts.length >= 3) savedAccountExpiry = parts[2].trim();
                if (parts.length >= 4) savedAccountCvv = parts[3].trim();
                return;
            }
        }
        for (String line : notes.split("\\R")) {
            String trimmed = line.trim();
            if (!trimmed.toUpperCase().startsWith("COURIER:") && !trimmed.isEmpty()) {
                savedAccountNumber = trimmed.replaceAll("[\\s-]", "");
                return;
            }
        }
    }

    private String resolvePreferredCourier(Account user) {
        if (user == null) return "";
        String direct = readStringField(user, "preferredCourier", "defaultCourier", "courier");
        if (!direct.isEmpty()) return direct.trim();

        String notes = user.getSavedNotes();
        if (notes != null && !notes.trim().isEmpty()) {
            for (String line : notes.split("\\R")) {
                String trimmed = line.trim();
                if (trimmed.toLowerCase().startsWith("courier:")) {
                    return trimmed.substring("courier:".length()).trim();
                }
                if (trimmed.toLowerCase().startsWith("preferred courier:")) {
                    return trimmed.substring("preferred courier:".length()).trim();
                }
            }
        }
        return "";
    }

    private void selectCourierByPreference(String pref) {
        String p = pref.toLowerCase();
        String target = "";
        if (p.contains("flash")) {
            target = "Flash Express";
        } else if (p.contains("lbc")) {
            target = "LBC Express";
        } else if (p.contains("ninja")) {
            target = "Ninja Van Philippines";
        } else if (p.contains("same-day") || p.equals("spx express")) {
            target = "SPX Express";
        } else if (p.contains("j&t") || p.contains("standard")) {
            target = "J&T Express (Standard Shipping)";
        }

        for (int i = 0; i < cmbCourier.getItemCount(); i++) {
            String item = cmbCourier.getItemAt(i);
            if ((!target.isEmpty() && item.equalsIgnoreCase(target))
                    || item.equalsIgnoreCase(pref)
                    || item.toLowerCase().contains(p)) {
                cmbCourier.setSelectedIndex(i);
                return;
            }
        }
    }

    private void updatePaymentLinkState(boolean promptImmediately) {
        updateSummaryPaymentLabel();
        if (rbCod.isSelected()) {
            btnLinkAccount.setEnabled(false);
            btnLinkAccount.setText("Link GCash / Card Account");
            lblLinkedAccount.setText("No digital account required for COD.");
        } else if (rbGcash.isSelected()) {
            btnLinkAccount.setEnabled(true);
            if (!linkedGcashMasked.isEmpty()) {
                btnLinkAccount.setText("Change / Re-verify GCash");
                lblLinkedAccount.setText("Linked (Saved): " + linkedGcashMasked);
            } else {
                btnLinkAccount.setText("Link GCash Account");
                lblLinkedAccount.setText("GCash account not linked yet.");
                if (promptImmediately) {
                    openAccountLinkDialog();
                }
            }
        } else if (rbCard.isSelected()) {
            btnLinkAccount.setEnabled(true);
            if (!linkedCardMasked.isEmpty()) {
                btnLinkAccount.setText("Change / Re-verify Card");
                lblLinkedAccount.setText("Linked (Saved): " + linkedCardMasked);
            } else {
                btnLinkAccount.setText("Link Card Account");
                lblLinkedAccount.setText("Card not linked yet.");
                if (promptImmediately) {
                    openAccountLinkDialog();
                }
            }
        }
    }

    private void updateSummaryPaymentLabel() {
        if (lblSummaryPayment == null) return;
        String method = rbGcash != null && rbGcash.isSelected() ? "GCash E-Wallet"
                : rbCard != null && rbCard.isSelected() ? "Credit / Debit Card" : "Cash on Delivery";
        lblSummaryPayment.setText("Payment Method: " + method);
    }

    private boolean isCardExpired(String expiryMmYy) {
        try {
            String[] parts = expiryMmYy.split("/");
            int month = Integer.parseInt(parts[0]);
            int year = 2000 + Integer.parseInt(parts[1]);
            YearMonth expYm = YearMonth.of(year, month);
            return expYm.isBefore(YearMonth.now());
        } catch (Exception ex) {
            return true;
        }
    }

    private void openAccountLinkDialog() {
        Window owner = SwingUtilities.getWindowAncestor(this);
        JDialog dialog = new JDialog(owner,
                rbGcash.isSelected() ? "Link & Verify GCash Account" : "Link & Verify Credit / Debit Card",
                JDialog.ModalityType.APPLICATION_MODAL);
        dialog.setSize(420, rbGcash.isSelected() ? 240 : 300);
        dialog.setLocationRelativeTo(this);
        dialog.setResizable(false);

        JPanel panel = new JPanel(null);
        panel.setBackground(Color.WHITE);
        panel.setBorder(new EmptyBorder(18, 20, 18, 20));

        if (rbGcash.isSelected()) {
            boolean hasSavedGcash = "GCash".equalsIgnoreCase(savedAccountPaymentMethod)
                    && savedAccountNumber.matches("^09\\d{9}$");

            JTextField txtGcashName = new JTextField(
                    !savedAccountHolder.isEmpty() && hasSavedGcash ? savedAccountHolder : txtRecipientName.getText().trim()
            );
            JTextField txtGcashNumber = new JTextField();

            JLabel lblGcashName = new JLabel("GCash Account Name:"); lblGcashName.setBounds(20, 15, 360, 20); panel.add(lblGcashName);
            txtGcashName.setBounds(20, 38, 360, 28); panel.add(txtGcashName);
            JLabel lblGcashNumber = new JLabel("GCash Mobile Number (11 digits, e.g., 09171234567):"); lblGcashNumber.setBounds(20, 75, 360, 20); panel.add(lblGcashNumber);
            txtGcashNumber.setBounds(20, 98, 360, 28); panel.add(txtGcashNumber);

            JButton btnConfirm = new JButton("Verify & Link GCash");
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
                if (hasSavedGcash) {
                    boolean holderMatches = savedAccountHolder.isEmpty() || savedAccountHolder.equalsIgnoreCase(name);
                    boolean numberMatches = savedAccountNumber.equals(num);
                    if (!holderMatches || !numberMatches) {
                        JOptionPane.showMessageDialog(dialog,
                                "Entered GCash details do not match your verified GCash account saved in Account Settings.",
                                "Account Verification Mismatch", JOptionPane.ERROR_MESSAGE);
                        return;
                    }
                }
                linkedGcashMasked = "GCash (" + num.substring(0, 4) + "****" + num.substring(8) + ")";
                btnLinkAccount.setText("Change / Re-verify GCash");
                lblLinkedAccount.setText("Linked: " + linkedGcashMasked);
                dialog.dispose();
            });

            btnConfirm.setBounds(20, 145, 360, 34); panel.add(btnConfirm);
        } else {
            boolean hasSavedCard = savedAccountPaymentMethod.toLowerCase().contains("card")
                    && savedAccountNumber.matches("^\\d{16}$");

            JTextField txtCardHolder = new JTextField(
                    !savedAccountHolder.isEmpty() && hasSavedCard ? savedAccountHolder : txtRecipientName.getText().trim()
            );
            JTextField txtCardNumber = new JTextField();
            JTextField txtExpiry = new JTextField();
            JTextField txtCvv = new JTextField();

            JLabel lblCardHolder = new JLabel("Cardholder Name:"); lblCardHolder.setBounds(20, 12, 360, 20); panel.add(lblCardHolder);
            txtCardHolder.setBounds(20, 34, 360, 27); panel.add(txtCardHolder);
            JLabel lblCardNumber = new JLabel("Card Number (Global Standard 16 Digits):"); lblCardNumber.setBounds(20, 68, 360, 20); panel.add(lblCardNumber);
            txtCardNumber.setBounds(20, 90, 360, 27); panel.add(txtCardNumber);
            JLabel lblExpiry = new JLabel("Expiry (MM/YY):"); lblExpiry.setBounds(20, 124, 170, 20); panel.add(lblExpiry);
            JLabel lblCvv = new JLabel("CVV (3 digits):"); lblCvv.setBounds(210, 124, 170, 20); panel.add(lblCvv);
            txtExpiry.setBounds(20, 146, 170, 27); panel.add(txtExpiry);
            txtCvv.setBounds(210, 146, 170, 27); panel.add(txtCvv);

            JButton btnConfirm = new JButton("Verify & Link Card");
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
                if (isCardExpired(exp)) {
                    JOptionPane.showMessageDialog(dialog,
                            "This card is expired. Please enter a valid future expiry date.",
                            "Expired Card", JOptionPane.WARNING_MESSAGE);
                    return;
                }
                if (!cvv.matches("^\\d{3}$")) {
                    JOptionPane.showMessageDialog(dialog,
                            "CVV must be exactly 3 digits.",
                            "Invalid CVV", JOptionPane.WARNING_MESSAGE);
                    return;
                }
                if (hasSavedCard) {
                    boolean holderMatches = savedAccountHolder.isEmpty() || savedAccountHolder.equalsIgnoreCase(holder);
                    boolean numberMatches = savedAccountNumber.equals(digits);
                    boolean expiryMatches = savedAccountExpiry.isEmpty() || savedAccountExpiry.equals(exp);
                    boolean cvvMatches = savedAccountCvv.isEmpty() || savedAccountCvv.equals(cvv);
                    if (!holderMatches || !numberMatches || !expiryMatches || !cvvMatches) {
                        JOptionPane.showMessageDialog(dialog,
                                "Entered card details do not match your verified card saved in Account Settings.",
                                "Card Verification Mismatch", JOptionPane.ERROR_MESSAGE);
                        return;
                    }
                }
                linkedCardMasked = "Card (**** **** **** " + digits.substring(12) + ")";
                btnLinkAccount.setText("Change / Re-verify Card");
                lblLinkedAccount.setText("Linked: " + linkedCardMasked);
                dialog.dispose();
            });

            btnConfirm.setBounds(20, 190, 360, 34); panel.add(btnConfirm);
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
                : "";
        String courier = (String) cmbCourier.getSelectedItem();
        String voucherCode = (appliedVoucher != null) ? appliedVoucher.getCode() : "";

        try {
            String orderId = DatabaseManager.saveCheckoutOrder(
                    userId, checkoutItems, subtotalPhp, shippingPhp, discountPhp, totalPhp,
                    courier, paymentMethod, paymentAccount, voucherCode,
                    txtRecipientName.getText().trim(), txtPhone.getText().trim(), txtAddress.getText().trim()
            );

            if (mainFrame != null) {
                mainFrame.reloadProductCatalog();
                mainFrame.getOrderService().reloadOrdersFromDatabase();
            }

            JOptionPane.showMessageDialog(this,
                    "Order Placed Successfully!\n\n"
                    + "Order ID: " + orderId + "\n"
                    + "Items: " + checkoutItems.size() + "\n"
                    + "Merchandise Subtotal: " + formatMoney(subtotalPhp) + "\n"
                    + "Shipping: " + formatMoney(shippingPhp) + "\n"
                    + "Voucher Discount: -" + formatMoney(discountPhp) + "\n"
                    + "Courier: " + courier + "\n"
                    + "Payment: " + paymentMethod + " (" + paymentAccount + ")\n"
                    + "Order Total: " + formatMoney(totalPhp),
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
        JPanel box = new JPanel(null);
        box.setOpaque(false);
        JLabel lbl = new JLabel(labelText);
        lbl.setFont(new Font("Arial", Font.BOLD, 12));
        lbl.setBounds(0, 0, 400, 20); box.add(lbl);
        comp.setBounds(0, 22, 400, 30); box.add(comp);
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