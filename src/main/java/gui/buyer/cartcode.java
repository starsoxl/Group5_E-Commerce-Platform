package gui.buyer;

import java.awt.*;
import java.awt.event.*;
import java.awt.geom.*;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import javax.swing.*;
import javax.swing.plaf.basic.BasicButtonUI;
import javax.swing.plaf.basic.BasicScrollBarUI;

import db.DatabaseManager;
import db.ImageLoader;
import db.ShippidieDAO;
import gui.MainFrame;
import gui.seller.Product;

public class cartcode extends JPanel implements ActionListener {

    private final MainFrame mainFrame;

    // ---------- colors
    private Color bg = new Color(255, 253, 247);
    private Color beige = new Color(240, 234, 220);
    private Color ticketBeige = new Color(230, 224, 209);
    private Color ticketGray = new Color(122, 122, 122);
    private Color yellow = new Color(233, 185, 83);
    private Color redbar = new Color(242, 107, 107);
    private Color delred = new Color(224, 60, 60);
    private Color linegray = new Color(214, 209, 198);

    // ---------- header & panels
    private BuyerHeader header;
    private JPanel colbar, listpanel, content, bottombar;
    private VoucherPopover voucherPopover;

    // ---------- column header
    private JLabel colproduct, colunit, colqty, coltotal;

    // ---------- list
    private JScrollPane scroll;
    private JScrollBar scrollbar;

    // ---------- bottom bar
    private JCheckBox selectall;
    private JButton delete, vouchers, checkout;
    private JLabel totalcount, totalamount, saved, savedamount;

    // ---------- data (LinkedList)
    private LinkedList<Seller> sellers = new LinkedList<Seller>();
    private LinkedList<VoucherOption> voucherList = new LinkedList<VoucherOption>();

    // ---------- components of each row
    private LinkedList<CartItem> allitems = new LinkedList<CartItem>();
    private LinkedList<JCheckBox> checks = new LinkedList<JCheckBox>();
    private LinkedList<JButton> variations = new LinkedList<JButton>();
    private LinkedList<JButton> minuses = new LinkedList<JButton>();
    private LinkedList<JButton> pluses = new LinkedList<JButton>();
    private LinkedList<JButton> trashes = new LinkedList<JButton>();
    private LinkedList<JLabel> varlabels = new LinkedList<JLabel>();
    private LinkedList<JLabel> qtylabels = new LinkedList<JLabel>();
    private LinkedList<JLabel> totallabels = new LinkedList<JLabel>();

    private VoucherOption appliedVoucher = null;

    public cartcode() {
        this(null);
    }

