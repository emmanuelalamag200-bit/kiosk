package kiosk;

/** Parent class of everything on the menu (Encapsulation + Inheritance). */
public class Product {

    private String name;
    private double price;
    private String category;

    public Product(String name, double price, String category) {
        this.name = name;
        this.price = price;
        this.category = category;
    }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public double getPrice() { return price; }
    public void setPrice(double price) {
        if (price >= 0) {
            this.price = price;
        }
    }

    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }

    /* Methods below are overridden by subclasses (Polymorphism). */
    public double getUnitPrice(String size) { return price; }

    public String getDescription(String size, boolean warm) { return name; }

    public double getStartingPrice() { return price; }
}
