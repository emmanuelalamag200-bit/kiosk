package kiosk.backend;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/** A customer's order: the items, the computations, and the receipt. */
public class CustomerOrder {

    private final String orderId;
    private final double taxRate;
    private final List<CartItem> items = new ArrayList<>();

    public CustomerOrder(String orderId, double taxRate) {
        this.orderId = orderId;
        this.taxRate = taxRate;
    }

    public String getOrderId() {
        return orderId;
    }

    /** Read-only view, so outside code cannot change the list directly. */
    public List<CartItem> getItemsList() {
        return Collections.unmodifiableList(items);
    }

    /** Adds an item. Same product and choices are merged into one line. */
    public void addItem(CartItem item) {
        for (CartItem existing : items) {
            if (existing.sameChoiceAs(item)) {
                existing.updateQuantity(item.getQuantity());
                return;
            }
        }
        items.add(item);
    }

    public void removeItem(int index) {
        if (index >= 0 && index < items.size()) {
            items.remove(index);
        }
    }

    /** Total number of pieces in the order. */
    public int getItemCount() {
        int n = 0;
        for (CartItem i : items) {
            n += i.getQuantity();
        }
        return n;
    }

    public double calculateSubtotal() {
        double sum = 0;
        for (CartItem i : items) {
            sum += i.getSubtotal();
        }
        return sum;
    }

    public double calculateTax() {
        return calculateSubtotal() * taxRate;
    }

    public double calculateTotal() {
        return calculateSubtotal() + calculateTax();
    }

    public String printReceipt() {
        StringBuilder sb = new StringBuilder();
        String line = "------------------------------------\n";
        sb.append("        SYNTAX BANDITS CAFE\n");
        sb.append("     Alangilan, Batangas City\n");
        sb.append(line);
        sb.append("Order No: ").append(orderId).append("\n");
        sb.append(line);
        for (CartItem i : items) {
            String left = i.getQuantity() + " x " + i.getDescription();
            sb.append(String.format("%-26s%10s%n", left, String.format("P%.2f", i.getSubtotal())));
            if (i.getFlavor() != null) {
                sb.append("    ").append(i.getFlavor()).append("\n");
            }
        }
        sb.append(line);
        sb.append(String.format("%-26s%10s%n", "Subtotal", String.format("P%.2f", calculateSubtotal())));
        sb.append(String.format("%-26s%10s%n", "Tax (" + Math.round(taxRate * 100) + "%)",
                String.format("P%.2f", calculateTax())));
        sb.append(String.format("%-26s%10s%n", "TOTAL", String.format("P%.2f", calculateTotal())));
        sb.append(line);
        sb.append("   Please wait for your number.\n");
        return sb.toString();
    }
}