    public cartcode(MainFrame mainFrame) {
        this.mainFrame = mainFrame;

        setPreferredSize(new Dimension(1280, 720));
        setBackground(bg);
        setLayout(null);

        // ---------- voucher popover (added at index 0 so it floats above everything)
        voucherPopover = new VoucherPopover();
        voucherPopover.setBounds(250, 152, 396, 468);
        voucherPopover.setVisible(false);
        add(voucherPopover, 0);

        // ---------- bottom bar
        bottombar = new RoundPanel(bg, 8, true);
        bottombar.setBounds(47, 608, 1185, 102);
        add(bottombar);

        selectall = new JCheckBox("Select All");
        selectall.setIcon(new BoxIcon(false));
        selectall.setSelectedIcon(new BoxIcon(true));
        selectall.setFont(new Font("SansSerif", Font.PLAIN, 16));
        selectall.setIconTextGap(10);
        selectall.setOpaque(false);
        selectall.setFocusPainted(false);
        selectall.setBorder(null);
        selectall.setMargin(new Insets(0, 0, 0, 0));
        selectall.setBounds(26, 40, 130, 24);
        bottombar.add(selectall);

        delete = new JButton("Delete");
        flat(delete);
        delete.setFont(new Font("SansSerif", Font.PLAIN, 16));
        delete.setForeground(delred);
        delete.setHorizontalAlignment(SwingConstants.LEFT);
        delete.setBounds(164, 39, 65, 24);
        bottombar.add(delete);

        vouchers = new JButton("Vouchers", new DrawIcon(6, 34, 24));
        flat(vouchers);
        vouchers.setFont(new Font("SansSerif", Font.PLAIN, 17));
        vouchers.setIconTextGap(10);
        vouchers.setHorizontalAlignment(SwingConstants.LEFT);
        vouchers.setBounds(338, 31, 130, 39);
        bottombar.add(vouchers);

        totalcount = new JLabel("Total (0):", SwingConstants.RIGHT);
        totalcount.setFont(new Font("SansSerif", Font.PLAIN, 14));
        totalcount.setBounds(650, 31, 95, 21);
        bottombar.add(totalcount);

        totalamount = new JLabel(formatMoney(0), SwingConstants.LEFT);
        totalamount.setFont(new Font("SansSerif", Font.BOLD, 28));
        totalamount.setBounds(752, 18, 225, 47);
        bottombar.add(totalamount);

        saved = new JLabel("Saved", SwingConstants.RIGHT);
        saved.setFont(new Font("SansSerif", Font.BOLD, 12));
        saved.setBounds(693, 65, 52, 18);
        bottombar.add(saved);

        savedamount = new JLabel(formatMoney(0), SwingConstants.LEFT);
        savedamount.setFont(new Font("SansSerif", Font.PLAIN, 13));
        savedamount.setBounds(752, 65, 140, 18);
        bottombar.add(savedamount);

        checkout = new JButton("Check Out");
        flat(checkout);
        checkout.setOpaque(true);
        checkout.setContentAreaFilled(true);
        checkout.setBackground(yellow);
        checkout.setForeground(new Color(35, 28, 10));
        checkout.setFont(new Font("SansSerif", Font.PLAIN, 18));
        checkout.setBounds(985, 27, 178, 46);
        bottombar.add(checkout);

        // ---------- list
        listpanel = new RoundPanel(beige, 10, false);
        listpanel.setBounds(51, 181, 1177, 524);
        add(listpanel);

        content = new JPanel();
        content.setLayout(null);
        content.setOpaque(false);

        scroll = new JScrollPane(content, ScrollPaneConstants.VERTICAL_SCROLLBAR_NEVER,
                ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        scroll.setBorder(null);
        scroll.setOpaque(false);
        scroll.getViewport().setOpaque(false);
        scroll.setWheelScrollingEnabled(false);
        scroll.setBounds(0, 0, 1177, 524);
        listpanel.add(scroll);

        scrollbar = new JScrollBar(JScrollBar.VERTICAL, 0, 171, 0, 340);
        scrollbar.setUI(new RedBarUI());
        scrollbar.setOpaque(false);
        scrollbar.setBounds(1169, 79, 8, 445);
        listpanel.add(scrollbar, 0);

        scrollbar.addAdjustmentListener(new AdjustmentListener() {
            public void adjustmentValueChanged(AdjustmentEvent e) {
                int max = scrollbar.getMaximum() - scrollbar.getVisibleAmount();
                if (max <= 0) return;
                int contentheight = content.getPreferredSize().height;
                int viewheight = scroll.getViewport().getHeight();
                int offset = (int) ((scrollbar.getValue() / (double) max) * Math.max(0, contentheight - viewheight));
                scroll.getViewport().setViewPosition(new Point(0, offset));
            }
        });
        MouseWheelListener wheel = new MouseWheelListener() {
            public void mouseWheelMoved(MouseWheelEvent e) {
                scrollbar.setValue(scrollbar.getValue() + e.getWheelRotation() * 12);
            }
        };
        scroll.addMouseWheelListener(wheel);
        scrollbar.addMouseWheelListener(wheel);

        // ---------- column header
        colbar = new RoundPanel(beige, 10, false);
        colbar.setBounds(51, 103, 1177, 56);
        add(colbar);

        colproduct = new JLabel("Product");
        colproduct.setFont(new Font("SansSerif", Font.PLAIN, 14));
        colproduct.setBounds(78, 16, 131, 21);
        colbar.add(colproduct);

        colunit = new JLabel("Unit Price", SwingConstants.CENTER);
        colunit.setFont(new Font("SansSerif", Font.PLAIN, 14));
        colunit.setBounds(562, 16, 131, 21);
        colbar.add(colunit);

        colqty = new JLabel("Quantity", SwingConstants.CENTER);
        colqty.setFont(new Font("SansSerif", Font.PLAIN, 14));
        colqty.setBounds(741, 16, 131, 21);
        colbar.add(colqty);

        coltotal = new JLabel("Total Price", SwingConstants.CENTER);
        coltotal.setFont(new Font("SansSerif", Font.PLAIN, 14));
        coltotal.setBounds(922, 16, 131, 21);
        colbar.add(coltotal);

        // ---------- shared header
        header = new BuyerHeader(mainFrame, true, "Cart (0)", this::backClicked);
        add(header);

        // ---------- action listeners
        selectall.addActionListener(this);
        delete.addActionListener(this);
        vouchers.addActionListener(this);
        checkout.addActionListener(this);

        // FORCE reload immediately on construction so items populate right away
        reloadFromDatabase();

        addComponentListener(new ComponentAdapter() {
            @Override
            public void componentShown(ComponentEvent e) {
                reloadFromDatabase();
            }
        });
    }

    private String getActiveUserId() {
        if (mainFrame != null && mainFrame.getCurrentUser() != null) {
            return mainFrame.getCurrentUser().getUserId();
        }
        return "";
    }

    private String formatMoney(double phpAmount) {
        if (mainFrame != null) {
            return mainFrame.formatPrice(phpAmount);
        }
        return String.format("PHP %.2f", phpAmount);
    }

    private String resolveStoreName(ShippidieDAO.CartRow r) {
        if (r.sellerName != null && !r.sellerName.trim().isEmpty()) {
            return r.sellerName.trim();
        }
        Product prod = DatabaseManager.loadProductById(r.productId);
        if (prod != null && prod.getSellerId() != null && !prod.getSellerId().trim().isEmpty()) {
            gui.seller.Seller dbSeller = DatabaseManager.loadSeller(prod.getSellerId());
            if (dbSeller != null && dbSeller.getStoreName() != null && !dbSeller.getStoreName().trim().isEmpty()) {
                return dbSeller.getStoreName().trim();
            }
        }
        return "Shippidie Store";
    }

    public void reloadFromDatabase() {
        String userId = getActiveUserId();
        sellers.clear();

        if (!userId.isEmpty()) {
            List<ShippidieDAO.CartRow> dbRows = ShippidieDAO.getCartItems(userId);
            Map<String, Seller> grouped = new LinkedHashMap<>();
            for (ShippidieDAO.CartRow r : dbRows) {
                String storeName = resolveStoreName(r);
                Seller seller = grouped.computeIfAbsent(storeName, Seller::new);
                CartItem item = new CartItem(
                        r.cartItemId,
                        r.productId,
                        r.productName,
                        r.category,
                        r.selectedVariation,
                        r.availableColors,
                        r.mainImagePath,
                        r.pricePhp,
                        r.stock,
                        r.quantity,
                        r.selected
                );
                seller.items.add(item);
            }
            sellers.addAll(grouped.values());
        }

        // Load admin-configured vouchers from DB
        voucherList.clear();
        for (ShippidieDAO.VoucherRecord vr : ShippidieDAO.getAvailableVouchers()) {
            voucherList.add(VoucherOption.fromRecord(vr));
        }

        if (appliedVoucher != null) {
            boolean stillValid = false;
            for (VoucherOption v : voucherList) {
                if (v.code.equalsIgnoreCase(appliedVoucher.code)) {
                    appliedVoucher = v;
                    stillValid = true;
                    break;
                }
            }
            if (!stillValid) appliedVoucher = null;
        }

        showItems();
        updateTotals();
    }

    void showItems() {
        content.removeAll();
        allitems.clear();
        checks.clear();
        variations.clear();
        minuses.clear();
        pluses.clear();
        trashes.clear();
        varlabels.clear();
        qtylabels.clear();
        totallabels.clear();

        if (sellers.isEmpty()) {
            JLabel emptyLbl = new JLabel("Your shopping cart is currently empty.", SwingConstants.CENTER);
            emptyLbl.setFont(new Font("SansSerif", Font.BOLD, 16));
            emptyLbl.setForeground(new Color(110, 105, 95));
            emptyLbl.setBounds(340, 180, 500, 30);
            content.add(emptyLbl);
            content.setPreferredSize(new Dimension(1177, 524));
            content.revalidate();
            content.repaint();
            return;
        }

        int y0 = 0;
        for (Seller s : sellers) {

            JLabel store = new JLabel(new DrawIcon(4, 29, 26));
            store.setBounds(51, y0 + 26, 29, 26);
            content.add(store);

            JLabel sname = new JLabel(s.name);
            sname.setFont(new Font("SansSerif", Font.BOLD, 21));
            sname.setForeground(new Color(45, 40, 30));
            sname.setBounds(90, y0 + 24, 480, 31);
            content.add(sname);

            JPanel line = new JPanel();
            line.setBackground(linegray);
            line.setBounds(48, y0 + 77, 1041, 1);
            content.add(line);

            int k = 0;
            for (CartItem it : s.items) {
                int cy = y0 + 140 + 102 * k;

                JCheckBox cb = new JCheckBox();
                cb.setIcon(new BoxIcon(false));
                cb.setSelectedIcon(new BoxIcon(true));
                cb.setSelected(it.selected);
                cb.setOpaque(false);
                cb.setFocusPainted(false);
                cb.setBorder(null);
                cb.setMargin(new Insets(0, 0, 0, 0));
                cb.setBounds(29, cy - 9, 17, 17);
                cb.addActionListener(this);
                content.add(cb);

                JPanel img = new RoundPanel(Color.WHITE, 8, false);
                img.setBounds(67, cy - 38, 77, 77);
                img.add(ImageLoader.createImageLabel(it.imagePath, 77, 77, ""));
                content.add(img);

                JLabel name = new JLabel(it.name);
                name.setFont(new Font("SansSerif", Font.PLAIN, 16));
                name.setBounds(157, cy - 39, 235, 26);
                content.add(name);

                JButton var = new JButton("Variation ▼");
                flat(var);
                var.setFont(new Font("SansSerif", Font.PLAIN, 14));
                var.setForeground(new Color(60, 60, 60));
                var.setBounds(400, cy - 26, 84, 21);
                var.addActionListener(this);
                content.add(var);

                JLabel varlbl = new JLabel(it.variation, SwingConstants.CENTER);
                varlbl.setFont(new Font("SansSerif", Font.PLAIN, 13));
                varlbl.setForeground(new Color(125, 125, 125));
                varlbl.setBounds(393, cy - 8, 95, 18);
                content.add(varlbl);

                JLabel unit = new JLabel(formatMoney(it.pricePhp), SwingConstants.CENTER);
                unit.setFont(new Font("SansSerif", Font.PLAIN, 16));
                unit.setBounds(560, cy - 12, 134, 24);
                content.add(unit);

                JPanel qp = new QtyPanel();
                qp.setBounds(743, cy - 14, 124, 30);
                content.add(qp);

                JButton minus = new JButton(new DrawIcon(7, 34, 30));
                flat(minus);
                minus.setBounds(0, 0, 34, 30);
                minus.addActionListener(this);
                qp.add(minus);

                JLabel qty = new JLabel("" + it.qty, SwingConstants.CENTER);
                qty.setFont(new Font("SansSerif", Font.PLAIN, 16));
                qty.setBounds(34, 0, 55, 30);
                qp.add(qty);

                JButton plus = new JButton(new DrawIcon(8, 34, 30));
                flat(plus);
                plus.setBounds(90, 0, 34, 30);
                plus.addActionListener(this);
                qp.add(plus);

                JLabel tot = new JLabel(formatMoney(it.totalPhp()), SwingConstants.CENTER);
                tot.setFont(new Font("SansSerif", Font.PLAIN, 16));
                tot.setBounds(920, cy - 12, 134, 24);
                content.add(tot);

                JButton trash = new JButton(new DrawIcon(5, 21, 24));
                flat(trash);
                trash.setBounds(1078, cy - 12, 21, 24);
                trash.addActionListener(this);
                content.add(trash);

                allitems.add(it);
                checks.add(cb);
                variations.add(var);
                varlabels.add(varlbl);
                minuses.add(minus);
                pluses.add(plus);
                qtylabels.add(qty);
                totallabels.add(tot);
                trashes.add(trash);
                k++;
            }
            y0 += 94 + 102 * s.items.size();
        }

        int ch = y0 + 118;
        content.setPreferredSize(new Dimension(1177, ch));
        content.revalidate();
        content.repaint();
        int maxy = Math.max(0, ch - 524);
        scroll.getViewport().setViewPosition(new Point(0, Math.min(scroll.getViewport().getViewPosition().y, maxy)));
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        Object src = e.getSource();

        if (src == selectall) {
            selectAllClicked();
            return;
        }
        if (src == delete) {
            deleteClicked();
            return;
        }
        if (src == vouchers) {
            vouchersClicked();
            return;
        }
        if (src == checkout) {
            checkoutClicked();
            return;
        }

        int i = checks.indexOf(src);
        if (i != -1) {
            checkboxClicked(i);
            return;
        }
        i = variations.indexOf(src);
        if (i != -1) {
            variationClicked(i);
            return;
        }
        i = minuses.indexOf(src);
        if (i != -1) {
            minusClicked(i);
            return;
        }
        i = pluses.indexOf(src);
        if (i != -1) {
            plusClicked(i);
            return;
        }
        i = trashes.indexOf(src);
        if (i != -1) {
            trashClicked(i);
            return;
        }
    }

    void backClicked() {
        if (mainFrame != null) {
            mainFrame.showScreen("HOME");
        }
    }

    void selectAllClicked() {
        boolean sel = selectall.isSelected();
        for (CartItem it : allitems) {
            it.selected = sel;
            if (it.cartItemId > 0) {
                ShippidieDAO.updateCartItemSelected(it.cartItemId, sel);
            }
        }
        showItems();
        updateTotals();
    }

    void deleteClicked() {
        int removed = 0;
        Iterator<Seller> si = sellers.iterator();
        while (si.hasNext()) {
            Seller s = si.next();
            Iterator<CartItem> ii = s.items.iterator();
            while (ii.hasNext()) {
                CartItem item = ii.next();
                if (item.selected) {
                    if (item.cartItemId > 0) {
                        ShippidieDAO.deleteCartItem(item.cartItemId);
                    }
                    ii.remove();
                    removed++;
                }
            }
            if (s.items.isEmpty()) {
                si.remove();
            }
        }
        if (removed == 0) {
            JOptionPane.showMessageDialog(this, "No items selected.", "Delete", JOptionPane.INFORMATION_MESSAGE);
        }
        showItems();
        updateTotals();
    }

    void vouchersClicked() {
        if (voucherPopover.isVisible()) {
            voucherPopover.setVisible(false);
        } else {
            voucherPopover.openWithCurrentSelection(appliedVoucher);
        }
    }

    void checkoutClicked() {
        voucherPopover.setVisible(false);
        LinkedList<CartItem> picked = new LinkedList<CartItem>();

        for (CartItem it : allitems) {
            if (it.selected) {
                picked.add(it);
            }
        }

        if (picked.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                    "Please select at least one item to check out.",
                    "Check Out", JOptionPane.WARNING_MESSAGE);
            return;
        }

        if (appliedVoucher != null && !isVoucherEligibleForSelectedItems(appliedVoucher)) {
            String removedCode = appliedVoucher.code;
            appliedVoucher = null;
            updateTotals();
            JOptionPane.showMessageDialog(this,
                    "Voucher " + removedCode + " was removed because your selected items no longer meet its requirements.",
                    "Voucher Removed", JOptionPane.WARNING_MESSAGE);
        }

        if (mainFrame != null) {
            mainFrame.showDynamicScreen("CHECKOUT", new checkoutCode(mainFrame, this, picked, appliedVoucher));
        }
    }

