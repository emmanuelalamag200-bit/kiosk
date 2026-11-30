package cafekiosk;

/**
 * Abstract base class representing any sellable product in the kiosk.
 * Demonstrates abstraction and serves as the parent for Drink and Pastry.
 */
public abstract class Product {

    private String name;
    private double price;
    private String category;

    public Product(String name, double price, String category) {
        this.name = name;
        this.price = price;
        this.category = category;
    }

    // Getters
    public String getName()     { return name; }
    public double getPrice()    { return price; }
    public String getCategory() { return category; }

    // Setters (encapsulation)
    public void setName(String name)       { this.name = name; }
    public void setPrice(double price)     { this.price = price; }
    public void setCategory(String cat)    { this.category = cat; }

    /**
     * Abstract method: each subclass provides its own description.
     * Demonstrates abstraction and polymorphism.
     */
    public abstract String getDescription();

    /**
     * Abstract method: subclasses may compute price differently.
     */
    public abstract double calculateTotal(int quantity);

    @Override
    public String toString() {
        return String.format("%s (₱%.2f)", name, price);
    }
}
