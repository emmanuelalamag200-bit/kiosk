package cafekiosk;

import java.util.Collections;
import java.util.EnumSet;
import java.util.Objects;
import java.util.Set;

public class Drink extends Product {

    public enum Size {
        SMALL("Small", "S", 0.0),
        MEDIUM("Medium", "M", 15.0),
        LARGE("Large", "L", 30.0);

        private final String displayName;
        private final String label;
        private final double surcharge;

        Size(String displayName, String label, double surcharge) {
            this.displayName = displayName;
            this.label = label;
            this.surcharge = surcharge;
        }

        public String getDisplayName() { return displayName; }
        public String getLabel()       { return label; }
        public double getSurcharge()   { return surcharge; }
    }

    public enum Temperature {
        HOT("Hot"), ICED("Iced");

        private final String displayName;
        Temperature(String displayName) { this.displayName = displayName; }
        public String getDisplayName()  { return displayName; }
    }

    public enum SugarLevel {
        NONE("No sugar", 0), QUARTER("25% sugar", 25), HALF("50% sugar", 50),
        THREE_QUARTER("75% sugar", 75), FULL("100% sugar", 100);

        private final String displayName;
        private final int percent;

        SugarLevel(String displayName, int percent) {
            this.displayName = displayName;
            this.percent = percent;
        }

        public String getDisplayName() { return displayName; }
        public int getPercent()        { return percent; }
    }

    public enum AddOn {
        EXTRA_SHOT("Extra Shot", 25.0),
        WHIPPED_CREAM("Whipped Cream", 15.0),
        CARAMEL_DRIZZLE("Caramel Drizzle", 15.0),
        OAT_MILK("Oat Milk", 30.0),
        PEARLS("Pearls", 20.0);

        private final String displayName;
        private final double price;

        AddOn(String displayName, double price) {
            this.displayName = displayName;
            this.price = price;
        }

        public String getDisplayName() { return displayName; }
        public double getPrice()       { return price; }
    }

    private Size size = Size.MEDIUM;                       // default
    private Temperature temperature = Temperature.ICED;    // default
    private SugarLevel sugarLevel = SugarLevel.HALF;       // default
    private final Set<AddOn> addOns = EnumSet.noneOf(AddOn.class);

    public Drink(String name, double basePrice) {
        super(name, basePrice, "Drink");
    }

    public Size getSize()                  { return size; }
    public Temperature getTemperature()    { return temperature; }
    public SugarLevel getSugarLevel()      { return sugarLevel; }

    /** Read-only view of the chosen add-ons. */
    public Set<AddOn> getAddOns()          { return Collections.unmodifiableSet(addOns); }

    public void setSize(Size size) {
        this.size = Objects.requireNonNull(size, "Size cannot be null.");
    }

    public void setTemperature(Temperature temperature) {
        this.temperature = Objects.requireNonNull(temperature, "Temperature cannot be null.");
    }

    public void setSugarLevel(SugarLevel sugarLevel) {
        this.sugarLevel = Objects.requireNonNull(sugarLevel, "Sugar level cannot be null.");
    }

    public void addAddOn(AddOn addOn)      { addOns.add(Objects.requireNonNull(addOn)); }
    public void removeAddOn(AddOn addOn)   { addOns.remove(addOn); }
    public void clearAddOns()              { addOns.clear(); }


    public double getAddOnsTotal() {
        double total = 0;
        for (AddOn a : addOns) total += a.getPrice();
        return total;
    }

    public double getEffectivePrice() {
        return getPrice() + size.getSurcharge() + getAddOnsTotal();
    }

    @Override
    public double calculateTotal(int quantity) {
        return getEffectivePrice() * quantity;
    }

    public String getReceiptName() {
        return getName() + " (" + size.getLabel() + ")";
    }

    public String getCustomizationSummary() {
        StringBuilder sb = new StringBuilder();
        sb.append(size.getDisplayName()).append(", ")
          .append(temperature.getDisplayName()).append(", ")
          .append(sugarLevel.getDisplayName());
        for (AddOn a : addOns) {
            sb.append(", +").append(a.getDisplayName());
        }
        return sb.toString();
    }

    @Override
    public String getDescription() {
        return String.format("%s [%s] — ₱%,.2f", getName(), size.getLabel(), getEffectivePrice());
    }

    @Override
    public String toString() {
        return getReceiptName() + " | " + getCustomizationSummary();
    }

    public Drink copy() {
        Drink d = new Drink(getName(), getPrice());
        d.size = this.size;
        d.temperature = this.temperature;
        d.sugarLevel = this.sugarLevel;
        d.addOns.addAll(this.addOns);
        return d;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Drink d = (Drink) o;
        return getName().equals(d.getName())
                && Double.compare(getPrice(), d.getPrice()) == 0
                && size == d.size
                && temperature == d.temperature
                && sugarLevel == d.sugarLevel
                && addOns.equals(d.addOns);
    }

    @Override
    public int hashCode() {
        return Objects.hash(getName(), getPrice(), size, temperature, sugarLevel, addOns);
    }
}
