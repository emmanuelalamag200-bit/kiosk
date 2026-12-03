package kiosk.frontend;

import java.awt.*;
import java.util.HashMap;
import java.util.Map;
import javax.swing.*;
import javax.swing.border.CompoundBorder;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import javax.swing.border.MatteBorder;

import kiosk.backend.CartItem;
import kiosk.backend.CustomerOrder;
import kiosk.backend.Drink;
import kiosk.backend.InvalidQuantityException;
import kiosk.backend.Pastry;
import kiosk.backend.Product;

/** Syntax Bandits Cafe: landing page + online ordering, built with Swing. */
public class CafeFrame extends JFrame {

    // ---- palette (same as the website) ----
    private static final Color BG = new Color(0xDDE6D0);
    private static final Color BG2 = new Color(0xCDD9BD);
    private static final Color INK = new Color(0x2B1A12);
    private static final Color MUTED = new Color(0x5A4A3F);
    private static final Color ACCENT = new Color(0xB8672A);
    private static final Color CARD = new Color(0xF7F3EA);
    private static final Color LINE = new Color(0xB9C6A8);

    // ---- fixed array of default menu items ----
    private static final Product[] MENU = {
        new Drink("Caramel Macchiato",
                new String[]{"Small", "Medium", "Large"}, new String[]{"S", "M", "L"},
                new double[]{135, 150, 165}, new String[]{"Caramel", "Vanilla", "Hazelnut"}),
        new Drink("Iced Americano",
                new String[]{"Regular", "Large"}, new String[]{"R", "L"},
                new double[]{110, 130}, new String[]{}),
        new Drink("Matcha Latte",
                new String[]{"Small", "Medium", "Large"}, new String[]{"S", "M", "L"},
                new double[]{145, 160, 175}, new String[]{}),
        new Pastry("Butter Croissant", 85),
        new Pastry("Blueberry Muffin", 95),
        new Pastry("Chocolate Chip Cookie", 70)
    };
    private static final double TAX_RATE = 0.12;

    /** What the customer has chosen on a menu card but not yet added. */
    private static class Pick {
        String size;
        String flavor;
        boolean warm;
        int qty = 1;
    }

    // ---- state ----
    private final Map<Product, Pick> picks = new HashMap<>();
    private int orderCounter = 42;
    private CustomerOrder order;
    private String category = "Drinks";
    private boolean placed = false;
    private String placedReceipt = "";
    private String placedId = "";

    // ---- components ----
    private JScrollPane scroll;
    private Section menuSection;
    private Section brewSection;
    private Section visitSection;
    private final JPanel tabsPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
    private final JPanel menuGrid = new JPanel(new GridLayout(1, 3, 22, 22));
    private RoundButton cartButton;
    private final JLabel toastLabel = new JLabel(" ");
    private Timer toastTimer;
    private JDialog cartDialog;
    private final JPanel cartBody = new JPanel();

    public CafeFrame() {
        super("Syntax Bandits Cafe");
        order = new CustomerOrder(newOrderId(), TAX_RATE);
        for (Product p : MENU) {
            Pick k = new Pick();
            if (p instanceof Drink) {
                Drink d = (Drink) p;
                k.size = d.getSizeNames()[0];
                if (d.getFlavors().length > 0) {
                    k.flavor = d.getFlavors()[0];
                }
            }
            picks.put(p, k);
        }
        initComponents();
        rebuildMenu();
        updateNav();
    }

