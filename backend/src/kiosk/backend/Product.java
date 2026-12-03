package kiosk.backend;

/**
 * ABSTRACTION: describes what every menu item must be able to do,
 * without saying how each kind of item does it.
 */
public abstract class Product {

    // ENCAPSULATION: private data, read through a getter only
    private final String name;

    protected Product(String name) {
        this.name = name;
    }

    public String getName() {
        return name;
    }

    /** "Drinks" or "Pastries". */
    public abstract String getCategory();

    /** Price of one unit. Drinks depend on the size, pastries ignore it. */
    public abstract double getUnitPrice(String size);

    /** Short text shown in the cart and on the receipt. */
    public abstract String getDescription(String size, boolean warm);
}
