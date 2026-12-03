package kiosk.backend;

/** INHERITANCE: a Drink is a Product that comes in sizes and flavors. */
public class Drink extends Product {

    private final String[] sizeNames;
    private final String[] sizeCodes;
    private final double[] prices;
    private final String[] flavors;

    public Drink(String name, String[] sizeNames, String[] sizeCodes,
                 double[] prices, String[] flavors) {
        super(name);
        if (sizeNames.length == 0
                || sizeNames.length != sizeCodes.length
                || sizeNames.length != prices.length) {
            throw new IllegalArgumentException("Sizes, codes and prices must match.");
        }
        this.sizeNames = sizeNames.clone();
        this.sizeCodes = sizeCodes.clone();
        this.prices = prices.clone();
        this.flavors = flavors.clone();
    }

    public String[] getSizeNames() {
        return sizeNames.clone();
    }

    public String[] getFlavors() {
        return flavors.clone();
    }

    private int indexOfSize(String size) {
        for (int i = 0; i < sizeNames.length; i++) {
            if (sizeNames[i].equals(size)) {
                return i;
            }
        }
        throw new IllegalArgumentException("Unknown size: " + size);
    }

    @Override
    public String getCategory() {
        return "Drinks";
    }

    /** POLYMORPHISM: the price depends on the chosen size. */
    @Override
    public double getUnitPrice(String size) {
        return prices[indexOfSize(size)];
    }

    @Override
    public String getDescription(String size, boolean warm) {
        return getName() + " (" + sizeCodes[indexOfSize(size)] + ")";
    }
}
