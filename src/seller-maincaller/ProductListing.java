import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.ArrayList;
import java.util.List;

//Seller product CRUD screen backed by Product objects rather than display strings.
public class ProductListing extends JPanel implements ActionListener {
    private final JTextField txtId = new JTextField(16);
    private final JTextField txtName = new JTextField(16);
    private final JTextField txtCategory = new JTextField(16);
    private final JTextField txtPrice = new JTextField(16);
    private final JTextField txtStock = new JTextField(16);
    private final JTextField txtRating = new JTextField(16);
    private final JTextArea txtDescription = new JTextArea(3, 16);
    private final DefaultListModel<Product> listModel = new DefaultListModel<Product>();
    private final JList<Product> listProducts = new JList<Product>(listModel);
    private final List<Product> products;
    private final JButton btnAdd = new JButton("Add Product");
    private final JButton btnUpdate = new JButton("Update");
    private final JButton btnDelete = new JButton("Delete");
    private final JButton btnClear = new JButton("Clear All");
    private final JButton btnClearFields = new JButton("Clear Fields");
    private final JButton btnSearch = new JButton("Find by ID (Binary Search)");
    private final JComboBox<String> sortChoice = new JComboBox<String>(
            new String[]{"No sorting", "Price: Low to High (Merge Sort)", "Rating: Low to High (Merge Sort)"});
    private int nextId = 1;

    public ProductListing() { this(new ArrayList<Product>()); }

