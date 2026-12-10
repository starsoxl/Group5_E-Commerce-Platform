package gui.buyer;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Image;
import java.awt.RenderingHints;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.Ellipse2D;
import java.io.File;
import java.util.ArrayList;
import java.util.List;

import javax.swing.BorderFactory;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JSeparator;
import javax.swing.JTextArea;
import javax.swing.SwingConstants;

import db.DatabaseManager;
import gui.MainFrame;
import gui.seller.Product;

public class ProductView extends JPanel {

    private final MainFrame mainFrame;
    private final Product product;

    // ---------- colors
    private Color gold = new Color(208, 175, 102);
    private Color maroon = new Color(102, 34, 34);
    private Color bg = new Color(249, 245, 237);
    private Color cardBg = new Color(228, 219, 196);
    private Color white = Color.WHITE;
    private Color gray = Color.LIGHT_GRAY;

    // ---------- header
    private BuyerHeader header;

    // ---------- product view components
    private JPanel mainContainer;
    private JLabel productName, productPrice, productRating, availableLabel, quantityLabel;
    private JTextArea productDescription;
    private JPanel mainImagePlace;
    private final List<JPanel> colorDots = new ArrayList<>();
    private String selectedColor;
    private JPanel qtyBox;
    private JLabel minusBtn, qtyValue, plusBtn;
    private JButton addToCartBtn;

    // ---------- quantity tracking variable
    private int quantity = 1;

    public ProductView(MainFrame mainFrame) {
        this(mainFrame, mainFrame != null ? mainFrame.getSelectedProduct() : null);
    }

