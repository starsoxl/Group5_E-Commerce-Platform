package gui.seller;

import java.awt.Color;
import java.awt.Font;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.io.File;
import java.sql.SQLException;
import java.util.LinkedList;

import javax.swing.DefaultListModel;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFileChooser;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.filechooser.FileNameExtensionFilter;

import db.DatabaseManager;
import db.IdGenerator;
import gui.MainFrame;

/** Seller product maintenance screen using the lesson's null-layout approach. */
public class ProductListing extends JPanel implements ActionListener {
    private final MainFrame mainFrame;
    private final LinkedList<Product> productList = new LinkedList<>();
    private final DefaultListModel<String> listModel = new DefaultListModel<>();
    private final JList<String> listProducts = new JList<>(listModel);
    private final JTextField txtName = new JTextField();
    private final JTextField txtPrice = new JTextField();
    private final JTextField txtStock = new JTextField();
    private final JTextField txtImagePath = new JTextField();
    private final JTextField txtColors = new JTextField();
    private final JComboBox<String> cmbCategory = new JComboBox<>(buildCategoryOptions());
    private final JTextArea txtDescription = new JTextArea();
    private final JButton btnAdd = new JButton("Add Product");
    private final JButton btnUpdate = new JButton("Update Product");
    private final JButton btnDelete = new JButton("Delete Product");
    private final JButton btnClear = new JButton("Clear Fields");
    private final JButton btnBrowseImage = new JButton("Browse");

    private static String[] buildCategoryOptions() {
        String[] options = new String[DatabaseManager.SHOPPING_CATEGORIES.length + 1];
        options[0] = "Select category";
        System.arraycopy(DatabaseManager.SHOPPING_CATEGORIES, 0, options, 1, DatabaseManager.SHOPPING_CATEGORIES.length);
        return options;
    }

    public ProductListing() { this(null); }

    public ProductListing(MainFrame mainFrame) {
        this.mainFrame = mainFrame;
        setLayout(null);
        setBackground(new Color(222, 213, 191));

        JLabel lblTitle = new JLabel("Product Listing");
        lblTitle.setFont(new Font("Arial", Font.BOLD, 24));
        lblTitle.setForeground(new Color(114, 42, 53));
        lblTitle.setBounds(25, 12, 400, 30);
        add(lblTitle);

        JLabel lblSubtitle = new JLabel("Add, update, and manage the products in your shop.");
        lblSubtitle.setBounds(25, 42, 500, 20);
        add(lblSubtitle);

        addField("Product Name", txtName, 25, 72, 300);
        addField("Category", cmbCategory, 25, 124, 300);
        addField("Price (PHP)", txtPrice, 25, 176, 300);
        addField("Stock", txtStock, 25, 228, 300);
        addField("Available Colors (comma-separated)", txtColors, 25, 280, 300);
        addField("Image Path", txtImagePath, 25, 332, 210);
        btnBrowseImage.setBounds(240, 352, 85, 26);
        btnBrowseImage.setFocusPainted(false);
        add(btnBrowseImage);

        JLabel lblDescription = new JLabel("Description");
        lblDescription.setBounds(25, 384, 300, 18);
        add(lblDescription);
        txtDescription.setLineWrap(true);
        txtDescription.setWrapStyleWord(true);
        JScrollPane descriptionScroll = new JScrollPane(txtDescription);
        descriptionScroll.setBounds(25, 404, 300, 72);
        add(descriptionScroll);

        styleButton(btnAdd, 25, 492, 145);
        styleButton(btnUpdate, 180, 492, 145);
        styleButton(btnDelete, 25, 534, 145);
        styleButton(btnClear, 180, 534, 145);

        JLabel lblProducts = new JLabel("Your Products");
        lblProducts.setFont(new Font("Arial", Font.BOLD, 18));
        lblProducts.setBounds(375, 72, 400, 24);
        add(lblProducts);
        JScrollPane productScroll = new JScrollPane(listProducts);
        productScroll.setBounds(375, 100, 490, 468);
        add(productScroll);

        btnAdd.addActionListener(this);
        btnUpdate.addActionListener(this);
        btnDelete.addActionListener(this);
        btnClear.addActionListener(this);
        btnBrowseImage.addActionListener(this);
        listProducts.addListSelectionListener(e -> { if (!e.getValueIsAdjusting()) loadSelectedProduct(); });
        loadProducts();
    }

    private void addField(String label, java.awt.Component field, int x, int y, int width) {
        JLabel lbl = new JLabel(label);
        lbl.setBounds(x, y, 320, 18);
        add(lbl);
        field.setBounds(x, y + 20, width, 26);
        add(field);
    }

    private void styleButton(JButton button, int x, int y, int width) {
        button.setBounds(x, y, width, 34);
        button.setBackground(new Color(114, 42, 53));
        button.setForeground(Color.WHITE);
        button.setFocusPainted(false);
        add(button);
    }