    // ------------------------------------------------------------------
    // Page layout
    // ------------------------------------------------------------------
    private void initComponents() {
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(1180, 820);
        setMinimumSize(new Dimension(1000, 620));
        setLocationRelativeTo(null);

        Page page = new Page();
        page.add(buildNav());
        page.add(buildHero());
        menuSection = buildMenuSection();
        page.add(menuSection);
        brewSection = buildBrewSection();
        page.add(brewSection);
        visitSection = buildVisitSection();
        page.add(visitSection);

        scroll = new JScrollPane(page, ScrollPaneConstants.VERTICAL_SCROLLBAR_AS_NEEDED,
                ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        scroll.setBorder(null);
        scroll.getVerticalScrollBar().setUnitIncrement(24);
        setContentPane(scroll);

        buildCartDialog();
    }

    private Section buildNav() {
        Section nav = new Section(BG, 18, 40, 10, 40);
        JLabel brand = new JLabel("Syntax Bandits");
        brand.setFont(new Font("SansSerif", Font.BOLD, 22));
        brand.setForeground(INK);

        toastLabel.setForeground(ACCENT);
        toastLabel.setFont(new Font("SansSerif", Font.BOLD, 13));
        toastLabel.setHorizontalAlignment(SwingConstants.CENTER);

        JPanel links = new JPanel(new FlowLayout(FlowLayout.RIGHT, 18, 0));
        links.setOpaque(false);
        links.add(linkButton("Menu", () -> scrollTo(menuSection)));
        links.add(linkButton("How we brew", () -> scrollTo(brewSection)));
        links.add(linkButton("Visit", () -> scrollTo(visitSection)));
        cartButton = new RoundButton("View order", INK, BG, null, 999);
        cartButton.setBorder(new EmptyBorder(9, 20, 9, 20));
        cartButton.addActionListener(e -> openCart());
        links.add(cartButton);

        nav.add(brand, BorderLayout.WEST);
        nav.add(toastLabel, BorderLayout.CENTER);
        nav.add(links, BorderLayout.EAST);
        return nav;
    }

    private Section buildHero() {
        Section hero = new Section(BG, 30, 40, 60, 40);
        JPanel grid = new JPanel(new GridLayout(1, 2, 40, 0));
        grid.setOpaque(false);

        JPanel left = new JPanel();
        left.setOpaque(false);
        left.setLayout(new BoxLayout(left, BoxLayout.Y_AXIS));
        JLabel h1a = bigLabel("Coffee, brewed", 56);
        JLabel h1b = bigLabel("with care.", 56);
        JLabel p = htmlLabel("Small-batch espresso, silky milk and pastries baked every morning. "
                + "Order right here, no waiting in line.", 430, 17, MUTED);
        JPanel btns = new JPanel(new FlowLayout(FlowLayout.LEFT, 14, 0));
        btns.setOpaque(false);
        RoundButton order1 = new RoundButton("Order now", ACCENT, Color.WHITE, null, 999);
        order1.setBorder(new EmptyBorder(14, 30, 14, 30));
        order1.addActionListener(e -> scrollTo(menuSection));
        RoundButton find = new RoundButton("Find us", BG, INK, INK, 999);
        find.setBorder(new EmptyBorder(14, 30, 14, 30));
        find.addActionListener(e -> scrollTo(visitSection));
        btns.add(order1);
        btns.add(find);
        for (JComponent c : new JComponent[]{h1a, h1b, p, btns}) {
            c.setAlignmentX(LEFT_ALIGNMENT);
        }
        btns.setMaximumSize(new Dimension(Integer.MAX_VALUE, 56));
        left.add(h1a);
        left.add(h1b);
        left.add(Box.createVerticalStrut(22));
        left.add(p);
        left.add(Box.createVerticalStrut(28));
        left.add(btns);

        JPanel leftWrap = new JPanel(new GridBagLayout());
        leftWrap.setOpaque(false);
        GridBagConstraints gc = new GridBagConstraints();
        gc.anchor = GridBagConstraints.WEST;
        gc.weightx = 1;
        leftWrap.add(left, gc);

        grid.add(leftWrap);
        grid.add(new CoffeeArt());
        hero.add(grid, BorderLayout.CENTER);
        return hero;
    }

    private Section buildMenuSection() {
        Section s = new Section(BG2, 64, 40, 70, 40);
        JPanel head = new JPanel();
        head.setOpaque(false);
        head.setLayout(new BoxLayout(head, BoxLayout.Y_AXIS));
        JLabel t = bigLabel("Order here", 40);
        JLabel lead = htmlLabel("Pick a size, tap Add, and check out in seconds. No account needed.", 520, 16, MUTED);
        tabsPanel.setOpaque(false);
        tabsPanel.setAlignmentX(LEFT_ALIGNMENT);
        tabsPanel.setMaximumSize(new Dimension(Integer.MAX_VALUE, 48));
        t.setAlignmentX(LEFT_ALIGNMENT);
        lead.setAlignmentX(LEFT_ALIGNMENT);
        head.add(t);
        head.add(Box.createVerticalStrut(8));
        head.add(lead);
        head.add(Box.createVerticalStrut(24));
        head.add(tabsPanel);
        head.add(Box.createVerticalStrut(24));

        menuGrid.setOpaque(false);
        JPanel gridWrap = new JPanel(new BorderLayout());
        gridWrap.setOpaque(false);
        gridWrap.add(menuGrid, BorderLayout.NORTH);

        s.add(head, BorderLayout.NORTH);
        s.add(gridWrap, BorderLayout.CENTER);
        return s;
    }

    private Section buildBrewSection() {
        Section s = new Section(BG, 80, 40, 80, 40);
        JPanel grid = new JPanel(new GridLayout(1, 2, 56, 0));
        grid.setOpaque(false);

        JPanel left = new JPanel();
        left.setOpaque(false);
        left.setLayout(new BoxLayout(left, BoxLayout.Y_AXIS));
        JLabel a = bigLabel("Slow mornings,", 40);
        JLabel b = bigLabel("fast lines.", 40);
        JLabel lead = htmlLabel("We treat each cup like a small craft. Ordering online just makes sure "
                + "you spend your time on the part that matters: drinking it.", 440, 16, MUTED);
        a.setAlignmentX(LEFT_ALIGNMENT);
        b.setAlignmentX(LEFT_ALIGNMENT);
        lead.setAlignmentX(LEFT_ALIGNMENT);
        left.add(a);
        left.add(b);
        left.add(Box.createVerticalStrut(14));
        left.add(lead);
        JPanel leftTop = new JPanel(new BorderLayout());
        leftTop.setOpaque(false);
        leftTop.add(left, BorderLayout.NORTH);

        JPanel steps = new JPanel();
        steps.setOpaque(false);
        steps.setLayout(new BoxLayout(steps, BoxLayout.Y_AXIS));
        String[][] data = {
            {"Pick your drink", "Browse the menu at your own pace."},
            {"Make it yours", "Choose size, flavor and quantity before you add it."},
            {"Check the total", "See every item and the final price, tax included."},
            {"Wait for your number", "We call your order number when it is ready."}
        };
        for (String[] d : data) {
            JPanel step = new JPanel();
            step.setOpaque(false);
            step.setLayout(new BoxLayout(step, BoxLayout.Y_AXIS));
            step.setBorder(new CompoundBorder(new MatteBorder(0, 4, 0, 0, ACCENT), new EmptyBorder(0, 18, 0, 0)));
            JLabel title = new JLabel(d[0]);
            title.setFont(new Font("SansSerif", Font.BOLD, 18));
            title.setForeground(INK);
            JLabel desc = htmlLabel(d[1], 360, 15, MUTED);
            title.setAlignmentX(LEFT_ALIGNMENT);
            desc.setAlignmentX(LEFT_ALIGNMENT);
            step.add(title);
            step.add(desc);
            step.setAlignmentX(LEFT_ALIGNMENT);
            steps.add(step);
            steps.add(Box.createVerticalStrut(20));
        }
        JPanel stepsTop = new JPanel(new BorderLayout());
        stepsTop.setOpaque(false);
        stepsTop.add(steps, BorderLayout.NORTH);

        grid.add(leftTop);
        grid.add(stepsTop);
        s.add(grid, BorderLayout.CENTER);
        return s;
    }

    private Section buildVisitSection() {
        Section s = new Section(INK, 56, 40, 56, 40);
        JPanel text = new JPanel();
        text.setOpaque(false);
        text.setLayout(new BoxLayout(text, BoxLayout.Y_AXIS));
        JLabel h = new JLabel("Your table is waiting.");
        h.setFont(new Font("SansSerif", Font.BOLD, 34));
        h.setForeground(BG);
        JLabel sub = new JLabel("Syntax Bandits Cafe  |  Alangilan, Batangas City");
        sub.setForeground(new Color(0xC9D2BD));
        h.setAlignmentX(LEFT_ALIGNMENT);
        sub.setAlignmentX(LEFT_ALIGNMENT);
        text.add(h);
        text.add(Box.createVerticalStrut(8));
        text.add(sub);

        RoundButton go = new RoundButton("Order your first cup", BG, INK, null, 999);
        go.setBorder(new EmptyBorder(14, 30, 14, 30));
        go.addActionListener(e -> scrollTo(menuSection));
        JPanel goWrap = new JPanel(new GridBagLayout());
        goWrap.setOpaque(false);
        goWrap.add(go);

        s.add(text, BorderLayout.WEST);
        s.add(goWrap, BorderLayout.EAST);
        return s;
    }

    // ------------------------------------------------------------------
    // Menu
    // ------------------------------------------------------------------
    private void rebuildMenu() {
        tabsPanel.removeAll();
        for (String c : new String[]{"Drinks", "Pastries"}) {
            boolean on = category.equals(c);
            RoundButton b = new RoundButton(c, on ? INK : CARD, on ? BG : INK, null, 999);
            b.setBorder(new EmptyBorder(10, 26, 10, 26));
            b.addActionListener(e -> { category = c; rebuildMenu(); });
            tabsPanel.add(b);
        }
        menuGrid.removeAll();
        for (Product p : MENU) {
            if (p.getCategory().equals(category)) {
                menuGrid.add(productCard(p));
            }
        }
        menuSection.revalidate();
        menuSection.repaint();
        tabsPanel.revalidate();
        tabsPanel.repaint();
    }

    private JPanel productCard(Product p) {
        Pick k = picks.get(p);
        RoundPanel card = new RoundPanel(CARD, 30);
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBorder(new EmptyBorder(24, 24, 24, 24));

        IconDot icon = new IconDot(colorFor(p));
        JLabel name = new JLabel(p.getName());
        name.setFont(new Font("SansSerif", Font.BOLD, 22));
        name.setForeground(INK);
        JLabel desc = htmlLabel(describe(p), 250, 14, MUTED);
        for (JComponent c : new JComponent[]{icon, name, desc}) {
            c.setAlignmentX(LEFT_ALIGNMENT);
        }
        card.add(icon);
        card.add(Box.createVerticalStrut(10));
        card.add(name);
        card.add(Box.createVerticalStrut(6));
        card.add(desc);
        card.add(Box.createVerticalStrut(12));

        if (p instanceof Drink) {
            Drink d = (Drink) p;
            card.add(smallLabel("Size"));
            JPanel sizes = chipRow();
            for (String s : d.getSizeNames()) {
                sizes.add(chip(s, s.equals(k.size), () -> { k.size = s; rebuildMenu(); }));
            }
            card.add(sizes);
            if (d.getFlavors().length > 0) {
                card.add(smallLabel("Flavor"));
                JPanel flavors = chipRow();
                for (String f : d.getFlavors()) {
                    flavors.add(chip(f, f.equals(k.flavor), () -> { k.flavor = f; rebuildMenu(); }));
                }
                card.add(flavors);
            }
        } else {
            card.add(smallLabel("Serving"));
            JPanel serving = chipRow();
            serving.add(chip("As is", !k.warm, () -> { k.warm = false; rebuildMenu(); }));
            serving.add(chip("Warm", k.warm, () -> { k.warm = true; rebuildMenu(); }));
            card.add(serving);
        }

        card.add(Box.createVerticalGlue());
        card.add(Box.createVerticalStrut(12));

        double unit = p.getUnitPrice(k.size);
        JPanel buy = new JPanel(new BorderLayout());
        buy.setOpaque(false);
        JLabel price = new JLabel(String.format("P%.2f", unit));
        price.setFont(new Font("SansSerif", Font.BOLD, 21));
        price.setForeground(ACCENT);
        buy.add(price, BorderLayout.WEST);
        buy.add(stepper(k.qty, d -> {
            k.qty = Math.max(1, Math.min(20, k.qty + d));
            rebuildMenu();
        }), BorderLayout.EAST);
        lockHeight(buy, 44);
        buy.setAlignmentX(LEFT_ALIGNMENT);
        card.add(buy);
        card.add(Box.createVerticalStrut(10));

        RoundButton add = new RoundButton(String.format("Add to order  -  P%.2f", unit * k.qty),
                ACCENT, Color.WHITE, null, 999);
        add.addActionListener(e -> addToOrder(p));
        JPanel addWrap = new JPanel(new BorderLayout());
        addWrap.setOpaque(false);
        addWrap.add(add, BorderLayout.CENTER);
        lockHeight(addWrap, 46);
        addWrap.setAlignmentX(LEFT_ALIGNMENT);
        card.add(addWrap);
        return card;
    }

    private JPanel stepper(int qty, java.util.function.IntConsumer onChange) {
        RoundPanel box = new RoundPanel(BG2, 999);
        box.setLayout(new FlowLayout(FlowLayout.CENTER, 4, 3));
        RoundButton minus = new RoundButton("-", BG2, INK, null, 999);
        RoundButton plus = new RoundButton("+", BG2, INK, null, 999);
        for (RoundButton b : new RoundButton[]{minus, plus}) {
            b.setBorder(new EmptyBorder(4, 12, 4, 12));
            b.setFont(new Font("SansSerif", Font.BOLD, 18));
        }
        JLabel q = new JLabel(String.valueOf(qty), SwingConstants.CENTER);
        q.setFont(new Font("SansSerif", Font.BOLD, 15));
        q.setForeground(INK);
        q.setPreferredSize(new Dimension(26, 24));
        minus.addActionListener(e -> onChange.accept(-1));
        plus.addActionListener(e -> onChange.accept(1));
        box.add(minus);
        box.add(q);
        box.add(plus);
        return box;
    }

    private void addToOrder(Product p) {
        Pick k = picks.get(p);
        try {
            validateQuantity(k.qty);
            if (placed) {                 // last order is finished, start a fresh one
                newOrder();
            }
            order.addItem(new CartItem(p, k.size, k.flavor, k.warm, k.qty));
            toast("Added " + k.qty + " x " + p.getDescription(k.size, k.warm));
            k.qty = 1;
            rebuildMenu();
            updateNav();
            if (cartDialog.isVisible()) {
                rebuildCart();
            }
        } catch (InvalidQuantityException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Invalid quantity", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void validateQuantity(int qty) throws InvalidQuantityException {
        if (qty <= 0) {
            throw new InvalidQuantityException("Enter a whole number greater than 0, such as 3.");
        }
    }

    // ------------------------------------------------------------------
    // Cart / order dialog
    // ------------------------------------------------------------------
    private void buildCartDialog() {
        cartDialog = new JDialog(this, "Your order", false);
        cartDialog.setSize(460, 640);
        cartDialog.setLocationRelativeTo(this);
        cartBody.setLayout(new BoxLayout(cartBody, BoxLayout.Y_AXIS));
        cartBody.setBackground(CARD);
        cartBody.setBorder(new EmptyBorder(22, 24, 22, 24));
        JScrollPane sp = new JScrollPane(cartBody);
        sp.setBorder(null);
        sp.getVerticalScrollBar().setUnitIncrement(16);
        cartDialog.setContentPane(sp);
    }

    private void openCart() {
        rebuildCart();
        cartDialog.setLocationRelativeTo(this);
        cartDialog.setVisible(true);
        cartDialog.toFront();
    }

    private void rebuildCart() {
        cartBody.removeAll();
        if (placed) {
            cartDialog.setTitle("Order placed");
            cartBody.add(left(bigLabel("Order placed", 30)));
            cartBody.add(Box.createVerticalStrut(8));
            cartBody.add(left(htmlLabel("Your order number is <b>" + placedId
                    + "</b>. Please wait for it to be called.", 380, 15, MUTED)));
            cartBody.add(Box.createVerticalStrut(16));
            JTextArea receipt = new JTextArea(placedReceipt);
            receipt.setEditable(false);
            receipt.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 12));
            receipt.setForeground(INK);
            receipt.setBackground(BG);
            receipt.setBorder(new EmptyBorder(14, 14, 14, 14));
            cartBody.add(left(receipt));
            cartBody.add(Box.createVerticalStrut(18));
            RoundButton again = new RoundButton("Start new order", ACCENT, Color.WHITE, null, 999);
            again.addActionListener(e -> {
                newOrder();
                cartDialog.setVisible(false);
                scrollTo(menuSection);
            });
            cartBody.add(left(fullWidth(again)));
        } else {
            cartDialog.setTitle("Your order");
            cartBody.add(left(bigLabel("Your order", 30)));
            cartBody.add(Box.createVerticalStrut(12));
            if (order.getItemsList().isEmpty()) {
                cartBody.add(Box.createVerticalStrut(30));
                cartBody.add(left(htmlLabel("Your order is empty. Add a drink or pastry to begin.", 380, 15, MUTED)));
                cartBody.add(Box.createVerticalStrut(20));
                RoundButton browse = new RoundButton("Browse the menu", ACCENT, Color.WHITE, null, 999);
                browse.addActionListener(e -> {
                    cartDialog.setVisible(false);
                    scrollTo(menuSection);
                });
                cartBody.add(left(fullWidth(browse)));
            } else {
                for (int i = 0; i < order.getItemsList().size(); i++) {
                    cartBody.add(left(cartRow(i, order.getItemsList().get(i))));
                }
                cartBody.add(Box.createVerticalStrut(14));
                cartBody.add(left(kv("Subtotal", String.format("P%.2f", order.calculateSubtotal()), false)));
                cartBody.add(left(kv("Tax (12%)", String.format("P%.2f", order.calculateTax()), false)));
                cartBody.add(Box.createVerticalStrut(8));
                cartBody.add(left(kv("Total", String.format("P%.2f", order.calculateTotal()), true)));
                cartBody.add(Box.createVerticalStrut(16));
                RoundButton place = new RoundButton("Place order", ACCENT, Color.WHITE, null, 999);
                place.addActionListener(e -> placeOrder());
                cartBody.add(left(fullWidth(place)));
            }
        }
        cartBody.revalidate();
        cartBody.repaint();
    }

