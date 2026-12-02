package gui.admin;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.sql.SQLException;
import java.util.List;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;

import db.DatabaseManager;
import gui.MainFrame;
import model.Voucher;

public class Vouchers extends JPanel {

    private final MainFrame mainFrame;
    private final Color bgBeige = new Color(249, 245, 237);
    private final Color maroon = new Color(125, 39, 55);
    private final Color gold = new Color(239, 190, 75);

    private JTextField txtCode;
    private JTextField txtDescription;
    private JComboBox<String> cmbDiscountType;
    private JTextField txtDiscountValue;
    private JTextField txtMinSpend;
    private JTextField txtMaxDiscount;
    private JTextField txtUsageLimit;
    private JComboBox<String> cmbCategory;
    private JCheckBox chkActive;

    private DefaultTableModel tableModel;
    private JTable voucherTable;

    public Vouchers() {
        this(null);
    }

    public Vouchers(MainFrame mainFrame) {
        this.mainFrame = mainFrame;

        setLayout(new BorderLayout(16, 16));
        setBackground(bgBeige);
        setBorder(new EmptyBorder(20, 26, 22, 26));

        // Top Header Bar
        JPanel topBar = new JPanel(new BorderLayout());
        topBar.setBackground(maroon);
        topBar.setBorder(new EmptyBorder(14, 20, 14, 20));

        JLabel lblTitle = new JLabel("Shippiedie | Admin Voucher Management");
        lblTitle.setFont(new Font("Serif", Font.BOLD, 24));
        lblTitle.setForeground(Color.WHITE);

        JPanel navButtons = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        navButtons.setOpaque(false);

        JButton btnBuyerView = new JButton("Preview Storefront");
        btnBuyerView.setBackground(Color.WHITE);
        btnBuyerView.setForeground(maroon);
        btnBuyerView.setFont(new Font("Arial", Font.BOLD, 12));
        btnBuyerView.setFocusPainted(false);
        btnBuyerView.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btnBuyerView.addActionListener(e -> {
            if (mainFrame != null) {
                mainFrame.showScreen("HOME");
            }
        });

        JButton btnLogout = new JButton("Log Out");
        btnLogout.setBackground(gold);
        btnLogout.setForeground(Color.BLACK);
        btnLogout.setFont(new Font("Arial", Font.BOLD, 12));
        btnLogout.setFocusPainted(false);
        btnLogout.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btnLogout.addActionListener(e -> {
            if (mainFrame != null) {
                mainFrame.logout();
            }
        });

        navButtons.add(btnBuyerView);
        navButtons.add(btnLogout);
        topBar.add(lblTitle, BorderLayout.WEST);
        topBar.add(navButtons, BorderLayout.EAST);
        add(topBar, BorderLayout.NORTH);

        // Main Split: Left Form + Right Table
        JPanel content = new JPanel(new BorderLayout(18, 0));
        content.setOpaque(false);

        content.add(buildFormPanel(), BorderLayout.WEST);
        content.add(buildTablePanel(), BorderLayout.CENTER);

        add(content, BorderLayout.CENTER);
        loadVouchersTable();
    }

