package gui.buyer;

import java.awt.*;
import java.awt.geom.Ellipse2D;
import java.util.Random;
import javax.swing.*;

public class SellerVerificationDialog extends JDialog {

    private static final Color GOLD = new Color(208, 175, 102);
    private static final Color BTN_GOLD = new Color(239, 190, 75);
    private static final Color MAROON = new Color(102, 34, 34);
    private static final Color BEIGE = new Color(224, 215, 192);
    private static final Color BG_LIGHT = new Color(245, 242, 235);

    private final String buyerName;
    private final String buyerEmail;
    private final String buyerPhone;
    private final String expectedPassword;
    private final boolean twoFactorEnabled;
    private final Runnable onVerifiedAndOpenSeller;
    private final Runnable onVerifiedOnly;

    private JPanel step1Panel, step2Panel, step3Panel;
    private JLabel lblStep1, lblStep2, lblStep3;

    // Step 1 fields
    private JComboBox<String> cmbIdType;
    private JTextField txtIdNumber;
    private JPasswordField txtVerifyPassword;
    private JCheckBox chkAgeEligible;

    // Step 2 fields
    private String generatedOtp;
    private JLabel lblOtpBanner;
    private JTextField txtOtpCode, txtShopName;
    private JComboBox<String> cmbShopCategory;
    private JCheckBox chkSellerTerms;

    // Step 3 summary labels
    private JLabel lblApprovedShop, lblApprovedCategory, lblApprovedId;

    private static final String[] ID_TYPES = {
        "Philippine National ID (PhilSys)",
        "Driver's License",
        "Passport",
        "UMID / SSS ID",
        "Postal ID"
    };

    private static final String[] SHOP_CATEGORIES = {
        "Women's Apparel",
        "Men's Apparel",
        "Home Decor",
        "Electronics & Gadgets",
        "Accessories",
        "Beauty & Personal Care"
    };

    public SellerVerificationDialog(
            Window owner,
            String buyerName,
            String buyerEmail,
            String buyerPhone,
            String expectedPassword,
            boolean twoFactorEnabled,
            Runnable onVerifiedOnly,
            Runnable onVerifiedAndOpenSeller) {
        super(owner, "Shippidie — Seller Eligibility & Security Verification", ModalityType.APPLICATION_MODAL);

        this.buyerName = buyerName;
        this.buyerEmail = buyerEmail;
        this.buyerPhone = buyerPhone;
        this.expectedPassword = expectedPassword;
        this.twoFactorEnabled = twoFactorEnabled;
        this.onVerifiedOnly = onVerifiedOnly;
        this.onVerifiedAndOpenSeller = onVerifiedAndOpenSeller;

        setSize(560, 560);
        setResizable(false);
        setLocationRelativeTo(owner);
        setLayout(null);
        getContentPane().setBackground(BG_LIGHT);

        buildHeader();
        buildStepIndicator();
        buildStep1();
        buildStep2();
        buildStep3();

        showStep(1);
    }

    private void buildHeader() {
        JPanel header = new JPanel(null);
        header.setBounds(0, 0, 560, 64);
        header.setBackground(GOLD);
        add(header);

        JLabel title = new JLabel("Seller Account Verification");
        title.setFont(new Font("Serif", Font.BOLD, 24));
        title.setForeground(MAROON);
        title.setBounds(24, 10, 360, 28);
        header.add(title);

        JLabel subtitle = new JLabel("Complete security checks to unlock Shippidie Seller Center");
        subtitle.setFont(new Font("Arial", Font.PLAIN, 12));
        subtitle.setForeground(new Color(75, 35, 35));
        subtitle.setBounds(24, 38, 420, 18);
        header.add(subtitle);
    }

    private void buildStepIndicator() {
        JPanel bar = new JPanel(new GridLayout(1, 3, 6, 0));
        bar.setBounds(24, 76, 500, 30);
        bar.setOpaque(false);
        add(bar);

        lblStep1 = createStepBadge("1. Identity & Password");
        lblStep2 = createStepBadge("2. 2FA OTP & Shop");
        lblStep3 = createStepBadge("3. Approved");

        bar.add(lblStep1);
        bar.add(lblStep2);
        bar.add(lblStep3);
    }

