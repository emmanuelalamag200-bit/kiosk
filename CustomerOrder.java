import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.UUID;

/**
 * Primary backend data handler for one customer session.
 * Manages the cart, discounts, payment and the receipt.
 */
class CustomerOrder {

    // ───────────── Enums ─────────────
    public enum OrderType {
        DINE_IN("Dine-in"), TAKE_OUT("Take-out");
        private final String label;
        OrderType(String label) { this.label = label; }
        public String getLabel() { return label; }
    }

    public enum Discount {
        NONE("None", 0.0, false),
        SENIOR("Senior Citizen (20%)", 0.20, true),
        PWD("PWD (20%)", 0.20, true),
        PROMO("Promo (10%)", 0.10, false);

        private final String label;
        private final double rate;
        private final boolean vatExempt;

        Discount(String label, double rate, boolean vatExempt) {
            this.label = label;
            this.rate = rate;
            this.vatExempt = vatExempt;
        }
        public String getLabel()     { return label; }
        public double getRate()      { return rate; }
        public boolean isVatExempt() { return vatExempt; }
    }

    // ───────────── Constants ─────────────
    private static final double TAX_RATE  = 0.12;   // 12% VAT
    private static final int    MAX_QTY   = 20;     // per cart line
    private static final int    WIDTH     = 36;     // receipt width (monospaced)

    // ───────────── Fields ─────────────
    private final String orderId;
    private final LocalDateTime createdAt;
    private final List<CartItem> items;

    private OrderType orderType = OrderType.DINE_IN;
    private Discount  discount  = Discount.NONE;
    private double    cashTendered = 0;
    private boolean   paid = false;

    public CustomerOrder() {
        this.orderId   = UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        this.createdAt = LocalDateTime.now();
        this.items     = new ArrayList<>();
    }

    // ───────────── Getters / setters ─────────────
    public String getOrderId()        { return orderId; }
    public OrderType getOrderType()   { return orderType; }
    public Discount getDiscount()     { return discount; }
    public boolean isPaid()           { return paid; }
    public boolean isEmpty()          { return items.isEmpty(); }

    /** Read-only view: the UI must go through addItem/removeItem. */
    public List<CartItem> getItems()  { return Collections.unmodifiableList(items); }

    public void setOrderType(OrderType type) {
        this.orderType = (type == null) ? OrderType.DINE_IN : type;
    }

    public void setDiscount(Discount discount) {
        this.discount = (discount == null) ? Discount.NONE : discount;
    }

    // ───────────── Cart operations ─────────────

    /** Adds product+quantity. Merges with an existing line of the same product. */
    public void addItem(Product product, int quantity) {
        if (product == null) {
            throw new IllegalArgumentException("Product cannot be null.");
        }
        validateQuantity(quantity);

        for (CartItem ci : items) {
            if (ci.getProduct().equals(product)) {
                if (getQuantityOf(ci) + quantity > MAX_QTY) {
                    throw new IllegalArgumentException(
                            "Maximum of " + MAX_QTY + " per item.");
                }
                ci.updateQuantity(quantity);   // assumes CartItem ADDS to its quantity
                return;
            }
        }
        items.add(new CartItem(product, quantity));
    }

    public void removeItem(CartItem item) { items.remove(item); }

    public void clearCart() {
        items.clear();
        paid = false;
        cashTendered = 0;
    }

    /** Total number of pieces in the cart (for the "Cart (3)" badge). */
    public int getTotalQuantity() {
        int total = 0;
        for (CartItem ci : items) total += getQuantityOf(ci);
        return total;
    }

    private int getQuantityOf(CartItem ci) { return ci.getQuantity(); }

    private void validateQuantity(int q) {
        // Swap for your InvalidQuantityException if it is an unchecked exception.
        if (q <= 0 || q > MAX_QTY) {
            throw new IllegalArgumentException(
                    "Quantity must be between 1 and " + MAX_QTY + ".");
        }
    }

    // ───────────── Computations ─────────────

    /** Gross subtotal before discount and VAT. */
    public double getSubtotal() {
        return round(items.stream().mapToDouble(CartItem::getSubtotal).sum());
    }

    public double getDiscountAmount() {
        return round(getSubtotal() * discount.getRate());
    }

    /** VAT is computed AFTER the discount; Senior/PWD orders are VAT-exempt. */
    public double getTax() {
        if (discount.isVatExempt()) return 0;
        return round((getSubtotal() - getDiscountAmount()) * TAX_RATE);
    }

    /** Grand total. */
    public double calculateTotal() {
        return round(getSubtotal() - getDiscountAmount() + getTax());
    }

    public double getChange() { return paid ? round(cashTendered - calculateTotal()) : 0; }

    private static double round(double v) { return Math.round(v * 100.0) / 100.0; }

    // ───────────── Payment ─────────────

