package cafekiosk;

import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;
import java.awt.event.*;
import java.util.List;

/**
 * Main application window.
 * Hand-coded Swing UI (no NetBeans GUI builder needed).
 *
 * Layout:
 *   LEFT  — Menu panel (tabs: Drinks / Pastries)
 *   CENTER— Cart / receipt panel
 *   BOTTOM— Action bar (Checkout / Clear / Exit)
 */
public class CafeKioskFrame extends JFrame {

    // ── Palette ──────────────────────────────────────────────────────────
    private static final Color BG_DARK    = new Color(0x1A1A2E);
    private static final Color BG_PANEL   = new Color(0x16213E);
    private static final Color BG_CARD    = new Color(0x0F3460);
    private static final Color ACCENT     = new Color(0xE94560);
    private static final Color ACCENT2    = new Color(0x533483);
    private static final Color TEXT_MAIN  = new Color(0xEEEEEE);
    private static final Color TEXT_SUB   = new Color(0xAAB2BD);
    private static final Color TEXT_MUTED = new Color(0x666C76);
    private static final Color SUCCESS    = new Color(0x2ECC71);

    // ── Fonts ─────────────────────────────────────────────────────────────
    private static final Font FONT_TITLE  = new Font("Segoe UI", Font.BOLD,  22);
    private static final Font FONT_HEAD   = new Font("Segoe UI", Font.BOLD,  14);
    private static final Font FONT_BODY   = new Font("Segoe UI", Font.PLAIN, 13);
    private static final Font FONT_MONO   = new Font("Consolas",  Font.PLAIN, 12);
    private static final Font FONT_BTN    = new Font("Segoe UI", Font.BOLD,  13);
    private static final Font FONT_PRICE  = new Font("Segoe UI", Font.BOLD,  12);

    // ── State ─────────────────────────────────────────────────────────────
    private CustomerOrder order;
    private List<Drink>   drinks;
    private List<Pastry>  pastries;

    // ── UI Components ─────────────────────────────────────────────────────
    private JPanel     cartListPanel;
    private JLabel     lblSubtotal, lblTax, lblTotal;
    private JTextArea  receiptArea;
    private JPanel     mainView, receiptView;
    private CardLayout cardLayout;

    // ─────────────────────────────────────────────────────────────────────
    public CafeKioskFrame() {
        initData();
        initComponents();
    }

    private void initData() {
        order    = new CustomerOrder();
        drinks   = MenuData.getDrinks();
        pastries = MenuData.getPastries();
    }

    // ─────────────────────────────────────────────────────────────────────
    //  UI construction
    // ─────────────────────────────────────────────────────────────────────
    private void initComponents() {
        setTitle("Cafe Kiosk");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(1050, 700);
        setMinimumSize(new Dimension(900, 600));
        setLocationRelativeTo(null);
        getContentPane().setBackground(BG_DARK);
        setLayout(new BorderLayout(0, 0));

        add(buildHeader(),     BorderLayout.NORTH);
        add(buildBody(),       BorderLayout.CENTER);
        add(buildActionBar(),  BorderLayout.SOUTH);
    }