    private JPanel buildFormPanel() {
        JPanel card = new JPanel(new GridBagLayout());
        card.setPreferredSize(new Dimension(390, 560));
        card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(220, 214, 200)),
                new EmptyBorder(16, 18, 16, 18)
        ));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1.0;

        txtCode = new JTextField();
        txtDescription = new JTextField();
        cmbDiscountType = new JComboBox<>(new String[]{"FIXED", "PERCENT"});
        txtDiscountValue = new JTextField("50");
        txtMinSpend = new JTextField("300");
        txtMaxDiscount = new JTextField("0");
        txtUsageLimit = new JTextField("100");

        String[] categories = new String[DatabaseManager.SHOPPING_CATEGORIES.length + 1];
        categories[0] = "ALL";
        System.arraycopy(DatabaseManager.SHOPPING_CATEGORIES, 0, categories, 1, DatabaseManager.SHOPPING_CATEGORIES.length);
        cmbCategory = new JComboBox<>(categories);

        chkActive = new JCheckBox("Voucher is Active / Available", true);
        chkActive.setBackground(Color.WHITE);

        int r = 0;
        JLabel lblFormTitle = new JLabel("Create / Edit Voucher");
        lblFormTitle.setFont(new Font("Arial", Font.BOLD, 17));
        lblFormTitle.setForeground(maroon);
        gbc.gridx = 0; gbc.gridy = r++; gbc.gridwidth = 2;
        card.add(lblFormTitle, gbc);

        gbc.gridwidth = 1;
        addRow(card, gbc, r++, "Voucher Code:", txtCode);
        addRow(card, gbc, r++, "Description:", txtDescription);
        addRow(card, gbc, r++, "Discount Type:", cmbDiscountType);
        addRow(card, gbc, r++, "Amount / % Value:", txtDiscountValue);
        addRow(card, gbc, r++, "Min Spend (PHP):", txtMinSpend);
        addRow(card, gbc, r++, "Max Discount Cap:", txtMaxDiscount);
        addRow(card, gbc, r++, "Usage Limit:", txtUsageLimit);
        addRow(card, gbc, r++, "Applies To:", cmbCategory);

        gbc.gridx = 0; gbc.gridy = r++; gbc.gridwidth = 2;
        card.add(chkActive, gbc);

        JPanel btnGrid = new JPanel(new FlowLayout(FlowLayout.CENTER, 8, 4));
        btnGrid.setOpaque(false);

        JButton btnSave = new JButton("Save Voucher");
        btnSave.setBackground(gold);
        btnSave.setFont(new Font("Arial", Font.BOLD, 13));
        btnSave.setFocusPainted(false);
        btnSave.addActionListener(e -> saveVoucherFromForm());

        JButton btnClear = new JButton("Clear");
        btnClear.setFont(new Font("Arial", Font.BOLD, 13));
        btnClear.setFocusPainted(false);
        btnClear.addActionListener(e -> clearForm());

        btnGrid.add(btnSave);
        btnGrid.add(btnClear);

        gbc.gridy = r;
        card.add(btnGrid, gbc);

        return card;
    }

    private void addRow(JPanel panel, GridBagConstraints gbc, int row, String label, java.awt.Component comp) {
        gbc.gridx = 0; gbc.gridy = row; gbc.weightx = 0.42;
        JLabel lbl = new JLabel(label);
        lbl.setFont(new Font("Arial", Font.BOLD, 12));
        panel.add(lbl, gbc);

        gbc.gridx = 1; gbc.weightx = 0.58;
        panel.add(comp, gbc);
    }

    private JPanel buildTablePanel() {
        JPanel card = new JPanel(new BorderLayout(10, 12));
        card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(220, 214, 200)),
                new EmptyBorder(16, 18, 16, 18)
        ));

        JLabel lblList = new JLabel("Configured Vouchers & Availabilities");
        lblList.setFont(new Font("Arial", Font.BOLD, 17));
        lblList.setForeground(maroon);
        card.add(lblList, BorderLayout.NORTH);

        String[] cols = {"Code", "Type", "Value", "Min Spend", "Max Cap", "Used / Limit", "Category", "Status"};
        tableModel = new DefaultTableModel(cols, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        voucherTable = new JTable(tableModel);
        voucherTable.setRowHeight(26);
        voucherTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        voucherTable.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                populateFormFromSelectedRow();
            }
        });

        card.add(new JScrollPane(voucherTable), BorderLayout.CENTER);

        JPanel southActions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        southActions.setOpaque(false);

        JButton btnToggle = new JButton("Toggle Active / Inactive");
        btnToggle.setBackground(new Color(230, 234, 241));
        btnToggle.setFont(new Font("Arial", Font.BOLD, 12));
        btnToggle.setFocusPainted(false);
        btnToggle.addActionListener(e -> toggleSelectedVoucher());

        JButton btnDelete = new JButton("Delete Selected");
        btnDelete.setBackground(new Color(185, 45, 45));
        btnDelete.setForeground(Color.WHITE);
        btnDelete.setFont(new Font("Arial", Font.BOLD, 12));
        btnDelete.setFocusPainted(false);
        btnDelete.addActionListener(e -> deleteSelectedVoucher());

        southActions.add(btnToggle);
        southActions.add(btnDelete);
        card.add(southActions, BorderLayout.SOUTH);

        return card;
    }

    private void loadVouchersTable() {
        tableModel.setRowCount(0);
        List<Voucher> vouchers = DatabaseManager.loadAllVouchers();
        for (Voucher v : vouchers) {
            String valStr = "PERCENT".equals(v.getDiscountType())
                    ? String.format("%.0f%%", v.getDiscountValue())
                    : String.format("PHP %.2f", v.getDiscountValue());
            tableModel.addRow(new Object[]{
                v.getCode(),
                v.getDiscountType(),
                valStr,
                String.format("PHP %.2f", v.getMinSpend()),
                v.getMaxDiscount() > 0 ? String.format("PHP %.2f", v.getMaxDiscount()) : "None",
                v.getUsedCount() + " / " + v.getUsageLimit(),
                v.getApplicableCategory(),
                v.isActive() ? "ACTIVE" : "INACTIVE"
            });
        }
    }

    private void populateFormFromSelectedRow() {
        int row = voucherTable.getSelectedRow();
        if (row < 0) return;
        String code = tableModel.getValueAt(row, 0).toString();
        for (Voucher v : DatabaseManager.loadAllVouchers()) {
            if (v.getCode().equalsIgnoreCase(code)) {
                txtCode.setText(v.getCode());
                txtDescription.setText(v.getDescription());
                cmbDiscountType.setSelectedItem(v.getDiscountType());
                txtDiscountValue.setText(String.valueOf(v.getDiscountValue()));
                txtMinSpend.setText(String.valueOf(v.getMinSpend()));
                txtMaxDiscount.setText(String.valueOf(v.getMaxDiscount()));
                txtUsageLimit.setText(String.valueOf(v.getUsageLimit()));
                cmbCategory.setSelectedItem(v.getApplicableCategory());
                chkActive.setSelected(v.isActive());
                break;
            }
        }
    }

    private void saveVoucherFromForm() {
        String code = txtCode.getText().trim().toUpperCase();
        String desc = txtDescription.getText().trim();
        if (code.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Voucher code is required.", "Validation", JOptionPane.WARNING_MESSAGE);
            return;
        }
        try {
            double val = Double.parseDouble(txtDiscountValue.getText().trim());
            double min = Double.parseDouble(txtMinSpend.getText().trim());
            double max = Double.parseDouble(txtMaxDiscount.getText().trim());
            int limit = Integer.parseInt(txtUsageLimit.getText().trim());
            String type = (String) cmbDiscountType.getSelectedItem();
            String cat = (String) cmbCategory.getSelectedItem();

            if (val <= 0 || limit <= 0) {
                JOptionPane.showMessageDialog(this, "Discount value and usage limit must be greater than 0.",
                        "Validation", JOptionPane.WARNING_MESSAGE);
                return;
            }

            Voucher voucher = new Voucher(code, desc, type, val, min, max, limit, 0, cat, chkActive.isSelected());
            DatabaseManager.saveVoucher(voucher);
            loadVouchersTable();
            clearForm();
            JOptionPane.showMessageDialog(this, "Voucher '" + code + "' saved to database!");
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Please enter valid numbers for value, min spend, max cap, and limit.",
                    "Invalid Number", JOptionPane.WARNING_MESSAGE);
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Database error: " + ex.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void toggleSelectedVoucher() {
        int row = voucherTable.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Select a voucher row first.");
            return;
        }
        String code = tableModel.getValueAt(row, 0).toString();
        boolean currentlyActive = "ACTIVE".equals(tableModel.getValueAt(row, 7).toString());
        try {
            DatabaseManager.toggleVoucherActive(code, !currentlyActive);
            loadVouchersTable();
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Database error: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void deleteSelectedVoucher() {
        int row = voucherTable.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Select a voucher row to delete.");
            return;
        }
        String code = tableModel.getValueAt(row, 0).toString();
        try {
            DatabaseManager.deleteVoucher(code);
            loadVouchersTable();
            clearForm();
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Database error: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void clearForm() {
        txtCode.setText("");
        txtDescription.setText("");
        cmbDiscountType.setSelectedIndex(0);
        txtDiscountValue.setText("50");
        txtMinSpend.setText("300");
        txtMaxDiscount.setText("0");
        txtUsageLimit.setText("100");
        cmbCategory.setSelectedIndex(0);
        chkActive.setSelected(true);
        voucherTable.clearSelection();
    }
}