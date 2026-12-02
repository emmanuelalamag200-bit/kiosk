package kiosk;

/** A drink with sizes and optional flavors. */
public class Drink extends Product {

    private final String[] sizeNames;
    private final String[] sizeCodes;
    private final double[] sizePrices;
    private final String[] flavors;

    public Drink(String name, String[] sizeNames, String[] sizeCodes,
                 double[] sizePrices, String[] flavors) {
        super(name, sizePrices[0], "Drinks");
        this.sizeNames = sizeNames;
        this.sizeCodes = sizeCodes;
        this.sizePrices = sizePrices;
        this.flavors = flavors;
    }

    private int indexOf(String size) {
        for (int i = 0; i < sizeNames.length; i++) {
            if (sizeNames[i].equals(size)) {
                return i;
            }
        }
        return 0;
    }

    public String[] getSizeNames() { return sizeNames; }
    public String[] getFlavors() { return flavors; }

    @Override
    public double getUnitPrice(String size) {
        return sizePrices[indexOf(size)];
    }

    @Override
    public String getDescription(String size, boolean warm) {
        return getName() + " (" + sizeCodes[indexOf(size)] + ")";
    }

    @Override
    public double getStartingPrice() {
        double min = sizePrices[0];
        for (double p : sizePrices) {
            if (p < min) {
                min = p;
            }
        }
        return min;
    }
}