    private JPanel cartRow(int index, CartItem item) {
        JPanel row = new JPanel(new BorderLayout(0, 6));
        row.setOpaque(false);
        row.setBorder(new CompoundBorder(new MatteBorder(0, 0, 1, 0, LINE), new EmptyBorder(12, 0, 12, 0)));

        JLabel name = new JLabel(item.getDescription());
        name.setFont(new Font("SansSerif", Font.BOLD, 15));
        name.setForeground(INK);
        JLabel total = new JLabel(String.format("P%.2f", item.getSubtotal()));
        total.setFont(new Font("SansSerif", Font.BOLD, 15));
        total.setForeground(INK);
        JPanel top = new JPanel(new BorderLayout());
        top.setOpaque(false);
        top.add(name, BorderLayout.WEST);
        top.add(total, BorderLayout.EAST);

        String note = item.getFlavor() != null ? item.getFlavor() + "  |  " : "";
        JLabel each = new JLabel(note + String.format("P%.2f each", item.getUnitPrice()));
        each.setForeground(MUTED);
        each.setFont(new Font("SansSerif", Font.PLAIN, 13));

        JButton remove = new JButton("Remove");
        remove.setForeground(ACCENT);
        remove.setBorderPainted(false);
        remove.setContentAreaFilled(false);
        remove.setFocusPainted(false);
        remove.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        remove.addActionListener(e -> {
            order.removeItem(index);
            rebuildCart();
            updateNav();
        });

        JPanel bottom = new JPanel(new BorderLayout());
        bottom.setOpaque(false);
        bottom.add(stepper(item.getQuantity(), d -> {
            item.updateQuantity(d);
            if (item.getQuantity() < 1) {
                order.removeItem(index);
            }
            rebuildCart();
            updateNav();
        }), BorderLayout.WEST);
        bottom.add(remove, BorderLayout.EAST);

        JPanel mid = new JPanel(new BorderLayout(0, 8));
        mid.setOpaque(false);
        mid.add(each, BorderLayout.NORTH);
        mid.add(bottom, BorderLayout.CENTER);

        row.add(top, BorderLayout.NORTH);
        row.add(mid, BorderLayout.CENTER);
        return row;
    }

