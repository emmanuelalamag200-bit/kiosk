package kiosk;

/** Abstraction: every kind of order must know how to print its receipt. */
public abstract class Order {

    private final String orderId;

    protected Order(String orderId) {
        this.orderId = orderId;
    }

    public String getOrderId() { return orderId; }

    public abstract String printReceipt();
}
