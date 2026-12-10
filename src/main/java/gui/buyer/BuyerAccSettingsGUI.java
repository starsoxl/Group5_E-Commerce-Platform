package gui.buyer;

import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Window;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.sql.SQLException;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JScrollPane;
import javax.swing.JSeparator;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;

import db.DatabaseManager;
import gui.MainFrame;
import gui.seller.Order;

public class BuyerAccSettingsGUI extends JPanel implements ActionListener {

    private final MainFrame mainFrame;

    private BuyerHeader header;
    private JPanel sideNav, contentPanel;
    private JLabel lblTitle, lblSubtitle;
    private JButton btnLogout, btnSellerPortal, btnCardSeller;
    private JButton btnMenuProfile, btnMenuAddress, btnMenuPayment, btnMenuOrders, btnMenuVouchers, btnMenuSecurity;

    private JPanel pageProfile, pageAddress, pagePayment, pageOrders, pageVouchers, pageSecurity;

    private JPanel profileCard, formCard;
    private JLabel lblNameCard, lblEmailCard, lblBadge, lblSellerHint;
    private JLabel lblFullName, lblUsername, lblEmail, lblPhone, lblGender, lblDob;
    private JTextField txtFullName, txtUsername, txtEmail, txtPhone, txtDob;
    private JComboBox<String> cmbGender;
    private JButton btnSave, btnReset;

    private JPanel addressCard;
    private JLabel lblRecipient, lblContactNum, lblStreet, lblCity;
    private JTextField txtRecipient, txtContactNum, txtStreet, txtCity;
    private JButton btnSaveAddress;

    private JPanel paymentCard;
    private JLabel lblPayMethod, lblPayHolder, lblPayNumber, lblCardExpiry, lblCardCvv, lblCodNote, lblPayStatus;
    private JComboBox<String> cmbPayMethod;
    private JTextField txtPayHolder, txtPayNumber, txtCardExpiry, txtCardCvv;
    private JButton btnSavePayment;

    private JPanel ordersCard;
    private JTextArea txaOrders;
    private JComboBox<String> cmbOrderFilter;
    private JButton btnRefreshOrders;
    private JComboBox<String> cmbActiveOrderToReceive;
    private JButton btnOrderReceived;
    private JComboBox<String> cmbRefundableOrder;
    private JButton btnRequestRefund;
    private JComboBox<String> cmbDeliveredOrder;
    private JComboBox<String> cmbDeliveredItem;
    private JComboBox<String> cmbStarRating;
    private JButton btnSubmitRating;
    private final List<Order> shippedOrdersCache = new ArrayList<>();
    private final List<Order> refundableOrdersCache = new ArrayList<>();
    private final List<Order> deliveredOrdersCache = new ArrayList<>();

    private JPanel vouchersCard;
    private JTextArea txaVouchers;

    private JPanel securityCard;
    private JLabel lblOldPass, lblNewPass, lblConfirmPass;
    private JPasswordField txtOldPass, txtNewPass, txtConfirmPass;
    private JCheckBox chkTwoFactor;
    private JButton btnUpdatePass;

    private String savedFullName = "";
    private String savedUsername = "";
    private String savedEmail = "";
    private String savedPhone = "";
    private String savedAddress = "";
    private String savedRecipient = "";
    private String savedAddressContact = "";
    private String savedStreet = "";
    private String savedCity = "";
    private String savedPaymentMethod = "";
    private String savedPayHolder = "";
    private String savedPayNumber = "";
    private String savedCardExpiry = "";
    private String savedCardCvv = "";
    private String savedGender = "Select gender";
    private String savedDob = "";
    private boolean isVerifiedSeller = false;

    private static final String[] genders = {"Select gender", "Male", "Female", "Prefer not to say"};

    public BuyerAccSettingsGUI() {
        this(null);
    }

