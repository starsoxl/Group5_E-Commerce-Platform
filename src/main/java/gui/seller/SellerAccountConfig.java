package gui.seller;

import java.awt.Color;
import java.awt.Font;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.sql.SQLException;

import javax.swing.DefaultListModel;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextField;

import db.DatabaseManager;
import db.IdGenerator;
import gui.MainFrame;

/** Seller profile form using absolute positioning as required by the project rules. */
public class SellerAccountConfig extends JPanel implements ActionListener {
    private final MainFrame mainFrame;
    private Seller sellerProfile;
    private final JTextField txtStoreName = new JTextField();
    private final JTextField txtOwnerName = new JTextField();
    private final JTextField txtEmail = new JTextField();
    private final JTextField txtPhone = new JTextField();
    private final JTextField txtAddress = new JTextField();
    private final DefaultListModel<String> accountModel = new DefaultListModel<>();
    private final JList<String> accountList = new JList<>(accountModel);
    private final JButton btnSave = new JButton("Save Account");
    private final JButton btnClear = new JButton("Clear Fields");

    public SellerAccountConfig() { this(null); }

    public SellerAccountConfig(MainFrame mainFrame) {
        this.mainFrame = mainFrame;
        setLayout(null);
        setBackground(new Color(222, 213, 191));

        JLabel lblTitle = new JLabel("Seller Account Configuration");
        lblTitle.setFont(new Font("Arial", Font.BOLD, 24));
        lblTitle.setForeground(new Color(114, 42, 53));
        lblTitle.setBounds(25, 20, 500, 35);
        add(lblTitle);

        addField("Store Name", txtStoreName, 25, 90);
        addField("Owner Name", txtOwnerName, 25, 150);
        addField("Email Address", txtEmail, 25, 210);
        addField("Mobile Number (09XXXXXXXXX)", txtPhone, 25, 270);
        addField("Store Address", txtAddress, 25, 330);

        btnSave.setBounds(25, 405, 150, 38);
        btnSave.setBackground(new Color(114, 42, 53));
        btnSave.setForeground(Color.WHITE);
        btnSave.setFocusPainted(false);
        add(btnSave);

        btnClear.setBounds(185, 405, 150, 38);
        btnClear.setFocusPainted(false);
        add(btnClear);

        JLabel lblSummary = new JLabel("Account Summary");
        lblSummary.setFont(new Font("Arial", Font.BOLD, 18));
        lblSummary.setBounds(390, 90, 350, 25);
        add(lblSummary);

        JScrollPane summaryScroll = new JScrollPane(accountList);
        summaryScroll.setBounds(390, 125, 390, 300);
        add(summaryScroll);

        btnSave.addActionListener(this);
        btnClear.addActionListener(this);
        loadCurrentSeller();
    }

    private void addField(String label, JTextField field, int x, int y) {
        JLabel lbl = new JLabel(label);
        lbl.setBounds(x, y, 320, 20);
        add(lbl);
        field.setBounds(x, y + 23, 320, 29);
        add(field);
    }

    public void loadCurrentSeller() {
        if (mainFrame == null) return;
        Seller existingSeller = mainFrame.getCurrentSeller();
        if (existingSeller == null && mainFrame.getCurrentUser() != null) {
            existingSeller = DatabaseManager.loadSellerByUser(mainFrame.getCurrentUser());
            if (existingSeller != null) mainFrame.setCurrentSeller(existingSeller);
        }
        if (existingSeller != null) {
            sellerProfile = existingSeller;
            txtStoreName.setText(existingSeller.getStoreName());
            txtOwnerName.setText(existingSeller.getOwnerName());
            txtEmail.setText(existingSeller.getEmail());
            txtPhone.setText(existingSeller.getPhone());
            txtAddress.setText(existingSeller.getAddress());
            refreshSummaryList();
        } else if (mainFrame.getCurrentUser() != null) {
            txtOwnerName.setText(mainFrame.getCurrentUser().getFullName());
            txtEmail.setText(mainFrame.getCurrentUser().getEmail());
            txtPhone.setText(mainFrame.getCurrentUser().getPhone());
            txtAddress.setText(mainFrame.getCurrentUser().getAddress());
        }
    }

    private void refreshSummaryList() {
        accountModel.clear();
        accountModel.addElement("SELLER ID: " + (sellerProfile != null ? sellerProfile.getSellerId() : "Unassigned"));
        accountModel.addElement("STORE NAME: " + txtStoreName.getText());
        accountModel.addElement("OWNER NAME: " + txtOwnerName.getText());
        accountModel.addElement("EMAIL: " + txtEmail.getText());
        accountModel.addElement("MOBILE NUMBER: " + txtPhone.getText());
        accountModel.addElement("STORE ADDRESS: " + txtAddress.getText());
    }

    @Override
    public void actionPerformed(ActionEvent event) {
        if (event.getSource() == btnClear) {
            txtStoreName.setText("");
            txtOwnerName.setText("");
            txtEmail.setText("");
            txtPhone.setText("");
            txtAddress.setText("");
            accountModel.clear();
            return;
        }

        String storeName = txtStoreName.getText().trim();
        String ownerName = txtOwnerName.getText().trim();
        String email = txtEmail.getText().trim();
        String cleanPhone = txtPhone.getText().replaceAll("[\\s-]", "");
        String address = txtAddress.getText().trim();

        if (storeName.isEmpty() || ownerName.isEmpty() || email.isEmpty() || cleanPhone.isEmpty() || address.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please complete all fields.", "Missing Information", JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (!email.matches("^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$")) {
            JOptionPane.showMessageDialog(this, "Please enter a valid email address.", "Invalid Email", JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (!cleanPhone.matches("^09\\d{9}$")) {
            JOptionPane.showMessageDialog(this, "Mobile number must be 11 digits starting with 09 (e.g., 09171234567).",
                    "Invalid Mobile Number", JOptionPane.WARNING_MESSAGE);
            return;
        }

        String sellerId = sellerProfile == null ? IdGenerator.nextSellerId() : sellerProfile.getSellerId();
        String userId = mainFrame != null && mainFrame.getCurrentUser() != null ? mainFrame.getCurrentUser().getUserId() : null;
        try {
            DatabaseManager.saveSellerForUser(sellerId, userId, storeName, ownerName, email, cleanPhone, address);
            if (sellerProfile == null) {
                sellerProfile = new Seller(sellerId, storeName, ownerName, email, cleanPhone, address);
            } else {
                sellerProfile.updateProfile(storeName, ownerName, email, cleanPhone, address);
            }
            if (mainFrame != null) {
                mainFrame.setCurrentSeller(sellerProfile);
            }
            txtPhone.setText(cleanPhone);
            refreshSummaryList();
            JOptionPane.showMessageDialog(this, "Seller account information saved.");
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Unable to Save", JOptionPane.ERROR_MESSAGE);
        }
    }
}