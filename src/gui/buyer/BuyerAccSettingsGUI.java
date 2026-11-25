/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package buyerAccSettings;
/**
 *
 * @author Admin
 */
import javax.swing.*;
import java.awt.*;
import java.awt.event.*;

public class BuyerAccSettingsGUI extends JFrame implements ActionListener {

    private JPanel topNav, sideNav, contentPanel;
    private JLabel lblLogo, lblTitle, lblSubtitle;
    private JButton btnMenuProfile, btnMenuAddress, btnMenuPayment, btnMenuOrders, btnMenuVouchers, btnMenuSecurity;

    private JPanel pageProfile, pageAddress, pagePayment, pageOrders, pageVouchers, pageSecurity;

    private JPanel profileCard, formCard;
    private JLabel lblNameCard, lblEmailCard, lblBadge;
    private JLabel lblFullName, lblUsername, lblEmail, lblPhone, lblGender, lblDob;
    private JTextField txtFullName, txtUsername, txtEmail, txtPhone, txtDob;
    private JComboBox<String> cmbGender;
    private JButton btnSave, btnReset;

    private JPanel addressCard;
    private JLabel lblRecipient, lblContactNum, lblStreet, lblCity;
    private JTextField txtRecipient, txtContactNum, txtStreet, txtCity;
    private JButton btnSaveAddress;

    private JPanel paymentCard;
    private JLabel lblPayMethod, lblGcashNum;
    private JComboBox<String> cmbPayMethod;
    private JTextField txtGcashNum;
    private JButton btnSavePayment;

    private JPanel ordersCard;
    private JTextArea txaOrders;

    private JPanel vouchersCard;
    private JTextArea txaVouchers;

    private JPanel securityCard;
    private JLabel lblOldPass, lblNewPass, lblConfirmPass;
    private JPasswordField txtOldPass, txtNewPass, txtConfirmPass;
    private JCheckBox chkTwoFactor;
    private JButton btnUpdatePass;

    private String savedFullName = "Juan Dela Cruz";
    private String savedUsername = "juandc_99";
    private String savedEmail = "juan.delacruz@example.com";
    private String savedPhone = "+63 917 123 456";
    private String savedGender = "Male";
    private String savedDob = "06/15/1995";

    private static final String[] genders = {"Male", "Female", "Prefer not to say"};
    private static final String[] payMethods = {"Cash on Delivery", "GCash", "Credit / Debit Card"};