    public BuyerAccSettingsGUI(MainFrame mainFrame) {
        this.mainFrame = mainFrame;
        if (mainFrame != null && mainFrame.getCurrentUser() != null) {
            model.Account fresh = DatabaseManager.loadAccountById(mainFrame.getCurrentUser().getUserId());
            model.Account account = fresh != null ? fresh : mainFrame.getCurrentUser();
            savedFullName = account.getFullName();
            savedUsername = account.getUsername();
            savedEmail = account.getEmail();
            savedPhone = account.getPhone();
            savedGender = account.getGender().isEmpty() ? "Select gender" : account.getGender();
            savedDob = account.getDateOfBirth();

            gui.seller.Seller existingSeller = DatabaseManager.loadSellerByUser(account);
            isVerifiedSeller = "SELLER".equalsIgnoreCase(account.getRole()) || existingSeller != null;
            if (existingSeller != null && mainFrame.getCurrentSeller() == null) {
                mainFrame.setCurrentSeller(existingSeller);
            }

            savedAddress = account.getAddress();
            parseAddressFields(savedAddress);
            savedPaymentMethod = account.getDefaultPayment();
            parsePaymentNotes(account.getSavedNotes());
        }

        setPreferredSize(new Dimension(1280, 720));
        setLayout(null);

        Color beige = new Color(224, 215, 192);
        Color gold = new Color(239, 190, 75);
        Color maroon = new Color(102, 34, 34);
        Color activeTabColor = new Color(212, 200, 175);
        Color bgLight = new Color(245, 242, 235);

        setBackground(beige);

        header = new BuyerHeader(mainFrame, true, null, () -> {
            if (this.mainFrame != null) {
                this.mainFrame.showScreen("HOME");
            }
        });
        add(header);

        sideNav = new JPanel();
        sideNav.setLayout(null);
        sideNav.setBounds(0, 80, 260, 640);
        sideNav.setBackground(beige);
        add(sideNav);

        JLabel lblMenuTitle = new JLabel("ACCOUNT SETTINGS");
        lblMenuTitle.setBounds(30, 25, 180, 20);
        lblMenuTitle.setFont(new Font("Arial", Font.BOLD, 11));
        lblMenuTitle.setForeground(Color.GRAY);
        sideNav.add(lblMenuTitle);

        btnMenuProfile = new JButton("  My Profile");
        btnMenuProfile.setBounds(20, 55, 220, 40);
        btnMenuProfile.setFont(new Font("Arial", Font.BOLD, 13));
        btnMenuProfile.setHorizontalAlignment(SwingConstants.LEFT);
        btnMenuProfile.setBackground(activeTabColor);
        btnMenuProfile.setBorderPainted(false);
        btnMenuProfile.setFocusPainted(false);
        sideNav.add(btnMenuProfile);

        btnMenuAddress = new JButton("  Addresses & Shipping");
        btnMenuAddress.setBounds(20, 105, 220, 35);
        btnMenuAddress.setFont(new Font("Arial", Font.PLAIN, 13));
        btnMenuAddress.setHorizontalAlignment(SwingConstants.LEFT);
        btnMenuAddress.setBackground(beige);
        btnMenuAddress.setBorderPainted(false);
        btnMenuAddress.setFocusPainted(false);
        sideNav.add(btnMenuAddress);

        btnMenuPayment = new JButton("  Payment Methods");
        btnMenuPayment.setBounds(20, 145, 220, 35);
        btnMenuPayment.setFont(new Font("Arial", Font.PLAIN, 13));
        btnMenuPayment.setHorizontalAlignment(SwingConstants.LEFT);
        btnMenuPayment.setBackground(beige);
        btnMenuPayment.setBorderPainted(false);
        btnMenuPayment.setFocusPainted(false);
        sideNav.add(btnMenuPayment);

        btnMenuOrders = new JButton("  My Orders");
        btnMenuOrders.setBounds(20, 185, 220, 35);
        btnMenuOrders.setFont(new Font("Arial", Font.PLAIN, 13));
        btnMenuOrders.setHorizontalAlignment(SwingConstants.LEFT);
        btnMenuOrders.setBackground(beige);
        btnMenuOrders.setBorderPainted(false);
        btnMenuOrders.setFocusPainted(false);
        sideNav.add(btnMenuOrders);

        btnMenuVouchers = new JButton("  My Vouchers");
        btnMenuVouchers.setBounds(20, 225, 220, 35);
        btnMenuVouchers.setFont(new Font("Arial", Font.PLAIN, 13));
        btnMenuVouchers.setHorizontalAlignment(SwingConstants.LEFT);
        btnMenuVouchers.setBackground(beige);
        btnMenuVouchers.setBorderPainted(false);
        btnMenuVouchers.setFocusPainted(false);
        sideNav.add(btnMenuVouchers);

        btnMenuSecurity = new JButton("  Privacy & Security");
        btnMenuSecurity.setBounds(20, 265, 220, 35);
        btnMenuSecurity.setFont(new Font("Arial", Font.PLAIN, 13));
        btnMenuSecurity.setHorizontalAlignment(SwingConstants.LEFT);
        btnMenuSecurity.setBackground(beige);
        btnMenuSecurity.setBorderPainted(false);
        btnMenuSecurity.setFocusPainted(false);
        sideNav.add(btnMenuSecurity);

        btnLogout = new JButton("  Log Out");
        btnLogout.setBounds(20, 320, 220, 35);
        btnLogout.setFont(new Font("Arial", Font.BOLD, 13));
        btnLogout.setForeground(new Color(180, 40, 40));
        btnLogout.setHorizontalAlignment(SwingConstants.LEFT);
        btnLogout.setBackground(beige);
        btnLogout.setBorderPainted(false);
        btnLogout.setFocusPainted(false);
        sideNav.add(btnLogout);

        JSeparator navSep = new JSeparator();
        navSep.setBounds(25, 372, 210, 2);
        sideNav.add(navSep);

        JLabel lblSellerSection = new JLabel("SELLER CENTER");
        lblSellerSection.setBounds(30, 386, 180, 20);
        lblSellerSection.setFont(new Font("Arial", Font.BOLD, 11));
        lblSellerSection.setForeground(Color.GRAY);
        sideNav.add(lblSellerSection);

        btnSellerPortal = new JButton("  Become a Seller");
        btnSellerPortal.setBounds(20, 412, 220, 40);
        btnSellerPortal.setFont(new Font("Arial", Font.BOLD, 13));
        btnSellerPortal.setForeground(Color.WHITE);
        btnSellerPortal.setBackground(maroon);
        btnSellerPortal.setHorizontalAlignment(SwingConstants.LEFT);
        btnSellerPortal.setBorderPainted(false);
        btnSellerPortal.setFocusPainted(false);
        btnSellerPortal.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        sideNav.add(btnSellerPortal);

        contentPanel = new JPanel();
        contentPanel.setLayout(null);
        contentPanel.setBounds(260, 80, 1020, 640);
        contentPanel.setBackground(bgLight);
        add(contentPanel);

        lblTitle = new JLabel("My Profile Settings");
        lblTitle.setBounds(50, 25, 350, 30);
        lblTitle.setFont(new Font("Arial", Font.BOLD, 20));
        lblTitle.setForeground(Color.DARK_GRAY);
        contentPanel.add(lblTitle);

        lblSubtitle = new JLabel("Manage your personal information and account preferences.");
        lblSubtitle.setBounds(50, 55, 550, 20);
        lblSubtitle.setFont(new Font("Arial", Font.PLAIN, 12));
        lblSubtitle.setForeground(Color.GRAY);
        contentPanel.add(lblSubtitle);

        pageProfile = new JPanel();
        pageProfile.setLayout(null);
        pageProfile.setBounds(0, 90, 1020, 550);
        pageProfile.setBackground(bgLight);
        contentPanel.add(pageProfile);

        btnReset = new JButton("Reset");
        btnReset.setBounds(680, 0, 115, 40);
        btnReset.setBackground(beige);
        btnReset.setForeground(Color.DARK_GRAY);
        btnReset.setFont(new Font("Arial", Font.BOLD, 13));
        btnReset.setFocusPainted(false);
        pageProfile.add(btnReset);

        btnSave = new JButton("Save Changes");
        btnSave.setBounds(810, 0, 150, 40);
        btnSave.setBackground(gold);
        btnSave.setForeground(Color.DARK_GRAY);
        btnSave.setFont(new Font("Arial", Font.BOLD, 13));
        btnSave.setFocusPainted(false);
        pageProfile.add(btnSave);

        profileCard = new JPanel();
        profileCard.setLayout(null);
        profileCard.setBounds(50, 55, 240, 440);
        profileCard.setBackground(Color.WHITE);
        pageProfile.add(profileCard);

        lblNameCard = new JLabel(savedFullName, SwingConstants.CENTER);
        lblNameCard.setBounds(20, 125, 200, 25);
        lblNameCard.setFont(new Font("Arial", Font.BOLD, 15));
        profileCard.add(lblNameCard);

        lblEmailCard = new JLabel(savedEmail, SwingConstants.CENTER);
        lblEmailCard.setBounds(20, 150, 200, 20);
        lblEmailCard.setFont(new Font("Arial", Font.PLAIN, 11));
        lblEmailCard.setForeground(Color.GRAY);
        profileCard.add(lblEmailCard);

        lblBadge = new JLabel("Verified Buyer", SwingConstants.CENTER);
        lblBadge.setBounds(40, 190, 160, 30);
        lblBadge.setFont(new Font("Arial", Font.BOLD, 11));
        lblBadge.setForeground(new Color(40, 140, 40));
        lblBadge.setOpaque(true);
        lblBadge.setBackground(new Color(220, 245, 220));
        profileCard.add(lblBadge);

        JSeparator cardSep = new JSeparator();
        cardSep.setBounds(25, 245, 190, 2);
        profileCard.add(cardSep);

        lblSellerHint = new JLabel("Want to sell on Shippidie?", SwingConstants.CENTER);
        lblSellerHint.setBounds(20, 262, 200, 20);
        lblSellerHint.setFont(new Font("Arial", Font.PLAIN, 11));
        lblSellerHint.setForeground(Color.GRAY);
        profileCard.add(lblSellerHint);

        btnCardSeller = new JButton("Apply as Seller");
        btnCardSeller.setBounds(35, 290, 170, 36);
        btnCardSeller.setFont(new Font("Arial", Font.BOLD, 12));
        btnCardSeller.setForeground(Color.WHITE);
        btnCardSeller.setBackground(maroon);
        btnCardSeller.setFocusPainted(false);
        btnCardSeller.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        profileCard.add(btnCardSeller);

        if (isVerifiedSeller) {
            activateSellerStatus();
        }

        formCard = new JPanel();
        formCard.setLayout(null);
        formCard.setBounds(310, 55, 650, 440);
        formCard.setBackground(Color.WHITE);
        pageProfile.add(formCard);

        lblFullName = new JLabel("Full Name");
        lblFullName.setBounds(40, 30, 200, 20);
        lblFullName.setFont(new Font("Arial", Font.BOLD, 12));
        formCard.add(lblFullName);

        txtFullName = new JTextField(savedFullName);
        txtFullName.setBounds(40, 55, 260, 35);
        formCard.add(txtFullName);

        lblUsername = new JLabel("Username");
        lblUsername.setBounds(330, 30, 200, 20);
        lblUsername.setFont(new Font("Arial", Font.BOLD, 12));
        formCard.add(lblUsername);

        txtUsername = new JTextField(savedUsername);
        txtUsername.setBounds(330, 55, 260, 35);
        formCard.add(txtUsername);

        lblEmail = new JLabel("Email Address");
        lblEmail.setBounds(40, 120, 200, 20);
        lblEmail.setFont(new Font("Arial", Font.BOLD, 12));
        formCard.add(lblEmail);

        txtEmail = new JTextField(savedEmail);
        txtEmail.setBounds(40, 145, 260, 35);
        formCard.add(txtEmail);

        lblPhone = new JLabel("Phone Number");
        lblPhone.setBounds(330, 120, 200, 20);
        lblPhone.setFont(new Font("Arial", Font.BOLD, 12));
        formCard.add(lblPhone);

        txtPhone = new JTextField(savedPhone);
        txtPhone.setBounds(330, 145, 260, 35);
        formCard.add(txtPhone);

        lblGender = new JLabel("Gender");
        lblGender.setBounds(40, 210, 200, 20);
        lblGender.setFont(new Font("Arial", Font.BOLD, 12));
        formCard.add(lblGender);

        cmbGender = new JComboBox<>(genders);
        cmbGender.setSelectedItem(savedGender);
        cmbGender.setBounds(40, 235, 260, 35);
        cmbGender.setBackground(Color.WHITE);
        formCard.add(cmbGender);

        lblDob = new JLabel("Date of Birth");
        lblDob.setBounds(330, 210, 200, 20);
        lblDob.setFont(new Font("Arial", Font.BOLD, 12));
        formCard.add(lblDob);

        txtDob = new JTextField(savedDob);
        txtDob.setBounds(330, 235, 260, 35);
        formCard.add(txtDob);

        pageAddress = new JPanel();
        pageAddress.setLayout(null);
        pageAddress.setBounds(0, 90, 1020, 550);
        pageAddress.setBackground(bgLight);
        pageAddress.setVisible(false);
        contentPanel.add(pageAddress);

        addressCard = new JPanel();
        addressCard.setLayout(null);
        addressCard.setBounds(50, 20, 910, 460);
        addressCard.setBackground(Color.WHITE);
        pageAddress.add(addressCard);

        lblRecipient = new JLabel("Recipient Name");
        lblRecipient.setBounds(40, 35, 200, 20);
        lblRecipient.setFont(new Font("Arial", Font.BOLD, 12));
        addressCard.add(lblRecipient);

        txtRecipient = new JTextField(savedRecipient);
        txtRecipient.setBounds(40, 60, 380, 35);
        addressCard.add(txtRecipient);

        lblContactNum = new JLabel("Contact Number");
        lblContactNum.setBounds(460, 35, 200, 20);
        lblContactNum.setFont(new Font("Arial", Font.BOLD, 12));
        addressCard.add(lblContactNum);

        txtContactNum = new JTextField(savedAddressContact);
        txtContactNum.setBounds(460, 60, 380, 35);
        addressCard.add(txtContactNum);

        lblStreet = new JLabel("Street / Barangay");
        lblStreet.setBounds(40, 125, 200, 20);
        lblStreet.setFont(new Font("Arial", Font.BOLD, 12));
        addressCard.add(lblStreet);

        txtStreet = new JTextField(savedStreet);
        txtStreet.setBounds(40, 150, 800, 35);
        addressCard.add(txtStreet);

        lblCity = new JLabel("City / Province");
        lblCity.setBounds(40, 215, 200, 20);
        lblCity.setFont(new Font("Arial", Font.BOLD, 12));
        addressCard.add(lblCity);

        txtCity = new JTextField(savedCity);
        txtCity.setBounds(40, 240, 380, 35);
        addressCard.add(txtCity);

        btnSaveAddress = new JButton("Save Address");
        btnSaveAddress.setBounds(40, 315, 160, 40);
        btnSaveAddress.setBackground(gold);
        btnSaveAddress.setForeground(Color.DARK_GRAY);
        btnSaveAddress.setFont(new Font("Arial", Font.BOLD, 13));
        btnSaveAddress.setFocusPainted(false);
        addressCard.add(btnSaveAddress);

        // ==========================================
        // PAYMENT METHODS PAGE
        // ==========================================
        pagePayment = new JPanel();
        pagePayment.setLayout(null);
        pagePayment.setBounds(0, 90, 1020, 550);
        pagePayment.setBackground(bgLight);
        pagePayment.setVisible(false);
        contentPanel.add(pagePayment);

        paymentCard = new JPanel();
        paymentCard.setLayout(null);
        paymentCard.setBounds(50, 20, 910, 460);
        paymentCard.setBackground(Color.WHITE);
        pagePayment.add(paymentCard);

        lblPayMethod = new JLabel("Default Payment Method");
        lblPayMethod.setBounds(40, 35, 250, 20);
        lblPayMethod.setFont(new Font("Arial", Font.BOLD, 12));
        paymentCard.add(lblPayMethod);

        cmbPayMethod = new JComboBox<>(new String[]{"Select payment method", "Cash on Delivery", "GCash", "Credit / Debit Card"});
        if (!savedPaymentMethod.isEmpty()) cmbPayMethod.setSelectedItem(savedPaymentMethod);
        cmbPayMethod.setBounds(40, 60, 380, 35);
        cmbPayMethod.setBackground(Color.WHITE);
        paymentCard.add(cmbPayMethod);

        lblPayStatus = new JLabel();
        lblPayStatus.setBounds(450, 60, 420, 35);
        lblPayStatus.setFont(new Font("Arial", Font.BOLD, 12));
        lblPayStatus.setForeground(new Color(40, 140, 40));
        paymentCard.add(lblPayStatus);

        lblCodNote = new JLabel("No linked account required for Cash on Delivery.");
        lblCodNote.setBounds(40, 115, 420, 25);
        lblCodNote.setFont(new Font("Arial", Font.ITALIC, 12));
        lblCodNote.setForeground(Color.GRAY);
        paymentCard.add(lblCodNote);

        lblPayHolder = new JLabel("Account / Cardholder Name");
        lblPayHolder.setBounds(40, 115, 380, 20);
        lblPayHolder.setFont(new Font("Arial", Font.BOLD, 12));
        paymentCard.add(lblPayHolder);

        txtPayHolder = new JTextField(savedPayHolder.isEmpty() ? savedFullName : savedPayHolder);
        txtPayHolder.setBounds(40, 140, 380, 35);
        paymentCard.add(txtPayHolder);

        lblPayNumber = new JLabel("GCash Mobile Number (11 digits, e.g., 09171234567)");
        lblPayNumber.setBounds(40, 195, 380, 20);
        lblPayNumber.setFont(new Font("Arial", Font.BOLD, 12));
        paymentCard.add(lblPayNumber);

        txtPayNumber = new JTextField(savedPayNumber);
        txtPayNumber.setBounds(40, 220, 380, 35);
        paymentCard.add(txtPayNumber);

        lblCardExpiry = new JLabel("Expiry Date (MM/YY)");
        lblCardExpiry.setBounds(40, 275, 180, 20);
        lblCardExpiry.setFont(new Font("Arial", Font.BOLD, 12));
        paymentCard.add(lblCardExpiry);

        txtCardExpiry = new JTextField(savedCardExpiry);
        txtCardExpiry.setBounds(40, 300, 180, 35);
        paymentCard.add(txtCardExpiry);

        lblCardCvv = new JLabel("CVV (3 digits)");
        lblCardCvv.setBounds(240, 275, 180, 20);
        lblCardCvv.setFont(new Font("Arial", Font.BOLD, 12));
        paymentCard.add(lblCardCvv);

        txtCardCvv = new JPasswordField(savedCardCvv);
        txtCardCvv.setBounds(240, 300, 180, 35);
        paymentCard.add(txtCardCvv);

        btnSavePayment = new JButton("Verify & Save Payment");
        btnSavePayment.setBounds(40, 365, 220, 40);
        btnSavePayment.setBackground(gold);
        btnSavePayment.setForeground(Color.DARK_GRAY);
        btnSavePayment.setFont(new Font("Arial", Font.BOLD, 13));
        btnSavePayment.setFocusPainted(false);
        paymentCard.add(btnSavePayment);

        cmbPayMethod.addActionListener(e -> updatePaymentFormFields());
        updatePaymentFormFields();
        refreshSavedPaymentStatusLabel();

        // ==========================================
        // MY ORDERS, SHIPPED RECEIPT, REFUND & RATING PAGE
        // ==========================================
        pageOrders = new JPanel();
        pageOrders.setLayout(null);
        pageOrders.setBounds(0, 90, 1020, 550);
        pageOrders.setBackground(bgLight);
        pageOrders.setVisible(false);
        contentPanel.add(pageOrders);

        ordersCard = new JPanel();
        ordersCard.setLayout(null);
        ordersCard.setBounds(50, 15, 910, 495);
        ordersCard.setBackground(Color.WHITE);
        pageOrders.add(ordersCard);

        JLabel lblFilterOrders = new JLabel("Show Orders:");
        lblFilterOrders.setFont(new Font("Arial", Font.BOLD, 12));
        lblFilterOrders.setBounds(35, 14, 85, 28);
        ordersCard.add(lblFilterOrders);

        cmbOrderFilter = new JComboBox<>(new String[]{
            "All Orders", "Current / Active", "Delivered / Completed", "Refunds & Cancelled"
        });
        cmbOrderFilter.setBounds(120, 14, 175, 28);
        cmbOrderFilter.setBackground(Color.WHITE);
        cmbOrderFilter.addActionListener(e -> refreshOrders());
        ordersCard.add(cmbOrderFilter);

        JLabel lblConfirmReceive = new JLabel("Shipped Order:");
        lblConfirmReceive.setFont(new Font("Arial", Font.BOLD, 12));
        lblConfirmReceive.setBounds(310, 14, 95, 28);
        ordersCard.add(lblConfirmReceive);

        cmbActiveOrderToReceive = new JComboBox<>();
        cmbActiveOrderToReceive.setBounds(405, 14, 180, 28);
        cmbActiveOrderToReceive.setBackground(Color.WHITE);
        ordersCard.add(cmbActiveOrderToReceive);

        btnOrderReceived = new JButton("Order Received");
        btnOrderReceived.setBounds(592, 14, 135, 28);
        btnOrderReceived.setBackground(gold);
        btnOrderReceived.setForeground(Color.DARK_GRAY);
        btnOrderReceived.setFont(new Font("Arial", Font.BOLD, 12));
        btnOrderReceived.setFocusPainted(false);
        btnOrderReceived.addActionListener(e -> handleOrderReceived());
        ordersCard.add(btnOrderReceived);

        btnRefreshOrders = new JButton("Refresh Status");
        btnRefreshOrders.setBounds(735, 14, 140, 28);
        btnRefreshOrders.setBackground(beige);
        btnRefreshOrders.setForeground(Color.DARK_GRAY);
        btnRefreshOrders.setFont(new Font("Arial", Font.BOLD, 12));
        btnRefreshOrders.setFocusPainted(false);
        btnRefreshOrders.addActionListener(e -> refreshOrders());
        ordersCard.add(btnRefreshOrders);

        txaOrders = new JTextArea();
        txaOrders.setFont(new Font("Arial", Font.PLAIN, 13));
        txaOrders.setEditable(false);
        txaOrders.setLineWrap(true);
        txaOrders.setWrapStyleWord(true);
        txaOrders.setBackground(Color.WHITE);
        txaOrders.setText("No orders yet. Your completed checkouts will appear here.");

        JScrollPane ordersScrollPane = new JScrollPane(txaOrders);
        ordersScrollPane.setBounds(35, 52, 840, 275);
        ordersScrollPane.setBorder(javax.swing.BorderFactory.createLineBorder(new Color(230, 230, 230)));
        ordersScrollPane.getVerticalScrollBar().setUnitIncrement(16);
        ordersCard.add(ordersScrollPane);

        // --- Refund Request Bar ---
        JLabel lblRefundOrder = new JLabel("REQUEST REFUND:");
        lblRefundOrder.setFont(new Font("Arial", Font.BOLD, 12));
        lblRefundOrder.setForeground(new Color(180, 40, 40));
        lblRefundOrder.setBounds(35, 340, 125, 30);
        ordersCard.add(lblRefundOrder);

        cmbRefundableOrder = new JComboBox<>();
        cmbRefundableOrder.setBounds(165, 340, 235, 30);
        cmbRefundableOrder.setBackground(Color.WHITE);
        ordersCard.add(cmbRefundableOrder);

        btnRequestRefund = new JButton("Request Refund");
        btnRequestRefund.setBounds(410, 340, 150, 30);
        btnRequestRefund.setBackground(new Color(180, 40, 40));
        btnRequestRefund.setForeground(Color.WHITE);
        btnRequestRefund.setFont(new Font("Arial", Font.BOLD, 12));
        btnRequestRefund.setFocusPainted(false);
        btnRequestRefund.addActionListener(e -> handleRequestRefund());
        ordersCard.add(btnRequestRefund);

        JSeparator rateSep = new JSeparator();
        rateSep.setBounds(35, 382, 840, 2);
        ordersCard.add(rateSep);

        JLabel lblRateTitle = new JLabel("RATE A DELIVERED ITEM:");
        lblRateTitle.setFont(new Font("Arial", Font.BOLD, 12));
        lblRateTitle.setForeground(maroon);
        lblRateTitle.setBounds(35, 392, 220, 20);
        ordersCard.add(lblRateTitle);

        cmbDeliveredOrder = new JComboBox<>();
        cmbDeliveredOrder.setBounds(35, 418, 175, 32);
        cmbDeliveredOrder.setBackground(Color.WHITE);
        cmbDeliveredOrder.addActionListener(e -> populateDeliveredItemsForSelectedOrder());
        ordersCard.add(cmbDeliveredOrder);

        cmbDeliveredItem = new JComboBox<>();
        cmbDeliveredItem.setBounds(220, 418, 335, 32);
        cmbDeliveredItem.setBackground(Color.WHITE);
        ordersCard.add(cmbDeliveredItem);

        cmbStarRating = new JComboBox<>(new String[]{
            "5 ★ - Excellent",
            "4 ★ - Good",
            "3 ★ - Average",
            "2 ★ - Fair",
            "1 ★ - Poor"
        });
        cmbStarRating.setBounds(565, 418, 155, 32);
        cmbStarRating.setBackground(Color.WHITE);
        ordersCard.add(cmbStarRating);

        btnSubmitRating = new JButton("Submit Rating");
        btnSubmitRating.setBounds(730, 418, 145, 32);
        btnSubmitRating.setBackground(gold);
        btnSubmitRating.setForeground(Color.DARK_GRAY);
        btnSubmitRating.setFont(new Font("Arial", Font.BOLD, 12));
        btnSubmitRating.setFocusPainted(false);
        btnSubmitRating.addActionListener(e -> handleSubmitDeliveredRating());
        ordersCard.add(btnSubmitRating);

        pageVouchers = new JPanel();
        pageVouchers.setLayout(null);
        pageVouchers.setBounds(0, 90, 1020, 550);
        pageVouchers.setBackground(bgLight);
        pageVouchers.setVisible(false);
        contentPanel.add(pageVouchers);

        vouchersCard = new JPanel();
        vouchersCard.setLayout(null);
        vouchersCard.setBounds(50, 20, 910, 460);
        vouchersCard.setBackground(Color.WHITE);
        pageVouchers.add(vouchersCard);

        txaVouchers = new JTextArea();
        txaVouchers.setBounds(40, 35, 830, 380);
        txaVouchers.setFont(new Font("Arial", Font.PLAIN, 14));
        txaVouchers.setEditable(false);
        txaVouchers.setText("No vouchers available yet. Vouchers assigned to your account will appear here.");
        vouchersCard.add(txaVouchers);

        pageSecurity = new JPanel();
        pageSecurity.setLayout(null);
        pageSecurity.setBounds(0, 90, 1020, 550);
        pageSecurity.setBackground(bgLight);
        pageSecurity.setVisible(false);
        contentPanel.add(pageSecurity);

        securityCard = new JPanel();
        securityCard.setLayout(null);
        securityCard.setBounds(50, 20, 910, 460);
        securityCard.setBackground(Color.WHITE);
        pageSecurity.add(securityCard);

        lblOldPass = new JLabel("Current Password");
        lblOldPass.setBounds(40, 35, 200, 20);
        lblOldPass.setFont(new Font("Arial", Font.BOLD, 12));
        securityCard.add(lblOldPass);

        txtOldPass = new JPasswordField();
        txtOldPass.setBounds(40, 60, 380, 35);
        securityCard.add(txtOldPass);

        lblNewPass = new JLabel("New Password");
        lblNewPass.setBounds(40, 115, 200, 20);
        lblNewPass.setFont(new Font("Arial", Font.BOLD, 12));
        securityCard.add(lblNewPass);

        txtNewPass = new JPasswordField();
        txtNewPass.setBounds(40, 140, 380, 35);
        securityCard.add(txtNewPass);

        lblConfirmPass = new JLabel("Confirm New Password");
        lblConfirmPass.setBounds(40, 195, 200, 20);
        lblConfirmPass.setFont(new Font("Arial", Font.BOLD, 12));
        securityCard.add(lblConfirmPass);

        txtConfirmPass = new JPasswordField();
        txtConfirmPass.setBounds(40, 220, 380, 35);
        securityCard.add(txtConfirmPass);

        chkTwoFactor = new JCheckBox("Enable Two-Factor Authentication (SMS OTP)", false);
        chkTwoFactor.setBounds(40, 275, 400, 30);
        chkTwoFactor.setBackground(Color.WHITE);
        securityCard.add(chkTwoFactor);

        btnUpdatePass = new JButton("Update Password");
        btnUpdatePass.setBounds(40, 330, 170, 40);
        btnUpdatePass.setBackground(gold);
        btnUpdatePass.setForeground(Color.DARK_GRAY);
        btnUpdatePass.setFont(new Font("Arial", Font.BOLD, 13));
        btnUpdatePass.setFocusPainted(false);
        securityCard.add(btnUpdatePass);

        btnLogout.addActionListener(this);
        btnSellerPortal.addActionListener(this);
        btnCardSeller.addActionListener(this);
        btnSave.addActionListener(this);
        btnReset.addActionListener(this);
        btnSaveAddress.addActionListener(this);
        btnSavePayment.addActionListener(this);
        btnUpdatePass.addActionListener(this);

        btnMenuProfile.addActionListener(this);
        btnMenuAddress.addActionListener(this);
        btnMenuPayment.addActionListener(this);
        btnMenuOrders.addActionListener(this);
        btnMenuVouchers.addActionListener(this);
        btnMenuSecurity.addActionListener(this);
    }

