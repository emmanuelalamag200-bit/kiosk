package cafekiosk;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/**
 * Primary backend data handler for one customer session.
 * Manages the list of CartItems and computes totals.
 */
public class CustomerOrder {

    private static final double TAX_RATE = 0.12; // 12% VAT

    private final String orderId;
    private final LocalDateTime createdAt;
    private final List<CartItem> items;

    public CustomerOrder() {
        this.orderId   = UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        this.createdAt = LocalDateTime.now();
        this.items     = new ArrayList<>();
    }

    public String getOrderId() { return orderId; }

    public List<CartItem> getItems() { return items; }

    /** Adds a product+quantity to the cart. Merges with existing same product+size entry. */
    public void addItem(Product product, int quantity) {
        for (CartItem ci : items) {
            if (ci.getProduct() == product) {
                ci.updateQuantity(quantity);
                return;
            }
        }
        items.add(new CartItem(product, quantity));
    }

    public void removeItem(CartItem item) {
        items.remove(item);
    }

    public void clearCart() {
        items.clear();
    }

    /** Subtotal before tax. */
    public double getSubtotal() {
        return items.stream().mapToDouble(CartItem::getSubtotal).sum();
    }

    /** VAT amount. */
    public double getTax() {
        return getSubtotal() * TAX_RATE;
    }

    /** Grand total including VAT. */
    public double calculateTotal() {
        return getSubtotal() + getTax();
    }

    public boolean isEmpty() { return items.isEmpty(); }

    /** Builds the receipt string shown on screen. */
    public String buildReceipt() {
        DateTimeFormatter fmt = DateTimeFormatter.ofPattern("MMM dd, yyyy  hh:mm a");
        StringBuilder sb = new StringBuilder();
        sb.append("        ☕  CAFE KIOSK  ☕\n");
        sb.append("   ─────────────────────────────\n");
        sb.append("   Order ID : ").append(orderId).append("\n");
        sb.append("   Date     : ").append(createdAt.format(fmt)).append("\n");
        sb.append("   ─────────────────────────────\n\n");

        for (CartItem ci : items) {
            sb.append("   ").append(ci).append("\n");
        }

        sb.append("\n   ─────────────────────────────\n");
        sb.append(String.format("   Subtotal : ₱%,.2f%n", getSubtotal()));
        sb.append(String.format("   VAT(12%%) : ₱%,.2f%n", getTax()));
        sb.append(String.format("   TOTAL    : ₱%,.2f%n", calculateTotal()));
        sb.append("   ─────────────────────────────\n");
        sb.append("   Thank you for your order!\n");
        sb.append("        See you again soon.\n");
        return sb.toString();
    }
}