    public void loadProducts() {
        productList.clear();
        listModel.clear();
        if (mainFrame != null && mainFrame.getCurrentSeller() != null) {
            productList.addAll(DatabaseManager.loadProductsBySellerId(mainFrame.getCurrentSeller().getSellerId()));
        } else if (mainFrame == null) {
            productList.addAll(DatabaseManager.loadAllProducts());
        }
        for (Product product : productList) {
            listModel.addElement(product.getId() + " | " + product.getName()
                    + " | PHP " + String.format("%.2f", product.getPrice())
                    + " | Stock: " + product.getStock());
        }
    }

    private void loadSelectedProduct() {
        int index = listProducts.getSelectedIndex();
        if (index < 0 || index >= productList.size()) return;
        Product product = productList.get(index);
        txtName.setText(product.getName());
        txtPrice.setText(String.valueOf(product.getPrice()));
        txtStock.setText(String.valueOf(product.getStock()));
        txtImagePath.setText(product.getImagePath());
        txtColors.setText(product.getColors());
        txtDescription.setText(product.getDescription());
        cmbCategory.setSelectedItem(product.getCategory());
    }

    private Product createProduct(String id) {
        if (mainFrame != null && mainFrame.getCurrentSeller() == null) {
            throw new IllegalArgumentException("Please configure and save your Seller Account first before managing products.");
        }
        String name = txtName.getText().trim();
        String priceText = txtPrice.getText().trim();
        String stockText = txtStock.getText().trim();
        if (name.isEmpty() || priceText.isEmpty() || stockText.isEmpty()) {
            throw new IllegalArgumentException("Complete product name, price, and stock.");
        }
        if ("Select category".equals(cmbCategory.getSelectedItem())) {
            throw new IllegalArgumentException("Select a product category.");
        }
        double price = Double.parseDouble(priceText);
        int stock = Integer.parseInt(stockText);
        if (price <= 0) {
            throw new IllegalArgumentException("Price must be greater than PHP 0.00.");
        }
        if (stock < 0) {
            throw new IllegalArgumentException("Stock cannot be negative.");
        }
        String sellerId = (mainFrame != null && mainFrame.getCurrentSeller() != null)
                ? mainFrame.getCurrentSeller().getSellerId() : "SLR-001";
        return new Product(id, sellerId, name, String.valueOf(cmbCategory.getSelectedItem()), price, stock,
                0.0, txtDescription.getText().trim(), txtImagePath.getText().trim(), txtColors.getText().trim());
    }

    @Override
    public void actionPerformed(ActionEvent event) {
        try {
            if (event.getSource() == btnAdd) {
                IdGenerator.syncFromDatabase();
                Product product = createProduct(IdGenerator.nextProductId());
                DatabaseManager.saveProduct(product);
                loadProducts();
                clearFields();
                JOptionPane.showMessageDialog(this, "Product added: " + product.getId());
            } else if (event.getSource() == btnUpdate) {
                int index = listProducts.getSelectedIndex();
                if (index < 0) {
                    JOptionPane.showMessageDialog(this, "Select a product first.");
                    return;
                }
                Product existing = productList.get(index);
                Product product = createProduct(existing.getId());
                product.setRating(existing.getRating());
                product.setRatingCount(existing.getRatingCount());
                DatabaseManager.saveProduct(product);
                loadProducts();
                JOptionPane.showMessageDialog(this, "Product updated.");
            } else if (event.getSource() == btnDelete) {
                int index = listProducts.getSelectedIndex();
                if (index < 0) {
                    JOptionPane.showMessageDialog(this, "Select a product first.");
                    return;
                }
                DatabaseManager.deleteProduct(productList.get(index).getId());
                loadProducts();
                clearFields();
            } else if (event.getSource() == btnClear) {
                clearFields();
            } else if (event.getSource() == btnBrowseImage) {
                JFileChooser chooser = new JFileChooser();
                chooser.setDialogTitle("Select Product Image");
                chooser.setFileFilter(new FileNameExtensionFilter("Image Files (PNG, JPG, GIF)", "png", "jpg", "jpeg", "gif"));
                if (chooser.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) {
                    File selectedFile = chooser.getSelectedFile();
                    txtImagePath.setText(selectedFile.getAbsolutePath());
                }
            }
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Enter a valid numeric price and whole-number stock.", "Invalid Input", JOptionPane.WARNING_MESSAGE);
        } catch (IllegalArgumentException | SQLException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Unable to Save", JOptionPane.WARNING_MESSAGE);
        }
    }

    private void clearFields() {
        txtName.setText("");
        txtPrice.setText("");
        txtStock.setText("");
        txtImagePath.setText("");
        txtColors.setText("");
        txtDescription.setText("");
        cmbCategory.setSelectedIndex(0);
        listProducts.clearSelection();
    }
}