    private void placeOrder() {
        placedId = order.getOrderId();
        placedReceipt = order.printReceipt();
        placed = true;
        rebuildCart();
        updateNav();
    }

    private void newOrder() {
        orderCounter++;
        order = new CustomerOrder(newOrderId(), TAX_RATE);
        placed = false;
        updateNav();
    }

    private String newOrderId() {
        return String.format("A-%04d", orderCounter);
    }

    private void updateNav() {
        int n = placed ? 0 : order.getItemCount();
        cartButton.setText(n == 0 ? "View order"
                : String.format("View order  |  %d  |  P%.2f", n, order.calculateTotal()));
        cartButton.revalidate();
        cartButton.getParent().revalidate();
    }

    private void toast(String msg) {
        toastLabel.setText(msg);
        if (toastTimer != null) {
            toastTimer.stop();
        }
        toastTimer = new Timer(2200, e -> toastLabel.setText(" "));
        toastTimer.setRepeats(false);
        toastTimer.start();
    }

    private void scrollTo(Component c) {
        SwingUtilities.invokeLater(() ->
                scroll.getViewport().setViewPosition(new Point(0, Math.max(0, c.getY()))));
    }

    // ------------------------------------------------------------------
    // Small helpers
    // ------------------------------------------------------------------
    private static String describe(Product p) {
        String n = p.getName();
        if (n.equals("Caramel Macchiato")) return "Espresso, steamed milk and a ribbon of caramel.";
        if (n.equals("Iced Americano")) return "Two shots over cold water and ice.";
        if (n.equals("Matcha Latte")) return "Ceremonial matcha whisked into silky milk.";
        if (n.equals("Butter Croissant")) return "Flaky, golden and baked this morning.";
        if (n.equals("Blueberry Muffin")) return "Soft crumb with a jammy blueberry center.";
        return "Crisp edges, gooey middle, sea salt on top.";
    }

