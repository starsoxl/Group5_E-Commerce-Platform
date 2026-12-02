package gui.buyer;

import java.awt.BasicStroke;
import java.awt.BorderLayout;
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
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JRadioButton;
import javax.swing.JScrollPane;
import javax.swing.JSeparator;
import javax.swing.JTextField;
import javax.swing.SwingConstants;

import db.DatabaseManager;
import db.ImageLoader;
import gui.MainFrame;
import gui.seller.Product;

public class homePage extends JPanel {

    private final MainFrame mainFrame;

    // ---------- colors
    private Color gold = new Color(208, 175, 102);
    private Color maroon = new Color(102, 34, 34);
    private Color bg = new Color(249, 245, 237);
    private Color cardBg = new Color(228, 219, 196);
    private Color white = Color.WHITE;
    private Color gray = Color.LIGHT_GRAY;

    // ---------- header
    private BuyerHeader header;

    // ---------- filter sidebar
    private JPanel sidebar;
    private JLabel filterTitle;
    private JSeparator sep1, sep2, sep3, sep4, sep5;

    // ---------- category filter
    private JLabel catTitle;
    private JCheckBox[] categoryCheckboxes = new JCheckBox[8];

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

    public homePage(MainFrame mainFrame) {
        this.mainFrame = mainFrame;

        setPreferredSize(new Dimension(1280, 720));
        setBackground(bg);
        setLayout(null);

        // ==========================================
        // SHARED BUYER HEADER INITIALIZATION
        // ==========================================
        header = new BuyerHeader(mainFrame, true, null, () -> { if (this.mainFrame != null) { this.mainFrame.showScreen("HOME"); } });
        add(header);

        // ==========================================
        // FILTER SIDEBAR INITIALIZATION (Added with index 0 to sit ON TOP of header)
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
            String catName = (i < DatabaseManager.SHOPPING_CATEGORIES.length) ? DatabaseManager.SHOPPING_CATEGORIES[i] : "Category " + (i + 1);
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

        minField = new JTextField("0");
        minField.setHorizontalAlignment(JTextField.CENTER);
        minField.setBounds(40, 335, 70, 25);
        sidebar.add(minField);

        dashLabel = new JLabel("—", SwingConstants.CENTER);
        dashLabel.setBounds(110, 335, 40, 25);
        sidebar.add(dashLabel);

        maxField = new JTextField("50000");
        maxField.setHorizontalAlignment(JTextField.CENTER);
        maxField.setBounds(150, 335, 70, 25);
        sidebar.add(maxField);

        minField.addActionListener(e -> {
            refreshProductGrid();
        });

        maxField.addActionListener(e -> {
            refreshProductGrid();
        });

        sep3 = new JSeparator();
        sep3.setBounds(20, 375, 260, 2);
        sidebar.add(sep3);

        // --- Color ---
        colorTitle = new JLabel("COLOR");
        colorTitle.setFont(new Font("SansSerif", Font.BOLD, 12));
        colorTitle.setForeground(Color.DARK_GRAY);
        colorTitle.setBounds(20, 390, 100, 20);
        sidebar.add(colorTitle);

        c1 = new ColorPickerButton(Color.BLACK); c1.setBounds(20, 418, 25, 25); sidebar.add(c1);
        c2 = new ColorPickerButton(Color.WHITE); c2.setBounds(45, 418, 25, 25); sidebar.add(c2);
        c3 = new ColorPickerButton(Color.RED); c3.setBounds(70, 418, 25, 25); sidebar.add(c3);
        c4 = new ColorPickerButton(Color.ORANGE); c4.setBounds(95, 418, 25, 25); sidebar.add(c4);
        c5 = new ColorPickerButton(Color.YELLOW); c5.setBounds(120, 418, 25, 25); sidebar.add(c5);
        c6 = new ColorPickerButton(Color.GREEN); c6.setBounds(145, 418, 25, 25); sidebar.add(c6);
        c7 = new ColorPickerButton(new Color(0, 153, 204)); c7.setBounds(170, 418, 25, 25); sidebar.add(c7);
        c8 = new ColorPickerButton(Color.decode("#a855f7")); c8.setBounds(195, 418, 25, 25); sidebar.add(c8); 
        c9 = new ColorPickerButton(Color.decode("#f472b6")); c9.setBounds(220, 418, 25, 25); sidebar.add(c9); 
        c10 = new ColorPickerButton("rainbow.png"); c10.setBounds(245, 418, 25, 25); sidebar.add(c10);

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
        stockToggle.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                refreshProductGrid();
            }
        });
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

        // Add sidebar with explicit index 0 so it floats above the header
        add(sidebar, 0);

    
        // ==========================================
        // PRODUCT AREA INITIALIZATION
        // ==========================================
        productContainer = new JPanel();
        productContainer.setLayout(null);
        productContainer.setBackground(bg);
        productContainer.setBounds(300, 80, 980, 640);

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
        sortDropdown.setBounds(20, 15, 150, 30);
        sortDropdown.addActionListener(e -> refreshProductGrid());
        productContainer.add(sortDropdown);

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

        // Load initial products into grid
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

    public void refreshProductGrid() {
        gridContent.removeAll();

        List<Product> allProducts = (mainFrame != null) ? mainFrame.getProductCatalog() : null;
        if (allProducts == null || allProducts.isEmpty()) {
            allProducts = DatabaseManager.loadAllProducts();
        }
        List<Product> filtered = new ArrayList<>();

        // Gather active category filters
        List<String> activeCategories = new ArrayList<>();
        for (JCheckBox cb : categoryCheckboxes) {
            if (cb.isSelected()) {
                activeCategories.add(cb.getText());
            }
        }

        double minPrice = 0;
        double maxPrice = 50000;
        try { minPrice = Double.parseDouble(minField.getText().trim()); } catch (Exception ignored) {}
        try { maxPrice = Double.parseDouble(maxField.getText().trim()); } catch (Exception ignored) {}

        boolean inStockOnly = stockToggle.isOn();
        double minRating = rate2.isSelected() ? 4.0 : (rate3.isSelected() ? 3.0 : 0.0);

        for (Product p : allProducts) {
            if (!activeCategories.isEmpty() && !activeCategories.contains(p.getCategory())) {
                continue;
            }
            if (p.getPrice() < minPrice || p.getPrice() > maxPrice) {
                continue;
            }
            if (inStockOnly && p.getStock() <= 0) {
                continue;
            }
            if (p.getRating() < minRating) {
                continue;
            }
            filtered.add(p);
        }

        // Sorting logic
        String sortOpt = (String) sortDropdown.getSelectedItem();
        if ("Price: Low to High".equals(sortOpt)) {
            filtered.sort((a, b) -> Double.compare(a.getPrice(), b.getPrice()));
        } else if ("Price: High to Low".equals(sortOpt)) {
            filtered.sort((a, b) -> Double.compare(b.getPrice(), a.getPrice()));
        } else if ("Name: A to Z".equals(sortOpt)) {
            filtered.sort((a, b) -> a.getName().compareToIgnoreCase(b.getName()));
        } else if ("Name: Z to A".equals(sortOpt)) {
            filtered.sort((a, b) -> b.getName().compareToIgnoreCase(a.getName()));
        } else if ("Rating: High to Low".equals(sortOpt)) {
            filtered.sort((a, b) -> Double.compare(b.getRating(), a.getRating()));
        } else if ("Rating: Low to High".equals(sortOpt)) {
            filtered.sort((a, b) -> Double.compare(a.getRating(), b.getRating()));
        }

        int cardX = 40;
        int cardY = 20;
        int count = 0;

        if (filtered.isEmpty()) {
            JLabel lblEmpty = new JLabel("No products match your current filters.");
            lblEmpty.setFont(new Font("SansSerif", Font.BOLD, 14));
            lblEmpty.setBounds(40, 20, 400, 30);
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
    }

    private JPanel buildProductCard(Product p) {
        JPanel card = new JPanel();
        card.setLayout(null);
        card.setBackground(cardBg);
        card.setBorder(BorderFactory.createLineBorder(gray, 1));
        card.setCursor(new Cursor(Cursor.HAND_CURSOR));

        JPanel imgPlace = new JPanel(new BorderLayout());
        imgPlace.setBackground(white);
        imgPlace.setBounds(10, 10, 230, 230);

        // Using ImageLoader so images render correctly without disappearing
        JLabel lblImg = ImageLoader.createImageLabel(p.getImagePath(), 210, 210, "No Image");
        imgPlace.add(lblImg, BorderLayout.CENTER);
        card.add(imgPlace);

        JLabel pName = new JLabel(p.getName());
        pName.setFont(new Font("SansSerif", Font.BOLD, 12));
        pName.setBounds(15, 250, 150, 20);
        card.add(pName);

        String priceStr = (mainFrame != null) ? mainFrame.formatPrice(p.getPrice()) : String.format("₱%.2f", p.getPrice());
        JLabel pPrice = new JLabel(priceStr);
        pPrice.setFont(new Font("SansSerif", Font.BOLD, 12));
        pPrice.setHorizontalAlignment(SwingConstants.RIGHT);
        pPrice.setBounds(160, 250, 75, 20);
        card.add(pPrice);

        JLabel pColors = new JLabel("⚫ ⚪");
        pColors.setBounds(15, 275, 100, 20);
        card.add(pColors);

        JLabel pRating = new JLabel(String.format("★ %.1f (Stock: %d)", p.getRating(), p.getStock()));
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
        private Color buttonColor;
        private Image img;

        public ColorPickerButton(Color color) {
            this.buttonColor = color;
            init();
        }

        public ColorPickerButton(String imagePath) {
            try {
                java.net.URL imgURL = getClass().getResource(imagePath);
                if (imgURL != null) {
                    img = new ImageIcon(imgURL).getImage();
                } else {
                    System.err.println("Couldn't find file: " + imagePath);
                }
            } catch (Exception e) {
                e.printStackTrace();
            }
            init();
        }

        private void init() {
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
            } else {
                g2.setColor(buttonColor);
                g2.fill(new Ellipse2D.Double(x, y, diam, diam));
            }
            
            g2.setColor(gray);
            g2.draw(new Ellipse2D.Double(x, y, diam, diam));

            if (isSelected()) {
                g2.setColor(Color.BLUE);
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