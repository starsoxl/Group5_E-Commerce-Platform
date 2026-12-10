package gui.buyer;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Image;
import java.awt.RenderingHints;
import java.awt.event.ComponentAdapter;
import java.awt.event.ComponentEvent;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.Ellipse2D;
import java.awt.geom.RoundRectangle2D;
import java.util.ArrayList;
import java.util.List;

import javax.swing.AbstractButton;
import javax.swing.BorderFactory;
import javax.swing.ButtonGroup;
import javax.swing.Icon;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JRadioButton;
import javax.swing.JScrollPane;
import javax.swing.JSeparator;
import javax.swing.JTextField;
import javax.swing.SwingConstants;

import db.DatabaseManager;
import db.ImageLoader;
import ds.ProductAlgorithms;
import ds.ProductBST;
import gui.MainFrame;
import gui.seller.Product;

public class homePage extends JPanel {

    private final MainFrame mainFrame;
    private final ProductBST productBst = new ProductBST();

    // ---------- colors
    private final Color maroon = new Color(102, 34, 34);
    private final Color bg = new Color(249, 245, 237);
    private final Color cardBg = new Color(228, 219, 196);
    private final Color white = Color.WHITE;
    private final Color gray = Color.LIGHT_GRAY;

    // ---------- header
    private BuyerHeader header;

    // ---------- filter sidebar
    private JPanel sidebar;
    private JLabel filterTitle;
    private JSeparator sep1, sep2, sep3, sep4, sep5;

    // ---------- category filter
    private JLabel catTitle;
    private final JCheckBox[] categoryCheckboxes = new JCheckBox[8];

    // ---------- price filter
    private JLabel priceTitle, dashLabel;
    private JTextField minField, maxField;

    // ---------- color filter
    private JLabel colorTitle;
    private ColorPickerButton c1, c2, c3, c4, c5, c6, c7, c8, c9, c10;

    // ---------- stock filter
    private JLabel stockTitle;
    private ToggleSwitch stockToggle;

    // ---------- rating filter
    private JLabel ratingTitle;
    private JRadioButton rate1, rate2, rate3;
    private ButtonGroup rateGroup;

    // ---------- product area
    private JPanel productContainer, gridContent;
    private JScrollPane scroll;
    private JComboBox<String> sortDropdown;
    private JTextField searchField;
    private JButton searchButton;
    private JButton clearSearchButton;

