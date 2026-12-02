package gui.buyer;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.Window;
import java.sql.SQLException;
import java.util.Random;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import javax.swing.border.EmptyBorder;

import db.DatabaseManager;
import gui.MainFrame;
import model.Account;

public class SellerVerificationDialog extends JDialog {

    private final MainFrame mainFrame;
    private final Runnable onVerifiedCallback;
    private final Runnable onProceedToSellerCallback;

    private final Color maroon = new Color(125, 39, 55);
    private final Color gold = new Color(239, 190, 75);
    private final Color bgBeige = new Color(249, 245, 237);

    private JPasswordField txtAccountPassword;
    private JTextField txtStoreName;
    private JTextField txtOwnerName;
    private JTextField txtPhone;
    private JTextField txtStoreAddress;
    private JTextField txtOtpInput;
    private String generatedOtp = "";

    public SellerVerificationDialog(MainFrame mainFrame) {
        this(mainFrame, mainFrame, "", "", "", null, null);
    }

    public SellerVerificationDialog(Window owner, MainFrame mainFrame) {
        this(owner, mainFrame, "", "", "", null, null);
    }

    public SellerVerificationDialog(Window owner, String fullName, String email, String phone,
                                    String ignoredPassword, boolean twoFactorEnabled,
                                    Runnable onVerifiedCallback, Runnable onProceedToSellerCallback) {
        this(owner, (owner instanceof MainFrame) ? (MainFrame) owner : null,
             fullName, phone, "", onVerifiedCallback, onProceedToSellerCallback);
    }