    void completeCheckout(LinkedList<CartItem> purchasedItems) {
        appliedVoucher = null;
        reloadFromDatabase();
    }

    void checkboxClicked(int i) {
        CartItem it = allitems.get(i);
        it.selected = checks.get(i).isSelected();
        if (it.cartItemId > 0) {
            ShippidieDAO.updateCartItemSelected(it.cartItemId, it.selected);
        }
        updateTotals();
    }

    void variationClicked(int i) {
        CartItem it = allitems.get(i);
        String[] choices = it.availableColors.toArray(new String[0]);
        Object pick = JOptionPane.showInputDialog(this, "Choose available variation:", "Variation",
                JOptionPane.PLAIN_MESSAGE, null, choices, it.variation);
        if (pick != null) {
            it.variation = pick.toString();
            varlabels.get(i).setText(it.variation);
            if (it.cartItemId > 0) {
                ShippidieDAO.updateCartItemVariation(it.cartItemId, it.variation);
            }
        }
    }

    void minusClicked(int i) {
        CartItem it = allitems.get(i);
        if (it.qty > 1) {
            it.qty--;
            if (it.cartItemId > 0) {
                ShippidieDAO.updateCartItemQuantity(it.cartItemId, it.qty);
            }
        }
        qtylabels.get(i).setText("" + it.qty);
        totallabels.get(i).setText(formatMoney(it.totalPhp()));
        updateTotals();
    }