    BuyerAccSettingsGUI() {

        setTitle("Shippiedie - Buyer Account Settings");
        setSize(1280, 720);
        setLayout(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        Color beige = new Color(224, 215, 192);
        Color gold = new Color(239, 190, 75);
        Color activeTabColor = new Color(212, 200, 175);
        Color bgLight = new Color(245, 242, 235);

        getContentPane().setBackground(beige);

        topNav = new JPanel();
        topNav.setLayout(null);
        topNav.setBounds(0, 0, 1280, 75);
        topNav.setBackground(gold);
        add(topNav);

        lblLogo = new JLabel("SHIPPIEDIE");
        lblLogo.setBounds(40, 20, 150, 30);
        lblLogo.setFont(new Font("Arial", Font.BOLD, 18));
        lblLogo.setForeground(Color.DARK_GRAY);
        topNav.add(lblLogo);

        sideNav = new JPanel();
        sideNav.setLayout(null);
        sideNav.setBounds(0, 75, 260, 645);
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

        contentPanel = new JPanel();
        contentPanel.setLayout(null);
        contentPanel.setBounds(260, 75, 1020, 645);
        contentPanel.setBackground(bgLight);
        add(contentPanel);

        lblTitle = new JLabel("My Profile Settings");
        lblTitle.setBounds(50, 30, 350, 30);
        lblTitle.setFont(new Font("Arial", Font.BOLD, 20));
        lblTitle.setForeground(Color.DARK_GRAY);
        contentPanel.add(lblTitle);

        lblSubtitle = new JLabel("Manage your personal information and account preferences.");
        lblSubtitle.setBounds(50, 60, 550, 20);
        lblSubtitle.setFont(new Font("Arial", Font.PLAIN, 12));
        lblSubtitle.setForeground(Color.GRAY);
        contentPanel.add(lblSubtitle);

        pageProfile = new JPanel();
        pageProfile.setLayout(null);
        pageProfile.setBounds(0, 95, 1020, 550);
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
        lblNameCard.setBounds(20, 140, 200, 25);
        lblNameCard.setFont(new Font("Arial", Font.BOLD, 15));
        profileCard.add(lblNameCard);

        lblEmailCard = new JLabel(savedEmail, SwingConstants.CENTER);
        lblEmailCard.setBounds(20, 165, 200, 20);
        lblEmailCard.setFont(new Font("Arial", Font.PLAIN, 11));
        lblEmailCard.setForeground(Color.GRAY);
        profileCard.add(lblEmailCard);

        lblBadge = new JLabel("Verified Buyer", SwingConstants.CENTER);
        lblBadge.setBounds(50, 210, 140, 30);
        lblBadge.setFont(new Font("Arial", Font.BOLD, 11));
        lblBadge.setForeground(new Color(40, 140, 40));
        lblBadge.setOpaque(true);
        lblBadge.setBackground(new Color(220, 245, 220));
        profileCard.add(lblBadge);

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
        pageAddress.setBounds(0, 95, 1020, 550);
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

        txtRecipient = new JTextField("Juan Dela Cruz");
        txtRecipient.setBounds(40, 60, 380, 35);
        addressCard.add(txtRecipient);

        lblContactNum = new JLabel("Contact Number");
        lblContactNum.setBounds(460, 35, 200, 20);
        lblContactNum.setFont(new Font("Arial", Font.BOLD, 12));
        addressCard.add(lblContactNum);

        txtContactNum = new JTextField("+63 917 123 456");
        txtContactNum.setBounds(460, 60, 380, 35);
        addressCard.add(txtContactNum);

        lblStreet = new JLabel("Street / Barangay");
        lblStreet.setBounds(40, 125, 200, 20);
        lblStreet.setFont(new Font("Arial", Font.BOLD, 12));
        addressCard.add(lblStreet);

        txtStreet = new JTextField("123 Rizal Street, Brgy. Poblacion");
        txtStreet.setBounds(40, 150, 800, 35);
        addressCard.add(txtStreet);

        lblCity = new JLabel("City / Province");
        lblCity.setBounds(40, 215, 200, 20);
        lblCity.setFont(new Font("Arial", Font.BOLD, 12));
        addressCard.add(lblCity);

        txtCity = new JTextField("Biñan, Laguna");
        txtCity.setBounds(40, 240, 380, 35);
        addressCard.add(txtCity);

        btnSaveAddress = new JButton("Save Address");
        btnSaveAddress.setBounds(40, 315, 160, 40);
        btnSaveAddress.setBackground(gold);
        btnSaveAddress.setForeground(Color.DARK_GRAY);
        btnSaveAddress.setFont(new Font("Arial", Font.BOLD, 13));
        btnSaveAddress.setFocusPainted(false);
        addressCard.add(btnSaveAddress);

        pagePayment = new JPanel();
        pagePayment.setLayout(null);
        pagePayment.setBounds(0, 95, 1020, 550);
        pagePayment.setBackground(bgLight);
        pagePayment.setVisible(false);
        contentPanel.add(pagePayment);

        paymentCard = new JPanel();
        paymentCard.setLayout(null);
        paymentCard.setBounds(50, 20, 910, 460);
        paymentCard.setBackground(Color.WHITE);
        pagePayment.add(paymentCard);

        lblPayMethod = new JLabel("Default Payment Method");
        lblPayMethod.setBounds(40, 40, 250, 20);
        lblPayMethod.setFont(new Font("Arial", Font.BOLD, 12));
        paymentCard.add(lblPayMethod);

        cmbPayMethod = new JComboBox<>(payMethods);
        cmbPayMethod.setBounds(40, 65, 380, 35);
        cmbPayMethod.setBackground(Color.WHITE);
        paymentCard.add(cmbPayMethod);

        lblGcashNum = new JLabel("Linked GCash / Account Number");
        lblGcashNum.setBounds(40, 130, 250, 20);
        lblGcashNum.setFont(new Font("Arial", Font.BOLD, 12));
        paymentCard.add(lblGcashNum);

        txtGcashNum = new JTextField("+63 917 123 456");
        txtGcashNum.setBounds(40, 155, 380, 35);
        paymentCard.add(txtGcashNum);

        btnSavePayment = new JButton("Save Payment Method");
        btnSavePayment.setBounds(40, 230, 190, 40);
        btnSavePayment.setBackground(gold);
        btnSavePayment.setForeground(Color.DARK_GRAY);
        btnSavePayment.setFont(new Font("Arial", Font.BOLD, 13));
        btnSavePayment.setFocusPainted(false);
        paymentCard.add(btnSavePayment);

        pageOrders = new JPanel();
        pageOrders.setLayout(null);
        pageOrders.setBounds(0, 95, 1020, 550);
        pageOrders.setBackground(bgLight);
        pageOrders.setVisible(false);
        contentPanel.add(pageOrders);

        ordersCard = new JPanel();
        ordersCard.setLayout(null);
        ordersCard.setBounds(50, 20, 910, 460);
        ordersCard.setBackground(Color.WHITE);
        pageOrders.add(ordersCard);

        txaOrders = new JTextArea();
        txaOrders.setBounds(40, 35, 830, 380);
        txaOrders.setFont(new Font("Arial", Font.PLAIN, 14));
        txaOrders.setEditable(false);
        txaOrders.setText(
            "ORDER #SHP-1001  |  Status: To Receive\n" +
            "Item: Wireless Gaming Mouse (1x)  -  ₱850.00\n\n" +
            "--------------------------------------------------------------------------------\n\n" +
            "ORDER #SHP-1002  |  Status: To Ship\n" +
            "Item: Mechanical Keyboard Keycaps (1x)  -  ₱499.00\n\n" +
            "--------------------------------------------------------------------------------\n\n" +
            "ORDER #SHP-0998  |  Status: Completed\n" +
            "Item: Laptop Cooling Pad (1x)  -  ₱620.00"
        );
        ordersCard.add(txaOrders);

        pageVouchers = new JPanel();
        pageVouchers.setLayout(null);
        pageVouchers.setBounds(0, 95, 1020, 550);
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
        txaVouchers.setText(
            "[ FREE SHIPPING VOUCHER ]\n" +
            "Code: SHIPFREE50  |  Capped at ₱50 (Min. Spend ₱249)\n" +
            "Valid until: Dec 31, 2026\n\n" +
            "--------------------------------------------------------------------------------\n\n" +
            "[ 10% DISCOUNT VOUCHER ]\n" +
            "Code: BUYER10OFF  |  10% Off Capped at ₱150 (Min. Spend ₱500)\n" +
            "Valid until: Dec 15, 2026"
        );
        vouchersCard.add(txaVouchers);

        pageSecurity = new JPanel();
        pageSecurity.setLayout(null);
        pageSecurity.setBounds(0, 95, 1020, 550);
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

        chkTwoFactor = new JCheckBox("Enable Two-Factor Authentication (SMS OTP)", true);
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

        setVisible(true);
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

        if (e.getSource() == btnMenuProfile) {
            switchPage(btnMenuProfile, pageProfile, "My Profile Settings", "Manage your personal information and account preferences.");
        }
        else if (e.getSource() == btnMenuAddress) {
            switchPage(btnMenuAddress, pageAddress, "Addresses & Shipping", "Manage your default delivery and shipping addresses.");
        }
        else if (e.getSource() == btnMenuPayment) {
            switchPage(btnMenuPayment, pagePayment, "Payment Methods", "Select your preferred payment option and linked accounts.");
        }
        else if (e.getSource() == btnMenuOrders) {
            switchPage(btnMenuOrders, pageOrders, "My Orders", "View your active deliveries and past order history.");
        }
        else if (e.getSource() == btnMenuVouchers) {
            switchPage(btnMenuVouchers, pageVouchers, "My Vouchers", "Check your available shipping and discount vouchers.");
        }
        else if (e.getSource() == btnMenuSecurity) {
            switchPage(btnMenuSecurity, pageSecurity, "Privacy & Security", "Update your password and account security settings.");
        }
        else if (e.getSource() == btnSave) {
            String fullName = txtFullName.getText().trim();
            String username = txtUsername.getText().trim();
            String email = txtEmail.getText().trim();
            String phone = txtPhone.getText().trim();
            String dob = txtDob.getText().trim();
            String gender = (String) cmbGender.getSelectedItem();

            if (fullName.isEmpty() || username.isEmpty() || email.isEmpty() || phone.isEmpty() || dob.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Please fill out all required fields!", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            savedFullName = fullName;
            savedUsername = username;
            savedEmail = email;
            savedPhone = phone;
            savedGender = gender;
            savedDob = dob;

            lblNameCard.setText(savedFullName);
            lblEmailCard.setText(savedEmail);

            JOptionPane.showMessageDialog(this, "Profile settings successfully saved!");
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
            if (txtRecipient.getText().trim().isEmpty() || txtStreet.getText().trim().isEmpty()) {
                JOptionPane.showMessageDialog(this, "Please complete your address details!", "Error", JOptionPane.ERROR_MESSAGE);
            } else {
                JOptionPane.showMessageDialog(this, "Shipping address successfully saved!");
            }
        }
        else if (e.getSource() == btnSavePayment) {
            JOptionPane.showMessageDialog(this, "Payment method updated to: " + cmbPayMethod.getSelectedItem());
        }
        else if (e.getSource() == btnUpdatePass) {
            String oldPass = new String(txtOldPass.getPassword());
            String newPass = new String(txtNewPass.getPassword());
            String confirmPass = new String(txtConfirmPass.getPassword());

            if (oldPass.isEmpty() || newPass.isEmpty() || confirmPass.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Please fill out all password fields!", "Error", JOptionPane.ERROR_MESSAGE);
            } else if (!newPass.equals(confirmPass)) {
                JOptionPane.showMessageDialog(this, "New password and confirm password do not match!", "Error", JOptionPane.ERROR_MESSAGE);
            } else {
                txtOldPass.setText("");
                txtNewPass.setText("");
                txtConfirmPass.setText("");
                JOptionPane.showMessageDialog(this, "Password successfully updated!");
            }
        }
    }

    public static void main(String[] args) {
        new BuyerAccSettingsGUI();
    }
}