    // ── Header ────────────────────────────────────────────────────────────
    private JPanel buildHeader() {
        JPanel p = new JPanel(new BorderLayout());
        p.setBackground(BG_PANEL);
        p.setBorder(new EmptyBorder(14, 24, 14, 24));

        JLabel logo = new JLabel("☕  Cafe Kiosk");
        logo.setFont(FONT_TITLE);
        logo.setForeground(TEXT_MAIN);

        JLabel sub = new JLabel("Order at your own pace");
        sub.setFont(FONT_BODY);
        sub.setForeground(TEXT_SUB);

        JPanel left = new JPanel(new GridLayout(2, 1));
        left.setOpaque(false);
        left.add(logo);
        left.add(sub);

        // Order ID badge
        JLabel badge = new JLabel("Order #" + order.getOrderId());
        badge.setFont(FONT_PRICE);
        badge.setForeground(ACCENT);
        badge.setHorizontalAlignment(SwingConstants.RIGHT);

        p.add(left,  BorderLayout.WEST);
        p.add(badge, BorderLayout.EAST);

        // bottom border line
        p.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createMatteBorder(0, 0, 2, 0, ACCENT2),
            new EmptyBorder(14, 24, 14, 24)
        ));
        return p;
    }

    // ── Body = LEFT menu + CENTER cart ────────────────────────────────────
    private JSplitPane buildBody() {
        JSplitPane split = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT,
                buildMenuPanel(), buildCartPanel());
        split.setDividerLocation(520);
        split.setDividerSize(4);
        split.setBorder(null);
        split.setBackground(BG_DARK);
        return split;
    }

    // ── Menu panel with tabs ───────────────────────────────────────────────
    private JPanel buildMenuPanel() {
        JPanel p = new JPanel(new BorderLayout());
        p.setBackground(BG_PANEL);
        p.setBorder(new EmptyBorder(16, 16, 8, 8));

        JLabel lbl = new JLabel("Menu");
        lbl.setFont(FONT_HEAD);
        lbl.setForeground(TEXT_MAIN);
        lbl.setBorder(new EmptyBorder(0, 0, 10, 0));

        JTabbedPane tabs = new JTabbedPane();
        tabs.setBackground(BG_PANEL);
        tabs.setForeground(TEXT_MAIN);
        tabs.setFont(FONT_BTN);
        tabs.addTab("☕  Drinks",  buildDrinkGrid());
        tabs.addTab("🥐  Pastries", buildPastryGrid());

        p.add(lbl,  BorderLayout.NORTH);
        p.add(tabs, BorderLayout.CENTER);
        return p;
    }

    private JScrollPane buildDrinkGrid() {
        JPanel grid = new JPanel(new GridLayout(0, 2, 10, 10));
        grid.setBackground(BG_PANEL);
        grid.setBorder(new EmptyBorder(10, 4, 10, 4));

        for (Drink d : drinks) {
            grid.add(buildDrinkCard(d));
        }
        JScrollPane sp = new JScrollPane(grid);
        sp.setBorder(null);
        sp.getViewport().setBackground(BG_PANEL);
        return sp;
    }

    private JScrollPane buildPastryGrid() {
        JPanel grid = new JPanel(new GridLayout(0, 2, 10, 10));
        grid.setBackground(BG_PANEL);
        grid.setBorder(new EmptyBorder(10, 4, 10, 4));

        for (Pastry ps : pastries) {
            grid.add(buildPastryCard(ps));
        }
        JScrollPane sp = new JScrollPane(grid);
        sp.setBorder(null);
        sp.getViewport().setBackground(BG_PANEL);
        return sp;
    }

    // ── Drink card ────────────────────────────────────────────────────────
    private JPanel buildDrinkCard(Drink drink) {
        JPanel card = new JPanel(new GridBagLayout());
        card.setBackground(BG_CARD);
        card.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(ACCENT2, 1, true),
            new EmptyBorder(10, 12, 10, 12)
        ));

        GridBagConstraints g = new GridBagConstraints();
        g.fill = GridBagConstraints.HORIZONTAL;
        g.weightx = 1.0;
        g.insets = new Insets(2, 0, 2, 0);

        // Name
        JLabel name = new JLabel(drink.getName());
        name.setFont(FONT_HEAD);
        name.setForeground(TEXT_MAIN);
        g.gridy = 0; card.add(name, g);

        // Base price
        JLabel price = new JLabel("from ₱" + String.format("%.0f", drink.getPrice()));
        price.setFont(FONT_PRICE);
        price.setForeground(ACCENT);
        g.gridy = 1; card.add(price, g);

        // Size selector
        JPanel sizeRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 4, 0));
        sizeRow.setOpaque(false);
        JLabel sizeLbl = new JLabel("Size:");
        sizeLbl.setFont(FONT_BODY);
        sizeLbl.setForeground(TEXT_SUB);
        JComboBox<Drink.Size> sizeBox = new JComboBox<>(Drink.Size.values());
        sizeBox.setSelectedItem(Drink.Size.MEDIUM);
        sizeBox.setBackground(BG_DARK);
        sizeBox.setForeground(TEXT_MAIN);
        sizeBox.setFont(FONT_BODY);
        sizeBox.addActionListener(e -> drink.setSize((Drink.Size) sizeBox.getSelectedItem()));
        sizeRow.add(sizeLbl);
        sizeRow.add(sizeBox);
        g.gridy = 2; card.add(sizeRow, g);

        // Qty + Add
        JPanel row = buildQtyAddRow(drink);
        g.gridy = 3; card.add(row, g);

        return card;
    }

    // ── Pastry card ───────────────────────────────────────────────────────
    private JPanel buildPastryCard(Pastry pastry) {
        JPanel card = new JPanel(new GridBagLayout());
        card.setBackground(BG_CARD);
        card.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(ACCENT2, 1, true),
            new EmptyBorder(10, 12, 10, 12)
        ));

        GridBagConstraints g = new GridBagConstraints();
        g.fill = GridBagConstraints.HORIZONTAL;
        g.weightx = 1.0;
        g.insets = new Insets(2, 0, 2, 0);

        JLabel name = new JLabel(pastry.getName());
        name.setFont(FONT_HEAD);
        name.setForeground(TEXT_MAIN);
        g.gridy = 0; card.add(name, g);

        JLabel price = new JLabel("₱" + String.format("%.0f", pastry.getPrice()));
        price.setFont(FONT_PRICE);
        price.setForeground(ACCENT);
        g.gridy = 1; card.add(price, g);

        // Warm toggle
        JCheckBox warmBox = new JCheckBox("Warm it up");
        warmBox.setOpaque(false);
        warmBox.setForeground(TEXT_SUB);
        warmBox.setFont(FONT_BODY);
        warmBox.addActionListener(e -> pastry.setWarmed(warmBox.isSelected()));
        g.gridy = 2; card.add(warmBox, g);

        JPanel row = buildQtyAddRow(pastry);
        g.gridy = 3; card.add(row, g);

        return card;
    }

    // ── Qty spinner + Add button (shared) ─────────────────────────────────
    private JPanel buildQtyAddRow(Product product) {
        JPanel row = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
        row.setOpaque(false);

        JSpinner spinner = new JSpinner(new SpinnerNumberModel(1, 1, 99, 1));
        spinner.setPreferredSize(new Dimension(55, 26));
        spinner.setFont(FONT_BODY);
        ((JSpinner.DefaultEditor) spinner.getEditor()).getTextField().setBackground(BG_DARK);
        ((JSpinner.DefaultEditor) spinner.getEditor()).getTextField().setForeground(TEXT_MAIN);

        JButton addBtn = accentButton("Add to Order", ACCENT);
        addBtn.addActionListener(e -> {
            try {
                int qty = parseQty(spinner.getValue().toString());
                order.addItem(product, qty);
                refreshCart();
                flashButton(addBtn);
            } catch (InvalidQuantityException ex) {
                JOptionPane.showMessageDialog(this, ex.getMessage(),
                        "Invalid Quantity", JOptionPane.WARNING_MESSAGE);
            }
        });

        row.add(spinner);
        row.add(addBtn);
        return row;
    }

    // ── Cart / receipt panel ──────────────────────────────────────────────
    private JPanel buildCartPanel() {
        JPanel wrapper = new JPanel(new BorderLayout());
        wrapper.setBackground(BG_DARK);
        wrapper.setBorder(new EmptyBorder(16, 8, 8, 16));

        cardLayout = new CardLayout();
        JPanel cards = new JPanel(cardLayout);
        cards.setBackground(BG_DARK);

        // ---- MAIN VIEW (cart) ----
        mainView = new JPanel(new BorderLayout(0, 10));
        mainView.setBackground(BG_DARK);

        JLabel cartTitle = new JLabel("Your Order");
        cartTitle.setFont(FONT_HEAD);
        cartTitle.setForeground(TEXT_MAIN);
        cartTitle.setBorder(new EmptyBorder(0, 4, 6, 0));
        mainView.add(cartTitle, BorderLayout.NORTH);

        // Cart list
        cartListPanel = new JPanel();
        cartListPanel.setLayout(new BoxLayout(cartListPanel, BoxLayout.Y_AXIS));
        cartListPanel.setBackground(BG_DARK);
        JScrollPane cartScroll = new JScrollPane(cartListPanel);
        cartScroll.setBorder(null);
        cartScroll.getViewport().setBackground(BG_DARK);
        mainView.add(cartScroll, BorderLayout.CENTER);

        // Totals
        mainView.add(buildTotalsPanel(), BorderLayout.SOUTH);

        // ---- RECEIPT VIEW ----
        receiptView = new JPanel(new BorderLayout());
        receiptView.setBackground(BG_DARK);

        JLabel rcptTitle = new JLabel("Receipt");
        rcptTitle.setFont(FONT_HEAD);
        rcptTitle.setForeground(TEXT_MAIN);
        rcptTitle.setBorder(new EmptyBorder(0, 4, 6, 0));

        receiptArea = new JTextArea();
        receiptArea.setFont(FONT_MONO);
        receiptArea.setEditable(false);
        receiptArea.setBackground(BG_PANEL);
        receiptArea.setForeground(TEXT_MAIN);
        receiptArea.setBorder(new EmptyBorder(12, 16, 12, 16));
        JScrollPane rScroll = new JScrollPane(receiptArea);
        rScroll.setBorder(BorderFactory.createLineBorder(ACCENT2));

        JButton backBtn = accentButton("← Place New Order", SUCCESS);
        backBtn.addActionListener(e -> {
            order    = new CustomerOrder();
            drinks   = MenuData.getDrinks();
            pastries = MenuData.getPastries();
            refreshCart();
            cardLayout.show(cards, "main");
            // rebuild menu (simple: restart app or tell user to restart)
            JOptionPane.showMessageDialog(this,
                "New order started! Restart the app or re-add items from the menu.",
                "New Order", JOptionPane.INFORMATION_MESSAGE);
        });

        receiptView.add(rcptTitle,  BorderLayout.NORTH);
        receiptView.add(rScroll,    BorderLayout.CENTER);
        JPanel btnRow = new JPanel(new FlowLayout(FlowLayout.CENTER));
        btnRow.setOpaque(false);
        btnRow.add(backBtn);
        receiptView.add(btnRow, BorderLayout.SOUTH);

        cards.add(mainView,    "main");
        cards.add(receiptView, "receipt");
        cardLayout.show(cards, "main");

        wrapper.add(cards, BorderLayout.CENTER);
        return wrapper;
    }

    // ── Totals panel ──────────────────────────────────────────────────────
    private JPanel buildTotalsPanel() {
        JPanel p = new JPanel(new GridLayout(3, 2, 4, 4));
        p.setBackground(BG_PANEL);
        p.setBorder(new EmptyBorder(12, 16, 12, 16));

        lblSubtotal = totalsLabel("Subtotal", "₱0.00");
        lblTax      = totalsLabel("VAT (12%)", "₱0.00");
        lblTotal    = totalsLabel("Total", "₱0.00");

        p.add(totalsKey("Subtotal"));   p.add(lblSubtotal);
        p.add(totalsKey("VAT (12%)"));  p.add(lblTax);
        p.add(totalsKey("TOTAL"));      p.add(lblTotal);
        return p;
    }

    private JLabel totalsKey(String text) {
        JLabel l = new JLabel(text);
        l.setFont(FONT_BTN);
        l.setForeground(TEXT_SUB);
        return l;
    }

    private JLabel totalsLabel(String key, String val) {
        JLabel l = new JLabel(val);
        l.setFont(key.equals("Total") ? new Font("Segoe UI", Font.BOLD, 15) : FONT_BTN);
        l.setForeground(key.equals("Total") ? ACCENT : TEXT_MAIN);
        l.setHorizontalAlignment(SwingConstants.RIGHT);
        return l;
    }

    // ── Action bar ────────────────────────────────────────────────────────
    private JPanel buildActionBar() {
        JPanel bar = new JPanel(new FlowLayout(FlowLayout.RIGHT, 12, 10));
        bar.setBackground(BG_PANEL);
        bar.setBorder(BorderFactory.createMatteBorder(2, 0, 0, 0, ACCENT2));

        JButton clearBtn    = accentButton("Clear Order", TEXT_MUTED);
        JButton checkoutBtn = accentButton("Checkout →", SUCCESS);

        clearBtn.addActionListener(e -> {
            if (order.isEmpty()) return;
            int r = JOptionPane.showConfirmDialog(this,
                "Clear all items from your order?", "Clear Order",
                JOptionPane.YES_NO_OPTION);
            if (r == JOptionPane.YES_OPTION) {
                order.clearCart();
                refreshCart();
            }
        });

        checkoutBtn.addActionListener(e -> {
            if (order.isEmpty()) {
                JOptionPane.showMessageDialog(this,
                    "Your order is empty. Add some items first!",
                    "Empty Order", JOptionPane.INFORMATION_MESSAGE);
                return;
            }
            receiptArea.setText(order.buildReceipt());
            cardLayout.show((JPanel) checkoutBtn.getRootPane()
                .getContentPane().getComponent(1) /* body */, "receipt");
            // simpler: use the cards reference captured in closure
            showReceiptView();
        });

        bar.add(clearBtn);
        bar.add(checkoutBtn);
        return bar;
    }

    // ─────────────────────────────────────────────────────────────────────
    //  Cart refresh
    // ─────────────────────────────────────────────────────────────────────
    private void refreshCart() {
        cartListPanel.removeAll();

        if (order.isEmpty()) {
            JLabel empty = new JLabel("No items yet — add something from the menu.");
            empty.setForeground(TEXT_MUTED);
            empty.setFont(FONT_BODY);
            empty.setBorder(new EmptyBorder(20, 10, 0, 0));
            cartListPanel.add(empty);
        } else {
            for (CartItem ci : order.getItems()) {
                cartListPanel.add(buildCartRow(ci));
                cartListPanel.add(Box.createVerticalStrut(6));
            }
        }

        lblSubtotal.setText(String.format("₱%,.2f", order.getSubtotal()));
        lblTax.setText(String.format("₱%,.2f", order.getTax()));
        lblTotal.setText(String.format("₱%,.2f", order.calculateTotal()));

        cartListPanel.revalidate();
        cartListPanel.repaint();
    }

    private JPanel buildCartRow(CartItem ci) {
        JPanel row = new JPanel(new BorderLayout(8, 0));
        row.setBackground(BG_CARD);
        row.setBorder(new EmptyBorder(8, 12, 8, 12));
        row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 56));

        JLabel lbl = new JLabel(ci.getProduct().getDescription() + "  ×" + ci.getQuantity());
        lbl.setFont(FONT_BODY);
        lbl.setForeground(TEXT_MAIN);

        JLabel subtotal = new JLabel(String.format("₱%.2f", ci.getSubtotal()));
        subtotal.setFont(FONT_PRICE);
        subtotal.setForeground(ACCENT);

        JButton remove = new JButton("✕");
        remove.setFont(new Font("Segoe UI", Font.BOLD, 11));
        remove.setForeground(ACCENT);
        remove.setBackground(BG_CARD);
        remove.setBorder(new EmptyBorder(4, 8, 4, 8));
        remove.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        remove.setFocusPainted(false);
        remove.addActionListener(e -> {
            order.removeItem(ci);
            refreshCart();
        });

        JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT, 6, 0));
        right.setOpaque(false);
        right.add(subtotal);
        right.add(remove);

        row.add(lbl,   BorderLayout.CENTER);
        row.add(right, BorderLayout.EAST);
        return row;
    }

    // ─────────────────────────────────────────────────────────────────────
    //  Helpers
    // ─────────────────────────────────────────────────────────────────────
    /** Shows the receipt CardLayout panel. Navigates via stored card container. */
    private JPanel cardsRef; // set during buildCartPanel

    private void showReceiptView() {
        // Walk the component tree to find the cards panel
        Component body = getContentPane().getComponent(1); // CENTER
        if (body instanceof JSplitPane sp) {
            Component right = sp.getRightComponent();
            if (right instanceof JPanel wp) {
                Component inner = wp.getComponent(0);
                if (inner instanceof JPanel cards) {
                    receiptArea.setText(order.buildReceipt());
                    cardLayout.show(cards, "receipt");
                }
            }
        }
    }

    private int parseQty(String raw) throws InvalidQuantityException {
        try {
            int q = Integer.parseInt(raw.trim());
            if (q <= 0) throw new InvalidQuantityException(raw);
            return q;
        } catch (NumberFormatException e) {
            throw new InvalidQuantityException(raw);
        }
    }

    private JButton accentButton(String text, Color fg) {
        JButton btn = new JButton(text);
        btn.setFont(FONT_BTN);
        btn.setForeground(fg);
        btn.setBackground(BG_CARD);
        btn.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(fg, 1, true),
            new EmptyBorder(6, 16, 6, 16)
        ));
        btn.setFocusPainted(false);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.addMouseListener(new MouseAdapter() {
            @Override public void mouseEntered(MouseEvent e) {
                btn.setBackground(fg.darker());
                btn.setForeground(TEXT_MAIN);
            }
            @Override public void mouseExited(MouseEvent e) {
                btn.setBackground(BG_CARD);
                btn.setForeground(fg);
            }
        });
        return btn;
    }

    private void flashButton(JButton btn) {
        Color orig = btn.getBackground();
        btn.setBackground(SUCCESS);
        Timer t = new Timer(300, e -> btn.setBackground(orig));
        t.setRepeats(false);
        t.start();
    }

    // ─────────────────────────────────────────────────────────────────────
    //  Entry point
    // ─────────────────────────────────────────────────────────────────────
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            } catch (Exception ignored) {}
            new CafeKioskFrame().setVisible(true);
        });
    }
}
