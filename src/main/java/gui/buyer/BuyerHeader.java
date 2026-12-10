package gui.buyer;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Insets;
import java.awt.RenderingHints;
import java.awt.event.ComponentAdapter;
import java.awt.event.ComponentEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.Arc2D;
import java.awt.geom.Ellipse2D;
import java.awt.geom.Path2D;

import javax.swing.BorderFactory;
import javax.swing.Icon;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;

import gui.MainFrame;

public class BuyerHeader extends JPanel {

    private static final Color GOLD = new Color(208, 175, 102);
    private static final Color MAROON = new Color(102, 34, 34);
    private static final Color WHITE = Color.WHITE;

    private final MainFrame mainFrame;
    private JLabel leftTitleLabel;
    private final JButton cartBtn;
    private final JButton userBtn;
    private final JButton gearBtn;
    private final JButton backToAdminBtn;

    public BuyerHeader(MainFrame mainFrame) {
        this(mainFrame, false, null, null);
    }

    public BuyerHeader(MainFrame mainFrame, boolean showBack, String leftTitle, Runnable onBack) {
        this.mainFrame = mainFrame;

        setLayout(null);
        setBackground(GOLD);
        setBounds(0, 0, 1280, 80);

        if (showBack) {
            JButton backBtn = createIconButton(new HeaderIcon(HeaderIcon.BACK, 28, 24));
            backBtn.setBounds(27, 26, 32, 28);
            backBtn.addActionListener(e -> {
                if (onBack != null) {
                    onBack.run();
                } else if (this.mainFrame != null) {
                    this.mainFrame.showScreen("HOME");
                }
            });
            add(backBtn);
        }

        if (leftTitle != null && !leftTitle.isEmpty()) {
            leftTitleLabel = new JLabel(leftTitle);
            leftTitleLabel.setFont(new Font("Serif", Font.BOLD, 32));
            leftTitleLabel.setForeground(MAROON);
            leftTitleLabel.setBounds(showBack ? 75 : 30, 18, 360, 44);
            add(leftTitleLabel);
        }

        JLabel brandTitle = new JLabel("Shippidie", SwingConstants.CENTER);
        brandTitle.setFont(new Font("Serif", Font.BOLD, 36));
        brandTitle.setForeground(MAROON);
        brandTitle.setBounds(540, 20, 200, 40);
        brandTitle.setCursor(new Cursor(Cursor.HAND_CURSOR));
        brandTitle.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (BuyerHeader.this.mainFrame != null) {
                    BuyerHeader.this.mainFrame.showScreen("HOME");
                }
            }
        });
        add(brandTitle);

        cartBtn = createIconButton(new HeaderIcon(HeaderIcon.CART, 26, 24));
        cartBtn.setBounds(1118, 24, 32, 32);
        cartBtn.addActionListener(e -> {
            if (this.mainFrame != null && !isAdminUser()) {
                this.mainFrame.showScreen("CART");
            }
        });
        add(cartBtn);

        userBtn = createIconButton(new HeaderIcon(HeaderIcon.USER, 24, 24));
        userBtn.setBounds(1168, 24, 32, 32);
        userBtn.addActionListener(e -> {
            if (this.mainFrame != null && !isAdminUser()) {
                this.mainFrame.showScreen("BUYER_SETTINGS");
            }
        });
        add(userBtn);

        gearBtn = createIconButton(new HeaderIcon(HeaderIcon.GEAR, 24, 24));
        gearBtn.setBounds(1218, 24, 32, 32);
        gearBtn.addActionListener(e -> {
            if (this.mainFrame != null && !isAdminUser()) {
                this.mainFrame.showScreen("GENERAL_SETTINGS");
            }
        });
        add(gearBtn);

        backToAdminBtn = new JButton("← Back to Admin Portal");
        backToAdminBtn.setFont(new Font("Arial", Font.BOLD, 13));
        backToAdminBtn.setBackground(MAROON);
        backToAdminBtn.setForeground(WHITE);
        backToAdminBtn.setFocusPainted(false);
        backToAdminBtn.setBorder(BorderFactory.createEmptyBorder(6, 14, 6, 14));
        backToAdminBtn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        backToAdminBtn.setBounds(1055, 22, 195, 36);
        backToAdminBtn.addActionListener(e -> {
            if (this.mainFrame != null) {
                this.mainFrame.showScreen("ADMIN");
            }
        });
        add(backToAdminBtn);

        addComponentListener(new ComponentAdapter() {
            @Override
            public void componentShown(ComponentEvent e) {
                syncRoleControls();
            }
        });

        syncRoleControls();
    }

    private boolean isAdminUser() {
        return mainFrame != null
                && mainFrame.getCurrentUser() != null
                && "ADMIN".equalsIgnoreCase(mainFrame.getCurrentUser().getRole());
    }

    public final void syncRoleControls() {
        boolean admin = isAdminUser();
        cartBtn.setVisible(!admin);
        cartBtn.setEnabled(!admin);
        userBtn.setVisible(!admin);
        userBtn.setEnabled(!admin);
        gearBtn.setVisible(!admin);
        gearBtn.setEnabled(!admin);
        backToAdminBtn.setVisible(admin);
    }

    public void setLeftTitle(String text) {
        if (leftTitleLabel != null) {
            leftTitleLabel.setText(text);
        }
    }

    private JButton createIconButton(Icon icon) {
        JButton btn = new JButton(icon);
        btn.setContentAreaFilled(false);
        btn.setBorderPainted(false);
        btn.setFocusPainted(false);
        btn.setOpaque(false);
        btn.setMargin(new Insets(0, 0, 0, 0));
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        return btn;
    }

    private static class HeaderIcon implements Icon {
        static final int BACK = 1;
        static final int CART = 2;
        static final int USER = 3;
        static final int GEAR = 4;

        private final int type;
        private final int w;
        private final int h;

        HeaderIcon(int type, int w, int h) {
            this.type = type;
            this.w = w;
            this.h = h;
        }

        @Override
        public int getIconWidth() {
            return w;
        }

        @Override
        public int getIconHeight() {
            return h;
        }

        @Override
        public void paintIcon(Component c, Graphics g0, int x, int y) {
            Graphics2D g = (Graphics2D) g0.create();
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL, RenderingHints.VALUE_STROKE_PURE);
            g.translate(x, y);
            g.setColor(WHITE);

            if (type == BACK) {
                g.setStroke(new BasicStroke(2.4f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                g.drawLine(2, h / 2, w - 2, h / 2);
                g.drawLine(2, h / 2, w / 2 - 2, 3);
                g.drawLine(2, h / 2, w / 2 - 2, h - 3);
            } else if (type == CART) {
                g.setStroke(new BasicStroke(2.0f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                Path2D.Double cart = new Path2D.Double();
                cart.moveTo(1, 3);
                cart.lineTo(5, 3);
                cart.lineTo(8, 15);
                cart.lineTo(22, 15);
                cart.lineTo(24, 6);
                cart.lineTo(6, 6);
                g.draw(cart);
                g.setStroke(new BasicStroke(1.4f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                g.drawLine(7, 10, 23, 10);
                g.fillOval(8, 18, 4, 4);
                g.fillOval(18, 18, 4, 4);
            } else if (type == USER) {
                double headSize = w * 0.42;
                g.fill(new Ellipse2D.Double((w - headSize) / 2.0, 2, headSize, headSize));
                g.fill(new Arc2D.Double(2, h * 0.52, w - 4, h * 0.85, 0, 180, Arc2D.PIE));
            } else if (type == GEAR) {
                double cx = w / 2.0;
                double cy = h / 2.0;
                double outerR = Math.min(w, h) / 2.0 - 1.5;
                double innerR = outerR * 0.74;
                Path2D.Double gear = new Path2D.Double();
                double[] angles = {-13, -7, 7, 13};
                double[] radii = {innerR, outerR, outerR, innerR};
                for (int i = 0; i < 8; i++) {
                    double base = Math.toRadians(i * 45);
                    for (int k = 0; k < 4; k++) {
                        double a = base + Math.toRadians(angles[k]);
                        double px = cx + radii[k] * Math.cos(a);
                        double py = cy + radii[k] * Math.sin(a);
                        if (i == 0 && k == 0) {
                            gear.moveTo(px, py);
                        } else {
                            gear.lineTo(px, py);
                        }
                    }
                }
                gear.closePath();
                g.setStroke(new BasicStroke(2.0f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                g.draw(gear);
                double holeR = outerR * 0.34;
                g.draw(new Ellipse2D.Double(cx - holeR, cy - holeR, holeR * 2, holeR * 2));
            }

            g.dispose();
        }
    }
}