    void plusClicked(int i) {
        CartItem it = allitems.get(i);
        if (it.stock <= 0 || it.qty < it.stock) {
            it.qty++;
            if (it.cartItemId > 0) {
                ShippidieDAO.updateCartItemQuantity(it.cartItemId, it.qty);
            }
        }
        qtylabels.get(i).setText("" + it.qty);
        totallabels.get(i).setText(formatMoney(it.totalPhp()));
        updateTotals();
    }

    void trashClicked(int i) {
        final CartItem target = allitems.get(i);
        SwingUtilities.invokeLater(() -> deleteItem(target));
    }

    void deleteItem(CartItem target) {
        if (target.cartItemId > 0) {
            ShippidieDAO.deleteCartItem(target.cartItemId);
        }
        Iterator<Seller> si = sellers.iterator();
        while (si.hasNext()) {
            Seller s = si.next();
            if (s.items.remove(target)) {
                if (s.items.isEmpty()) {
                    si.remove();
                }
                break;
            }
        }
        showItems();
        updateTotals();
    }

    private double getSelectedSubtotalPhp() {
        double sub = 0.0;
        for (CartItem it : allitems) {
            if (it.selected) {
                sub += it.totalPhp();
            }
        }
        return sub;
    }

    private double getEligibleSubtotalPhp(VoucherOption v) {
        if (v == null) return 0.0;
        String appCat = v.applicableCategory;
        if (appCat == null || appCat.trim().isEmpty() || "ALL".equalsIgnoreCase(appCat.trim())) {
            return getSelectedSubtotalPhp();
        }
        double eligible = 0.0;
        for (CartItem it : allitems) {
            if (it.selected && it.category != null && appCat.trim().equalsIgnoreCase(it.category.trim())) {
                eligible += it.totalPhp();
            }
        }
        return eligible;
    }

    private boolean isVoucherEligibleForSelectedItems(VoucherOption v) {
        if (v == null) return true;
        double eligibleSub = getEligibleSubtotalPhp(v);
        return eligibleSub > 0.0 && eligibleSub >= v.minSpendPhp;
    }