    public homePage(MainFrame mainFrame) {
        this.mainFrame = mainFrame;

        setPreferredSize(new Dimension(1280, 720));
        setBackground(bg);
        setLayout(null);

        // ==========================================
        // SHARED BUYER HEADER INITIALIZATION
        // ==========================================
        header = new BuyerHeader(mainFrame, true, null, () -> {
            if (this.mainFrame != null) {
                this.mainFrame.showScreen("HOME");
            }
        });
        add(header);

        // ==========================================
        // FILTER SIDEBAR INITIALIZATION (Index 0 sits ON TOP of header)
        // ==========================================
        sidebar = new JPanel();
        sidebar.setLayout(null);
        sidebar.setBackground(white);
        sidebar.setBounds(0, 0, 300, 720);

        filterTitle = new JLabel("Filters");
        filterTitle.setFont(new Font("SansSerif", Font.BOLD, 18));
        filterTitle.setBounds(20, 25, 100, 30);
        sidebar.add(filterTitle);

        sep1 = new JSeparator();
        sep1.setBounds(20, 65, 260, 2);
        sidebar.add(sep1);

        // --- Category ---
        catTitle = new JLabel("CATEGORY");
        catTitle.setFont(new Font("SansSerif", Font.BOLD, 12));
        catTitle.setForeground(Color.DARK_GRAY);
        catTitle.setBounds(20, 78, 100, 20);
        sidebar.add(catTitle);

        int catY = 105;
        for (int i = 0; i < 8; i++) {
            String catName = (i < DatabaseManager.SHOPPING_CATEGORIES.length)
                    ? DatabaseManager.SHOPPING_CATEGORIES[i] : "Category " + (i + 1);
            categoryCheckboxes[i] = createRoundCheckBox(catName, catY);
            categoryCheckboxes[i].addActionListener(e -> refreshProductGrid());
            sidebar.add(categoryCheckboxes[i]);
            catY += 22;
        }

        sep2 = new JSeparator();
        sep2.setBounds(20, 290, 260, 2);
        sidebar.add(sep2);

        // --- Price ---
        priceTitle = new JLabel("PRICE");
        priceTitle.setFont(new Font("SansSerif", Font.BOLD, 12));
        priceTitle.setForeground(Color.DARK_GRAY);
        priceTitle.setBounds(20, 305, 100, 20);
        sidebar.add(priceTitle);

        minField = new JTextField();
        minField.setHorizontalAlignment(JTextField.CENTER);
        minField.setBounds(40, 335, 70, 25);
        sidebar.add(minField);

        dashLabel = new JLabel("—", SwingConstants.CENTER);
        dashLabel.setBounds(110, 335, 40, 25);
        sidebar.add(dashLabel);

        maxField = new JTextField();
        maxField.setHorizontalAlignment(JTextField.CENTER);
        maxField.setBounds(150, 335, 70, 25);
        sidebar.add(maxField);

        minField.addActionListener(e -> refreshProductGrid());
        maxField.addActionListener(e -> refreshProductGrid());

        sep3 = new JSeparator();
        sep3.setBounds(20, 375, 260, 2);
        sidebar.add(sep3);

        // --- Color ---
        colorTitle = new JLabel("COLOR");
        colorTitle.setFont(new Font("SansSerif", Font.BOLD, 12));
        colorTitle.setForeground(Color.DARK_GRAY);
        colorTitle.setBounds(20, 390, 100, 20);
        sidebar.add(colorTitle);

        c1 = new ColorPickerButton("Black", Color.BLACK); c1.setBounds(20, 418, 25, 25); sidebar.add(c1);
        c2 = new ColorPickerButton("White", Color.WHITE); c2.setBounds(45, 418, 25, 25); sidebar.add(c2);
        c3 = new ColorPickerButton("Red", Color.RED); c3.setBounds(70, 418, 25, 25); sidebar.add(c3);
        c4 = new ColorPickerButton("Orange", Color.ORANGE); c4.setBounds(95, 418, 25, 25); sidebar.add(c4);
        c5 = new ColorPickerButton("Yellow", Color.YELLOW); c5.setBounds(120, 418, 25, 25); sidebar.add(c5);
        c6 = new ColorPickerButton("Green", Color.GREEN); c6.setBounds(145, 418, 25, 25); sidebar.add(c6);
        c7 = new ColorPickerButton("Blue", new Color(0, 153, 204)); c7.setBounds(170, 418, 25, 25); sidebar.add(c7);
        c8 = new ColorPickerButton("Purple", Color.decode("#a855f7")); c8.setBounds(195, 418, 25, 25); sidebar.add(c8);
        c9 = new ColorPickerButton("Pink", Color.decode("#f472b6")); c9.setBounds(220, 418, 25, 25); sidebar.add(c9);
        c10 = new ColorPickerButton("Rainbow", "rainbow.png"); c10.setBounds(245, 418, 25, 25); sidebar.add(c10);

        for (ColorPickerButton cBtn : new ColorPickerButton[]{c1, c2, c3, c4, c5, c6, c7, c8, c9, c10}) {
            cBtn.addActionListener(e -> refreshProductGrid());
        }

        sep4 = new JSeparator();
        sep4.setBounds(20, 460, 260, 2);
        sidebar.add(sep4);

        // --- In Stock ---
        stockTitle = new JLabel("IN STOCK ONLY");
        stockTitle.setFont(new Font("SansSerif", Font.BOLD, 12));
        stockTitle.setForeground(Color.DARK_GRAY);
        stockTitle.setBounds(20, 475, 150, 20);
        sidebar.add(stockTitle);

        stockToggle = new ToggleSwitch();
        stockToggle.setBounds(230, 475, 40, 20);
        sidebar.add(stockToggle);

        sep5 = new JSeparator();
        sep5.setBounds(20, 510, 260, 2);
        sidebar.add(sep5);

        // --- Rating ---
        ratingTitle = new JLabel("RATING");
        ratingTitle.setFont(new Font("SansSerif", Font.BOLD, 12));
        ratingTitle.setForeground(Color.DARK_GRAY);
        ratingTitle.setBounds(20, 525, 100, 20);
        sidebar.add(ratingTitle);

        rateGroup = new ButtonGroup();
        rate1 = createRadio("Any rating", 555); rate1.setSelected(true); rateGroup.add(rate1); sidebar.add(rate1);
        rate2 = createRadio("★★★★☆ 4 stars & up", 580); rateGroup.add(rate2); sidebar.add(rate2);
        rate3 = createRadio("★★★☆☆ 3 stars & up", 605); rateGroup.add(rate3); sidebar.add(rate3);

        for (JRadioButton rb : new JRadioButton[]{rate1, rate2, rate3}) {
            rb.addActionListener(e -> refreshProductGrid());
        }

        add(sidebar, 0);

        // ==========================================
        // PRODUCT AREA INITIALIZATION
        // ==========================================
        productContainer = new JPanel();
        productContainer.setLayout(null);
        productContainer.setBackground(bg);
        productContainer.setBounds(300, 80, 980, 640);

        JLabel sortLabel = new JLabel("Sort by:");
        sortLabel.setFont(new Font("SansSerif", Font.BOLD, 12));
        sortLabel.setBounds(20, 18, 55, 25);
        productContainer.add(sortLabel);

        String[] sortOptions = {
            "Featured",
            "Name: A to Z",
            "Name: Z to A",
            "Price: Low to High",
            "Price: High to Low",
            "Rating: High to Low",
            "Rating: Low to High"
        };
        sortDropdown = new JComboBox<>(sortOptions);
        sortDropdown.setBackground(white);
        sortDropdown.setBounds(75, 15, 175, 30);
        sortDropdown.addActionListener(e -> refreshProductGrid());
        productContainer.add(sortDropdown);

        JLabel searchLabel = new JLabel("Search Product:");
        searchLabel.setFont(new Font("SansSerif", Font.BOLD, 12));
        searchLabel.setBounds(275, 18, 105, 25);
        productContainer.add(searchLabel);

        searchField = new JTextField();
        searchField.setBounds(385, 15, 270, 30);
        searchField.setToolTipText("Search by product name or exact ID (e.g., PRD-001)");
        searchField.addKeyListener(new KeyAdapter() {
            @Override
            public void keyReleased(KeyEvent e) {
                if (e.getKeyCode() != KeyEvent.VK_ENTER) {
                    refreshProductGrid();
                }
            }
        });
        searchField.addActionListener(e -> executeSearch());
        productContainer.add(searchField);

        searchButton = new JButton("Search");
        searchButton.setBounds(665, 15, 85, 30);
        searchButton.setBackground(maroon);
        searchButton.setForeground(white);
        searchButton.setFocusPainted(false);
        searchButton.addActionListener(e -> executeSearch());
        productContainer.add(searchButton);

        clearSearchButton = new JButton("Clear");
        clearSearchButton.setBounds(760, 15, 75, 30);
        clearSearchButton.setFocusPainted(false);
        clearSearchButton.addActionListener(e -> {
            searchField.setText("");
            refreshProductGrid();
        });
        productContainer.add(clearSearchButton);

        gridContent = new JPanel();
        gridContent.setLayout(null);
        gridContent.setBackground(bg);
        gridContent.setPreferredSize(new Dimension(960, 850));

        scroll = new JScrollPane(gridContent);
        scroll.setBounds(0, 60, 980, 580);
        scroll.setBorder(null);
        scroll.getVerticalScrollBar().setUnitIncrement(16);
        productContainer.add(scroll);

        add(productContainer);

        addComponentListener(new ComponentAdapter() {
            @Override
            public void componentShown(ComponentEvent e) {
                refreshProductGrid();
            }
        });

        refreshProductGrid();
    }