    private void updatePaymentFormFields() {
        String method = String.valueOf(cmbPayMethod.getSelectedItem());
        boolean isGcash = "GCash".equals(method);
        boolean isCard = "Credit / Debit Card".equals(method);

        lblCodNote.setVisible(!isGcash && !isCard);
        lblPayHolder.setVisible(isGcash || isCard);
        txtPayHolder.setVisible(isGcash || isCard);
        lblPayNumber.setVisible(isGcash || isCard);
        txtPayNumber.setVisible(isGcash || isCard);

        lblCardExpiry.setVisible(isCard);
        txtCardExpiry.setVisible(isCard);
        lblCardCvv.setVisible(isCard);
        txtCardCvv.setVisible(isCard);

        if (isGcash) {
            lblPayHolder.setText("GCash Account Name");
            lblPayNumber.setText("GCash Mobile Number (11 digits, e.g., 09171234567)");
        } else if (isCard) {
            lblPayHolder.setText("Cardholder Name");
            lblPayNumber.setText("Card Number (Global Standard 16 Digits)");
        }
    }

    private void refreshSavedPaymentStatusLabel() {
        if (lblPayStatus == null) return;
        if ("GCash".equalsIgnoreCase(savedPaymentMethod) && savedPayNumber.matches("^09\\d{9}$")) {
            lblPayStatus.setText("Verified & Linked: GCash (" + savedPayNumber.substring(0, 4) + "****" + savedPayNumber.substring(8) + ")");
        } else if ("Credit / Debit Card".equalsIgnoreCase(savedPaymentMethod) && savedPayNumber.matches("^\\d{16}$")) {
            lblPayStatus.setText("Verified & Linked: Card (**** **** **** " + savedPayNumber.substring(12) + ")");
        } else if ("Cash on Delivery".equalsIgnoreCase(savedPaymentMethod)) {
            lblPayStatus.setText("Active Default: Cash on Delivery");
        } else {
            lblPayStatus.setText("");
        }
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

    private boolean verifyBuyerIdentityForPayment(String method) {
        if (mainFrame == null || mainFrame.getCurrentUser() == null) return false;

        JPasswordField pfPassword = new JPasswordField();
        Object[] prompt = {
            "Security Verification Required to Link " + method + ".\nEnter your Shippidie account password:",
            pfPassword
        };
        int res = JOptionPane.showConfirmDialog(
                this, prompt, "Verify Account Ownership",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE
        );
        if (res != JOptionPane.OK_OPTION) {
            return false;
        }

        String enteredPassword = new String(pfPassword.getPassword());
        if (enteredPassword.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Password is required to verify and save a payment method.",
                    "Verification Failed", JOptionPane.WARNING_MESSAGE);
            return false;
        }

        model.Account verified;
        try {
            verified = DatabaseManager.authenticateUser(
                    mainFrame.getCurrentUser().getUsername(), enteredPassword
            );
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Database verification error: " + ex.getMessage(),
                    "Verification Failed", JOptionPane.ERROR_MESSAGE);
            return false;
        }
        if (verified == null) {
            JOptionPane.showMessageDialog(this, "Incorrect account password. Payment method was not saved.",
                    "Verification Failed", JOptionPane.ERROR_MESSAGE);
            return false;
        }