    private JLabel createStepBadge(String text) {
        JLabel lbl = new JLabel(text, SwingConstants.CENTER);
        lbl.setFont(new Font("Arial", Font.BOLD, 11));
        lbl.setOpaque(true);
        lbl.setBackground(BEIGE);
        lbl.setForeground(Color.DARK_GRAY);
        return lbl;
    }

    private void buildStep1() {
        step1Panel = new JPanel(null);
        step1Panel.setBounds(24, 118, 500, 392);
        step1Panel.setBackground(Color.WHITE);
        step1Panel.setBorder(BorderFactory.createLineBorder(new Color(220, 214, 198)));
        add(step1Panel);

        // Pre-check box
        JPanel checkBox = new JPanel(null);
        checkBox.setBounds(20, 16, 460, 74);
        checkBox.setBackground(new Color(248, 246, 240));
        checkBox.setBorder(BorderFactory.createLineBorder(BEIGE));
        step1Panel.add(checkBox);

        JLabel lblPreTitle = new JLabel("ACCOUNT ELIGIBILITY PRE-CHECK");
        lblPreTitle.setFont(new Font("Arial", Font.BOLD, 11));
        lblPreTitle.setForeground(MAROON);
        lblPreTitle.setBounds(14, 8, 260, 16);
        checkBox.add(lblPreTitle);

        JLabel lblAccountInfo = new JLabel("Applicant: " + buyerName + "  (" + buyerEmail + ")");
        lblAccountInfo.setFont(new Font("Arial", Font.PLAIN, 12));
        lblAccountInfo.setBounds(14, 28, 430, 18);
        checkBox.add(lblAccountInfo);

        String twoFaText = twoFactorEnabled ? "Enabled (" + buyerPhone + ")" : "Will verify via SMS OTP (" + buyerPhone + ")";
        JLabel lblTwoFa = new JLabel("Security Status: " + twoFaText);
        lblTwoFa.setFont(new Font("Arial", Font.PLAIN, 12));
        lblTwoFa.setForeground(new Color(40, 125, 40));
        lblTwoFa.setBounds(14, 48, 430, 18);
        checkBox.add(lblTwoFa);

        // Government ID Type
        JLabel lblIdType = new JLabel("Valid Government ID Type");
        lblIdType.setFont(new Font("Arial", Font.BOLD, 12));
        lblIdType.setBounds(20, 104, 240, 18);
        step1Panel.add(lblIdType);

        cmbIdType = new JComboBox<>(ID_TYPES);
        cmbIdType.setBounds(20, 126, 460, 32);
        cmbIdType.setBackground(Color.WHITE);
        step1Panel.add(cmbIdType);

        // Government ID Number
        JLabel lblIdNum = new JLabel("Government ID Number");
        lblIdNum.setFont(new Font("Arial", Font.BOLD, 12));
        lblIdNum.setBounds(20, 168, 240, 18);
        step1Panel.add(lblIdNum);

        txtIdNumber = new JTextField();
        txtIdNumber.setBounds(20, 190, 460, 32);
        step1Panel.add(txtIdNumber);

        // Re-authenticate password
        JLabel lblPass = new JLabel("Re-enter Account Password (Security Check)");
        lblPass.setFont(new Font("Arial", Font.BOLD, 12));
        lblPass.setBounds(20, 232, 320, 18);
        step1Panel.add(lblPass);

        txtVerifyPassword = new JPasswordField();
        txtVerifyPassword.setBounds(20, 254, 460, 32);
        step1Panel.add(txtVerifyPassword);

        JLabel lblHint = new JLabel("Default account password: " + expectedPassword);
        lblHint.setFont(new Font("Arial", Font.ITALIC, 11));
        lblHint.setForeground(Color.GRAY);
        lblHint.setBounds(20, 288, 340, 16);
        step1Panel.add(lblHint);

        chkAgeEligible = new JCheckBox("I confirm I am at least 18 years old and legally eligible to sell.");
        chkAgeEligible.setFont(new Font("Arial", Font.PLAIN, 12));
        chkAgeEligible.setBackground(Color.WHITE);
        chkAgeEligible.setFocusPainted(false);
        chkAgeEligible.setBounds(18, 310, 460, 24);
        step1Panel.add(chkAgeEligible);

        JButton btnCancel = new JButton("Cancel");
        btnCancel.setBounds(230, 346, 105, 34);
        btnCancel.setBackground(BEIGE);
        btnCancel.setForeground(Color.DARK_GRAY);
        btnCancel.setFont(new Font("Arial", Font.BOLD, 12));
        btnCancel.setFocusPainted(false);
        btnCancel.addActionListener(e -> dispose());
        step1Panel.add(btnCancel);

        JButton btnNext = new JButton("Verify & Next >");
        btnNext.setBounds(345, 346, 135, 34);
        btnNext.setBackground(BTN_GOLD);
        btnNext.setForeground(Color.DARK_GRAY);
        btnNext.setFont(new Font("Arial", Font.BOLD, 12));
        btnNext.setFocusPainted(false);
        btnNext.addActionListener(e -> validateStep1());
        step1Panel.add(btnNext);
    }