    // ==========================================
    // HELPER METHODS & DYNAMIC LOGIC
    // ==========================================
    private JCheckBox createRoundCheckBox(String text, int yPos) {
        JCheckBox cb = new JCheckBox(text);
        cb.setBackground(white);
        cb.setOpaque(false);
        cb.setFocusPainted(false);
        cb.setBounds(20, yPos, 200, 20);
        cb.setForeground(Color.DARK_GRAY);
        cb.setFont(new Font("SansSerif", Font.PLAIN, 12));

        Icon circleIcon = new Icon() {
            @Override
            public void paintIcon(Component c, Graphics g, int x, int y) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                int size = 14;
                g2.setColor(white);
                g2.fillOval(x, y, size, size);
                g2.setColor(gray);
                g2.drawOval(x, y, size, size);
                if (c instanceof AbstractButton && ((AbstractButton) c).isSelected()) {
                    g2.setColor(maroon);
                    g2.fillOval(x + 3, y + 3, size - 6, size - 6);
                }
                g2.dispose();
            }
            @Override
            public int getIconWidth() { return 14; }
            @Override
            public int getIconHeight() { return 14; }
        };

        cb.setIcon(circleIcon);
        cb.setSelectedIcon(circleIcon);
        cb.setRolloverIcon(circleIcon);
        return cb;
    }

    private JRadioButton createRadio(String text, int yPos) {
        JRadioButton rb = new JRadioButton(text);
        rb.setBackground(white);
        rb.setOpaque(false);
        rb.setFocusPainted(false);
        rb.setBounds(20, yPos, 200, 20);
        rb.setFont(new Font("SansSerif", Font.PLAIN, 12));
        rb.setForeground(Color.DARK_GRAY);
        return rb;
    }

    private void executeSearch() {
        String query = searchField.getText().trim();
        if (query.isEmpty()) {
            refreshProductGrid();
            return;
        }

        List<Product> products = getCatalogSnapshot();
        if (query.toUpperCase().matches("^PRD-\\d{3,}$")) {
            Product foundProduct = ProductAlgorithms.binarySearchById(products, query);
            if (foundProduct == null) {
                JOptionPane.showMessageDialog(this, "No product was found with ID " + query + ".",
                        "Product Not Found", JOptionPane.INFORMATION_MESSAGE);
            } else if (mainFrame != null) {
                mainFrame.openProductView(foundProduct);
            } else {
                JOptionPane.showMessageDialog(this, foundProduct.getName() + " was found.",
                        "Product Found", JOptionPane.INFORMATION_MESSAGE);
            }
            return;
        }

        refreshProductGrid();
    }

    private List<Product> getCatalogSnapshot() {
        if (mainFrame != null) {
            mainFrame.reloadProductCatalog();
            List<Product> allProducts = mainFrame.getProductCatalog();
            if (allProducts != null && !allProducts.isEmpty()) {
                return allProducts;
            }
        }
        return DatabaseManager.loadAllProducts();
    }

    public static Color resolveColorFromName(String name) {
        if (name == null) return Color.DARK_GRAY;
        String key = name.trim().toLowerCase();
        if (key.equals("black") || key.contains("black") || key.contains("charcoal") || key.contains("onyx")) return Color.BLACK;
        if (key.equals("white") || key.contains("white") || key.contains("ivory") || key.contains("cream")) return Color.WHITE;
        if (key.equals("red") || key.contains("red") || key.contains("crimson")) return Color.RED;
        if (key.contains("maroon")) return new Color(102, 34, 34);
        if (key.equals("orange") || key.contains("orange") || key.contains("coral") || key.contains("peach")) return Color.ORANGE;
        if (key.equals("yellow") || key.contains("yellow")) return Color.YELLOW;
        if (key.contains("gold") || key.contains("amber")) return new Color(234, 179, 8);
        if (key.equals("green") || key.contains("green") || key.contains("olive") || key.contains("mint") || key.contains("sage")) return Color.GREEN;
        if (key.equals("blue") || key.contains("blue") || key.contains("navy") || key.contains("teal") || key.contains("cyan")) return new Color(0, 153, 204);
        if (key.equals("purple") || key.contains("purple") || key.contains("violet") || key.contains("lavender")) return Color.decode("#a855f7");
        if (key.equals("magenta") || key.contains("magenta")) return Color.MAGENTA;
        if (key.equals("pink") || key.contains("pink") || key.contains("rose")) return Color.decode("#f472b6");
        if (key.contains("brown") || key.contains("tan") || key.contains("beige") || key.contains("khaki")) return new Color(161, 118, 76);
        if (key.contains("gray") || key.contains("grey") || key.contains("silver")) return Color.GRAY;
        try {
            if (key.startsWith("#")) return Color.decode(key);
        } catch (Exception ignored) { }
        return new Color(120, 113, 108);
    }

    public static Image loadRainbowImage() {
        java.net.URL imgURL = homePage.class.getResource("rainbow.png");
        if (imgURL == null) {
            imgURL = homePage.class.getResource("/gui/buyer/rainbow.png");
        }
        return imgURL != null ? new ImageIcon(imgURL).getImage() : null;
    }

    public static void paintColorSwatch(Graphics2D g2, String colorName, int x, int y, int size) {
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        if (colorName != null && (colorName.trim().equalsIgnoreCase("rainbow")
                || colorName.trim().toLowerCase().contains("multi"))) {
            Image img = loadRainbowImage();
            if (img != null) {
                g2.setClip(new Ellipse2D.Double(x, y, size, size));
                g2.drawImage(img, x, y, size, size, null);
                g2.setClip(null);
            } else {
                Color[] arcColors = {Color.RED, Color.ORANGE, Color.YELLOW, Color.GREEN, Color.BLUE, Color.MAGENTA};
                for (int i = 0; i < arcColors.length; i++) {
                    g2.setColor(arcColors[i]);
                    g2.fillArc(x, y, size, size, i * 60, 60);
                }
            }
        } else {
            g2.setColor(resolveColorFromName(colorName));
            g2.fill(new Ellipse2D.Double(x, y, size, size));
        }
        g2.setColor(Color.DARK_GRAY);
        g2.draw(new Ellipse2D.Double(x, y, size, size));
    }

    private boolean matchesSelectedColors(Product p, List<String> selectedColorNames) {
        if (selectedColorNames.isEmpty()) return true;
        List<String> productColors = p.getColorList();
        for (String selected : selectedColorNames) {
            if ("Rainbow".equalsIgnoreCase(selected)) {
                if (productColors.size() >= 3) return true;
                for (String pc : productColors) {
                    if (pc.toLowerCase().contains("rainbow") || pc.toLowerCase().contains("multi")) return true;
                }
            } else {
                for (String pc : productColors) {
                    if (pc.equalsIgnoreCase(selected) || pc.toLowerCase().contains(selected.toLowerCase())) {
                        return true;
                    }
                }
            }
        }
        return false;
    }

    public void refreshProductGrid() {
        gridContent.removeAll();

        List<Product> allProducts = getCatalogSnapshot();
        String rawQuery = searchField.getText() == null ? "" : searchField.getText().trim();
        List<Product> searchedProducts;
        if (rawQuery.isEmpty()) {
            searchedProducts = new ArrayList<>(allProducts);
        } else {
            productBst.buildFromList(allProducts);
            searchedProducts = productBst.searchByQuery(rawQuery);
            // Include any same-named products if ProductBST deduplicates by product name
            String lowerQuery = rawQuery.toLowerCase();
            for (Product p : allProducts) {
                if (!searchedProducts.contains(p)
                        && ((p.getName() != null && p.getName().toLowerCase().contains(lowerQuery))
                            || (p.getId() != null && p.getId().toLowerCase().contains(lowerQuery)))) {
                    searchedProducts.add(p);
                }
            }
        }
        List<Product> filtered = new ArrayList<>();

        List<String> activeCategories = new ArrayList<>();
        for (JCheckBox cb : categoryCheckboxes) {
            if (cb.isSelected()) {
                activeCategories.add(cb.getText());
            }
        }

        List<String> activeColors = new ArrayList<>();
        for (ColorPickerButton cBtn : new ColorPickerButton[]{c1, c2, c3, c4, c5, c6, c7, c8, c9, c10}) {
            if (cBtn.isSelected()) {
                activeColors.add(cBtn.getColorName());
            }
        }

        double minPrice = 0;
        double maxPrice = Double.MAX_VALUE;
        try {
            String minText = minField.getText().trim();
            if (!minText.isEmpty()) minPrice = Double.parseDouble(minText);
        } catch (Exception ignored) {}
        try {
            String maxText = maxField.getText().trim();
            if (!maxText.isEmpty()) maxPrice = Double.parseDouble(maxText);
        } catch (Exception ignored) {}

        boolean inStockOnly = stockToggle.isOn();
        double minRating = rate2.isSelected() ? 4.0 : (rate3.isSelected() ? 3.0 : 0.0);

        for (Product p : searchedProducts) {
            if (!activeCategories.isEmpty() && !activeCategories.contains(p.getCategory())) {
                continue;
            }
            if (!matchesSelectedColors(p, activeColors)) {
                continue;
            }
            if (p.getPrice() < minPrice || p.getPrice() > maxPrice) {
                continue;
            }
            if (inStockOnly && p.getStock() <= 0) {
                continue;
            }
            if (minRating > 0.0 && (!p.hasRatings() || p.getRating() < minRating)) {
                continue;
            }
            filtered.add(p);
        }

        String sortOpt = String.valueOf(sortDropdown.getSelectedItem());
        if ("Featured".equals(sortOpt)) {
            ProductAlgorithms.mergeSort(filtered, (a, b) -> a.getId().compareToIgnoreCase(b.getId()));
        } else if ("Price: Low to High".equals(sortOpt)) {
            ProductAlgorithms.mergeSort(filtered, (a, b) -> {
                int cmp = Double.compare(a.getPrice(), b.getPrice());
                return cmp != 0 ? cmp : a.getName().compareToIgnoreCase(b.getName());
            });
        } else if ("Price: High to Low".equals(sortOpt)) {
            ProductAlgorithms.mergeSort(filtered, (a, b) -> {
                int cmp = Double.compare(b.getPrice(), a.getPrice());
                return cmp != 0 ? cmp : a.getName().compareToIgnoreCase(b.getName());
            });
        } else if ("Name: A to Z".equals(sortOpt)) {
            ProductAlgorithms.mergeSort(filtered, (a, b) -> a.getName().compareToIgnoreCase(b.getName()));
        } else if ("Name: Z to A".equals(sortOpt)) {
            ProductAlgorithms.mergeSort(filtered, (a, b) -> b.getName().compareToIgnoreCase(a.getName()));
        } else if ("Rating: High to Low".equals(sortOpt)) {
            ProductAlgorithms.mergeSort(filtered, (a, b) -> {
                int cmp = Double.compare(b.getRating(), a.getRating());
                if (cmp != 0) return cmp;
                int cntCmp = Integer.compare(b.getRatingCount(), a.getRatingCount());
                return cntCmp != 0 ? cntCmp : a.getName().compareToIgnoreCase(b.getName());
            });
        } else if ("Rating: Low to High".equals(sortOpt)) {
            ProductAlgorithms.mergeSort(filtered, (a, b) -> {
                int cmp = Double.compare(a.getRating(), b.getRating());
                if (cmp != 0) return cmp;
                int cntCmp = Integer.compare(a.getRatingCount(), b.getRatingCount());
                return cntCmp != 0 ? cntCmp : a.getName().compareToIgnoreCase(b.getName());
            });
        }

        int cardX = 40;
        int cardY = 20;
        int count = 0;

        if (filtered.isEmpty()) {
            JLabel lblEmpty = new JLabel("No products match your current search or filters.");
            lblEmpty.setFont(new Font("SansSerif", Font.BOLD, 14));
            lblEmpty.setBounds(40, 20, 420, 30);
            gridContent.add(lblEmpty);
        } else {
            for (Product p : filtered) {
                JPanel card = buildProductCard(p);
                card.setBounds(cardX, cardY, 250, 350);
                gridContent.add(card);

                cardX += 290;
                if (cardX > 620) {
                    cardX = 40;
                    cardY += 390;
                }
                count++;
            }
        }

        int rows = Math.max(1, (count + 2) / 3);
        gridContent.setPreferredSize(new Dimension(960, Math.max(580, rows * 390 + 40)));
        gridContent.revalidate();
        gridContent.repaint();
        if (scroll != null) {
            scroll.getVerticalScrollBar().setValue(0);
        }
    }

    private JPanel buildProductCard(Product p) {
        JPanel card = new JPanel();
        card.setLayout(null);
        card.setBackground(cardBg);
        card.setBorder(BorderFactory.createLineBorder(gray, 1));
        card.setCursor(new Cursor(Cursor.HAND_CURSOR));

        JPanel imgPlace = new JPanel(null);
        imgPlace.setBackground(white);
        imgPlace.setBounds(10, 10, 230, 230);

        JLabel lblImg = ImageLoader.createImageLabel(p.getImagePath(), 210, 210, "No Image");
        lblImg.setBounds(0, 0, 230, 230);
        imgPlace.add(lblImg);
        card.add(imgPlace);

        JLabel pName = new JLabel(p.getName());
        pName.setFont(new Font("SansSerif", Font.BOLD, 12));
        pName.setBounds(15, 250, 150, 20);
        card.add(pName);

        String priceStr = (mainFrame != null) ? mainFrame.formatPrice(p.getPrice()) : String.format("PHP %.2f", p.getPrice());
        JLabel pPrice = new JLabel(priceStr);
        pPrice.setFont(new Font("SansSerif", Font.BOLD, 12));
        pPrice.setHorizontalAlignment(SwingConstants.RIGHT);
        pPrice.setBounds(160, 250, 75, 20);
        card.add(pPrice);

        List<String> colors = p.getColorList();
        int dotX = 15;
        int shown = Math.min(colors.size(), 5);
        for (int i = 0; i < shown; i++) {
            String colorName = colors.get(i);
            JPanel swatch = new JPanel() {
                @Override
                protected void paintComponent(Graphics g) {
                    super.paintComponent(g);
                    Graphics2D g2 = (Graphics2D) g.create();
                    paintColorSwatch(g2, colorName, 1, 1, getWidth() - 3);
                    g2.dispose();
                }
            };
            swatch.setOpaque(false);
            swatch.setToolTipText(colorName);
            swatch.setBounds(dotX, 277, 15, 15);
            card.add(swatch);
            dotX += 19;
        }
        if (colors.size() > 5) {
            JLabel lblMore = new JLabel("+" + (colors.size() - 5));
            lblMore.setFont(new Font("SansSerif", Font.PLAIN, 10));
            lblMore.setForeground(Color.DARK_GRAY);
            lblMore.setBounds(dotX, 275, 30, 18);
            card.add(lblMore);
        }

        String ratingText = p.getFormattedRating() + "  (Stock: " + p.getStock() + ")";
        JLabel pRating = new JLabel(ratingText);
        pRating.setFont(new Font("SansSerif", Font.PLAIN, 11));
        pRating.setBounds(15, 300, 220, 20);
        card.add(pRating);

        card.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (mainFrame != null) {
                    mainFrame.openProductView(p);
                }
            }
        });

        return card;
    }

    // ==========================================
    // CUSTOM UI COMPONENT CLASSES
    // ==========================================
    private class ColorPickerButton extends JCheckBox {
        private final String colorName;
        private Color buttonColor;
        private Image img;

        public ColorPickerButton(String colorName, Color color) {
            this.colorName = colorName;
            this.buttonColor = color;
            init();
        }

        public ColorPickerButton(String colorName, String imagePath) {
            this.colorName = colorName;
            this.img = loadRainbowImage();
            init();
        }

        public String getColorName() {
            return colorName;
        }

        private void init() {
            setToolTipText(colorName);
            setOpaque(false);
            setContentAreaFilled(false);
            setBorderPainted(false);
            setFocusPainted(false);
            setPreferredSize(new Dimension(30, 30));
            setIcon(new javax.swing.Icon() {
                public void paintIcon(Component c, Graphics g, int x, int y) {}
                public int getIconWidth() { return 30; }
                public int getIconHeight() { return 30; }
            });
            setSelectedIcon(getIcon());
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            int diam = 16;
            int x = (getWidth() - diam) / 2;
            int y = (getHeight() - diam) / 2;

            if (img != null) {
                g2.setClip(new Ellipse2D.Double(x, y, diam, diam));
                g2.drawImage(img, x, y, diam, diam, this);
                g2.setClip(null);
            } else if (buttonColor != null) {
                g2.setColor(buttonColor);
                g2.fill(new Ellipse2D.Double(x, y, diam, diam));
            } else {
                Color[] arcColors = {Color.RED, Color.ORANGE, Color.YELLOW, Color.GREEN, Color.BLUE, Color.MAGENTA};
                for (int i = 0; i < arcColors.length; i++) {
                    g2.setColor(arcColors[i]);
                    g2.fillArc(x, y, diam, diam, i * 60, 60);
                }
            }

            g2.setColor(gray);
            g2.draw(new Ellipse2D.Double(x, y, diam, diam));

            if (isSelected()) {
                g2.setColor(maroon);
                g2.setStroke(new BasicStroke(2));
                g2.draw(new Ellipse2D.Double(x - 2, y - 2, diam + 4, diam + 4));
            }
            g2.dispose();
        }
    }

    private class ToggleSwitch extends JPanel {
        private boolean isOn = false;

        public ToggleSwitch() {
            setOpaque(false);
            setCursor(new Cursor(Cursor.HAND_CURSOR));
            addMouseListener(new MouseAdapter() {
                @Override
                public void mouseClicked(MouseEvent e) {
                    isOn = !isOn;
                    repaint();
                    refreshProductGrid();
                }
            });
        }

        public boolean isOn() {
            return isOn;
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            int width = getWidth();
            int height = getHeight();

            if (isOn) {
                g2.setColor(new Color(76, 217, 100));
            } else {
                g2.setColor(gray);
            }
            g2.fill(new RoundRectangle2D.Double(0, 0, width, height, height, height));

            int knobDiam = height - 4;
            int knobX = isOn ? width - knobDiam - 2 : 2;
            int knobY = 2;

            g2.setColor(white);
            g2.fill(new Ellipse2D.Double(knobX, knobY, knobDiam, knobDiam));

            g2.dispose();
        }
    }
}