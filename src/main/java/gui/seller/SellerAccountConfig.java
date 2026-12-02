package gui.seller;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.sql.SQLException;
import java.util.LinkedList;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.DefaultListModel;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.border.EmptyBorder;

import db.DatabaseManager;
import gui.MainFrame;
import model.Account;

public class SellerAccountConfig extends JPanel implements ActionListener {

    private final MainFrame mainFrame;
    private Seller sellerProfile;

    private JTextField txtStoreName, txtOwnerName, txtEmail;
    private JTextField txtPhone, txtAddress;
    private DefaultListModel<String> accountModel;
    private JList<String> accountList;
    private JButton btnSave, btnClear;
    private LinkedList<String> accountListData;
    private Color bgColor = new Color(222, 213, 191);

    public SellerAccountConfig() {
        this(null);
    }

    public SellerAccountConfig(MainFrame mainFrame) {
        this.mainFrame = mainFrame;

        setLayout(new BorderLayout(15, 15));
        setBackground(bgColor);
        setBorder(new EmptyBorder(24, 30, 24, 30));

        JLabel lblTitle = new JLabel("Seller Account Configuration");
        lblTitle.setFont(new Font("Arial", Font.BOLD, 25));

        JLabel lblSubtitle = new JLabel("Manage your shop information and seller details.");
        lblSubtitle.setFont(new Font("Arial", Font.PLAIN, 14));

        JPanel heading = new JPanel();
        heading.setOpaque(false);
        heading.setLayout(new BoxLayout(heading, BoxLayout.Y_AXIS));

        heading.add(lblTitle);
        heading.add(Box.createVerticalStrut(6));
        heading.add(lblSubtitle);
        add(heading, BorderLayout.NORTH);

        JPanel form = new JPanel(new GridBagLayout());
        form.setBackground(Color.WHITE);
        form.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(225, 230, 238)),
                new EmptyBorder(24, 26, 24, 26)
        ));

        txtStoreName = new JTextField(25);
        txtOwnerName = new JTextField(25);
        txtEmail = new JTextField(25);
        txtPhone = new JTextField(25);
        txtAddress = new JTextField(25);

        accountListData = new LinkedList<>();
        accountModel = new DefaultListModel<>();
        accountList = new JList<>(accountModel);
        accountList.setFont(new Font("Arial", Font.PLAIN, 13));
        accountList.setBackground(Color.WHITE);
        accountList.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        accountList.setVisibleRowCount(6);

        int row = 0;

        addField(form, row++, "Store Name", txtStoreName);
        addField(form, row++, "Seller / Owner Name", txtOwnerName);
        addField(form, row++, "E-mail Address", txtEmail);
        addField(form, row++, "Mobile Number", txtPhone);
        addField(form, row++, "Store Address", txtAddress);
        addField(form, row++, "Seller Account Information", new JScrollPane(accountList));

        JScrollPane formScroll = new JScrollPane(form);
        formScroll.setBorder(null);
        formScroll.getViewport().setBackground(bgColor);

        add(formScroll, BorderLayout.CENTER);

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        actions.setOpaque(false);

        btnClear = new JButton("Clear");
        btnSave = new JButton("Save Changes");

        styleButton(btnClear, new Color(230, 234, 241), new Color(45, 55, 72));
        styleButton(btnSave, new Color(230, 234, 241), new Color(45, 55, 72));

        btnClear.addActionListener(this);
        btnSave.addActionListener(this);

        actions.add(btnClear);
        actions.add(btnSave);

        add(actions, BorderLayout.SOUTH);

        accountList.addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                int selected = accountList.getSelectedIndex();
                if (selected != -1) {
                    String selectedInfo = accountListData.get(selected);
                    String[] details = selectedInfo.split(": ", 2);
                    if (details.length == 2) {
                        if (selected == 0) {
                            txtStoreName.setText(details[1]);
                        } else if (selected == 1) {
                            txtOwnerName.setText(details[1]);
                        } else if (selected == 2) {
                            txtEmail.setText(details[1]);
                        } else if (selected == 3) {
                            txtPhone.setText(details[1]);
                        } else if (selected == 4) {
                            txtAddress.setText(details[1]);
                        }
                    }
                }
            }
        });

        loadInitialProfile();
    }

    private void loadInitialProfile() {
        if (mainFrame == null) {
            return;
        }
        Seller existingSeller = (Seller) mainFrame.getCurrentSeller();
        Account currentUser = mainFrame.getCurrentUser();

        if (existingSeller != null) {
            this.sellerProfile = existingSeller;
            String emailVal = existingSeller.getEmail();
            if ((emailVal == null || emailVal.trim().isEmpty()) && currentUser != null) {
                emailVal = currentUser.getEmail();
            }
            txtStoreName.setText(existingSeller.getStoreName());
            txtOwnerName.setText(existingSeller.getOwnerName());
            txtEmail.setText(emailVal);
            txtPhone.setText(existingSeller.getPhone());
            txtAddress.setText(existingSeller.getAddress());
            refreshSummaryList(existingSeller.getStoreName(), existingSeller.getOwnerName(),
                    emailVal, existingSeller.getPhone(), existingSeller.getAddress());
        } else if (currentUser != null) {
            txtStoreName.setText("");
            txtOwnerName.setText(currentUser.getFullName());
            txtEmail.setText(currentUser.getEmail());
            txtPhone.setText(currentUser.getPhone());
            txtAddress.setText(currentUser.getAddress());
        }
    }

    private void refreshSummaryList(String storeName, String ownerName, String email, String phone, String address) {
        accountListData.clear();
        accountListData.add("STORE NAME: " + storeName);
        accountListData.add("OWNER NAME: " + ownerName);
        accountListData.add("EMAIL: " + email);
        accountListData.add("MOBILE NUMBER: " + phone);
        accountListData.add("STORE ADDRESS: " + address);

        accountModel.clear();
        for (String account : accountListData) {
            accountModel.addElement(account);
        }
    }

    private void addField(JPanel panel, int row, String label, JComponent field) {
        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(8, 8, 8, 8);
        c.anchor = GridBagConstraints.NORTHWEST;
        c.fill = GridBagConstraints.HORIZONTAL;
        c.gridx = 0;
        c.gridy = row;
        c.weightx = 0;

        JLabel lbl = new JLabel(label);
        lbl.setFont(new Font("Arial", Font.BOLD, 13));

        panel.add(lbl, c);

        c.gridx = 1;
        c.weightx = 1;

        if (field instanceof JScrollPane) {
            c.ipady = 90;
        }

        panel.add(field, c);
    }

    private void styleButton(JButton button, Color background, Color foreground) {
        button.setFont(new Font("Arial", Font.BOLD, 13));
        button.setBackground(background);
        button.setForeground(foreground);
        button.setFocusPainted(false);
        button.setBorder(new EmptyBorder(10, 18, 10, 18));
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        if (e.getSource() == btnSave) {
            String storeName = txtStoreName.getText().trim();
            String ownerName = txtOwnerName.getText().trim();
            String email = txtEmail.getText().trim();
            String phone = txtPhone.getText().trim();
            String address = txtAddress.getText().trim();

            if (storeName.isEmpty()
                    || ownerName.isEmpty()
                    || email.isEmpty()
                    || phone.isEmpty()
                    || address.isEmpty()) {

                JOptionPane.showMessageDialog(this,
                        "Please complete all fields!",
                        "Missing Information",
                        JOptionPane.WARNING_MESSAGE);
                return;
            }

            Account currentUser = (mainFrame != null) ? mainFrame.getCurrentUser() : null;
            Seller existingSeller = (mainFrame != null) ? (Seller) mainFrame.getCurrentSeller() : null;
            String sellerId = (existingSeller != null && existingSeller.getSellerId() != null)
                    ? existingSeller.getSellerId()
                    : "SLR-" + (System.currentTimeMillis() % 100000);
            String userId = (currentUser != null) ? currentUser.getUserId() : null;

            try {
                DatabaseManager.saveSellerForUser(sellerId, userId, storeName, ownerName, email, phone, address);

                if (sellerProfile == null) {
                    sellerProfile = new Seller(sellerId, storeName, ownerName, email, phone, address);
                } else {
                    sellerProfile.updateProfile(storeName, ownerName, email, phone, address);
                }

                if (mainFrame != null) {
                    mainFrame.setCurrentSeller(sellerProfile);
                }

                refreshSummaryList(storeName, ownerName, email, phone, address);

                JOptionPane.showMessageDialog(this,
                        "Seller account information saved successfully!",
                        "Success",
                        JOptionPane.INFORMATION_MESSAGE);
            } catch (SQLException ex) {
                JOptionPane.showMessageDialog(this,
                        "Database error: " + ex.getMessage(),
                        "Error",
                        JOptionPane.ERROR_MESSAGE);
            }

        } else if (e.getSource() == btnClear) {
            txtStoreName.setText("");
            txtOwnerName.setText("");
            txtEmail.setText("");
            txtPhone.setText("");
            txtAddress.setText("");

            accountListData.clear();
            accountModel.clear();
            accountList.clearSelection();

            JOptionPane.showMessageDialog(this,
                    "All fields have been cleared!");
        }
    }
}