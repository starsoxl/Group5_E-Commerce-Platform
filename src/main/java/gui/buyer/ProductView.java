package gui.buyer;

import java.awt.BorderLayout;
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
import db.ShippidieDAO;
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
    private JLabel backButton, productName, productPrice, productRating, availableLabel, quantityLabel;
    private JTextArea productDescription;
    private JPanel mainImagePlace;
    private JPanel colorBlackDot, colorWhiteDot;
    private JLabel colorBlackText, colorWhiteText;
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
        this.product = product != null ? product : new Product("Sample Product", "Electronics & Gadgets", 249.0, 10, "Sample description", "", "Black,White");

        setPreferredSize(new Dimension(1280, 720));
        setBackground(bg);
        setLayout(null);

        // ==========================================
        // SHARED BUYER HEADER INITIALIZATION
        // ==========================================
        header = new BuyerHeader(mainFrame, true, null, () -> { if (this.mainFrame != null) { this.mainFrame.showScreen("HOME"); } });
        add(header);

        // ==========================================
        // MAIN CONTENT AREA
        // ==========================================
        mainContainer = new JPanel();
        mainContainer.setLayout(null);
        mainContainer.setBackground(bg);
        mainContainer.setBounds(0, 80, 1280, 640);

        // Back Button
        backButton = new JLabel("←");
        backButton.setFont(new Font("SansSerif", Font.BOLD, 28));
        backButton.setForeground(Color.DARK_GRAY);
        backButton.setBounds(40, 30, 40, 30);
        backButton.setCursor(new Cursor(Cursor.HAND_CURSOR));
        backButton.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (mainFrame != null) {
                    mainFrame.showScreen("HOME");
                }
            }
        });
        mainContainer.add(backButton);

        // Large Main Image Placeholder
        mainImagePlace = new JPanel(new BorderLayout());
        mainImagePlace.setBackground(gray);
        mainImagePlace.setBounds(75, 90, 250, 250);

        JLabel lblMainImg = new JLabel("", SwingConstants.CENTER);
        String imgPath = DatabaseManager.getProductImagePath(this.product.getId());
        if (imgPath != null && !imgPath.trim().isEmpty() && new File(imgPath.trim()).exists()) {
            ImageIcon icon = new ImageIcon(new ImageIcon(imgPath.trim()).getImage().getScaledInstance(230, 230, Image.SCALE_SMOOTH));
            lblMainImg.setIcon(icon);
        } else {
            lblMainImg.setText("No Image");
            lblMainImg.setFont(new Font("SansSerif", Font.PLAIN, 12));
        }
        mainImagePlace.add(lblMainImg, BorderLayout.CENTER);
        mainContainer.add(mainImagePlace);

        // Product Name & Price
        productName = new JLabel(this.product.getName());
        productName.setFont(new Font("SansSerif", Font.BOLD, 24));
        productName.setForeground(Color.DARK_GRAY);
        productName.setBounds(370, 95, 600, 30);
        mainContainer.add(productName);

        String priceStr = (mainFrame != null) ? mainFrame.formatPrice(this.product.getPrice()) : String.format("₱%.2f", this.product.getPrice());
        productPrice = new JLabel(priceStr);
        productPrice.setFont(new Font("SansSerif", Font.BOLD, 32));
        productPrice.setForeground(Color.DARK_GRAY);
        productPrice.setHorizontalAlignment(SwingConstants.RIGHT);
        productPrice.setBounds(980, 90, 220, 40);
        mainContainer.add(productPrice);

        // Rating
        productRating = new JLabel(String.format("★ %.1f (Stock: %d)", this.product.getRating(), this.product.getStock()));
        productRating.setFont(new Font("SansSerif", Font.PLAIN, 12));
        productRating.setForeground(Color.GRAY);
        productRating.setBounds(370, 132, 250, 20);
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
        productDescription.setBounds(370, 168, 830, 95);
        mainContainer.add(productDescription);

        // Separator Line
        JSeparator sep = new JSeparator();
        sep.setBounds(370, 280, 830, 2);
        mainContainer.add(sep);

        // Available in Section
        availableLabel = new JLabel("Available in:");
        availableLabel.setFont(new Font("SansSerif", Font.PLAIN, 12));
        availableLabel.setForeground(Color.DARK_GRAY);
        availableLabel.setBounds(370, 305, 100, 20);
        mainContainer.add(availableLabel);

        colorBlackDot = createColorDot(Color.BLACK);
        colorBlackDot.setBounds(370, 335, 20, 20);
        mainContainer.add(colorBlackDot);

        colorBlackText = new JLabel("Black");
        colorBlackText.setFont(new Font("SansSerif", Font.PLAIN, 11));
        colorBlackText.setBounds(365, 358, 40, 15);
        mainContainer.add(colorBlackText);

        colorWhiteDot = createColorDot(Color.WHITE);
        colorWhiteDot.setBounds(420, 335, 20, 20);
        mainContainer.add(colorWhiteDot);

        colorWhiteText = new JLabel("White");
        colorWhiteText.setFont(new Font("SansSerif", Font.PLAIN, 11));
        colorWhiteText.setBounds(413, 358, 40, 15);
        mainContainer.add(colorWhiteText);

        // Quantity Section
        quantityLabel = new JLabel("Quantity:");
        quantityLabel.setFont(new Font("SansSerif", Font.PLAIN, 12));
        quantityLabel.setForeground(Color.DARK_GRAY);
        quantityLabel.setBounds(960, 305, 70, 20);
        mainContainer.add(quantityLabel);

        qtyBox = new JPanel();
        qtyBox.setLayout(null);
        qtyBox.setBackground(white);
        qtyBox.setBorder(BorderFactory.createLineBorder(gray, 1));
        qtyBox.setBounds(960, 330, 110, 35);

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
                if (quantity > 1) {
                    quantity--;
                    qtyValue.setText(String.valueOf(quantity));
                }
            }
        });

        plusBtn.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (quantity < product.getStock()) {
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
        addToCartBtn.setBounds(500, 440, 280, 50);
        addToCartBtn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        mainContainer.add(addToCartBtn);

        addToCartBtn.addActionListener(e -> {
            int userId = (mainFrame != null)
                ? mainFrame.getUserSession().getCurrentUserId()
                : -1;
            if (userId <= 0) {
                JOptionPane.showMessageDialog(this, "Please log in as a buyer to add items to your cart.", "Login Required", JOptionPane.WARNING_MESSAGE);
                return;
            }
            try {
                // Pass the string product ID (e.g. "PRD-001") directly to the overloaded DAO method
                ShippidieDAO.addToCart(userId, product.getId(), "Black", quantity);
                JOptionPane.showMessageDialog(this, "Successfully added " + quantity + " item(s) to your cart!");
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Error adding to cart: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        });

        add(mainContainer);
    }

    // ==========================================
    // HELPER METHODS
    // ==========================================
    private JPanel createColorDot(Color c) {
        JPanel dot = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(c);
                g2.fill(new Ellipse2D.Double(0, 0, getWidth() - 1, getHeight() - 1));
                g2.setColor(gray);
                g2.draw(new Ellipse2D.Double(0, 0, getWidth() - 1, getHeight() - 1));
                g2.dispose();
            }
        };
        dot.setOpaque(false);
        return dot;
    }
}
