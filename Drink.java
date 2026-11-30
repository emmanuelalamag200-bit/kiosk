package cafekiosk;

/**
 * Represents a drink menu item.
 * Extends Product and adds size customization.
 * Demonstrates inheritance.
 */
public class Drink extends Product {

    public enum Size {
        SMALL(0.0, "S"),
        MEDIUM(15.0, "M"),
        LARGE(30.0, "L");

        private final double surcharge;
        private final String label;

        Size(double surcharge, String label) {
            this.surcharge = surcharge;
            this.label = label;
        }

        public double getSurcharge() { return surcharge; }
        public String getLabel()     { return label; }
    }

    private Size size;

    public Drink(String name, double basePrice) {
        super(name, basePrice, "Drink");
        this.size = Size.MEDIUM; // default
    }

    public Size getSize()          { return size; }
    public void setSize(Size size) { this.size = size; }

    public double getEffectivePrice() {
        return getPrice() + size.getSurcharge();
    }

    @Override
    public String getDescription() {
        return String.format("%s [%s] — ₱%.2f", getName(), size.getLabel(), getEffectivePrice());
    }

    @Override
    public double calculateTotal(int quantity) {
        return getEffectivePrice() * quantity;
    }
}