    private static Color colorFor(Product p) {
        String n = p.getName();
        if (n.equals("Caramel Macchiato")) return new Color(0xB8672A);
        if (n.equals("Iced Americano")) return new Color(0x6B4129);
        if (n.equals("Matcha Latte")) return new Color(0x8FB36B);
        if (n.equals("Butter Croissant")) return new Color(0xD9A24E);
        if (n.equals("Blueberry Muffin")) return new Color(0x6A6FB0);
        return new Color(0x7A4A2C);
    }

    private static JLabel bigLabel(String text, int size) {
        JLabel l = new JLabel(text);
        l.setFont(new Font("SansSerif", Font.BOLD, size));
        l.setForeground(INK);
        return l;
    }

    private static JLabel htmlLabel(String text, int width, int size, Color color) {
        JLabel l = new JLabel("<html><div style='width:" + width + "px'>" + text + "</div></html>");
        l.setFont(new Font("SansSerif", Font.PLAIN, size));
        l.setForeground(color);
        return l;
    }

    private static JLabel smallLabel(String text) {
        JLabel l = new JLabel(text);
        l.setFont(new Font("SansSerif", Font.PLAIN, 12));
        l.setForeground(MUTED);
        l.setAlignmentX(LEFT_ALIGNMENT);
        return l;
    }

