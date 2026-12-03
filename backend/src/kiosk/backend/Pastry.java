package kiosk.backend;

/** INHERITANCE: a Pastry is a Product with one fixed price. */
public class Pastry extends Product {

    private final double price;

    public Pastry(String name, double price) {
        super(name);
        this.price = price;
    }

    @Override
    public String getCategory() {
        return "Pastries";
    }

    /** POLYMORPHISM: the size is ignored, the price is always the same. */
    @Override
    public double getUnitPrice(String size) {
        return price;
    }

    @Override
    public String getDescription(String size, boolean warm) {
        return getName() + (warm ? " (Warm)" : "");
    }
}