    private String getVoucherIneligibilityReason(VoucherOption v) {
        if (v == null) return "";
        double selectedSub = getSelectedSubtotalPhp();
        if (selectedSub <= 0.0) {
            return "Please select at least one item in your cart before applying a voucher.";
        }
        String appCat = v.applicableCategory;
        boolean categoryRestricted = appCat != null && !appCat.trim().isEmpty() && !"ALL".equalsIgnoreCase(appCat.trim());
        double eligibleSub = getEligibleSubtotalPhp(v);
        if (categoryRestricted && eligibleSub <= 0.0) {
            return "Voucher " + v.code + " only applies to \"" + appCat + "\" items.";
        }
        if (eligibleSub < v.minSpendPhp) {
            double needed = v.minSpendPhp - eligibleSub;
            String scope = categoryRestricted ? " (" + appCat + " items)" : "";
            return "Voucher " + v.code + " requires a minimum spend of " + formatMoney(v.minSpendPhp)
                    + scope + ".\nCurrent eligible subtotal: " + formatMoney(eligibleSub)
                    + " (add " + formatMoney(needed) + " more).";
        }
        return "";
    }

    void updateTotals() {
        int count = allitems.size();
        int n = 0;
        double subPhp = 0;
        boolean all = count > 0;

        for (CartItem it : allitems) {
            if (it.selected) {
                n++;
                subPhp += it.totalPhp();
            } else {
                all = false;
            }
        }

        if (appliedVoucher != null && !isVoucherEligibleForSelectedItems(appliedVoucher)) {
            appliedVoucher = null;
            if (voucherPopover != null && voucherPopover.isVisible()) {
                voucherPopover.openWithCurrentSelection(null);
            }
        }

        double eligibleSubPhp = getEligibleSubtotalPhp(appliedVoucher);
        double savePhp = computeVoucherDiscountPhp(appliedVoucher, eligibleSubPhp, 59.0);

        header.setLeftTitle("Cart (" + count + ")");
        totalcount.setText("Total (" + n + "):");
        totalamount.setText(formatMoney(Math.max(0, subPhp - savePhp)));
        savedamount.setText(formatMoney(savePhp));
        selectall.setSelected(all && count > 0);
    }

    public static double computeVoucherDiscountPhp(VoucherOption v, double eligibleSubtotalPhp, double shippingFeePhp) {
        if (v == null || eligibleSubtotalPhp <= 0 || eligibleSubtotalPhp < v.minSpendPhp) {
            return 0.0;
        }
        if ("Free Shipping".equalsIgnoreCase(v.category)) {
            double cap = v.maxDiscountPhp > 0 ? v.maxDiscountPhp : shippingFeePhp;
            return Math.min(shippingFeePhp, cap);
        }
        double raw;
        if ("PERCENT".equalsIgnoreCase(v.discountType)) {
            raw = eligibleSubtotalPhp * (v.discountValue / 100.0);
        } else {
            raw = v.discountValue;
        }
        if (v.maxDiscountPhp > 0) {
            raw = Math.min(raw, v.maxDiscountPhp);
        }
        return Math.min(eligibleSubtotalPhp, raw);
    }

    void flat(JButton b) {
        b.setContentAreaFilled(false);
        b.setBorderPainted(false);
        b.setFocusPainted(false);
        b.setOpaque(false);
        b.setMargin(new Insets(0, 0, 0, 0));
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
    }

    static class CartItem {
        int cartItemId;
        String productId;
        String name, category, variation, imagePath;
        List<String> availableColors;
        double pricePhp;
        int stock;
        int qty;
        boolean selected;

        CartItem(int cartItemId, String productId, String productName, String category, String selectedVariation,
                 List<String> availableColors, String imagePath, double unitPricePhp, int availableStock,
                 int quantity, boolean selected) {
            this.cartItemId = cartItemId;
            this.productId = productId;
            this.name = productName;
            this.category = category;
            this.variation = selectedVariation;
            this.availableColors = (availableColors != null && !availableColors.isEmpty())
                    ? availableColors : List.of(selectedVariation);
            this.imagePath = imagePath;
            this.pricePhp = unitPricePhp;
            this.stock = availableStock;
            this.qty = quantity;
            this.selected = selected;
        }

        double totalPhp() {
            return pricePhp * qty;
        }
    }

    static class Seller {
        String name;
        LinkedList<CartItem> items = new LinkedList<CartItem>();

        Seller(String n) {
            name = n;
        }
    }

    public static class VoucherOption {
        String category;
        String applicableCategory;
        String code;
        String title;
        String discountType;
        double discountValue;
        double maxDiscountPhp;
        double minSpendPhp;
        String validUntil;

        static VoucherOption fromRecord(ShippidieDAO.VoucherRecord vr) {
            VoucherOption v = new VoucherOption();
            v.category = vr.category;
            v.applicableCategory = vr.applicableCategory;
            v.code = vr.code;
            v.title = vr.title;
            v.discountType = vr.discountType;
            v.discountValue = vr.discountValue;
            v.maxDiscountPhp = vr.maxDiscount;
            v.minSpendPhp = vr.minSpend;
            v.validUntil = vr.validUntil;
            return v;
        }
    }

    // ==========================================
    // CUSTOM VOUCHER POPOVER (Admin-Configured DB Vouchers)
    // ==========================================
    class VoucherPopover extends JPanel {
        private JTextField codeField;
        private JButton okBtn, cancelBtn, applyBtn;
        private JPanel listContent;
        private JScrollPane listScroll;
        private VoucherOption pendingSelection;

        VoucherPopover() {
            setLayout(null);
            setOpaque(false);

            JLabel titleLbl = new JLabel("Select Voucher");
            titleLbl.setFont(new Font("SansSerif", Font.BOLD, 16));
            titleLbl.setForeground(new Color(25, 25, 25));
            titleLbl.setBounds(24, 18, 220, 24);
            add(titleLbl);

            JPanel divider = new JPanel();
            divider.setBackground(new Color(222, 217, 207));
            divider.setBounds(24, 50, 348, 1);
            add(divider);

            JPanel addBar = new JPanel(null);
            addBar.setBackground(ticketBeige);
            addBar.setBounds(24, 62, 348, 44);
            add(addBar);

            JLabel addLbl = new JLabel("Voucher Code");
            addLbl.setFont(new Font("SansSerif", Font.PLAIN, 11));
            addLbl.setForeground(new Color(45, 45, 45));
            addLbl.setBounds(10, 12, 75, 20);
            addBar.add(addLbl);

            codeField = new JTextField();
            codeField.setFont(new Font("SansSerif", Font.PLAIN, 12));
            codeField.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(new Color(216, 211, 199), 1),
                    BorderFactory.createEmptyBorder(2, 8, 2, 8)));
            codeField.setBounds(88, 7, 188, 30);
            addBar.add(codeField);

