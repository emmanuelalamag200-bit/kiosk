package cafekiosk;

/**
 * Represents one line in a customer's cart.
 * Pairs a Product (possibly a Drink with a chosen size) to a quantity.
 */
public class CartItem {

    private final Product product;
    private int quantity;

    public CartItem(Product product, int quantity) {
        this.product  = product;
        this.quantity = quantity;
    }

    public Product getProduct()  { return product; }
    public int     getQuantity() { return quantity; }

    public void setQuantity(int q) { this.quantity = q; }

    /** Increments quantity by delta (can be negative to decrement). */
    public void updateQuantity(int delta) {
        this.quantity = Math.max(1, this.quantity + delta);
    }

    /** Subtotal for this line item. */
    public double getSubtotal() {
        return product.calculateTotal(quantity);
    }

    @Override
    public String toString() {
        return String.format("%-30s x%d  ₱%.2f",
                product.getDescription(), quantity, getSubtotal());
    }
}