    private void buildStep2() {
        step2Panel = new JPanel(null);
        step2Panel.setBounds(24, 118, 500, 392);
        step2Panel.setBackground(Color.WHITE);
        step2Panel.setBorder(BorderFactory.createLineBorder(new Color(220, 214, 198)));
        add(step2Panel);

        // OTP Banner
        JPanel otpBox = new JPanel(null);
        otpBox.setBounds(20, 16, 460, 56);
        otpBox.setBackground(new Color(235, 247, 235));
        otpBox.setBorder(BorderFactory.createLineBorder(new Color(170, 215, 170)));
        step2Panel.add(otpBox);

        lblOtpBanner = new JLabel();
        lblOtpBanner.setFont(new Font("Arial", Font.BOLD, 12));
        lblOtpBanner.setForeground(new Color(30, 110, 30));
        lblOtpBanner.setBounds(12, 8, 436, 40);
        otpBox.add(lblOtpBanner);

        JLabel lblOtp = new JLabel("Enter 6-Digit Security OTP Code");
        lblOtp.setFont(new Font("Arial", Font.BOLD, 12));
        lblOtp.setBounds(20, 84, 260, 18);
        step2Panel.add(lblOtp);

        txtOtpCode = new JTextField();
        txtOtpCode.setBounds(20, 106, 320, 32);
        step2Panel.add(txtOtpCode);

        JButton btnResend = new JButton("Resend Code");
        btnResend.setBounds(350, 106, 130, 32);
        btnResend.setBackground(BEIGE);
        btnResend.setForeground(Color.DARK_GRAY);
        btnResend.setFont(new Font("Arial", Font.BOLD, 12));
        btnResend.setFocusPainted(false);
        btnResend.addActionListener(e -> regenerateOtp());
        step2Panel.add(btnResend);

        JLabel lblShop = new JLabel("Proposed Shop Name");
        lblShop.setFont(new Font("Arial", Font.BOLD, 12));
        lblShop.setBounds(20, 152, 260, 18);
        step2Panel.add(lblShop);

        txtShopName = new JTextField(buyerName.split(" ")[0] + "'s Store");
        txtShopName.setBounds(20, 174, 460, 32);
        step2Panel.add(txtShopName);

        JLabel lblCat = new JLabel("Primary Product Category");
        lblCat.setFont(new Font("Arial", Font.BOLD, 12));
        lblCat.setBounds(20, 218, 260, 18);
        step2Panel.add(lblCat);

        cmbShopCategory = new JComboBox<>(SHOP_CATEGORIES);
        cmbShopCategory.setBounds(20, 240, 460, 32);
        cmbShopCategory.setBackground(Color.WHITE);
        step2Panel.add(cmbShopCategory);

        chkSellerTerms = new JCheckBox("I agree to Shippidie's Seller Terms & Anti-Counterfeit Policy.");
        chkSellerTerms.setFont(new Font("Arial", Font.PLAIN, 12));
        chkSellerTerms.setBackground(Color.WHITE);
        chkSellerTerms.setFocusPainted(false);
        chkSellerTerms.setBounds(18, 286, 460, 24);
        step2Panel.add(chkSellerTerms);

        JButton btnBack = new JButton("< Back");
        btnBack.setBounds(200, 346, 105, 34);
        btnBack.setBackground(BEIGE);
        btnBack.setForeground(Color.DARK_GRAY);
        btnBack.setFont(new Font("Arial", Font.BOLD, 12));
        btnBack.setFocusPainted(false);
        btnBack.addActionListener(e -> showStep(1));
        step2Panel.add(btnBack);

        JButton btnSubmit = new JButton("Complete Verification");
        btnSubmit.setBounds(315, 346, 165, 34);
        btnSubmit.setBackground(BTN_GOLD);
        btnSubmit.setForeground(Color.DARK_GRAY);
        btnSubmit.setFont(new Font("Arial", Font.BOLD, 12));
        btnSubmit.setFocusPainted(false);
        btnSubmit.addActionListener(e -> validateStep2());
        step2Panel.add(btnSubmit);
    }

