package gui.buyer;

import java.awt.Color;
import java.awt.Font;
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

        JPanel root = new JPanel(null);
        root.setBackground(bgBeige);
        root.setBorder(new EmptyBorder(18, 22, 18, 22));

        JLabel lblHeader = new JLabel("Apply & Verify as a Shippidie Seller");
        lblHeader.setFont(new Font("Arial", Font.BOLD, 20));
        lblHeader.setForeground(maroon);
        lblHeader.setBounds(20, 12, 470, 30);
        root.add(lblHeader);

        JPanel form = new JPanel(null);
        form.setBackground(Color.WHITE);
        form.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(new Color(220, 214, 200)), new EmptyBorder(12, 14, 12, 14)));
        form.setBounds(18, 52, 466, 330);
        root.add(form);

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

        addFormRow(form, 0, "Your Account Password:", txtAccountPassword);
        addFormRow(form, 1, "Proposed Store Name:", txtStoreName);
        addFormRow(form, 2, "Owner Full Name:", txtOwnerName);
        addFormRow(form, 3, "Mobile Number (09XXXXXXXXX):", txtPhone);
        addFormRow(form, 4, "Pickup / Store Address:", txtStoreAddress);

        JLabel lblOtp = new JLabel("SMS / OTP Code:"); lblOtp.setFont(new Font("Arial", Font.BOLD, 12)); lblOtp.setBounds(12, 267, 150, 24); form.add(lblOtp);
        txtOtpInput.setBounds(165, 267, 170, 28); form.add(txtOtpInput);
        JButton btnSendOtp = new JButton("Send OTP"); btnSendOtp.setFont(new Font("Arial", Font.BOLD, 12)); btnSendOtp.setBackground(maroon); btnSendOtp.setForeground(Color.WHITE);
        btnSendOtp.setBounds(342, 267, 108, 28); btnSendOtp.addActionListener(e -> handleSendOtp()); form.add(btnSendOtp);

        JButton btnCancel = new JButton("Cancel"); btnCancel.setFont(new Font("Arial", Font.BOLD, 13)); btnCancel.setBounds(205, 397, 105, 32); btnCancel.addActionListener(e -> dispose()); root.add(btnCancel);
        JButton btnVerify = new JButton("Verify & Become a Seller"); btnVerify.setFont(new Font("Arial", Font.BOLD, 13)); btnVerify.setBackground(gold); btnVerify.setForeground(Color.BLACK);
        btnVerify.setBounds(318, 397, 185, 32); btnVerify.addActionListener(e -> handleVerifyAndUpgrade()); root.add(btnVerify);

        setContentPane(root);
    }

    private void addFormRow(JPanel panel, int row, String label, JTextField field) {
        int y = 12 + row * 49;
        JLabel lbl = new JLabel(label); lbl.setFont(new Font("Arial", Font.BOLD, 12)); lbl.setBounds(12, y, 150, 25); panel.add(lbl);
        field.setBounds(165, y, 285, 28); panel.add(field);
    }

    private void handleSendOtp() {
        String phone = txtPhone.getText().replaceAll("[\\s-]", "");
        if (!phone.matches("^09\\d{9}$")) {
            JOptionPane.showMessageDialog(this,
                    "Please enter a valid 11-digit Philippine mobile number starting with 09 (e.g., 09171234567).",
                    "Invalid Mobile Number",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }
        generatedOtp = String.valueOf(100000 + new Random().nextInt(900000));
        JOptionPane.showMessageDialog(this,
                "Shippidie SMS Verification\n\n"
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
        String phone = txtPhone.getText().replaceAll("[\\s-]", "");
        String address = txtStoreAddress.getText().trim();
        String enteredOtp = txtOtpInput.getText().trim();

        if (enteredPassword.isEmpty() || storeName.isEmpty() || ownerName.isEmpty()
                || phone.isEmpty() || address.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please fill out all fields including your account password.",
                    "Missing Fields", JOptionPane.WARNING_MESSAGE);
            return;
        }

        if (!phone.matches("^09\\d{9}$")) {
            JOptionPane.showMessageDialog(this,
                    "Mobile number must be 11 digits starting with 09 (e.g., 09171234567).",
                    "Invalid Mobile Number", JOptionPane.WARNING_MESSAGE);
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

            if (!enteredOtp.matches("^\\d{6}$") || !generatedOtp.equals(enteredOtp)) {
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