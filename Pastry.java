package kiosk;

/** A pastry that can optionally be served warm. */
public class Pastry extends Product {

    public Pastry(String name, double price) {
        super(name, price, "Pastries");
    }

    @Override
    public String getDescription(String size, boolean warm) {
        return warm ? getName() + " (Warm)" : getName();
    }
}