    /** Records a cash payment. Throws if the cart is empty or cash is not enough. */
    public void payCash(double tendered) {
        if (items.isEmpty()) {
            throw new IllegalStateException("Your cart is empty.");
        }
        if (tendered < calculateTotal()) {
            throw new IllegalArgumentException(String.format(
                    "Not enough cash. Total is %s.", money(calculateTotal())));
        }
        this.cashTendered = tendered;
        this.paid = true;
    }

    // ───────────── Receipt ─────────────

    private static String money(double v)   { return String.format("₱%,.2f", v); }
    private static String line(char c)      { return String.valueOf(c).repeat(WIDTH); }

    private static String center(String s) {
        int pad = Math.max(0, (WIDTH - s.length()) / 2);
        return " ".repeat(pad) + s;
    }

    /** Label on the left, amount on the right. */
    private static String row(String label, String amount) {
        return String.format("%-" + (WIDTH - 12) + "s%12s%n", label, amount);
    }

    /** Builds the receipt shown on screen. Use a MONOSPACED font in the JTextArea. */
    public String buildReceipt() {
        DateTimeFormatter fmt = DateTimeFormatter.ofPattern("MMM dd, yyyy  hh:mm a");
        StringBuilder sb = new StringBuilder();

        sb.append(line('═')).append("\n");
        sb.append(center("☕  CAFE KIOSK  ☕")).append("\n");
        sb.append(center("Brewed fresh, served fast")).append("\n");
        sb.append(line('═')).append("\n");
        sb.append(String.format("%-10s: %s%n", "Order ID", orderId));
        sb.append(String.format("%-10s: %s%n", "Date", createdAt.format(fmt)));
        sb.append(String.format("%-10s: %s%n", "Type", orderType.getLabel()));
        sb.append(line('─')).append("\n");
        sb.append(String.format("%-20s %4s %10s%n", "ITEM", "QTY", "AMOUNT"));
        sb.append(line('─')).append("\n");

        for (CartItem ci : items) {
            sb.append(String.format("%-20.20s %3dx %10s%n",
                    ci.getProduct().getName(),
                    ci.getQuantity(),
                    money(ci.getSubtotal())));
        }

        sb.append(line('─')).append("\n");
        sb.append(row("Items (" + getTotalQuantity() + ")", ""));
        sb.append(row("Subtotal", money(getSubtotal())));
        if (discount != Discount.NONE) {
            sb.append(row("Discount: " + discount.getLabel().replaceAll(" \\(.*\\)", ""),
                          "-" + money(getDiscountAmount())));
        }
        sb.append(row(discount.isVatExempt() ? "VAT (exempt)" : "VAT (12%)",
                      money(getTax())));
        sb.append(line('═')).append("\n");
        sb.append(row("TOTAL", money(calculateTotal())));
        sb.append(line('═')).append("\n");

        if (paid) {
            sb.append(row("Cash", money(cashTendered)));
            sb.append(row("Change", money(getChange())));
            sb.append(line('─')).append("\n");
        }

        sb.append("\n");
        sb.append(center("Thank you for your order!")).append("\n");
        sb.append(center("See you again soon. ♥")).append("\n");
        return sb.toString();
    }
}

/** Base class of everything on the menu. */
class Product {
    private final String name;
    private final double price;

    public Product(String name, double price) {
        this.name = name;
        this.price = price;
    }
    public String getName()  { return name; }
    public double getPrice() { return price; }

    @Override public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Product p = (Product) o;
        return name.equals(p.name) && Double.compare(price, p.price) == 0;
    }
    @Override public int hashCode() { return java.util.Objects.hash(name, price); }
}

class Drink extends Product {
    public Drink(String name, double price) { super(name, price); }
}

class Pastry extends Product {
    public Pastry(String name, double price) { super(name, price); }
}

/** One line in the cart: a product and how many. */
class CartItem {
    private final Product product;
    private int quantity;

    public CartItem(Product product, int quantity) {
        this.product = product;
        this.quantity = quantity;
    }
    public Product getProduct() { return product; }
    public int getQuantity()    { return quantity; }

    /** ADDS to the current quantity. */
    public void updateQuantity(int extra) { this.quantity += extra; }

    public double getSubtotal() { return product.getPrice() * quantity; }

    @Override public String toString() {
        return quantity + "x " + product.getName();
    }
}

/** Demo: run this to test everything. */
public class Main {
    public static void main(String[] args) {
        Product latte  = new Drink("Caffe Latte", 120);
        Product mocha  = new Drink("Iced Mocha", 135.50);
        Product donut  = new Pastry("Glazed Donut", 45);

        CustomerOrder order = new CustomerOrder();
        order.setOrderType(CustomerOrder.OrderType.TAKE_OUT);
        order.addItem(latte, 2);
        order.addItem(mocha, 1);
        order.addItem(donut, 3);
        order.addItem(latte, 1);   // merges: latte becomes 3
        order.payCash(1500);

        System.out.println(order.buildReceipt());

        // Senior discount example
        CustomerOrder senior = new CustomerOrder();
        senior.setDiscount(CustomerOrder.Discount.SENIOR);
        senior.addItem(latte, 2);
        senior.payCash(500);
        System.out.println(senior.buildReceipt());
    }
}
