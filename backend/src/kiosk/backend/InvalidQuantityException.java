package kiosk.backend;

/** Thrown when the customer tries to order a quantity that is not allowed. */
public class InvalidQuantityException extends Exception {
    public InvalidQuantityException(String message) {
        super(message);
    }
}
