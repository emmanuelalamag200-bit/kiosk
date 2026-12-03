package kiosk;

/** Thrown when the customer enters a quantity that is zero or negative. */
public class InvalidQuantityException extends Exception {

    public InvalidQuantityException(String message) {
        super(message);
    }

    @Override
    public String getMessage() {
        return super.getMessage();
    }
}