        if (chkTwoFactor != null && chkTwoFactor.isSelected()) {
            String otp = String.format("%06d", new Random().nextInt(1_000_000));
            String inputOtp = JOptionPane.showInputDialog(
                    this,
                    "Two-Factor Authentication is enabled.\nEnter the 6-digit verification code sent to "
                            + (savedPhone.isEmpty() ? "your phone" : savedPhone) + ":\n(Demo OTP: " + otp + ")",
                    "2FA Payment Verification",
                    JOptionPane.INFORMATION_MESSAGE
            );
            if (inputOtp == null || !otp.equals(inputOtp.trim())) {
                JOptionPane.showMessageDialog(this, "Invalid or cancelled OTP code. Payment method was not saved.",
                        "2FA Verification Failed", JOptionPane.ERROR_MESSAGE);
                return false;
            }
        }
        return true;
    }

    private void parsePaymentNotes(String notes) {
        savedPayHolder = "";
        savedPayNumber = "";
        savedCardExpiry = "";
        savedCardCvv = "";
        if (notes == null || notes.trim().isEmpty()) return;

        for (String line : notes.split("\\R")) {
            String trimmed = line.trim();
            if (trimmed.toUpperCase().startsWith("PAYMENT:")) {
                String payload = trimmed.substring("PAYMENT:".length());
                String[] parts = payload.split("\\|", -1);
                if (parts.length >= 1) savedPayHolder = parts[0].trim();
                if (parts.length >= 2) savedPayNumber = parts[1].trim();
                if (parts.length >= 3) savedCardExpiry = parts[2].trim();
                if (parts.length >= 4) savedCardCvv = parts[3].trim();
                return;
            }
        }
        for (String line : notes.split("\\R")) {
            String trimmed = line.trim();
            if (!trimmed.toUpperCase().startsWith("COURIER:") && !trimmed.isEmpty()) {
                savedPayNumber = trimmed;
                break;
            }
        }
    }

    private String mergePaymentIntoNotes(String existingNotes, String paymentPayload) {
        StringBuilder sb = new StringBuilder();
        if (existingNotes != null && !existingNotes.trim().isEmpty()) {
            for (String line : existingNotes.split("\\R")) {
                String upper = line.trim().toUpperCase();
                if (upper.startsWith("COURIER:")) {
                    if (sb.length() > 0) sb.append("\n");
                    sb.append(line.trim());
                }
            }
        }
        if (paymentPayload != null && !paymentPayload.isEmpty()) {
            if (sb.length() > 0) sb.append("\n");
            sb.append("PAYMENT:").append(paymentPayload);
        }
        return sb.toString();
    }

    private void parseAddressFields(String rawAddress) {
        if (rawAddress == null || rawAddress.trim().isEmpty()) {
            savedRecipient = savedFullName;
            savedAddressContact = savedPhone;
            savedStreet = "";
            savedCity = "";
            return;
        }
        String[] addressParts = rawAddress.split(java.util.regex.Pattern.quote(" | "), -1);
        if (addressParts.length == 4) {
            savedRecipient = addressParts[0];
            savedAddressContact = addressParts[1];
            savedStreet = addressParts[2];
            savedCity = addressParts[3];
        } else {
            savedRecipient = savedFullName;
            savedAddressContact = savedPhone;
            savedStreet = rawAddress;
            savedCity = "";
        }
    }

    private void handleSellerAccess() {
        if (isVerifiedSeller) {
            if (mainFrame != null) {
                if (mainFrame.getCurrentSeller() == null && mainFrame.getCurrentUser() != null) {
                    gui.seller.Seller s = DatabaseManager.loadSellerByUser(mainFrame.getCurrentUser());
                    if (s != null) {
                        mainFrame.setCurrentSeller(s);
                    }
                }
                mainFrame.showScreen("SELLER_CENTER");
            }
            return;
        }

        Window parentWindow = SwingUtilities.getWindowAncestor(this);
        SellerVerificationDialog dialog = new SellerVerificationDialog(
                parentWindow,
                savedFullName,
                savedEmail,
                savedPhone,
                "",
                chkTwoFactor.isSelected(),
                this::activateSellerStatus,
                () -> {
                    activateSellerStatus();
                    if (mainFrame != null) {
                        mainFrame.showScreen("SELLER_CENTER");
                    }
                }
        );
        dialog.setVisible(true);
    }

    private void activateSellerStatus() {
        isVerifiedSeller = true;
        lblBadge.setText("Verified Buyer & Seller");
        lblBadge.setForeground(new Color(102, 34, 34));
        lblBadge.setBackground(new Color(247, 232, 190));

        lblSellerHint.setText("Seller privileges active");
        btnCardSeller.setText("Open Seller Center");
        btnSellerPortal.setText("  Open Seller Center");
    }

    private void refreshVouchers() {
        txaVouchers.setText("");
        java.util.List<model.Voucher> activeVouchers = db.DatabaseManager.loadActiveVouchers();
        if (activeVouchers.isEmpty()) {
            txaVouchers.setText("No vouchers available yet. Admin-created active vouchers will appear here.");
            return;
        }
        StringBuilder voucherText = new StringBuilder();
        for (model.Voucher voucher : activeVouchers) {
            voucherText.append(voucher.getCode()).append("\n")
                    .append(voucher.getDescription()).append("\n")
                    .append(voucher.toString()).append("\n\n");
        }
        txaVouchers.setText(voucherText.toString());
    }

    private boolean isOrderShipped(Order order) {
        if (order == null || order.getStatus() == null) return false;
        String st = order.getStatus().trim().toUpperCase();
        return "SHIPPED".equals(st) || "OUT FOR DELIVERY".equals(st) || "IN TRANSIT".equals(st);
    }

    private void handleOrderReceived() {
        int idx = cmbActiveOrderToReceive.getSelectedIndex();
        if (idx < 0 || idx >= shippedOrdersCache.size()) {
            JOptionPane.showMessageDialog(this,
                    "Only orders with status SHIPPED can be marked as received.",
                    "Order Not Shipped Yet", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        Order target = shippedOrdersCache.get(idx);
        if (!isOrderShipped(target)) {
            JOptionPane.showMessageDialog(this,
                    "Order " + target.getOrderId() + " is currently " + target.getStatus()
                            + ". Wait for the seller to ship it before marking as received.",
                    "Cannot Receive Pending Order", JOptionPane.WARNING_MESSAGE);
            return;
        }

        int confirm = JOptionPane.showConfirmDialog(this,
                "Confirm that you have received shipped Order " + target.getOrderId()
                        + "?\nThis will mark the order as DELIVERED so you can rate the items.",
                "Confirm Order Received", JOptionPane.YES_NO_OPTION);
        if (confirm != JOptionPane.YES_OPTION) return;

        try {
            DatabaseManager.updateOrderStatus(target.getOrderId(), "DELIVERED");
            if (mainFrame != null) {
                mainFrame.getOrderService().reloadOrdersFromDatabase();
            }
            refreshOrders();
            JOptionPane.showMessageDialog(this,
                    "Order " + target.getOrderId() + " is now marked as DELIVERED! You can rate your items below.");
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Unable to Update Order", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void handleRequestRefund() {
        if (mainFrame == null || mainFrame.getCurrentUser() == null) {
            JOptionPane.showMessageDialog(this, "Please log in to request a refund.");
            return;
        }
        int idx = cmbRefundableOrder.getSelectedIndex();
        if (idx < 0 || idx >= refundableOrdersCache.size()) {
            JOptionPane.showMessageDialog(this, "No eligible orders available for a refund request.",
                    "Request Refund", JOptionPane.INFORMATION_MESSAGE);
            return;
        }

        Order target = refundableOrdersCache.get(idx);
        String[] reasons = {
            "Item arrived damaged or defective",
            "Wrong item or variation received",
            "Item not received / lost in transit",
            "Changed mind before delivery",
            "Other"
        };
        Object selectedReason = JOptionPane.showInputDialog(
                this,
                "Select a reason to request a refund for Order " + target.getOrderId()
                        + " (Total: PHP " + String.format("%.2f", target.getTotalPrice()) + "):",
                "Request Order Refund",
                JOptionPane.QUESTION_MESSAGE,
                null,
                reasons,
                reasons[0]
        );
        if (selectedReason == null) return;

        String reasonText = selectedReason.toString();
        if ("Other".equals(reasonText)) {
            String custom = JOptionPane.showInputDialog(this, "Enter your refund reason:");
            if (custom == null || custom.trim().isEmpty()) return;
            reasonText = custom.trim();
        }

        try {
            DatabaseManager.requestOrderRefund(
                    target.getOrderId(),
                    mainFrame.getCurrentUser().getUserId(),
                    reasonText
            );
            if (mainFrame != null) {
                mainFrame.getOrderService().reloadOrdersFromDatabase();
            }
            refreshOrders();
            JOptionPane.showMessageDialog(this,
                    "Refund request submitted for Order " + target.getOrderId()
                            + ".\nStatus is now REFUND_REQUESTED pending Seller/Admin approval.");
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Unable to Request Refund", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void populateDeliveredItemsForSelectedOrder() {
        cmbDeliveredItem.removeAllItems();
        int idx = cmbDeliveredOrder.getSelectedIndex();
        if (idx < 0 || idx >= deliveredOrdersCache.size()) {
            cmbDeliveredItem.addItem("No delivered orders available");
            btnSubmitRating.setEnabled(false);
            return;
        }
        Order order = deliveredOrdersCache.get(idx);
        String userId = mainFrame != null && mainFrame.getCurrentUser() != null
                ? mainFrame.getCurrentUser().getUserId() : "";
        for (Order.OrderItem item : order.getProductList()) {
            boolean alreadyRated = DatabaseManager.hasBuyerRatedProduct(userId, order.getOrderId(), item.getProductId());
            String label = item.getProductId() + " | " + item.getProductName() + (alreadyRated ? " (Rated)" : "");
            cmbDeliveredItem.addItem(label);
        }
        btnSubmitRating.setEnabled(cmbDeliveredItem.getItemCount() > 0);
    }

    private void handleSubmitDeliveredRating() {
        if (mainFrame == null || mainFrame.getCurrentUser() == null) {
            JOptionPane.showMessageDialog(this, "Please log in to submit a product rating.");
            return;
        }
        int orderIdx = cmbDeliveredOrder.getSelectedIndex();
        int itemIdx = cmbDeliveredItem.getSelectedIndex();
        if (orderIdx < 0 || orderIdx >= deliveredOrdersCache.size() || itemIdx < 0) {
            JOptionPane.showMessageDialog(this, "Only items from Delivered orders can be rated.",
                    "No Delivered Item Selected", JOptionPane.WARNING_MESSAGE);
            return;
        }

        Order order = deliveredOrdersCache.get(orderIdx);
        Order.OrderItem item = order.getProductList().get(itemIdx);
        String starRaw = String.valueOf(cmbStarRating.getSelectedItem());
        int stars = Character.getNumericValue(starRaw.charAt(0));

        try {
            DatabaseManager.submitProductRating(
                    mainFrame.getCurrentUser().getUserId(),
                    order.getOrderId(),
                    item.getProductId(),
                    stars
            );
            mainFrame.reloadProductCatalog();
            refreshOrders();
            JOptionPane.showMessageDialog(this,
                    "Thank you! You rated " + item.getProductName() + " " + stars + " star(s).");
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Unable to Submit Rating", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void refreshOrders() {
        txaOrders.setText("");
        shippedOrdersCache.clear();
        refundableOrdersCache.clear();
        deliveredOrdersCache.clear();
        cmbActiveOrderToReceive.removeAllItems();
        cmbRefundableOrder.removeAllItems();
        cmbDeliveredOrder.removeAllItems();

        if (mainFrame == null || mainFrame.getCurrentUser() == null) {
            txaOrders.setText("Please log in to view your orders.");
            cmbActiveOrderToReceive.addItem("No shipped orders");
            btnOrderReceived.setEnabled(false);
            cmbRefundableOrder.addItem("No eligible orders");
            btnRequestRefund.setEnabled(false);
            populateDeliveredItemsForSelectedOrder();
            return;
        }

        mainFrame.getOrderService().reloadOrdersFromDatabase();
        String currentUserId = mainFrame.getCurrentUser().getUserId();
        List<Order> userOrders = DatabaseManager.loadOrdersByUser(currentUserId);

        if (userOrders.isEmpty()) {
            txaOrders.setText("No orders yet. Your completed checkouts will appear here.");
            cmbActiveOrderToReceive.addItem("No shipped orders");
            btnOrderReceived.setEnabled(false);
            cmbRefundableOrder.addItem("No eligible orders");
            btnRequestRefund.setEnabled(false);
            populateDeliveredItemsForSelectedOrder();
            return;
        }

        for (Order order : userOrders) {
            String st = order.getStatus() == null ? "" : order.getStatus().trim().toUpperCase();
            boolean isRefundOrCancelled = "CANCELLED".equals(st) || "REFUNDED".equals(st) || st.startsWith("REFUND_REQUESTED");

            if (order.isDelivered()) {
                deliveredOrdersCache.add(order);
                cmbDeliveredOrder.addItem(order.getOrderId() + " (" + order.getStatus() + ")");
            } else if (isOrderShipped(order)) {
                shippedOrdersCache.add(order);
                cmbActiveOrderToReceive.addItem(order.getOrderId() + " (" + order.getStatus() + ")");
            }

            if (!isRefundOrCancelled) {
                refundableOrdersCache.add(order);
                cmbRefundableOrder.addItem(order.getOrderId() + " - " + order.getStatus());
            }
        }

        if (shippedOrdersCache.isEmpty()) {
            cmbActiveOrderToReceive.addItem("No shipped orders");
            btnOrderReceived.setEnabled(false);
        } else {
            btnOrderReceived.setEnabled(true);
        }

        if (refundableOrdersCache.isEmpty()) {
            cmbRefundableOrder.addItem("No eligible orders");
            btnRequestRefund.setEnabled(false);
        } else {
            btnRequestRefund.setEnabled(true);
        }

        populateDeliveredItemsForSelectedOrder();

        String filterMode = cmbOrderFilter != null
                ? String.valueOf(cmbOrderFilter.getSelectedItem()) : "All Orders";

        StringBuilder orderText = new StringBuilder();
        java.text.SimpleDateFormat dateFormat =
                new java.text.SimpleDateFormat("MMM dd, yyyy hh:mm a");

        int shownCount = 0;
        for (Order order : userOrders) {
            String st = order.getStatus() == null ? "" : order.getStatus().trim().toUpperCase();
            boolean delivered = order.isDelivered();
            boolean refundOrCancelled = "CANCELLED".equals(st) || "REFUNDED".equals(st) || st.startsWith("REFUND_REQUESTED");

            if ("Current / Active".equals(filterMode) && (delivered || refundOrCancelled)) continue;
            if ("Delivered / Completed".equals(filterMode) && !delivered) continue;
            if ("Refunds & Cancelled".equals(filterMode) && !refundOrCancelled) continue;

            shownCount++;
            String badge;
            if ("REFUNDED".equals(st)) {
                badge = "[REFUNDED]";
            } else if (st.startsWith("REFUND_REQUESTED")) {
                badge = "[REFUND PENDING APPROVAL]";
            } else if ("CANCELLED".equals(st)) {
                badge = "[CANCELLED]";
            } else if (delivered) {
                badge = "[DELIVERED - ELIGIBLE FOR RATING]";
            } else if (isOrderShipped(order)) {
                badge = "[SHIPPED - READY TO RECEIVE]";
            } else {
                badge = "[PENDING SELLER SHIPMENT]";
            }

            orderText.append("ORDER ID: ").append(order.getOrderId()).append("   ").append(badge).append("\n")
                    .append("Status: ").append(order.getStatus()).append("\n")
                    .append("Date: ").append(dateFormat.format(order.getCreatedAt())).append("\n")
                    .append("Items:\n");

            String itemsSummary = order.getItemsSummary();
            orderText.append(itemsSummary.isEmpty() ? "  No item details available.\n" : itemsSummary);

            orderText.append("Merchandise Subtotal: PHP ")
                    .append(String.format("%.2f", order.getMerchandiseSubtotal())).append("\n")
                    .append("Shipping Fee: PHP ")
                    .append(String.format("%.2f", order.getShippingFee())).append("\n")
                    .append("Voucher Discount: -PHP ")
                    .append(String.format("%.2f", order.getVoucherDiscount())).append("\n");

            if (!order.getCourier().isEmpty())
                orderText.append("Courier: ").append(order.getCourier()).append("\n");
            if (!order.getPaymentMethod().isEmpty()) {
                orderText.append("Payment Method: ").append(order.getPaymentMethod());
                if (!order.getPaymentAccountMasked().isEmpty())
                    orderText.append(" (").append(order.getPaymentAccountMasked()).append(")");
                orderText.append("\n");
            }
            if (!order.getRecipientName().isEmpty())
                orderText.append("Recipient: ").append(order.getRecipientName()).append("\n");
            if (!order.getContactNumber().isEmpty())
                orderText.append("Contact: ").append(order.getContactNumber()).append("\n");
            if (!order.getDeliveryAddress().isEmpty())
                orderText.append("Delivery Address: ").append(order.getDeliveryAddress()).append("\n");
            if (!order.getVoucherCode().isEmpty())
                orderText.append("Voucher: ").append(order.getVoucherCode()).append("\n");

            orderText.append("ORDER TOTAL: PHP ")
                    .append(String.format("%.2f", order.getTotalPrice()))
                    .append("\n")
                    .append("------------------------------------------------------------\n\n");
        }

        if (shownCount == 0) {
            txaOrders.setText("No orders match the selected filter (" + filterMode + ").");
        } else {
            txaOrders.setText(orderText.toString());
        }
        txaOrders.setCaretPosition(0);
    }

    private void switchPage(JButton activeBtn, JPanel activePage, String title, String subtitle) {
        Color beige = new Color(224, 215, 192);
        Color activeTabColor = new Color(212, 200, 175);

        JButton[] menuButtons = {
            btnMenuProfile, btnMenuAddress, btnMenuPayment,
            btnMenuOrders, btnMenuVouchers, btnMenuSecurity
        };

        for (JButton btn : menuButtons) {
            btn.setBackground(beige);
            btn.setFont(new Font("Arial", Font.PLAIN, 13));
        }

        activeBtn.setBackground(activeTabColor);
        activeBtn.setFont(new Font("Arial", Font.BOLD, 13));

        pageProfile.setVisible(false);
        pageAddress.setVisible(false);
        pagePayment.setVisible(false);
        pageOrders.setVisible(false);
        pageVouchers.setVisible(false);
        pageSecurity.setVisible(false);

        activePage.setVisible(true);
        lblTitle.setText(title);
        lblSubtitle.setText(subtitle);
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        if (e.getSource() == btnLogout) {
            if (mainFrame != null) {
                mainFrame.logout();
            }
        }
        else if (e.getSource() == btnSellerPortal || e.getSource() == btnCardSeller) {
            handleSellerAccess();
        }
        else if (e.getSource() == btnMenuProfile) {
            switchPage(btnMenuProfile, pageProfile, "My Profile Settings", "Manage your personal information and account preferences.");
        }
        else if (e.getSource() == btnMenuAddress) {
            txtRecipient.setText(savedRecipient);
            txtContactNum.setText(savedAddressContact);
            txtStreet.setText(savedStreet);
            txtCity.setText(savedCity);
            switchPage(btnMenuAddress, pageAddress, "Addresses & Shipping", "Manage your default delivery and shipping addresses.");
        }
        else if (e.getSource() == btnMenuPayment) {
            if (mainFrame != null && mainFrame.getCurrentUser() != null) {
                model.Account fresh = DatabaseManager.loadAccountById(mainFrame.getCurrentUser().getUserId());
                if (fresh != null) {
                    savedPaymentMethod = fresh.getDefaultPayment();
                    parsePaymentNotes(fresh.getSavedNotes());
                }
            }
            if (!savedPaymentMethod.isEmpty()) cmbPayMethod.setSelectedItem(savedPaymentMethod);
            txtPayHolder.setText(savedPayHolder.isEmpty() ? savedFullName : savedPayHolder);
            txtPayNumber.setText(savedPayNumber);
            txtCardExpiry.setText(savedCardExpiry);
            txtCardCvv.setText(savedCardCvv);
            updatePaymentFormFields();
            refreshSavedPaymentStatusLabel();
            switchPage(btnMenuPayment, pagePayment, "Payment Methods", "Select your preferred payment option and linked accounts.");
        }
        else if (e.getSource() == btnMenuOrders) {
            refreshOrders();
            switchPage(btnMenuOrders, pageOrders, "My Orders", "Confirm shipped deliveries, request refunds, and rate delivered items.");
        }
        else if (e.getSource() == btnMenuVouchers) {
            refreshVouchers();
            switchPage(btnMenuVouchers, pageVouchers, "My Vouchers", "View vouchers created and made available by the Admin.");
        }
        else if (e.getSource() == btnMenuSecurity) {
            switchPage(btnMenuSecurity, pageSecurity, "Privacy & Security", "Update your password and account security settings.");
        }
        else if (e.getSource() == btnSave) {
            String fullName = txtFullName.getText().trim();
            String username = txtUsername.getText().trim();
            String email = txtEmail.getText().trim();
            String phone = txtPhone.getText().replaceAll("[\\s-]", "");
            String dob = txtDob.getText().trim();
            String gender = (String) cmbGender.getSelectedItem();

            if (fullName.isEmpty() || username.isEmpty() || email.isEmpty() || phone.isEmpty() || dob.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Please fill out all required fields!", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }
            if (!username.matches("^[A-Za-z0-9._-]{3,30}$")) {
                JOptionPane.showMessageDialog(this, "Username must be 3-30 characters (letters, numbers, '.', '_', '-').", "Invalid Username", JOptionPane.WARNING_MESSAGE);
                return;
            }
            if (!email.matches("^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$")) {
                JOptionPane.showMessageDialog(this, "Please enter a valid email address.", "Invalid Email", JOptionPane.WARNING_MESSAGE);
                return;
            }
            if (!phone.matches("^09\\d{9}$")) {
                JOptionPane.showMessageDialog(this, "Phone number must be 11 digits starting with 09 (e.g., 09171234567).", "Invalid Phone Number", JOptionPane.WARNING_MESSAGE);
                return;
            }
            if (!dob.matches("^(\\d{4}-\\d{2}-\\d{2}|\\d{2}/\\d{2}/\\d{4})$")) {
                JOptionPane.showMessageDialog(this, "Date of Birth must use YYYY-MM-DD or MM/DD/YYYY format.", "Invalid Date of Birth", JOptionPane.WARNING_MESSAGE);
                return;
            }
            if (mainFrame == null || mainFrame.getCurrentUser() == null) {
                JOptionPane.showMessageDialog(this, "Please log in before saving profile changes.", "No Active Account", JOptionPane.WARNING_MESSAGE);
                return;
            }
            String cleanGender = "Select gender".equals(gender) ? "" : gender;
            try {
                DatabaseManager.updateBuyerProfile(mainFrame.getCurrentUser().getUserId(),
                        fullName, username, email, phone, cleanGender, dob);
                savedFullName = fullName;
                savedUsername = username;
                savedEmail = email;
                savedPhone = phone;
                savedGender = gender;
                savedDob = dob;

                mainFrame.getCurrentUser().setFullName(fullName);
                mainFrame.getCurrentUser().setUsername(username);
                mainFrame.getCurrentUser().setEmail(email);
                mainFrame.getCurrentUser().setPhone(phone);
                mainFrame.getCurrentUser().setGender(cleanGender);
                mainFrame.getCurrentUser().setDateOfBirth(dob);

                lblNameCard.setText(fullName);
                lblEmailCard.setText(email);
                JOptionPane.showMessageDialog(this, "Profile changes successfully saved!");
            } catch (SQLException ex) {
                JOptionPane.showMessageDialog(this, ex.getMessage(), "Profile Error", JOptionPane.ERROR_MESSAGE);
            }
        }
        else if (e.getSource() == btnReset) {
            txtFullName.setText(savedFullName);
            txtUsername.setText(savedUsername);
            txtEmail.setText(savedEmail);
            txtPhone.setText(savedPhone);
            cmbGender.setSelectedItem(savedGender);
            txtDob.setText(savedDob);
        }
        else if (e.getSource() == btnSaveAddress) {
            String recipient = txtRecipient.getText().trim();
            String contact = txtContactNum.getText().replaceAll("[\\s-]", "");
            String street = txtStreet.getText().trim();
            String city = txtCity.getText().trim();
            if (recipient.isEmpty() || contact.isEmpty() || street.isEmpty() || city.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Please complete all address fields.", "Missing Address Details", JOptionPane.WARNING_MESSAGE);
                return;
            }
            if (!contact.matches("^09\\d{9}$")) {
                JOptionPane.showMessageDialog(this, "Contact number must be 11 digits starting with 09 (e.g., 09171234567).", "Invalid Contact Number", JOptionPane.WARNING_MESSAGE);
                return;
            }
            if (mainFrame == null || mainFrame.getCurrentUser() == null) {
                JOptionPane.showMessageDialog(this, "Please log in before saving an address.", "No Active Account", JOptionPane.WARNING_MESSAGE);
                return;
            }
            savedRecipient = recipient;
            savedAddressContact = contact;
            savedStreet = street;
            savedCity = city;
            savedAddress = recipient + " | " + contact + " | " + street + " | " + city;
            mainFrame.getCurrentUser().setAddress(savedAddress);
            try {
                DatabaseManager.updateBuyerAccountSettings(mainFrame.getCurrentUser().getUserId(),
                        mainFrame.getCurrentUser().getFullName(), mainFrame.getCurrentUser().getPhone(), savedAddress,
                        mainFrame.getCurrentUser().getDefaultPayment(), mainFrame.getCurrentUser().getSavedNotes());
                JOptionPane.showMessageDialog(this, "Shipping address successfully saved.");
            } catch (SQLException ex) {
                JOptionPane.showMessageDialog(this, ex.getMessage(), "Address Error", JOptionPane.ERROR_MESSAGE);
            }
        }
        else if (e.getSource() == btnSavePayment) {
            String method = String.valueOf(cmbPayMethod.getSelectedItem());
            if ("Select payment method".equals(method)) {
                JOptionPane.showMessageDialog(this, "Please select a payment method.", "Missing Payment Method", JOptionPane.WARNING_MESSAGE);
                return;
            }
            if (mainFrame == null || mainFrame.getCurrentUser() == null) {
                JOptionPane.showMessageDialog(this, "Please log in before saving a payment method.", "No Active Account", JOptionPane.WARNING_MESSAGE);
                return;
            }

            String holder = txtPayHolder.getText().trim();
            String number = txtPayNumber.getText().replaceAll("[\\s-]", "");
            String expiry = txtCardExpiry.getText().trim();
            String cvv = txtCardCvv.getText().trim();
            String paymentPayload = "";

            if ("GCash".equals(method)) {
                if (holder.isEmpty()) {
                    JOptionPane.showMessageDialog(this, "Please enter the GCash account name.", "Validation", JOptionPane.WARNING_MESSAGE);
                    return;
                }
                if (!number.matches("^09\\d{9}$")) {
                    JOptionPane.showMessageDialog(this,
                            "GCash number must follow the standard 11-digit format starting with 09 (e.g., 09171234567).",
                            "Invalid Length", JOptionPane.WARNING_MESSAGE);
                    return;
                }
                if (!verifyBuyerIdentityForPayment("GCash")) {
                    return;
                }
                paymentPayload = holder + "|" + number + "||";
            } else if ("Credit / Debit Card".equals(method)) {
                if (holder.isEmpty()) {
                    JOptionPane.showMessageDialog(this, "Please enter the cardholder name.", "Validation", JOptionPane.WARNING_MESSAGE);
                    return;
                }
                if (!number.matches("^\\d{16}$")) {
                    JOptionPane.showMessageDialog(this,
                            "Card number must be exactly 16 digits (global ISO card standard).",
                            "Invalid Card Length", JOptionPane.WARNING_MESSAGE);
                    return;
                }
                if (!expiry.matches("^(0[1-9]|1[0-2])/\\d{2}$")) {
                    JOptionPane.showMessageDialog(this,
                            "Expiry date must be 5 characters in MM/YY format (e.g., 08/28).",
                            "Invalid Expiry", JOptionPane.WARNING_MESSAGE);
                    return;
                }
                if (isCardExpired(expiry)) {
                    JOptionPane.showMessageDialog(this,
                            "This card is expired. Please enter a valid future expiry date.",
                            "Expired Card", JOptionPane.WARNING_MESSAGE);
                    return;
                }
                if (!cvv.matches("^\\d{3}$")) {
                    JOptionPane.showMessageDialog(this,
                            "CVV must be exactly 3 digits.",
                            "Invalid CVV", JOptionPane.WARNING_MESSAGE);
                    return;
                }
                if (!verifyBuyerIdentityForPayment("Credit / Debit Card")) {
                    return;
                }
                paymentPayload = holder + "|" + number + "|" + expiry + "|" + cvv;
            } else {
                holder = "";
                number = "";
                expiry = "";
                cvv = "";
            }

            String mergedNotes = mergePaymentIntoNotes(mainFrame.getCurrentUser().getSavedNotes(), paymentPayload);
            savedPaymentMethod = method;
            savedPayHolder = holder;
            savedPayNumber = number;
            savedCardExpiry = expiry;
            savedCardCvv = cvv;

            mainFrame.getCurrentUser().setDefaultPayment(method);
            mainFrame.getCurrentUser().setSavedNotes(mergedNotes);
            try {
                DatabaseManager.updateBuyerAccountSettings(mainFrame.getCurrentUser().getUserId(),
                        mainFrame.getCurrentUser().getFullName(), mainFrame.getCurrentUser().getPhone(),
                        mainFrame.getCurrentUser().getAddress(), method, mergedNotes);
                refreshSavedPaymentStatusLabel();
                JOptionPane.showMessageDialog(this, "Payment method verified and saved: " + method);
            } catch (SQLException ex) {
                JOptionPane.showMessageDialog(this, ex.getMessage(), "Payment Error", JOptionPane.ERROR_MESSAGE);
            }
        }
        else if (e.getSource() == btnUpdatePass) {
            String oldPass = new String(txtOldPass.getPassword());
            String newPass = new String(txtNewPass.getPassword());
            String confirmPass = new String(txtConfirmPass.getPassword());

            if (oldPass.isEmpty() || newPass.isEmpty() || confirmPass.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Please fill out all password fields!", "Error", JOptionPane.ERROR_MESSAGE);
            } else if (!newPass.equals(confirmPass)) {
                JOptionPane.showMessageDialog(this, "New password and confirm password do not match!", "Error", JOptionPane.ERROR_MESSAGE);
            } else if (mainFrame == null || mainFrame.getCurrentUser() == null
                    || !DatabaseManager.updateUserPassword(mainFrame.getCurrentUser().getUserId(), oldPass, newPass)) {
                JOptionPane.showMessageDialog(this, "Current password is incorrect!", "Error", JOptionPane.ERROR_MESSAGE);
            } else {
                txtOldPass.setText("");
                txtNewPass.setText("");
                txtConfirmPass.setText("");
                JOptionPane.showMessageDialog(this, "Password successfully updated!");
            }
        }
    }
}