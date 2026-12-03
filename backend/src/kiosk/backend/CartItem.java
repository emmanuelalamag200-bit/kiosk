package kiosk.backend;

import java.util.Objects;

/** One line in an order: a product plus the customer's choices. */
public class CartItem {

    private final Product product;
    private final String size;
    private final String flavor;
    private final boolean warm;
    private int quantity;

    public CartItem(Product product, String size, String flavor, boolean warm, int quantity) {
        this.product = product;
        this.size = size;
        this.flavor = flavor;
        this.warm = warm;
        this.quantity = quantity;
    }

    public Product getProduct() { return product; }
    public String getSize() { return size; }
    public String getFlavor() { return flavor; }
    public boolean isWarm() { return warm; }
    public int getQuantity() { return quantity; }

    /** Adds (or subtracts, if negative) from the quantity. */
    public void updateQuantity(int delta) {
        quantity += delta;
    }

    public double getUnitPrice() {
        return product.getUnitPrice(size);
    }

    public double getSubtotal() {
        return getUnitPrice() * quantity;
    }

    public String getDescription() {
        return product.getDescription(size, warm);
    }

    /** True when the other item is the exact same choice (so quantities can be merged). */
    boolean sameChoiceAs(CartItem o) {
        return product == o.product
                && Objects.equals(size, o.size)
                && Objects.equals(flavor, o.flavor)
                && warm == o.warm;
    }
}
