package kiosk;

import java.util.ArrayList;

/** Backend handler for the active shopping session. */
public class CustomerOrder extends Order {

    private static final int WIDTH = 40;

    private final ArrayList<CartItem> itemsList = new ArrayList<>();
    private final double taxRate;
    private double discount = 0;   // 0.10 = 10% off

    public CustomerOrder(String orderId, double taxRate) {
        super(orderId);
        this.taxRate = taxRate;
    }

    public ArrayList<CartItem> getItemsList() { return itemsList; }

    public void addItem(CartItem item) {
        for (CartItem existing : itemsList) {
            if (existing.isSameAs(item)) {
                existing.updateQuantity(item.getQuantity());
                return;
            }
        }
        itemsList.add(item);
    }

    public void removeItem(int index) { itemsList.remove(index); }

    public void clearCart() { itemsList.clear(); }

    public void applyDiscount(double percent) { this.discount = percent; }

    public int getItemCount() {
        int n = 0;
        for (CartItem i : itemsList) {
            n += i.getQuantity();
        }
        return n;
    }

    public double calculateSubtotal() {
        double sum = 0;
        for (CartItem i : itemsList) {
            sum += i.getSubtotal();
        }
        return sum * (1 - discount);
    }

    public double calculateTax() { return calculateSubtotal() * taxRate; }

    public double calculateTotal() { return calculateSubtotal() + calculateTax(); }

    @Override
    public String printReceipt() {
        return buildReceipt(true);
    }

    public String buildReceipt(boolean withFooter) {
        String line = "-".repeat(WIDTH);
        StringBuilder sb = new StringBuilder();
        sb.append(center("SYNTAX BANDITS CAFE")).append('\n');
        sb.append(center("Order #" + getOrderId())).append('\n');
        sb.append(line).append('\n');
        if (itemsList.isEmpty()) {
            sb.append(center("No items yet")).append('\n');
        }
        for (CartItem i : itemsList) {
            sb.append(row(i.getQuantity() + "x " + i.getDescription(),
                    String.format("%.2f", i.getSubtotal()))).append('\n');
        }
        sb.append(line).append('\n');
        sb.append(row("Subtotal", String.format("%.2f", calculateSubtotal()))).append('\n');
        sb.append(row("Tax (" + Math.round(taxRate * 100) + "%)",
                String.format("%.2f", calculateTax()))).append('\n');
        sb.append(line).append('\n');
        sb.append(row("TOTAL", String.format("P%.2f", calculateTotal()))).append('\n');
        if (withFooter) {
            sb.append(line).append('\n');
            sb.append(center("Thank you! Please wait for your number."));
        }
        return sb.toString();
    }

    private String row(String left, String right) {
        int spaces = Math.max(1, WIDTH - left.length() - right.length());
        return left + " ".repeat(spaces) + right;
    }

    private String center(String text) {
        int pad = Math.max(0, (WIDTH - text.length()) / 2);
        return " ".repeat(pad) + text;
    }
}