    private void buildStep3() {
        step3Panel = new JPanel(null);
        step3Panel.setBounds(24, 118, 500, 392);
        step3Panel.setBackground(Color.WHITE);
        step3Panel.setBorder(BorderFactory.createLineBorder(new Color(220, 214, 198)));
        add(step3Panel);

        JPanel checkCircle = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(new Color(46, 160, 67));
                g2.fill(new Ellipse2D.Double(4, 4, 56, 56));
                g2.setColor(Color.WHITE);
                g2.setStroke(new BasicStroke(4f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                g2.drawLine(20, 33, 29, 42);
                g2.drawLine(29, 42, 45, 23);
                g2.dispose();
            }
        };
        checkCircle.setOpaque(false);
        checkCircle.setBounds(218, 22, 64, 64);
        step3Panel.add(checkCircle);

        JLabel lblDone = new JLabel("Seller Eligibility Verified!", SwingConstants.CENTER);
        lblDone.setFont(new Font("Arial", Font.BOLD, 20));
        lblDone.setForeground(MAROON);
        lblDone.setBounds(40, 96, 420, 28);
        step3Panel.add(lblDone);

        JLabel lblSub = new JLabel("Your account passed all security checks and now has Seller Center access.", SwingConstants.CENTER);
        lblSub.setFont(new Font("Arial", Font.PLAIN, 12));
        lblSub.setForeground(Color.GRAY);
        lblSub.setBounds(30, 126, 440, 20);
        step3Panel.add(lblSub);

        JPanel summary = new JPanel(null);
        summary.setBounds(40, 162, 420, 124);
        summary.setBackground(new Color(248, 246, 240));
        summary.setBorder(BorderFactory.createLineBorder(BEIGE));
        step3Panel.add(summary);

        lblApprovedShop = new JLabel();
        lblApprovedShop.setFont(new Font("Arial", Font.BOLD, 13));
        lblApprovedShop.setBounds(18, 16, 384, 22);
        summary.add(lblApprovedShop);

        lblApprovedCategory = new JLabel();
        lblApprovedCategory.setFont(new Font("Arial", Font.PLAIN, 12));
        lblApprovedCategory.setBounds(18, 48, 384, 22);
        summary.add(lblApprovedCategory);

        lblApprovedId = new JLabel();
        lblApprovedId.setFont(new Font("Arial", Font.PLAIN, 12));
        lblApprovedId.setForeground(new Color(40, 125, 40));
        lblApprovedId.setBounds(18, 80, 384, 22);
        summary.add(lblApprovedId);

        JButton btnStay = new JButton("Stay in Settings");
        btnStay.setBounds(140, 336, 145, 36);
        btnStay.setBackground(BEIGE);
        btnStay.setForeground(Color.DARK_GRAY);
        btnStay.setFont(new Font("Arial", Font.BOLD, 12));
        btnStay.setFocusPainted(false);
        btnStay.addActionListener(e -> {
            if (onVerifiedOnly != null) {
                onVerifiedOnly.run();
            }
            dispose();
        });
        step3Panel.add(btnStay);

        JButton btnEnterSeller = new JButton("Open Seller Center");
        btnEnterSeller.setBounds(295, 336, 165, 36);
        btnEnterSeller.setBackground(MAROON);
        btnEnterSeller.setForeground(Color.WHITE);
        btnEnterSeller.setFont(new Font("Arial", Font.BOLD, 12));
        btnEnterSeller.setFocusPainted(false);
        btnEnterSeller.addActionListener(e -> {
            if (onVerifiedAndOpenSeller != null) {
                onVerifiedAndOpenSeller.run();
            }
            dispose();
        });
        step3Panel.add(btnEnterSeller);
    }