    private static JPanel chipRow() {
        JPanel row = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 4));
        row.setOpaque(false);
        row.setAlignmentX(LEFT_ALIGNMENT);
        row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        return row;
    }

    private static RoundButton chip(String text, boolean on, Runnable action) {
        RoundButton b = on ? new RoundButton(text, INK, CARD, INK, 999)
                           : new RoundButton(text, CARD, INK, LINE, 999);
        b.setBorder(new EmptyBorder(6, 14, 6, 14));
        b.setFont(new Font("SansSerif", Font.PLAIN, 13));
        b.addActionListener(e -> action.run());
        return b;
    }

    private static JButton linkButton(String text, Runnable action) {
        JButton b = new JButton(text);
        b.setForeground(INK);
        b.setFont(new Font("SansSerif", Font.BOLD, 14));
        b.setBorderPainted(false);
        b.setContentAreaFilled(false);
        b.setFocusPainted(false);
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        b.addActionListener(e -> action.run());
        return b;
    }

    private static JPanel kv(String key, String value, boolean bold) {
        JPanel row = new JPanel(new BorderLayout());
        row.setOpaque(false);
        JLabel k = new JLabel(key);
        JLabel v = new JLabel(value);
        int size = bold ? 20 : 14;
        int style = bold ? Font.BOLD : Font.PLAIN;
        k.setFont(new Font("SansSerif", style, size));
        v.setFont(new Font("SansSerif", style, size));
        k.setForeground(bold ? INK : MUTED);
        v.setForeground(bold ? INK : MUTED);
        row.add(k, BorderLayout.WEST);
        row.add(v, BorderLayout.EAST);
        row.setMaximumSize(new Dimension(Integer.MAX_VALUE, row.getPreferredSize().height + 4));
        return row;
    }

    private static JPanel fullWidth(JComponent c) {
        JPanel w = new JPanel(new BorderLayout());
        w.setOpaque(false);
        w.add(c, BorderLayout.CENTER);
        lockHeight(w, 48);
        return w;
    }

    private static JComponent left(JComponent c) {
        c.setAlignmentX(LEFT_ALIGNMENT);
        return c;
    }

    private static void lockHeight(JComponent c, int h) {
        c.setPreferredSize(new Dimension(10, h));
        c.setMaximumSize(new Dimension(Integer.MAX_VALUE, h));
    }

    // ------------------------------------------------------------------
    // Small custom components
    // ------------------------------------------------------------------
    /** Page panel that always matches the window width (no sideways scrolling). */
    private static class Page extends JPanel implements Scrollable {
        Page() {
            setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
            setBackground(BG);
        }
        public Dimension getPreferredScrollableViewportSize() { return getPreferredSize(); }
        public int getScrollableUnitIncrement(Rectangle r, int o, int d) { return 24; }
        public int getScrollableBlockIncrement(Rectangle r, int o, int d) { return 240; }
        public boolean getScrollableTracksViewportWidth() { return true; }
        public boolean getScrollableTracksViewportHeight() { return false; }
    }

    /** A full-width page section that never grows taller than its content. */
    private static class Section extends JPanel {
        Section(Color bg, int top, int left, int bottom, int right) {
            super(new BorderLayout());
            setBackground(bg);
            setBorder(new EmptyBorder(top, left, bottom, right));
        }
        @Override
        public Dimension getMaximumSize() {
            return new Dimension(Integer.MAX_VALUE, getPreferredSize().height);
        }
    }

    private static class RoundPanel extends JPanel {
        private final Color fill;
        private final int arc;
        RoundPanel(Color fill, int arc) {
            this.fill = fill;
            this.arc = arc;
            setOpaque(false);
        }
        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(fill);
            g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, arc, arc);
            g2.dispose();
            super.paintComponent(g);
        }
    }

    /** The small round icon on each menu card. */
    private static class IconDot extends JComponent {
        private final Color color;
        IconDot(Color color) {
            this.color = color;
            setPreferredSize(new Dimension(56, 56));
            setMaximumSize(new Dimension(56, 56));
        }
        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(BG2);
            g2.fillOval(0, 0, 55, 55);
            g2.setColor(color);
            g2.fillOval(12, 12, 31, 31);
            g2.setColor(new Color(255, 255, 255, 180));
            g2.fillOval(21, 19, 13, 17);
            g2.dispose();
        }
    }
}
