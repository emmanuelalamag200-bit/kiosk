package cafekiosk;

/**
 * Represents a pastry / food item.
 * Extends Product. Demonstrates inheritance alongside Drink.
 */
public class Pastry extends Product {

    private boolean warmed;

    public Pastry(String name, double price) {
        super(name, price, "Pastry");
        this.warmed = false;
    }

    public boolean isWarmed()         { return warmed; }
    public void setWarmed(boolean w)  { this.warmed = w; }

    @Override
    public String getDescription() {
        String suffix = warmed ? " (Warmed)" : "";
        return String.format("%s%s — ₱%.2f", getName(), suffix, getPrice());
    }

    @Override
    public double calculateTotal(int quantity) {
        return getPrice() * quantity;
    }
}