    private SellerVerificationDialog(Window owner, MainFrame mainFrame,
                                     String defaultOwnerName, String defaultPhone, String defaultAddress,
                                     Runnable onVerifiedCallback, Runnable onProceedToSellerCallback) {
        super(owner, "Seller Account Verification", ModalityType.APPLICATION_MODAL);
        this.mainFrame = mainFrame;
        this.onVerifiedCallback = onVerifiedCallback;
        this.onProceedToSellerCallback = onProceedToSellerCallback;

        setSize(520, 480);
        setLocationRelativeTo(owner);
        setResizable(false);

        JPanel root = new JPanel(new BorderLayout(0, 12));
        root.setBackground(bgBeige);
        root.setBorder(new EmptyBorder(18, 22, 18, 22));

        JLabel lblHeader = new JLabel("Apply & Verify as a Shippidie Seller");
        lblHeader.setFont(new Font("Arial", Font.BOLD, 20));
        lblHeader.setForeground(maroon);
        root.add(lblHeader, BorderLayout.NORTH);

        JPanel form = new JPanel(new GridBagLayout());
        form.setBackground(Color.WHITE);
        form.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(220, 214, 200)),
                new EmptyBorder(16, 18, 16, 18)
        ));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 6, 6, 6);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        Account user = (mainFrame != null) ? mainFrame.getCurrentUser() : null;

        String initOwner = (user != null && !user.getFullName().isEmpty()) ? user.getFullName() : defaultOwnerName;
        String initPhone = (user != null && !user.getPhone().isEmpty()) ? user.getPhone() : defaultPhone;
        String initAddr = (user != null && !user.getAddress().isEmpty()) ? user.getAddress() : defaultAddress;

        txtAccountPassword = new JPasswordField();
        txtStoreName = new JTextField();
        txtOwnerName = new JTextField(initOwner != null ? initOwner : "");
        txtPhone = new JTextField(initPhone != null ? initPhone : "");
        txtStoreAddress = new JTextField(initAddr != null ? initAddr : "");
        txtOtpInput = new JTextField();

        int row = 0;
        addFormRow(form, gbc, row++, "Your Account Password:", txtAccountPassword);
        addFormRow(form, gbc, row++, "Proposed Store Name:", txtStoreName);
        addFormRow(form, gbc, row++, "Owner Full Name:", txtOwnerName);
        addFormRow(form, gbc, row++, "Mobile Number (SMS):", txtPhone);
        addFormRow(form, gbc, row++, "Pickup / Store Address:", txtStoreAddress);

        gbc.gridx = 0;
        gbc.gridy = row;
        gbc.weightx = 0.35;
        JLabel lblOtp = new JLabel("SMS / OTP Code:");
        lblOtp.setFont(new Font("Arial", Font.BOLD, 12));
        form.add(lblOtp, gbc);

        JPanel otpRow = new JPanel(new BorderLayout(8, 0));
        otpRow.setOpaque(false);
        otpRow.add(txtOtpInput, BorderLayout.CENTER);

        JButton btnSendOtp = new JButton("Send OTP");
        btnSendOtp.setFont(new Font("Arial", Font.BOLD, 12));
        btnSendOtp.setBackground(maroon);
        btnSendOtp.setForeground(Color.WHITE);
        btnSendOtp.setFocusPainted(false);
        btnSendOtp.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btnSendOtp.addActionListener(e -> handleSendOtp());
        otpRow.add(btnSendOtp, BorderLayout.EAST);

        gbc.gridx = 1;
        gbc.weightx = 0.65;
        form.add(otpRow, gbc);

        root.add(form, BorderLayout.CENTER);

        JPanel actions = new JPanel(new BorderLayout(10, 0));
        actions.setOpaque(false);

        JButton btnCancel = new JButton("Cancel");
        btnCancel.setFont(new Font("Arial", Font.BOLD, 13));
        btnCancel.addActionListener(e -> dispose());

        JButton btnVerify = new JButton("Verify & Become a Seller");
        btnVerify.setFont(new Font("Arial", Font.BOLD, 13));
        btnVerify.setBackground(gold);
        btnVerify.setForeground(Color.BLACK);
        btnVerify.setFocusPainted(false);
        btnVerify.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btnVerify.addActionListener(e -> handleVerifyAndUpgrade());

        actions.add(btnCancel, BorderLayout.WEST);
        actions.add(btnVerify, BorderLayout.EAST);
        root.add(actions, BorderLayout.SOUTH);

        setContentPane(root);
    }

    private void addFormRow(JPanel panel, GridBagConstraints gbc, int row, String label, JTextField field) {
        gbc.gridx = 0;
        gbc.gridy = row;
        gbc.weightx = 0.35;
        JLabel lbl = new JLabel(label);
        lbl.setFont(new Font("Arial", Font.BOLD, 12));
        panel.add(lbl, gbc);

        gbc.gridx = 1;
        gbc.weightx = 0.65;
        panel.add(field, gbc);
    }

    private void handleSendOtp() {
        String phone = txtPhone.getText().trim();
        if (phone.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                    "Please enter your mobile number first before requesting an OTP.",
                    "Mobile Number Required",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }
        generatedOtp = String.valueOf(100000 + new Random().nextInt(900000));
        JOptionPane.showMessageDialog(this,
                "Shippiedie SMS Verification\n\n"
                + "Your one-time verification code sent to " + phone + " is:\n\n"
                + "        " + generatedOtp + "\n\n"
                + "Enter this 6-digit code in the OTP field to complete verification.",
                "OTP Verification Code",
                JOptionPane.INFORMATION_MESSAGE);
    }

    private void handleVerifyAndUpgrade() {
        Account currentUser = (mainFrame != null) ? mainFrame.getCurrentUser() : null;
        if (currentUser == null) {
            JOptionPane.showMessageDialog(this, "You must be logged in to apply as a seller.",
                    "Session Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        String enteredPassword = new String(txtAccountPassword.getPassword());
        String storeName = txtStoreName.getText().trim();
        String ownerName = txtOwnerName.getText().trim();
        String phone = txtPhone.getText().trim();
        String address = txtStoreAddress.getText().trim();
        String enteredOtp = txtOtpInput.getText().trim();

        if (enteredPassword.isEmpty() || storeName.isEmpty() || ownerName.isEmpty()
                || phone.isEmpty() || address.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please fill out all fields including your account password.",
                    "Missing Fields", JOptionPane.WARNING_MESSAGE);
            return;
        }

        try {
            if (!DatabaseManager.verifyUserPassword(currentUser.getUserId(), enteredPassword)) {
                JOptionPane.showMessageDialog(this,
                        "Incorrect account password. Please enter the password for " + currentUser.getEmail() + ".",
                        "Password Verification Failed",
                        JOptionPane.ERROR_MESSAGE);
                return;
            }

            if (generatedOtp.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Please click 'Send OTP' first to receive your verification code.",
                        "OTP Required", JOptionPane.WARNING_MESSAGE);
                return;
            }

            if (!generatedOtp.equals(enteredOtp)) {
                JOptionPane.showMessageDialog(this, "Invalid OTP code. Please enter the 6-digit code shown in the OTP window.",
                        "OTP Mismatch", JOptionPane.ERROR_MESSAGE);
                return;
            }

            gui.seller.Seller newSeller = (gui.seller.Seller) DatabaseManager.upgradeUserToSeller(
                    currentUser.getUserId(),
                    storeName,
                    ownerName,
                    currentUser.getEmail(),
                    phone,
                    address
            );

            currentUser.setRole("SELLER");
            currentUser.setPhone(phone);
            currentUser.setAddress(address);

            if (mainFrame != null && newSeller != null) {
                mainFrame.setCurrentSeller(newSeller);
            }

            if (onVerifiedCallback != null) {
                onVerifiedCallback.run();
            }

            JOptionPane.showMessageDialog(this,
                    "Congratulations! Your seller account '" + storeName + "' is now verified and active.",
                    "Seller Account Verified",
                    JOptionPane.INFORMATION_MESSAGE);

            dispose();
            if (onProceedToSellerCallback != null) {
                onProceedToSellerCallback.run();
            } else if (mainFrame != null) {
                mainFrame.onLoginSuccess(currentUser);
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Database error during verification: " + ex.getMessage(),
                    "Database Error", JOptionPane.ERROR_MESSAGE);
        }
    }
}