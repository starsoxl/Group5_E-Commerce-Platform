package gui.admin;

import java.awt.Color;
import java.awt.Font;
import java.awt.event.ComponentAdapter;
import java.awt.event.ComponentEvent;
import java.sql.SQLException;

import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTabbedPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.table.DefaultTableModel;

import db.DatabaseManager;
import gui.MainFrame;
import gui.seller.Product;
import gui.seller.Seller;
import model.Account;
import model.Voucher;

/** Admin-only management portal for Vouchers, User Moderation, Product Moderation, and Seller Moderation. */
public class Vouchers extends JPanel {
    private final MainFrame mainFrame;
    private final Color bgBeige = new Color(249, 245, 237);
    private final Color maroon = new Color(125, 39, 55);
    private final Color gold = new Color(239, 190, 75);

    // Voucher controls
    private JTextField txtCode, txtDescription, txtDiscountValue, txtMinSpend, txtMaxDiscount, txtUsageLimit;
    private JComboBox<String> cmbDiscountType, cmbCategory;
    private JCheckBox chkActive;
    private DefaultTableModel voucherModel;
    private JTable voucherTable;

    // User moderation controls
    private DefaultTableModel userModel;
    private JTable userTable;
    private JTextField txtUserSearch;

    // Product moderation controls
    private DefaultTableModel productModel;
    private JTable productTable;
    private JTextField txtProductSearch;

    // Seller moderation controls
    private DefaultTableModel sellerModel;
    private JTable sellerTable;
    private JTextField txtSellerSearch;

    public Vouchers() { this(null); }

    public Vouchers(MainFrame mainFrame) {
        this.mainFrame = mainFrame;
        setLayout(null);
        setBackground(bgBeige);

        JPanel topBar = new JPanel(null);
        topBar.setBackground(maroon);
        topBar.setBounds(0, 0, 1280, 70);
        add(topBar);

        JLabel title = new JLabel("Shippidie | Admin Portal (Vouchers & Content Moderation)");
        title.setFont(new Font("Serif", Font.BOLD, 23));
        title.setForeground(Color.WHITE);
        title.setBounds(22, 15, 700, 40);
        topBar.add(title);

        JButton btnRefreshAll = new JButton("Refresh Data");
        btnRefreshAll.setBounds(815, 18, 130, 34);
        btnRefreshAll.addActionListener(e -> refreshAllTables());
        topBar.add(btnRefreshAll);

        JButton btnBuyerView = new JButton("Preview Storefront");
        btnBuyerView.setBounds(960, 18, 145, 34);
        btnBuyerView.addActionListener(e -> {
            if (this.mainFrame != null) this.mainFrame.showScreen("HOME");
        });
        topBar.add(btnBuyerView);

        JButton btnLogout = new JButton("Log Out");
        btnLogout.setBounds(1115, 18, 125, 34);
        btnLogout.addActionListener(e -> {
            if (this.mainFrame != null) this.mainFrame.logout();
        });
        topBar.add(btnLogout);

        JTabbedPane tabs = new JTabbedPane();
        tabs.setFont(new Font("Arial", Font.BOLD, 14));
        tabs.setBounds(20, 82, 1240, 618);
        tabs.addTab("1. Voucher Management", buildVouchersTab());
        tabs.addTab("2. User Moderation", buildUsersTab());
        tabs.addTab("3. Product Moderation", buildProductsTab());
        tabs.addTab("4. Seller Moderation", buildSellersTab());
        add(tabs);

        addComponentListener(new ComponentAdapter() {
            @Override
            public void componentShown(ComponentEvent e) {
                if (!verifyAdminAccess()) return;
                refreshAllTables();
            }
        });

        refreshAllTables();
    }

    private boolean verifyAdminAccess() {
        if (mainFrame == null) return true;
        Account current = mainFrame.getCurrentUser();
        if (current == null || !"ADMIN".equalsIgnoreCase(current.getRole())) {
            JOptionPane.showMessageDialog(this,
                    "Access denied. Only ADMIN accounts may open the Admin Portal.",
                    "Unauthorized Access", JOptionPane.ERROR_MESSAGE);
            mainFrame.showScreen(current == null ? "LOGIN" : "HOME");
            return false;
        }
        return true;
    }