    public ProductListing(List<Product> sharedProducts) {
        products = sharedProducts;
        setLayout(new BorderLayout(15, 15));
        setBackground(new Color(222, 213, 191));
        setBorder(new EmptyBorder(20, 24, 20, 24));

        JLabel title = new JLabel("Product Listing");
        title.setFont(new Font("Arial", Font.BOLD, 24));
        JLabel subtitle = new JLabel("Add, update, search, sort, and manage your shop products.");
        subtitle.setFont(new Font("Arial", Font.PLAIN, 13));
        JPanel heading = new JPanel();
        heading.setOpaque(false);
        heading.setLayout(new BoxLayout(heading, BoxLayout.Y_AXIS));
        heading.add(title); heading.add(Box.createVerticalStrut(5)); heading.add(subtitle);
        add(heading, BorderLayout.NORTH);

        JPanel content = new JPanel(new GridLayout(1, 2, 16, 0));
        content.setOpaque(false);
        JPanel form = new JPanel(new GridBagLayout());
        form.setBackground(Color.WHITE);
        form.setBorder(new EmptyBorder(15, 16, 15, 16));
        txtId.setEditable(false);
        txtDescription.setLineWrap(true); txtDescription.setWrapStyleWord(true);
        int row = 0;
        addField(form, row++, "Product ID (auto)", txtId);
        addField(form, row++, "Product Name", txtName);
        addField(form, row++, "Category", txtCategory);
        addField(form, row++, "Price (PHP)", txtPrice);
        addField(form, row++, "Stock Quantity", txtStock);
        addField(form, row++, "Rating (0-5)", txtRating);
        addField(form, row++, "Description", new JScrollPane(txtDescription));

        JPanel formButtons = new JPanel(new FlowLayout(FlowLayout.LEFT, 5, 4));
        formButtons.setOpaque(false);
        style(btnAdd, new Color(114, 42, 53), Color.WHITE);
        style(btnUpdate, new Color(230, 234, 241), new Color(45, 55, 72));
        style(btnClearFields, new Color(230, 234, 241), new Color(45, 55, 72));
        formButtons.add(btnAdd); formButtons.add(btnUpdate); formButtons.add(btnClearFields);
        GridBagConstraints bc = new GridBagConstraints();
        bc.gridx = 0; bc.gridy = row; bc.gridwidth = 2; bc.anchor = GridBagConstraints.WEST;
        form.add(formButtons, bc);

        JPanel listPanel = new JPanel(new BorderLayout(8, 8));
        listPanel.setBackground(Color.WHITE);
        listPanel.setBorder(new EmptyBorder(15, 15, 15, 15));
        JLabel listTitle = new JLabel("Your Products");
        listTitle.setFont(new Font("Arial", Font.BOLD, 16));
        listTitle.setForeground(new Color(114, 42, 53));
        listPanel.add(listTitle, BorderLayout.NORTH);
        listProducts.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        listProducts.setFont(new Font("Arial", Font.PLAIN, 12));
        listProducts.setVisibleRowCount(12);
        listPanel.add(new JScrollPane(listProducts), BorderLayout.CENTER);

        JPanel listActions = new JPanel(new GridLayout(0, 1, 5, 5));
        listActions.setOpaque(false);
        style(btnDelete, new Color(190, 55, 55), Color.WHITE);
        style(btnClear, new Color(230, 234, 241), new Color(45, 55, 72));
        style(btnSearch, new Color(114, 42, 53), Color.WHITE);
        listActions.add(sortChoice); listActions.add(btnSearch);
        listActions.add(btnDelete); listActions.add(btnClear);
        listPanel.add(listActions, BorderLayout.SOUTH);
        content.add(form); content.add(listPanel);
        add(content, BorderLayout.CENTER);

        btnAdd.addActionListener(this); btnUpdate.addActionListener(this);
        btnDelete.addActionListener(this); btnClear.addActionListener(this);
        btnClearFields.addActionListener(this); btnSearch.addActionListener(this);
        sortChoice.addActionListener(this);
        listProducts.addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) loadSelectedProduct();
        });
        refreshList();
        updateNextId();
    }

    private void addField(JPanel panel, int row, String label, JComponent field) {
        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(6, 4, 6, 4); c.gridy = row; c.gridx = 0;
        c.anchor = GridBagConstraints.WEST;
        JLabel lbl = new JLabel(label); lbl.setFont(new Font("Arial", Font.BOLD, 11));
        lbl.setForeground(new Color(114, 42, 53)); panel.add(lbl, c);
        c.gridx = 1; c.weightx = 1; c.fill = GridBagConstraints.HORIZONTAL;
        if (field instanceof JScrollPane) c.ipady = 35;
        panel.add(field, c);
    }

    private void style(JButton button, Color bg, Color fg) {
        button.setFont(new Font("Arial", Font.BOLD, 11)); button.setBackground(bg);
        button.setForeground(fg); button.setFocusPainted(false);
        button.setBorder(new EmptyBorder(8, 10, 8, 10));
    }

    private void updateNextId() { txtId.setText(String.format("PRD-%04d", nextId)); }

    private Product readForm(String id) {
        String name = txtName.getText().trim();
        String category = txtCategory.getText().trim();
        if (name.isEmpty() || category.isEmpty()) throw new IllegalArgumentException("Product name and category are required.");
        double price = Double.parseDouble(txtPrice.getText().trim());
        int stock = Integer.parseInt(txtStock.getText().trim());
        double rating = txtRating.getText().trim().isEmpty() ? 0.0 : Double.parseDouble(txtRating.getText().trim());
        return new Product(id, name, price, category, stock, rating, txtDescription.getText());
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        Object source = e.getSource();
        if (source == btnAdd) {
            try {
                Product product = readForm(txtId.getText());
                if (ProductSearch.binarySearchById(products, product.getId()) != null)
                    throw new IllegalArgumentException("Product ID already exists.");
                products.add(product); nextId++; updateNextId(); refreshList(); clearFields();
                JOptionPane.showMessageDialog(this, "Product added successfully.");
            } catch (NumberFormatException ex) {
                showError("Enter a valid number for price, stock, and rating.");
            } catch (IllegalArgumentException ex) { showError(ex.getMessage()); }
        } else if (source == btnUpdate) {
            Product selected = listProducts.getSelectedValue();
            if (selected == null) { showError("Select a product before updating."); return; }
            try {
                Product updated = readForm(selected.getId());
                selected.setName(updated.getName()); selected.setCategory(updated.getCategory());
                selected.setPrice(updated.getPrice()); selected.setStock(updated.getStock());
                selected.setRating(updated.getRating()); selected.setDescription(updated.getDescription());
                refreshList(); selectById(selected.getId());
                JOptionPane.showMessageDialog(this, "Product updated successfully.");
            } catch (NumberFormatException ex) { showError("Enter valid numeric values."); }
            catch (IllegalArgumentException ex) { showError(ex.getMessage()); }
        } else if (source == btnDelete) {
            Product selected = listProducts.getSelectedValue();
            if (selected == null) { showError("Select a product before deleting."); return; }
            products.remove(selected); refreshList(); clearFields();
        } else if (source == btnClear) {
            if (products.isEmpty()) { showError("There are no products to clear."); return; }
            int answer = JOptionPane.showConfirmDialog(this, "Remove all listed products?",
                    "Confirm Clear", JOptionPane.YES_NO_OPTION);
            if (answer == JOptionPane.YES_OPTION) { products.clear(); refreshList(); clearFields(); }
        } else if (source == btnClearFields) {
            clearFields();
        } else if (source == btnSearch) {
            String id = JOptionPane.showInputDialog(this, "Enter the exact product ID:");
            if (id == null || id.trim().isEmpty()) return;
            Product found = ProductSearch.binarySearchById(products, id.trim());
            refreshList();
            if (found == null) JOptionPane.showMessageDialog(this, "No product found with ID " + id);
            else { selectById(found.getId()); JOptionPane.showMessageDialog(this, "Found: " + found); }
        } else if (source == sortChoice) {
            String selected = (String) sortChoice.getSelectedItem();
            if (selected != null && selected.startsWith("Price")) ProductSorter.sortByPrice(products);
            else if (selected != null && selected.startsWith("Rating")) ProductSorter.sortByRating(products);
            refreshList();
        }
    }

    private void showError(String message) {
        JOptionPane.showMessageDialog(this, message, "Seller Center", JOptionPane.WARNING_MESSAGE);
    }

    private void refreshList() {
        listModel.clear();
        for (Product product : products) listModel.addElement(product);
    }

    private void selectById(String id) {
        for (int i = 0; i < listModel.size(); i++) {
            if (listModel.get(i).getId().equalsIgnoreCase(id)) {
                listProducts.setSelectedIndex(i); listProducts.ensureIndexIsVisible(i); return;
            }
        }
    }

    private void loadSelectedProduct() {
        Product p = listProducts.getSelectedValue();
        if (p == null) return;
        txtId.setText(p.getId()); txtName.setText(p.getName()); txtCategory.setText(p.getCategory());
        txtPrice.setText(String.valueOf(p.getPrice())); txtStock.setText(String.valueOf(p.getStock()));
        txtRating.setText(String.valueOf(p.getRating())); txtDescription.setText(p.getDescription());
    }

    private void clearFields() {
        txtName.setText(""); txtCategory.setText(""); txtPrice.setText("");
        txtStock.setText(""); txtRating.setText(""); txtDescription.setText("");
        listProducts.clearSelection(); updateNextId();
    }

    public List<Product> getProducts() { return products; }
}