            okBtn = new JButton("OK");
            okBtn.setFont(new Font("SansSerif", Font.PLAIN, 12));
            okBtn.setForeground(new Color(35, 35, 35));
            okBtn.setMargin(new Insets(0, 0, 0, 0));
            okBtn.setContentAreaFilled(false);
            okBtn.setBorderPainted(false);
            okBtn.setFocusPainted(false);
            okBtn.setOpaque(false);
            okBtn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            okBtn.setUI(new SimpleRoundButtonUI(Color.WHITE, new Color(216, 211, 199), 4));
            okBtn.setBounds(284, 7, 54, 30);
            okBtn.addActionListener(e -> lookupAdminVoucherCode());
            addBar.add(okBtn);

            listContent = new JPanel(null);
            listContent.setBackground(Color.WHITE);

            listScroll = new JScrollPane(listContent,
                    ScrollPaneConstants.VERTICAL_SCROLLBAR_AS_NEEDED,
                    ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
            listScroll.setBorder(null);
            listScroll.setBackground(Color.WHITE);
            listScroll.getViewport().setBackground(Color.WHITE);
            listScroll.getVerticalScrollBar().setUI(new GrayBarUI());
            listScroll.getVerticalScrollBar().setPreferredSize(new Dimension(6, 0));
            listScroll.getVerticalScrollBar().setUnitIncrement(14);
            listScroll.setBounds(24, 116, 356, 270);
            add(listScroll);

            cancelBtn = new JButton("Cancel");
            cancelBtn.setFont(new Font("SansSerif", Font.PLAIN, 13));
            cancelBtn.setForeground(new Color(35, 35, 35));
            cancelBtn.setMargin(new Insets(0, 0, 0, 0));
            cancelBtn.setContentAreaFilled(false);
            cancelBtn.setBorderPainted(false);
            cancelBtn.setFocusPainted(false);
            cancelBtn.setOpaque(false);
            cancelBtn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            cancelBtn.setUI(new SimpleRoundButtonUI(new Color(242, 242, 242), new Color(218, 218, 218), 4));
            cancelBtn.setBounds(190, 400, 86, 34);
            cancelBtn.addActionListener(e -> setVisible(false));
            add(cancelBtn);

            applyBtn = new JButton("Apply");
            applyBtn.setFont(new Font("SansSerif", Font.PLAIN, 13));
            applyBtn.setForeground(new Color(35, 28, 10));
            applyBtn.setMargin(new Insets(0, 0, 0, 0));
            applyBtn.setContentAreaFilled(false);
            applyBtn.setBorderPainted(false);
            applyBtn.setFocusPainted(false);
            applyBtn.setOpaque(false);
            applyBtn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            applyBtn.setUI(new SimpleRoundButtonUI(yellow, yellow, 4));
            applyBtn.setBounds(286, 400, 86, 34);
            applyBtn.addActionListener(e -> {
                if (pendingSelection != null && !isVoucherEligibleForSelectedItems(pendingSelection)) {
                    JOptionPane.showMessageDialog(cartcode.this,
                            getVoucherIneligibilityReason(pendingSelection),
                            "Minimum Spend Not Met", JOptionPane.WARNING_MESSAGE);
                    return;
                }
                appliedVoucher = pendingSelection;
                updateTotals();
                setVisible(false);
            });
            add(applyBtn);
        }

        void openWithCurrentSelection(VoucherOption current) {
            this.pendingSelection = (current != null && isVoucherEligibleForSelectedItems(current)) ? current : null;
            codeField.setText("");
            rebuildVoucherCards();
            setVisible(true);
        }

        private void lookupAdminVoucherCode() {
            String raw = codeField.getText().trim().toUpperCase();
            if (raw.isEmpty()) return;

            ShippidieDAO.VoucherRecord vr = ShippidieDAO.findVoucherByCode(raw);
            if (vr == null || !vr.isActive || vr.usedCount >= vr.usageLimit) {
                JOptionPane.showMessageDialog(cartcode.this,
                        "Voucher code \"" + raw + "\" is invalid, inactive, or has reached its admin usage limit.",
                        "Invalid Voucher", JOptionPane.WARNING_MESSAGE);
                return;
            }

            VoucherOption matched = null;
            for (VoucherOption v : voucherList) {
                if (v.code.equalsIgnoreCase(vr.code)) {
                    matched = v;
                    break;
                }
            }
            if (matched == null) {
                matched = VoucherOption.fromRecord(vr);
                voucherList.add(matched);
            }

            if (!isVoucherEligibleForSelectedItems(matched)) {
                JOptionPane.showMessageDialog(cartcode.this,
                        getVoucherIneligibilityReason(matched),
                        "Minimum Spend Not Met", JOptionPane.WARNING_MESSAGE);
                rebuildVoucherCards();
                return;
            }

            pendingSelection = matched;
            codeField.setText("");
            rebuildVoucherCards();
        }

        private void rebuildVoucherCards() {
            listContent.removeAll();
            int y = 4;

            y = addCategorySection("Free Shipping", y);
            y += 6;
            y = addCategorySection("Discount", y);

            listContent.setPreferredSize(new Dimension(346, Math.max(270, y + 8)));
            listContent.revalidate();
            listContent.repaint();
        }

