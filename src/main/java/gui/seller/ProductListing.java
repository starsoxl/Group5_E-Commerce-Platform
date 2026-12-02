package gui.seller;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Insets;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.io.File;
import java.sql.SQLException;
import java.util.LinkedList;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.DefaultListModel;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JFileChooser;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.border.EmptyBorder;

import db.DatabaseManager;
import gui.MainFrame;

public class ProductListing extends JPanel implements ActionListener {

    private final MainFrame mainFrame;

    private JTextField txtName, txtPrice, txtStock, txtImagePath, txtColors;
    private JComboBox<String> cmbCategory;
    private JTextArea txtDescription;

    private DefaultListModel<String> listModel;
    private JList<String> listProducts;
    private LinkedList<Product> productList;

    private JButton btnAdd, btnUpdate, btnDelete, btnClear, btnClearFields, btnBrowseImage;

    public ProductListing() {
        this(null);
    }

    public ProductListing(MainFrame mainFrame) {
        this.mainFrame = mainFrame;

        setLayout(new BorderLayout(15, 15));
        setBackground(new Color(222, 213, 191));
        setBorder(new EmptyBorder(24, 30, 24, 30));

        JLabel lblTitle = new JLabel("Product Listing");
        lblTitle.setFont(new Font("Arial", Font.BOLD, 25));

        JLabel lblSubtitle = new JLabel("Add, update, and manage the products in your shop.");
        lblSubtitle.setFont(new Font("Arial", Font.PLAIN, 14));

        JPanel heading = new JPanel();
        heading.setOpaque(false);
        heading.setLayout(new BoxLayout(heading, BoxLayout.Y_AXIS));
        heading.add(lblTitle);
        heading.add(Box.createVerticalStrut(6));
        heading.add(lblSubtitle);
        add(heading, BorderLayout.NORTH);

        productList = new LinkedList<>();       
        listModel = new DefaultListModel<>();   

        if (this.mainFrame != null) {
            for (Product existing : this.mainFrame.getProductCatalog()) {
                productList.add(existing);
                listModel.addElement(formatProductDisplay(existing));
            }
        }

        JPanel content = new JPanel(new GridLayout(1, 2, 18, 0));
        content.setOpaque(false);

        JPanel form = new JPanel(new GridBagLayout());
        form.setBackground(Color.WHITE);
        form.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(225, 230, 238)),
                new EmptyBorder(18, 18, 18, 18)));

        txtName = new JTextField(18);
        
        cmbCategory = new JComboBox<>(DatabaseManager.SHOPPING_CATEGORIES);
        cmbCategory.setBackground(Color.WHITE);

        txtPrice = new JTextField(18);
        txtStock = new JTextField(18);
        txtImagePath = new JTextField(12);
        txtColors = new JTextField("Black,White", 18);
        txtDescription = new JTextArea(3, 18);
        txtDescription.setLineWrap(true);
        txtDescription.setWrapStyleWord(true);

        btnBrowseImage = new JButton("Browse...");
        btnBrowseImage.setFont(new Font("Arial", Font.BOLD, 11));
        btnBrowseImage.addActionListener(e -> {
            JFileChooser chooser = new JFileChooser();
            int result = chooser.showOpenDialog(this);
            if (result == JFileChooser.APPROVE_OPTION) {
                File file = chooser.getSelectedFile();
                txtImagePath.setText(file.getAbsolutePath());
            }
        });

        JPanel imageRow = new JPanel(new BorderLayout(6, 0));
        imageRow.setOpaque(false);
        imageRow.add(txtImagePath, BorderLayout.CENTER);
        imageRow.add(btnBrowseImage, BorderLayout.EAST);

        int row = 0;
        addField(form, row++, "Product Name", txtName);
        addField(form, row++, "Category", cmbCategory);
        addField(form, row++, "Price (PHP)", txtPrice);
        addField(form, row++, "Stock Quantity", txtStock);
        addField(form, row++, "Image File / Path", imageRow);
        addField(form, row++, "Available Colors", txtColors);
        addField(form, row++, "Description", new JScrollPane(txtDescription));

        JPanel formButtons = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 4));
        formButtons.setOpaque(false);

        btnAdd = new JButton("Add Product");
        btnUpdate = new JButton("Update");
        btnClearFields = new JButton("Clear Fields");

        styleButton(btnAdd, new Color(114, 42, 53), Color.WHITE);
        styleButton(btnUpdate, new Color(230, 234, 241), new Color(45, 55, 72));
        styleButton(btnClearFields, new Color(230, 234, 241), new Color(45, 55, 72));

        formButtons.add(btnAdd);
        formButtons.add(btnUpdate);
        formButtons.add(btnClearFields);

        GridBagConstraints buttonC = new GridBagConstraints();
        buttonC.gridx = 0;
        buttonC.gridy = row;
        buttonC.gridwidth = 2;
        buttonC.anchor = GridBagConstraints.WEST;
        buttonC.insets = new Insets(12, 4, 4, 4);
        form.add(formButtons, buttonC);

        JPanel listPanel = new JPanel(new BorderLayout(8, 8));
        listPanel.setBackground(Color.WHITE);
        listPanel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(225, 230, 238)),
                new EmptyBorder(18, 18, 18, 18)));

        JLabel lblProducts = new JLabel("Your Products");
        lblProducts.setFont(new Font("Arial", Font.BOLD, 16));
        lblProducts.setForeground(new Color(114, 42, 53));
        listPanel.add(lblProducts, BorderLayout.NORTH);

        listProducts = new JList<>(listModel);
        listProducts.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        listProducts.setFont(new Font("Arial", Font.PLAIN, 13));
        listProducts.setFixedCellHeight(42);
        listProducts.setBorder(new EmptyBorder(5, 5, 5, 5));

        listProducts.addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                loadSelectedProduct();
            }
        });

        listPanel.add(new JScrollPane(listProducts), BorderLayout.CENTER);

        JPanel listButtons = new JPanel(new FlowLayout(FlowLayout.RIGHT, 6, 0));
        listButtons.setOpaque(false);

        btnDelete = new JButton("Delete Selected");
        btnClear = new JButton("Clear All");

        styleButton(btnDelete, new Color(190, 55, 55), Color.WHITE);
        styleButton(btnClear, new Color(230, 234, 241), new Color(45, 55, 72));

        listButtons.add(btnDelete);
        listButtons.add(btnClear);
        listPanel.add(listButtons, BorderLayout.SOUTH);

        content.add(form);
        content.add(listPanel);
        add(content, BorderLayout.CENTER);

        btnAdd.addActionListener(this);
        btnUpdate.addActionListener(this);
        btnDelete.addActionListener(this);
        btnClear.addActionListener(this);
        btnClearFields.addActionListener(this);
    }

    private String formatProductDisplay(Product p) {
        return p.getName() + " | " + p.getCategory()
                + " | ₱" + p.getPrice()
                + " | Stock: " + p.getStock()
                + " | Colors: " + p.getColors();
    }

    private void addField(JPanel panel, int row, String label, JComponent field) {
        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(6, 4, 6, 4);
        c.anchor = GridBagConstraints.NORTHWEST;
        c.fill = GridBagConstraints.HORIZONTAL;
        c.gridx = 0;
        c.gridy = row;
        c.weightx = 0;

        JLabel lbl = new JLabel(label);
        lbl.setFont(new Font("Arial", Font.BOLD, 12));
        lbl.setForeground(new Color(114, 42, 53));
        panel.add(lbl, c);

        c.gridx = 1;
        c.weightx = 1;

        if (field instanceof JScrollPane) {
            c.ipady = 30;
        }

        panel.add(field, c);
    }

    private void styleButton(JButton button, Color background, Color foreground) {
        button.setFont(new Font("Arial", Font.BOLD, 12));
        button.setBackground(background);
        button.setForeground(foreground);
        button.setFocusPainted(false);
        button.setBorder(new EmptyBorder(8, 12, 8, 12));
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        if (e.getSource() == btnAdd) {
            String name = txtName.getText().trim();
            String category = (String) cmbCategory.getSelectedItem();
            String price = txtPrice.getText().trim();
            String stock = txtStock.getText().trim();
            String imagePath = txtImagePath.getText().trim();
            String colors = txtColors.getText().trim();
            String description = txtDescription.getText().trim();

            if (!name.isEmpty() && !price.isEmpty() && !stock.isEmpty()) {
                try {
                    double productPrice = Double.parseDouble(price);
                    int productStock = Integer.parseInt(stock);

                    if (productPrice >= 0 && productStock >= 0) {
                        Seller currentSeller = (mainFrame != null) ? mainFrame.getCurrentSeller() : null;
                        String sellerId = (currentSeller != null) ? currentSeller.getSellerId() : "SLR-001";

                        Product newProduct = new Product(
                                "PRD-" + System.currentTimeMillis() % 100000,
                                sellerId, name, category, productPrice, productStock,
                                4.80, description, imagePath, colors
                        );

                        DatabaseManager.saveProduct(newProduct);

                        productList.add(newProduct); 
                        listModel.addElement(formatProductDisplay(newProduct)); 

                        if (mainFrame != null) {
                            mainFrame.reloadProductCatalog();
                        }

                        clearFields();
                        JOptionPane.showMessageDialog(this, "Product added and saved to database successfully.");
                    } else {
                        JOptionPane.showMessageDialog(this, "Price and stock cannot be negative.", "Error", JOptionPane.ERROR_MESSAGE);
                    }
                } catch (NumberFormatException | SQLException ex) {
                    JOptionPane.showMessageDialog(this, "Error saving product: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
                }
            } else {
                JOptionPane.showMessageDialog(this, "Complete product name, price, and stock.", "Error", JOptionPane.ERROR_MESSAGE);
            }

        } else if (e.getSource() == btnUpdate) {
            int indexSelected = listProducts.getSelectedIndex();
            if (indexSelected != -1) {
                String name = txtName.getText().trim();
                String category = (String) cmbCategory.getSelectedItem();
                String price = txtPrice.getText().trim();
                String stock = txtStock.getText().trim();
                String imagePath = txtImagePath.getText().trim();
                String colors = txtColors.getText().trim();
                String description = txtDescription.getText().trim();

                if (!name.isEmpty() && !price.isEmpty() && !stock.isEmpty()) {
                    try {
                        double productPrice = Double.parseDouble(price);
                        int productStock = Integer.parseInt(stock);

                        if (productPrice >= 0 && productStock >= 0) {
                            Product existing = productList.get(indexSelected);
                            existing.setName(name);
                            existing.setCategory(category);
                            existing.setPrice(productPrice);
                            existing.setStock(productStock);
                            existing.setImagePath(imagePath);
                            existing.setColors(colors);
                            existing.setDescription(description);

                            DatabaseManager.saveProduct(existing);

                            listModel.set(indexSelected, formatProductDisplay(existing)); 
                            listProducts.setSelectedIndex(indexSelected);

                            if (mainFrame != null) {
                                mainFrame.reloadProductCatalog();
                            }

                            JOptionPane.showMessageDialog(this, "Product updated in database successfully.");
                        } else {
                            JOptionPane.showMessageDialog(this, "Price and stock cannot be negative.", "Error", JOptionPane.ERROR_MESSAGE);
                        }
                    } catch (NumberFormatException | SQLException ex) {
                        JOptionPane.showMessageDialog(this, "Error updating product: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
                    }
                } else {
                    JOptionPane.showMessageDialog(this, "Complete required product info.", "Error", JOptionPane.ERROR_MESSAGE);
                }
            } else {
                JOptionPane.showMessageDialog(this, "Select a product first before updating.", "Error", JOptionPane.ERROR_MESSAGE);
            }

        } else if (e.getSource() == btnDelete) {
            int indexSelected = listProducts.getSelectedIndex();
            if (indexSelected != -1) {
                Product removed = productList.get(indexSelected);
                try {
                    DatabaseManager.deleteProduct(removed.getId());
                    productList.remove(indexSelected); 
                    listModel.removeElementAt(indexSelected); 

                    if (mainFrame != null) {
                        mainFrame.reloadProductCatalog();
                    }
                    clearFields();
                    JOptionPane.showMessageDialog(this, "Product deleted successfully.");
                } catch (SQLException ex) {
                    JOptionPane.showMessageDialog(this, "Error deleting product: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
                }
            } else {
                JOptionPane.showMessageDialog(this, "Select a product first before deleting.", "Error", JOptionPane.ERROR_MESSAGE);
            }

        } else if (e.getSource() == btnClear) {
            if (!productList.isEmpty()) {
                int confirm = JOptionPane.showConfirmDialog(this, "Remove all products?", "Confirm Clear", JOptionPane.YES_NO_OPTION);
                if (confirm == JOptionPane.YES_OPTION) {
                    try {
                        for (Product p : productList) {
                            DatabaseManager.deleteProduct(p.getId());
                        }
                        if (mainFrame != null) {
                            mainFrame.reloadProductCatalog();
                        }
                        productList.clear();
                        listModel.clear();
                        clearFields();
                    } catch (SQLException ex) {
                        JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
                    }
                }
            } else {
                JOptionPane.showMessageDialog(this, "There are no products to clear.");
            }

        } else if (e.getSource() == btnClearFields) {
            clearFields();
        }
    }

    private void loadSelectedProduct() {
        int indexSelected = listProducts.getSelectedIndex();
        if (indexSelected != -1) {
            Product selected = productList.get(indexSelected);
            txtName.setText(selected.getName());
            cmbCategory.setSelectedItem(selected.getCategory());
            txtPrice.setText(String.valueOf(selected.getPrice()));
            txtStock.setText(String.valueOf(selected.getStock()));
            txtImagePath.setText(selected.getImagePath());
            txtColors.setText(selected.getColors());
            txtDescription.setText(selected.getDescription() != null ? selected.getDescription() : "");
        }
    }

    private void clearFields() {
        txtName.setText("");
        cmbCategory.setSelectedIndex(0);
        txtPrice.setText("");
        txtStock.setText("");
        txtImagePath.setText("");
        txtColors.setText("Black,White");
        txtDescription.setText("");
        listProducts.clearSelection();
    }
}