    private void showStep(int step) {
        step1Panel.setVisible(step == 1);
        step2Panel.setVisible(step == 2);
        step3Panel.setVisible(step == 3);

        styleStepTab(lblStep1, step == 1);
        styleStepTab(lblStep2, step == 2);
        styleStepTab(lblStep3, step == 3);
    }

    private void styleStepTab(JLabel lbl, boolean active) {
        if (active) {
            lbl.setBackground(MAROON);
            lbl.setForeground(Color.WHITE);
        } else {
            lbl.setBackground(BEIGE);
            lbl.setForeground(Color.DARK_GRAY);
        }
    }

    private void validateStep1() {
        String idNum = txtIdNumber.getText().trim();
        String pass = new String(txtVerifyPassword.getPassword());

        if (idNum.length() < 6) {
            JOptionPane.showMessageDialog(
                    this,
                    "Please enter a valid Government ID number (at least 6 characters).",
                    "Identity Check Failed",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }

        if (!pass.equals(expectedPassword)) {
            JOptionPane.showMessageDialog(
                    this,
                    "Incorrect account password. Please re-authenticate to continue.",
                    "Authentication Failed",
                    JOptionPane.ERROR_MESSAGE);
            return;
        }

        if (!chkAgeEligible.isSelected()) {
            JOptionPane.showMessageDialog(
                    this,
                    "You must confirm age and legal selling eligibility before proceeding.",
                    "Eligibility Required",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }

        regenerateOtp();
        showStep(2);
    }

    private void regenerateOtp() {
        int code = 100000 + new Random().nextInt(900000);
        generatedOtp = String.valueOf(code);
        lblOtpBanner.setText("<html>Security OTP sent to <b>" + buyerPhone + "</b> & <b>" + buyerEmail
                + "</b><br>Verification Code: <b>" + generatedOtp + "</b></html>");
    }

    private void validateStep2() {
        String enteredOtp = txtOtpCode.getText().trim();
        String shopName = txtShopName.getText().trim();

        if (!enteredOtp.equals(generatedOtp)) {
            JOptionPane.showMessageDialog(
                    this,
                    "Invalid 6-digit OTP code. Please check the code sent to your device.",
                    "2FA Verification Failed",
                    JOptionPane.ERROR_MESSAGE);
            return;
        }

        if (shopName.isEmpty()) {
            JOptionPane.showMessageDialog(
                    this,
                    "Please enter a shop name for your seller profile.",
                    "Missing Shop Name",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }

        if (!chkSellerTerms.isSelected()) {
            JOptionPane.showMessageDialog(
                    this,
                    "Please agree to Shippidie's Seller Terms & Anti-Counterfeit Policy.",
                    "Agreement Required",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }

        lblApprovedShop.setText("Shop Name: " + shopName);
        lblApprovedCategory.setText("Primary Category: " + cmbShopCategory.getSelectedItem());
        lblApprovedId.setText("Verified via " + cmbIdType.getSelectedItem() + "  •  2FA Passed");

        showStep(3);
    }
}