        private int addCategorySection(String categoryName, int startY) {
            JLabel catLbl = new JLabel(categoryName);
            catLbl.setFont(new Font("SansSerif", Font.BOLD, 13));
            catLbl.setForeground(new Color(25, 25, 25));
            catLbl.setBounds(0, startY, 220, 20);
            listContent.add(catLbl);

            int y = startY + 26;
            for (VoucherOption v : voucherList) {
                if (!v.category.equalsIgnoreCase(categoryName)) continue;
                boolean eligible = isVoucherEligibleForSelectedItems(v);
                boolean isSelected = eligible && pendingSelection != null && v.code.equalsIgnoreCase(pendingSelection.code);
                VoucherTicketCard card = new VoucherTicketCard(v, isSelected, eligible);
                card.setBounds(4, y, 336, 82);
                card.addMouseListener(new MouseAdapter() {
                    @Override
                    public void mouseClicked(MouseEvent e) {
                        if (!isVoucherEligibleForSelectedItems(v)) {
                            JOptionPane.showMessageDialog(cartcode.this,
                                    getVoucherIneligibilityReason(v),
                                    "Minimum Spend Not Met", JOptionPane.WARNING_MESSAGE);
                            return;
                        }
                        boolean same = pendingSelection != null && pendingSelection.code.equalsIgnoreCase(v.code);
                        pendingSelection = same ? null : v;
                        rebuildVoucherCards();
                    }
                });
                listContent.add(card);
                y += 90;
            }
            return y;
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            int pad = 6;
            int cardX = pad;
            int cardY = pad;
            int cardW = getWidth() - pad * 2;
            int cardH = getHeight() - pad * 2 - 14;
            int tipX = cardX + cardW / 2;
            int tipY = cardY + cardH + 14;

            for (int i = 5; i >= 1; i--) {
                g2.setColor(new Color(0, 0, 0, 10));
                g2.fillRoundRect(cardX - i, cardY - i + 2, cardW + i * 2, cardH + i * 2, 12 + i, 12 + i);
                Polygon shadowTri = new Polygon(
                        new int[] { tipX - 15 - i, tipX + 15 + i, tipX },
                        new int[] { cardY + cardH - 1, cardY + cardH - 1, tipY + i },
                        3
                );
                g2.fill(shadowTri);
            }

            g2.setColor(Color.WHITE);
            g2.fillRoundRect(cardX, cardY, cardW, cardH, 12, 12);
            Polygon pointer = new Polygon(
                    new int[] { tipX - 15, tipX + 15, tipX },
                    new int[] { cardY + cardH - 1, cardY + cardH - 1, tipY },
                    3
            );
            g2.fill(pointer);

            g2.dispose();
        }
    }

    class VoucherTicketCard extends JPanel {
        private final VoucherOption voucher;
        private final boolean selected;
        private final boolean eligible;

        VoucherTicketCard(VoucherOption voucher, boolean selected, boolean eligible) {
            this.voucher = voucher;
            this.selected = selected;
            this.eligible = eligible;
            setLayout(null);
            setOpaque(false);
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            int w = getWidth();
            int h = getHeight();
            int stubW = 116;

            g2.setColor(eligible ? ticketBeige : new Color(241, 239, 234));
            g2.fillRect(stubW, 0, w - stubW, h);

            Area stubArea = new Area(new Rectangle2D.Double(0, 0, stubW, h));
            int notchRadius = 3;
            int step = 10;
            for (int ny = 5; ny < h; ny += step) {
                stubArea.subtract(new Area(new Ellipse2D.Double(-notchRadius, ny - notchRadius, notchRadius * 2, notchRadius * 2)));
            }
            g2.setColor(eligible ? ticketGray : new Color(175, 175, 175));
            g2.fill(stubArea);

            g2.setColor(Color.WHITE);
            g2.setFont(new Font("SansSerif", Font.BOLD, 12));
            g2.drawString(voucher.code, 14, h / 2 + 4);

            g2.setColor(eligible ? new Color(20, 20, 20) : new Color(135, 135, 135));
            g2.setFont(new Font("SansSerif", Font.BOLD, 12));
            g2.drawString(voucher.title, stubW + 12, 24);

            g2.setFont(new Font("SansSerif", Font.PLAIN, 10));
            String minLine = "Min. Spend " + formatMoney(voucher.minSpendPhp) + (eligible ? "" : " (Not met)");
            g2.drawString(minLine, stubW + 12, 38);

            g2.setColor(new Color(120, 120, 120));
            g2.drawString("Valid Until: " + voucher.validUntil, stubW + 12, h - 12);

            int rx = w - 24;
            int ry = (h - 13) / 2;
            g2.setColor(eligible ? Color.WHITE : new Color(235, 235, 235));
            g2.fillOval(rx, ry, 13, 13);
            g2.setColor(selected ? new Color(60, 60, 60) : new Color(175, 175, 175));
            g2.drawOval(rx, ry, 13, 13);

            if (selected) {
                g2.setColor(yellow.darker());
                g2.fillOval(rx + 3, ry + 3, 7, 7);
            }

            g2.dispose();
        }
    }

    class SimpleRoundButtonUI extends BasicButtonUI {
        Color fill, border;
        int arc;

        SimpleRoundButtonUI(Color fill, Color border, int arc) {
            this.fill = fill;
            this.border = border;
            this.arc = arc;
        }

        public void paint(Graphics g, JComponent c) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            AbstractButton b = (AbstractButton) c;
            Color f = b.getModel().isPressed() ? fill.darker() : fill;
            g2.setColor(f);
            g2.fillRoundRect(0, 0, c.getWidth() - 1, c.getHeight() - 1, arc, arc);
            g2.setColor(border);
            g2.drawRoundRect(0, 0, c.getWidth() - 1, c.getHeight() - 1, arc, arc);
            g2.dispose();
            super.paint(g, c);
        }
    }

    class GrayBarUI extends BasicScrollBarUI {
        protected JButton createDecreaseButton(int o) { return zero(); }
        protected JButton createIncreaseButton(int o) { return zero(); }

        JButton zero() {
            JButton b = new JButton();
            b.setPreferredSize(new Dimension(0, 0));
            return b;
        }

        protected void paintTrack(Graphics g, JComponent c, Rectangle r) {
            g.setColor(new Color(232, 232, 232));
            g.fillRect(r.x, r.y, r.width, r.height);
        }

        protected void paintThumb(Graphics g, JComponent c, Rectangle r) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setColor(new Color(165, 165, 165));
            g2.fillRoundRect(r.x, r.y, r.width, r.height, 3, 3);
            g2.dispose();
        }
    }

    class RoundPanel extends JPanel {
        Color c;
        int arc;
        boolean shadow;

        RoundPanel(Color c, int arc, boolean shadow) {
            this.c = c;
            this.arc = arc;
            this.shadow = shadow;
            setLayout(null);
            setOpaque(false);
        }

        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            if (shadow) {
                for (int i = 5; i >= 1; i--) {
                    g2.setColor(new Color(0, 0, 0, 9));
                    g2.fillRoundRect(5 - i, 5 - i + 3, getWidth() - 10 + 2 * i, getHeight() - 10 + 2 * i, arc + i, arc + i);
                }
                g2.setColor(c);
                g2.fillRoundRect(5, 5, getWidth() - 10, getHeight() - 10, arc, arc);
            } else {
                g2.setColor(c);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), arc, arc);
            }
            g2.dispose();
        }
    }

    class QtyPanel extends JPanel {
        QtyPanel() {
            setLayout(null);
            setOpaque(false);
        }

        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(Color.WHITE);
            g2.fillRoundRect(0, 0, getWidth(), getHeight(), 5, 5);
            g2.setColor(new Color(228, 224, 214));
            g2.drawLine(34, 0, 34, getHeight());
            g2.drawLine(89, 0, 89, getHeight());
            g2.dispose();
        }
    }

    class BoxIcon implements Icon {
        boolean on;

        BoxIcon(boolean on) {
            this.on = on;
        }

        public int getIconWidth() { return 17; }
        public int getIconHeight() { return 17; }

        public void paintIcon(Component c, Graphics g0, int x, int y) {
            Graphics2D g = (Graphics2D) g0.create();
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g.setColor(Color.WHITE);
            g.fillRoundRect(x, y, 16, 16, 3, 3);
            g.setColor(new Color(120, 120, 120));
            g.drawRoundRect(x, y, 16, 16, 3, 3);
            if (on) {
                g.setColor(new Color(40, 40, 40));
                g.setStroke(new BasicStroke(1.8f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                g.drawLine(x + 3, y + 9, x + 7, y + 13);
                g.drawLine(x + 7, y + 13, x + 13, y + 3);
            }
            g.dispose();
        }
    }

    class DrawIcon implements Icon {
        int type, w, h;

        DrawIcon(int type, int w, int h) {
            this.type = type;
            this.w = w;
            this.h = h;
        }

        public int getIconWidth() { return w; }
        public int getIconHeight() { return h; }

        public void paintIcon(Component c, Graphics g0, int x, int y) {
            Graphics2D g = (Graphics2D) g0.create();
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL, RenderingHints.VALUE_STROKE_PURE);
            g.translate(x, y);
            g.setStroke(new BasicStroke(1.7f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            g.setColor(Color.BLACK);

            if (type == 4) {
                int ab = (int) (h * 0.40);
                g.drawRoundRect(1, 1, w - 3, ab, 4, 4);
                g.drawLine(w / 3, 1, w / 3, ab + 1);
                g.drawLine(2 * w / 3, 1, 2 * w / 3, ab + 1);
                g.drawLine(3, ab + 1, 3, h - 2);
                g.drawLine(w - 4, ab + 1, w - 4, h - 2);
                g.drawLine(3, h - 2, w - 4, h - 2);
                int dh = (int) (h * 0.30);
                g.drawRect(w / 2 - 3, h - 2 - dh, 6, dh);
            } else if (type == 5) {
                g.setStroke(new BasicStroke(1.4f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                g.drawLine(0, 3, w, 3);
                g.drawRect((int) (w * 0.33), 0, (int) (w * 0.34), 3);
                g.drawLine(2, 5, 3, h - 1);
                g.drawLine(w - 2, 5, w - 3, h - 1);
                g.drawLine(3, h - 1, w - 3, h - 1);
                g.drawLine((int) (w * 0.33), 8, (int) (w * 0.33), h - 4);
                g.drawLine((int) (w * 0.5), 8, (int) (w * 0.5), h - 4);
                g.drawLine((int) (w * 0.67), 8, (int) (w * 0.67), h - 4);
            } else if (type == 6) {
                g.setStroke(new BasicStroke(1.5f));
                g.drawRoundRect(1, 1, w - 2, h - 2, 6, 6);
                g.setStroke(new BasicStroke(1.3f, BasicStroke.CAP_BUTT, BasicStroke.JOIN_MITER, 10f,
                        new float[] { 2f, 2f }, 0f));
                g.drawLine(w / 3, 4, w / 3, h - 4);
                g.setStroke(new BasicStroke(1f));
                g.setFont(new Font("SansSerif", Font.BOLD, 13));
                g.drawString("%", w / 3 + 5, h / 2 + 5);
            } else if (type == 7) {
                g.setStroke(new BasicStroke(1.4f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                g.drawLine(w / 2 - 6, h / 2, w / 2 + 6, h / 2);
            } else if (type == 8) {
                g.setStroke(new BasicStroke(1.4f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                g.drawLine(w / 2 - 6, h / 2, w / 2 + 6, h / 2);
                g.drawLine(w / 2, h / 2 - 6, w / 2, h / 2 + 6);
            }
            g.dispose();
        }
    }

    class RedBarUI extends BasicScrollBarUI {
        protected JButton createDecreaseButton(int o) { return zero(); }
        protected JButton createIncreaseButton(int o) { return zero(); }

        JButton zero() {
            JButton b = new JButton();
            b.setPreferredSize(new Dimension(0, 0));
            return b;
        }

        protected void paintTrack(Graphics g, JComponent c, Rectangle r) {}

        protected void paintThumb(Graphics g, JComponent c, Rectangle r) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setColor(redbar);
            g2.fillRoundRect(r.x, r.y, r.width, r.height, 2, 2);
            g2.dispose();
        }
    }
}