    private void refreshAllTables() {
        loadVouchersTable();
        loadUsersTable("");
        loadProductsTable("");
        loadSellersTable("");
    }

    // =========================================================================
    // TAB 1: VOUCHERS
    // =========================================================================

    private JPanel buildVouchersTab() {
        JPanel panel = new JPanel(null);
        panel.setBackground(bgBeige);

        JPanel form = new JPanel(null);
        form.setBackground(Color.WHITE);
        form.setBounds(10, 10, 385, 565);
        panel.add(form);

        JLabel title = new JLabel("Create / Edit Voucher");
        title.setFont(new Font("Arial", Font.BOLD, 18));
        title.setForeground(maroon);
        title.setBounds(18, 12, 350, 26);
        form.add(title);

        txtCode = new JTextField();
        txtDescription = new JTextField();
        cmbDiscountType = new JComboBox<>(new String[]{"Select discount type", "FIXED", "PERCENT"});
        txtDiscountValue = new JTextField();
        txtMinSpend = new JTextField();
        txtMaxDiscount = new JTextField();
        txtUsageLimit = new JTextField();

        String[] categories = new String[DatabaseManager.SHOPPING_CATEGORIES.length + 2];
        categories[0] = "Select category";
        categories[1] = "ALL";
        System.arraycopy(DatabaseManager.SHOPPING_CATEGORIES, 0, categories, 2, DatabaseManager.SHOPPING_CATEGORIES.length);
        cmbCategory = new JComboBox<>(categories);

        chkActive = new JCheckBox("Voucher is Active / Available", true);
        chkActive.setBackground(Color.WHITE);

        addField(form, "Voucher Code:", txtCode, 18, 48);
        addField(form, "Description:", txtDescription, 18, 100);
        addField(form, "Discount Type:", cmbDiscountType, 18, 152);
        addField(form, "Amount / % Value:", txtDiscountValue, 18, 204);
        addField(form, "Min Spend (PHP):", txtMinSpend, 18, 256);
        addField(form, "Max Discount Cap (0 = None):", txtMaxDiscount, 18, 308);
        addField(form, "Usage Limit:", txtUsageLimit, 18, 360);
        addField(form, "Applies To:", cmbCategory, 18, 412);

        chkActive.setBounds(18, 466, 330, 26);
        form.add(chkActive);

        JButton btnSave = new JButton("Save Voucher");
        btnSave.setBounds(18, 505, 165, 36);
        btnSave.setBackground(gold);
        btnSave.addActionListener(e -> saveVoucherFromForm());
        form.add(btnSave);

        JButton btnClear = new JButton("Clear");
        btnClear.setBounds(195, 505, 165, 36);
        btnClear.addActionListener(e -> clearForm());
        form.add(btnClear);

        JPanel card = new JPanel(null);
        card.setBackground(Color.WHITE);
        card.setBounds(410, 10, 815, 565);
        panel.add(card);

        JLabel lblList = new JLabel("Configured Vouchers & Availabilities");
        lblList.setFont(new Font("Arial", Font.BOLD, 18));
        lblList.setForeground(maroon);
        lblList.setBounds(18, 12, 500, 26);
        card.add(lblList);

        String[] columns = {"Code", "Type", "Value", "Min Spend", "Max Cap", "Used / Limit", "Category", "Status"};
        voucherModel = new DefaultTableModel(columns, 0) {
            @Override public boolean isCellEditable(int row, int column) { return false; }
        };
        voucherTable = new JTable(voucherModel);
        voucherTable.setRowHeight(26);
        voucherTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        voucherTable.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) populateFormFromSelectedRow();
        });

        JScrollPane scrollPane = new JScrollPane(voucherTable);
        scrollPane.setBounds(18, 48, 780, 440);
        card.add(scrollPane);

        JButton btnToggle = new JButton("Toggle Active / Inactive");
        btnToggle.setBounds(385, 505, 205, 36);
        btnToggle.addActionListener(e -> toggleSelectedVoucher());
        card.add(btnToggle);

        JButton btnDelete = new JButton("Delete Selected");
        btnDelete.setBounds(605, 505, 190, 36);
        btnDelete.setBackground(new Color(185, 45, 45));
        btnDelete.setForeground(Color.WHITE);
        btnDelete.addActionListener(e -> deleteSelectedVoucher());
        card.add(btnDelete);

        return panel;
    }

    private void addField(JPanel panel, String labelText, java.awt.Component component, int x, int y) {
        JLabel label = new JLabel(labelText);
        label.setFont(new Font("Arial", Font.BOLD, 12));
        label.setBounds(x, y, 345, 18);
        panel.add(label);
        component.setBounds(x, y + 19, 345, 26);
        panel.add(component);
    }

    private void loadVouchersTable() {
        voucherModel.setRowCount(0);
        for (Voucher voucher : DatabaseManager.loadAllVouchers()) {
            String value = "PERCENT".equals(voucher.getDiscountType())
                    ? String.format("%.0f%%", voucher.getDiscountValue())
                    : String.format("PHP %.2f", voucher.getDiscountValue());
            voucherModel.addRow(new Object[]{
                    voucher.getCode(), voucher.getDiscountType(), value,
                    String.format("PHP %.2f", voucher.getMinSpend()),
                    voucher.getMaxDiscount() > 0 ? String.format("PHP %.2f", voucher.getMaxDiscount()) : "None",
                    voucher.getUsedCount() + " / " + voucher.getUsageLimit(),
                    voucher.getApplicableCategory(),
                    voucher.isActive() ? "ACTIVE" : "INACTIVE"
            });
        }
    }

    private void populateFormFromSelectedRow() {
        int row = voucherTable.getSelectedRow();
        if (row < 0) return;
        String code = String.valueOf(voucherModel.getValueAt(row, 0));
        for (Voucher voucher : DatabaseManager.loadAllVouchers()) {
            if (voucher.getCode().equalsIgnoreCase(code)) {
                txtCode.setText(voucher.getCode());
                txtDescription.setText(voucher.getDescription());
                cmbDiscountType.setSelectedItem(voucher.getDiscountType());
                txtDiscountValue.setText(String.valueOf(voucher.getDiscountValue()));
                txtMinSpend.setText(String.valueOf(voucher.getMinSpend()));
                txtMaxDiscount.setText(String.valueOf(voucher.getMaxDiscount()));
                txtUsageLimit.setText(String.valueOf(voucher.getUsageLimit()));
                cmbCategory.setSelectedItem(voucher.getApplicableCategory());
                chkActive.setSelected(voucher.isActive());
                break;
            }
        }
    }

    private void saveVoucherFromForm() {
        if (!verifyAdminAccess()) return;
        String code = txtCode.getText().trim().toUpperCase();
        String description = txtDescription.getText().trim();
        if (code.isEmpty() || description.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Voucher code and description are required.");
            return;
        }
        if ("Select discount type".equals(cmbDiscountType.getSelectedItem())
                || "Select category".equals(cmbCategory.getSelectedItem())) {
            JOptionPane.showMessageDialog(this, "Select a discount type and category.");
            return;
        }
        try {
            double value = Double.parseDouble(txtDiscountValue.getText().trim());
            double minimum = Double.parseDouble(txtMinSpend.getText().trim());
            double maximum = Double.parseDouble(txtMaxDiscount.getText().trim());
            int limit = Integer.parseInt(txtUsageLimit.getText().trim());
            if (value <= 0 || limit <= 0 || minimum < 0 || maximum < 0) throw new NumberFormatException();

            Voucher voucher = new Voucher(code, description, String.valueOf(cmbDiscountType.getSelectedItem()),
                    value, minimum, maximum, limit, 0, String.valueOf(cmbCategory.getSelectedItem()), chkActive.isSelected());
            DatabaseManager.saveVoucher(voucher);
            loadVouchersTable();
            clearForm();
            JOptionPane.showMessageDialog(this, "Voucher saved to MySQL database.");
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Enter valid positive numbers for discount/limit and non-negative numbers for min/max.",
                    "Invalid Number", JOptionPane.WARNING_MESSAGE);
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Database Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void toggleSelectedVoucher() {
        if (!verifyAdminAccess()) return;
        int row = voucherTable.getSelectedRow();
        if (row < 0) { JOptionPane.showMessageDialog(this, "Select a voucher row first."); return; }
        String code = String.valueOf(voucherModel.getValueAt(row, 0));
        boolean active = "ACTIVE".equals(voucherModel.getValueAt(row, 7));
        try {
            DatabaseManager.toggleVoucherActive(code, !active);
            loadVouchersTable();
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage());
        }
    }

    private void deleteSelectedVoucher() {
        if (!verifyAdminAccess()) return;
        int row = voucherTable.getSelectedRow();
        if (row < 0) { JOptionPane.showMessageDialog(this, "Select a voucher row to delete."); return; }
        String code = String.valueOf(voucherModel.getValueAt(row, 0));
        int confirm = JOptionPane.showConfirmDialog(this, "Delete voucher " + code + "?", "Confirm Delete", JOptionPane.YES_NO_OPTION);
        if (confirm != JOptionPane.YES_OPTION) return;
        try {
            DatabaseManager.deleteVoucher(code);
            loadVouchersTable();
            clearForm();
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage());
        }
    }

    private void clearForm() {
        txtCode.setText("");
        txtDescription.setText("");
        cmbDiscountType.setSelectedIndex(0);
        txtDiscountValue.setText("");
        txtMinSpend.setText("");
        txtMaxDiscount.setText("");
        txtUsageLimit.setText("");
        cmbCategory.setSelectedIndex(0);
        chkActive.setSelected(true);
        voucherTable.clearSelection();
    }

    // =========================================================================
    // TAB 2: USER MODERATION (Check Usernames & Enforce Rules)
    // =========================================================================

    private JPanel buildUsersTab() {
        JPanel panel = new JPanel(null);
        panel.setBackground(Color.WHITE);

        JLabel lblTitle = new JLabel("Registered Accounts & Username Compliance");
        lblTitle.setFont(new Font("Arial", Font.BOLD, 18));
        lblTitle.setForeground(maroon);
        lblTitle.setBounds(20, 14, 480, 28);
        panel.add(lblTitle);

        JLabel lblSearch = new JLabel("Filter:");
        lblSearch.setBounds(680, 16, 45, 26);
        panel.add(lblSearch);

        txtUserSearch = new JTextField();
        txtUserSearch.setBounds(725, 16, 260, 28);
        panel.add(txtUserSearch);

        JButton btnSearch = new JButton("Search");
        btnSearch.setBounds(995, 16, 95, 28);
        btnSearch.addActionListener(e -> loadUsersTable(txtUserSearch.getText()));
        panel.add(btnSearch);

        JButton btnReset = new JButton("Show All");
        btnReset.setBounds(1100, 16, 105, 28);
        btnReset.addActionListener(e -> { txtUserSearch.setText(""); loadUsersTable(""); });
        panel.add(btnReset);

        String[] cols = {"User ID", "Username", "Full Name", "Email", "Phone", "Role"};
        userModel = new DefaultTableModel(cols, 0) {
            @Override public boolean isCellEditable(int row, int column) { return false; }
        };
        userTable = new JTable(userModel);
        userTable.setRowHeight(26);
        userTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        JScrollPane scroll = new JScrollPane(userTable);
        scroll.setBounds(20, 56, 1185, 455);
        panel.add(scroll);

        JButton btnRename = new JButton("Rename Violating Username");
        btnRename.setBounds(690, 526, 250, 36);
        btnRename.setBackground(gold);
        btnRename.addActionListener(e -> renameSelectedUsername());
        panel.add(btnRename);

        JButton btnDeleteUser = new JButton("Delete Violating Account");
        btnDeleteUser.setBounds(955, 526, 250, 36);
        btnDeleteUser.setBackground(new Color(185, 45, 45));
        btnDeleteUser.setForeground(Color.WHITE);
        btnDeleteUser.addActionListener(e -> deleteSelectedUser());
        panel.add(btnDeleteUser);

        return panel;
    }

    private void loadUsersTable(String keyword) {
        userModel.setRowCount(0);
        String q = keyword == null ? "" : keyword.trim().toLowerCase();
        for (Account acc : DatabaseManager.loadAllUsers()) {
            if (!q.isEmpty()
                    && !acc.getUserId().toLowerCase().contains(q)
                    && !acc.getUsername().toLowerCase().contains(q)
                    && !acc.getFullName().toLowerCase().contains(q)
                    && !acc.getEmail().toLowerCase().contains(q)) {
                continue;
            }
            userModel.addRow(new Object[]{
                    acc.getUserId(), acc.getUsername(), acc.getFullName(),
                    acc.getEmail(), acc.getPhone(), acc.getRole()
            });
        }
    }

    private void renameSelectedUsername() {
        if (!verifyAdminAccess()) return;
        int row = userTable.getSelectedRow();
        if (row < 0) { JOptionPane.showMessageDialog(this, "Select a user account first."); return; }
        String userId = String.valueOf(userModel.getValueAt(row, 0));
        String currentUsername = String.valueOf(userModel.getValueAt(row, 1));
        String replacement = JOptionPane.showInputDialog(this,
                "Enter a compliant replacement username for " + userId + " (current: " + currentUsername + "):",
                "user_" + userId.toLowerCase().replace("-", ""));
        if (replacement == null || replacement.trim().isEmpty()) return;
        try {
            DatabaseManager.updateUsernameByAdmin(userId, replacement.trim());
            loadUsersTable(txtUserSearch.getText());
            loadSellersTable(txtSellerSearch.getText());
            JOptionPane.showMessageDialog(this, "Username updated for " + userId + ".");
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void deleteSelectedUser() {
        if (!verifyAdminAccess()) return;
        int row = userTable.getSelectedRow();
        if (row < 0) { JOptionPane.showMessageDialog(this, "Select a user account first."); return; }
        String userId = String.valueOf(userModel.getValueAt(row, 0));
        String username = String.valueOf(userModel.getValueAt(row, 1));
        if ("USR-001".equalsIgnoreCase(userId)) {
            JOptionPane.showMessageDialog(this, "The primary Admin account (USR-001) cannot be deleted.");
            return;
        }
        int confirm = JOptionPane.showConfirmDialog(this,
                "Permanently delete account " + userId + " (" + username + ") and its associated store/cart data?",
                "Confirm Account Removal", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        if (confirm != JOptionPane.YES_OPTION) return;
        try {
            DatabaseManager.deleteUserByAdmin(userId);
            loadUsersTable(txtUserSearch.getText());
            loadSellersTable(txtSellerSearch.getText());
            loadProductsTable(txtProductSearch.getText());
            if (mainFrame != null) mainFrame.reloadProductCatalog();
            JOptionPane.showMessageDialog(this, "Account " + userId + " removed.");
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    // =========================================================================
    // TAB 3: PRODUCT MODERATION (Check Listings for Rule Violations / Indecency)
    // =========================================================================

    private JPanel buildProductsTab() {
        JPanel panel = new JPanel(null);
        panel.setBackground(Color.WHITE);

        JLabel lblTitle = new JLabel("Listed Products & Content Compliance Review");
        lblTitle.setFont(new Font("Arial", Font.BOLD, 18));
        lblTitle.setForeground(maroon);
        lblTitle.setBounds(20, 14, 520, 28);
        panel.add(lblTitle);

        JLabel lblSearch = new JLabel("Filter:");
        lblSearch.setBounds(680, 16, 45, 26);
        panel.add(lblSearch);

        txtProductSearch = new JTextField();
        txtProductSearch.setBounds(725, 16, 260, 28);
        panel.add(txtProductSearch);

        JButton btnSearch = new JButton("Search");
        btnSearch.setBounds(995, 16, 95, 28);
        btnSearch.addActionListener(e -> loadProductsTable(txtProductSearch.getText()));
        panel.add(btnSearch);

        JButton btnReset = new JButton("Show All");
        btnReset.setBounds(1100, 16, 105, 28);
        btnReset.addActionListener(e -> { txtProductSearch.setText(""); loadProductsTable(""); });
        panel.add(btnReset);

        String[] cols = {"Product ID", "Seller ID", "Product Name", "Category", "Price (PHP)", "Stock", "Description"};
        productModel = new DefaultTableModel(cols, 0) {
            @Override public boolean isCellEditable(int row, int column) { return false; }
        };
        productTable = new JTable(productModel);
        productTable.setRowHeight(26);
        productTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        JScrollPane scroll = new JScrollPane(productTable);
        scroll.setBounds(20, 56, 1185, 455);
        panel.add(scroll);

        JButton btnInspect = new JButton("Inspect Full Listing Details");
        btnInspect.setBounds(670, 526, 250, 36);
        btnInspect.setBackground(gold);
        btnInspect.addActionListener(e -> inspectSelectedProduct());
        panel.add(btnInspect);

        JButton btnRemoveProduct = new JButton("Remove Violating Product");
        btnRemoveProduct.setBounds(935, 526, 270, 36);
        btnRemoveProduct.setBackground(new Color(185, 45, 45));
        btnRemoveProduct.setForeground(Color.WHITE);
        btnRemoveProduct.addActionListener(e -> removeSelectedProduct());
        panel.add(btnRemoveProduct);

        return panel;
    }

    private void loadProductsTable(String keyword) {
        productModel.setRowCount(0);
        String q = keyword == null ? "" : keyword.trim().toLowerCase();
        for (Product p : DatabaseManager.loadAllProducts()) {
            if (!q.isEmpty()
                    && !p.getId().toLowerCase().contains(q)
                    && !p.getSellerId().toLowerCase().contains(q)
                    && !p.getName().toLowerCase().contains(q)
                    && !p.getCategory().toLowerCase().contains(q)
                    && !p.getDescription().toLowerCase().contains(q)) {
                continue;
            }
            productModel.addRow(new Object[]{
                    p.getId(), p.getSellerId(), p.getName(), p.getCategory(),
                    String.format("PHP %.2f", p.getPrice()), p.getStock(), p.getDescription()
            });
        }
    }

    private void inspectSelectedProduct() {
        int row = productTable.getSelectedRow();
        if (row < 0) { JOptionPane.showMessageDialog(this, "Select a product row first."); return; }
        String productId = String.valueOf(productModel.getValueAt(row, 0));
        Product p = DatabaseManager.loadProductById(productId);
        if (p == null) return;
        String details = "Product ID: " + p.getId()
                + "\nSeller ID: " + p.getSellerId()
                + "\nName: " + p.getName()
                + "\nCategory: " + p.getCategory()
                + "\nPrice: PHP " + String.format("%.2f", p.getPrice())
                + "\nStock: " + p.getStock()
                + "\nColors/Variants: " + (p.getColors().isEmpty() ? "None" : p.getColors())
                + "\nImage Path: " + (p.getImagePath().isEmpty() ? "None" : p.getImagePath())
                + "\n\nDescription:\n" + p.getDescription();
        JOptionPane.showMessageDialog(this, details, "Product Moderation Inspection", JOptionPane.INFORMATION_MESSAGE);
    }

    private void removeSelectedProduct() {
        if (!verifyAdminAccess()) return;
        int row = productTable.getSelectedRow();
        if (row < 0) { JOptionPane.showMessageDialog(this, "Select a product row to remove."); return; }
        String productId = String.valueOf(productModel.getValueAt(row, 0));
        String name = String.valueOf(productModel.getValueAt(row, 2));
        int confirm = JOptionPane.showConfirmDialog(this,
                "Remove product " + productId + " (" + name + ") for policy/decency violation?",
                "Confirm Product Removal", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        if (confirm != JOptionPane.YES_OPTION) return;
        try {
            DatabaseManager.deleteProduct(productId);
            loadProductsTable(txtProductSearch.getText());
            if (mainFrame != null) mainFrame.reloadProductCatalog();
            JOptionPane.showMessageDialog(this, "Product " + productId + " has been removed from the platform.");
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    // =========================================================================
    // TAB 4: SELLER MODERATION (Store Name Compliance & Seller Removal)
    // =========================================================================

    private JPanel buildSellersTab() {
        JPanel panel = new JPanel(null);
        panel.setBackground(Color.WHITE);

        JLabel lblTitle = new JLabel("Registered Seller Stores & Store Name Compliance");
        lblTitle.setFont(new Font("Arial", Font.BOLD, 18));
        lblTitle.setForeground(maroon);
        lblTitle.setBounds(20, 14, 520, 28);
        panel.add(lblTitle);

        JLabel lblSearch = new JLabel("Filter:");
        lblSearch.setBounds(680, 16, 45, 26);
        panel.add(lblSearch);

        txtSellerSearch = new JTextField();
        txtSellerSearch.setBounds(725, 16, 260, 28);
        panel.add(txtSellerSearch);

        JButton btnSearch = new JButton("Search");
        btnSearch.setBounds(995, 16, 95, 28);
        btnSearch.addActionListener(e -> loadSellersTable(txtSellerSearch.getText()));
        panel.add(btnSearch);

        JButton btnReset = new JButton("Show All");
        btnReset.setBounds(1100, 16, 105, 28);
        btnReset.addActionListener(e -> { txtSellerSearch.setText(""); loadSellersTable(""); });
        panel.add(btnReset);

        String[] cols = {"Seller ID", "Store Name", "Owner Name", "Email", "Phone", "Store Address"};
        sellerModel = new DefaultTableModel(cols, 0) {
            @Override public boolean isCellEditable(int row, int column) { return false; }
        };
        sellerTable = new JTable(sellerModel);
        sellerTable.setRowHeight(26);
        sellerTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        JScrollPane scroll = new JScrollPane(sellerTable);
        scroll.setBounds(20, 56, 1185, 455);
        panel.add(scroll);

        JButton btnRenameStore = new JButton("Rename Violating Store Name");
        btnRenameStore.setBounds(670, 526, 265, 36);
        btnRenameStore.setBackground(gold);
        btnRenameStore.addActionListener(e -> renameSelectedSellerStore());
        panel.add(btnRenameStore);

        JButton btnDeleteSeller = new JButton("Delete Violating Seller");
        btnDeleteSeller.setBounds(950, 526, 255, 36);
        btnDeleteSeller.setBackground(new Color(185, 45, 45));
        btnDeleteSeller.setForeground(Color.WHITE);
        btnDeleteSeller.addActionListener(e -> deleteSelectedSeller());
        panel.add(btnDeleteSeller);

        return panel;
    }

    private void loadSellersTable(String keyword) {
        if (sellerModel == null) return;
        sellerModel.setRowCount(0);
        String q = keyword == null ? "" : keyword.trim().toLowerCase();
        for (Seller s : DatabaseManager.loadAllSellers()) {
            if (!q.isEmpty()
                    && !s.getSellerId().toLowerCase().contains(q)
                    && !s.getStoreName().toLowerCase().contains(q)
                    && !s.getOwnerName().toLowerCase().contains(q)
                    && !s.getEmail().toLowerCase().contains(q)
                    && !s.getAddress().toLowerCase().contains(q)) {
                continue;
            }
            sellerModel.addRow(new Object[]{
                    s.getSellerId(), s.getStoreName(), s.getOwnerName(),
                    s.getEmail(), s.getPhone(), s.getAddress()
            });
        }
    }

    private void renameSelectedSellerStore() {
        if (!verifyAdminAccess()) return;
        int row = sellerTable.getSelectedRow();
        if (row < 0) { JOptionPane.showMessageDialog(this, "Select a seller store row first."); return; }
        String sellerId = String.valueOf(sellerModel.getValueAt(row, 0));
        String currentStore = String.valueOf(sellerModel.getValueAt(row, 1));
        String replacement = JOptionPane.showInputDialog(this,
                "Enter a compliant replacement store name for " + sellerId + " (current: " + currentStore + "):",
                "Store_" + sellerId.toLowerCase().replace("-", ""));
        if (replacement == null || replacement.trim().isEmpty()) return;
        try {
            DatabaseManager.renameSellerStoreByAdmin(sellerId, replacement.trim());
            loadSellersTable(txtSellerSearch.getText());
            JOptionPane.showMessageDialog(this, "Store name updated for " + sellerId + ".");
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void deleteSelectedSeller() {
        if (!verifyAdminAccess()) return;
        int row = sellerTable.getSelectedRow();
        if (row < 0) { JOptionPane.showMessageDialog(this, "Select a seller store row first."); return; }
        String sellerId = String.valueOf(sellerModel.getValueAt(row, 0));
        String storeName = String.valueOf(sellerModel.getValueAt(row, 1));
        int confirm = JOptionPane.showConfirmDialog(this,
                "Delete seller store " + sellerId + " (" + storeName + ") and all of its listed products?\n"
                + "(The linked user account will remain active as a BUYER.)",
                "Confirm Seller Removal", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        if (confirm != JOptionPane.YES_OPTION) return;
        try {
            DatabaseManager.deleteSellerByAdmin(sellerId);
            loadSellersTable(txtSellerSearch.getText());
            loadUsersTable(txtUserSearch.getText());
            loadProductsTable(txtProductSearch.getText());
            if (mainFrame != null) mainFrame.reloadProductCatalog();
            JOptionPane.showMessageDialog(this, "Seller " + sellerId + " (" + storeName + ") removed.");
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
}