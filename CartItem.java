package kiosk;

import java.util.Objects;

/** One line in the customer's order: a product with its options and quantity. */
public class CartItem {

    private final Product itemProduct;
    private final String size;
    private final String flavor;
    private final boolean warm;
    private int quantity;

    public CartItem(Product itemProduct, String size, String flavor, boolean warm, int quantity) {
        this.itemProduct = itemProduct;
        this.size = size;
        this.flavor = flavor;
        this.warm = warm;
        this.quantity = quantity;
    }

    public Product getItemProduct() { return itemProduct; }
    public int getQuantity() { return quantity; }
    public String getFlavor() { return flavor; }

    public double getUnitPrice() { return itemProduct.getUnitPrice(size); }

    public double getSubtotal() { return getUnitPrice() * quantity; }

    public void updateQuantity(int delta) { quantity += delta; }

    public String getDescription() { return itemProduct.getDescription(size, warm); }

    public boolean isSameAs(CartItem o) {
        return itemProduct == o.itemProduct
                && Objects.equals(size, o.size)
                && Objects.equals(flavor, o.flavor)
                && warm == o.warm;
    }
}