    public ProductView(MainFrame mainFrame, Product product) {
        this.mainFrame = mainFrame;
        this.product = product != null
                ? product
                : new Product("Sample Product", "Electronics & Gadgets", 249.0, 10, "Sample description", "", "Black,White");

        List<String> availableColors = this.product.getColorList();
        this.selectedColor = availableColors.isEmpty() ? "Default" : availableColors.get(0);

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
        // MAIN CONTENT AREA
        // ==========================================
        mainContainer = new JPanel();
        mainContainer.setLayout(null);
        mainContainer.setBackground(bg);
        mainContainer.setBounds(0, 80, 1280, 640);

        // Large Main Image Placeholder
        mainImagePlace = new JPanel(null);
        mainImagePlace.setBackground(gray);
        mainImagePlace.setBounds(75, 65, 250, 250);

        JLabel lblMainImg = new JLabel("", SwingConstants.CENTER);
        String imgPath = DatabaseManager.getProductImagePath(this.product.getId());
        if (imgPath != null && !imgPath.trim().isEmpty() && new File(imgPath.trim()).exists()) {
            ImageIcon icon = new ImageIcon(new ImageIcon(imgPath.trim()).getImage().getScaledInstance(230, 230, Image.SCALE_SMOOTH));
            lblMainImg.setIcon(icon);
        } else {
            lblMainImg.setText("No Image");
            lblMainImg.setFont(new Font("SansSerif", Font.PLAIN, 12));
        }
        lblMainImg.setBounds(0, 0, 250, 250);
        mainImagePlace.add(lblMainImg);
        mainContainer.add(mainImagePlace);

        // Product Name & Price
        productName = new JLabel(this.product.getName());
        productName.setFont(new Font("SansSerif", Font.BOLD, 24));
        productName.setForeground(Color.DARK_GRAY);
        productName.setBounds(370, 70, 600, 30);
        mainContainer.add(productName);

        String priceStr = (mainFrame != null) ? mainFrame.formatPrice(this.product.getPrice()) : String.format("PHP %.2f", this.product.getPrice());
        productPrice = new JLabel(priceStr);
        productPrice.setFont(new Font("SansSerif", Font.BOLD, 32));
        productPrice.setForeground(Color.DARK_GRAY);
        productPrice.setHorizontalAlignment(SwingConstants.RIGHT);
        productPrice.setBounds(940, 65, 260, 40);
        mainContainer.add(productPrice);

        // Rating & Cart-Aware Stock Label
        productRating = new JLabel();
        productRating.setFont(new Font("SansSerif", Font.PLAIN, 12));
        productRating.setForeground(Color.GRAY);
        productRating.setBounds(370, 107, 460, 20);
        mainContainer.add(productRating);

        // Description text area
        String desc = this.product.getDescription();
        if (desc == null || desc.trim().isEmpty()) {
            desc = "No product description provided.";
        }
        productDescription = new JTextArea(desc);
        productDescription.setFont(new Font("SansSerif", Font.PLAIN, 12));
        productDescription.setForeground(Color.DARK_GRAY);
        productDescription.setBackground(bg);
        productDescription.setLineWrap(true);
        productDescription.setWrapStyleWord(true);
        productDescription.setEditable(false);
        productDescription.setBounds(370, 143, 830, 95);
        mainContainer.add(productDescription);

        // Separator Line
        JSeparator sep = new JSeparator();
        sep.setBounds(370, 255, 830, 2);
        mainContainer.add(sep);

        // Available in Section (Dynamic Color Options)
        availableLabel = new JLabel("Available in: " + selectedColor);
        availableLabel.setFont(new Font("SansSerif", Font.BOLD, 12));
        availableLabel.setForeground(Color.DARK_GRAY);
        availableLabel.setBounds(370, 280, 320, 20);
        mainContainer.add(availableLabel);

        int dotX = 370;
        int dotY = 310;
        for (String colorName : availableColors) {
            JPanel dot = createSelectableColorDot(colorName);
            dot.setBounds(dotX, dotY, 24, 24);
            mainContainer.add(dot);
            colorDots.add(dot);

            JLabel colorText = new JLabel(colorName, SwingConstants.CENTER);
            colorText.setFont(new Font("SansSerif", Font.PLAIN, 11));
            colorText.setBounds(dotX - 18, dotY + 26, 60, 15);
            mainContainer.add(colorText);

            dotX += 68;
            if (dotX > 880) {
                dotX = 370;
                dotY += 50;
            }
        }

        // Quantity Section
        quantityLabel = new JLabel("Quantity:");
        quantityLabel.setFont(new Font("SansSerif", Font.PLAIN, 12));
        quantityLabel.setForeground(Color.DARK_GRAY);
        quantityLabel.setBounds(960, 280, 70, 20);
        mainContainer.add(quantityLabel);

        qtyBox = new JPanel();
        qtyBox.setLayout(null);
        qtyBox.setBackground(white);
        qtyBox.setBorder(BorderFactory.createLineBorder(gray, 1));
        qtyBox.setBounds(960, 305, 110, 35);

        minusBtn = new JLabel("-", SwingConstants.CENTER);
        minusBtn.setFont(new Font("SansSerif", Font.BOLD, 16));
        minusBtn.setBounds(10, 5, 25, 25);
        minusBtn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        qtyBox.add(minusBtn);

        qtyValue = new JLabel("1", SwingConstants.CENTER);
        qtyValue.setFont(new Font("SansSerif", Font.BOLD, 14));
        qtyValue.setBounds(40, 5, 30, 25);
        qtyBox.add(qtyValue);

        plusBtn = new JLabel("+", SwingConstants.CENTER);
        plusBtn.setFont(new Font("SansSerif", Font.BOLD, 16));
        plusBtn.setBounds(75, 5, 25, 25);
        plusBtn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        qtyBox.add(plusBtn);

        mainContainer.add(qtyBox);

        // --- Quantity Logic ---
        minusBtn.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (isAdminUser()) return;
                if (quantity > 1) {
                    quantity--;
                    qtyValue.setText(String.valueOf(quantity));
                }
            }
        });

        plusBtn.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (isAdminUser()) return;
                int remaining = getRemainingAddableStock();
                if (quantity < remaining) {
                    quantity++;
                    qtyValue.setText(String.valueOf(quantity));
                }
            }
        });

        // Add to Cart Button
        addToCartBtn = new JButton("Add to Cart");
        addToCartBtn.setFont(new Font("SansSerif", Font.BOLD, 16));
        addToCartBtn.setForeground(Color.DARK_GRAY);
        addToCartBtn.setBackground(cardBg);
        addToCartBtn.setFocusPainted(false);
        addToCartBtn.setBounds(500, 420, 280, 50);
        addToCartBtn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        mainContainer.add(addToCartBtn);

        refreshStockState();

        addToCartBtn.addActionListener(e -> {
            if (isAdminUser()) {
                JOptionPane.showMessageDialog(this,
                        "Storefront shopping actions are disabled in Admin Preview Mode.",
                        "Admin Preview Mode", JOptionPane.INFORMATION_MESSAGE);
                return;
            }
            String userId = (mainFrame != null && mainFrame.getCurrentUser() != null)
                    ? mainFrame.getCurrentUser().getUserId()
                    : null;
            if (userId == null || userId.trim().isEmpty()) {
                JOptionPane.showMessageDialog(this, "Please log in as a buyer to add items to your cart.", "Login Required", JOptionPane.WARNING_MESSAGE);
                return;
            }
            if (this.product.getStock() <= 0) {
                JOptionPane.showMessageDialog(this, "This item is currently out of stock.", "Out of Stock", JOptionPane.WARNING_MESSAGE);
                return;
            }
            int remaining = getRemainingAddableStock();
            if (remaining <= 0) {
                JOptionPane.showMessageDialog(this,
                        "You already have all available stock (" + this.product.getStock() + ") in your cart.",
                        "Maximum Stock in Cart", JOptionPane.WARNING_MESSAGE);
                refreshStockState();
                return;
            }
            try {
                DatabaseManager.addToCart(userId, this.product.getId(), selectedColor, quantity);
                JOptionPane.showMessageDialog(this,
                        "Successfully added " + quantity + " x " + this.product.getName() + " (" + selectedColor + ") to your cart!");
                refreshStockState();
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, ex.getMessage(), "Unable to Add to Cart", JOptionPane.WARNING_MESSAGE);
                refreshStockState();
            }
        });

        add(mainContainer);
    }

    private boolean isAdminUser() {
        return mainFrame != null
                && mainFrame.getCurrentUser() != null
                && "ADMIN".equalsIgnoreCase(mainFrame.getCurrentUser().getRole());
    }

    private int getInCartQuantity() {
        if (mainFrame == null || mainFrame.getCurrentUser() == null || product == null) {
            return 0;
        }
        return DatabaseManager.getCartQuantityForProduct(mainFrame.getCurrentUser().getUserId(), product.getId());
    }

    private int getRemainingAddableStock() {
        return Math.max(0, product.getStock() - getInCartQuantity());
    }

    private void refreshStockState() {
        int totalStock = product.getStock();
        int inCart = getInCartQuantity();
        int remaining = Math.max(0, totalStock - inCart);

        if (isAdminUser()) {
            productRating.setText(product.getFormattedRating() + "  (Stock: " + totalStock + " | Admin Preview)");
            addToCartBtn.setText("Admin Preview Mode");
            addToCartBtn.setEnabled(false);
            quantity = 1;
            qtyValue.setText("1");
            return;
        }

        if (totalStock <= 0) {
            productRating.setText(product.getFormattedRating() + "  (Out of Stock)");
            addToCartBtn.setText("Out of Stock");
            addToCartBtn.setEnabled(false);
            quantity = 0;
            qtyValue.setText("0");
        } else if (remaining == 0) {
            productRating.setText(product.getFormattedRating() + "  (In Cart: " + inCart + " / Max stock reached)");
            addToCartBtn.setText("Max Stock in Cart");
            addToCartBtn.setEnabled(false);
            quantity = 0;
            qtyValue.setText("0");
        } else if (inCart > 0) {
            productRating.setText(product.getFormattedRating() + "  (Stock: " + totalStock + " | " + remaining + " left to add)");
            addToCartBtn.setText("Add to Cart");
            addToCartBtn.setEnabled(true);
            if (quantity < 1 || quantity > remaining) {
                quantity = 1;
            }
            qtyValue.setText(String.valueOf(quantity));
        } else {
            productRating.setText(product.getFormattedRating() + "  (Stock: " + totalStock + ")");
            addToCartBtn.setText("Add to Cart");
            addToCartBtn.setEnabled(true);
            if (quantity < 1 || quantity > remaining) {
                quantity = 1;
            }
            qtyValue.setText(String.valueOf(quantity));
        }
    }

    // ==========================================
    // HELPER METHODS
    // ==========================================
    private JPanel createSelectableColorDot(String colorName) {
        JPanel dot = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                int pad = 3;
                int d = getWidth() - (pad * 2);
                homePage.paintColorSwatch(g2, colorName, pad, pad, d);

                if (colorName.equalsIgnoreCase(selectedColor)) {
                    g2.setColor(maroon);
                    g2.setStroke(new BasicStroke(2f));
                    g2.draw(new Ellipse2D.Double(1, 1, getWidth() - 3, getHeight() - 3));
                }
                g2.dispose();
            }
        };
        dot.setOpaque(false);
        dot.setCursor(new Cursor(Cursor.HAND_CURSOR));
        dot.setToolTipText("Select " + colorName);
        dot.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                selectedColor = colorName;
                availableLabel.setText("Available in: " + selectedColor);
                for (JPanel d : colorDots) {
                    d.repaint();
                }
            }
        });
        return dot;
    }
}