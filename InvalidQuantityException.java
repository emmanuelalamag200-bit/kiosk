package cafekiosk;

/**
 * Custom exception thrown when a customer enters an invalid quantity.
 * Demonstrates exception handling.
 */
public class InvalidQuantityException extends Exception {

    private final String rawInput;

    public InvalidQuantityException(String rawInput) {
        super("Invalid quantity: \"" + rawInput + "\". Please enter a whole number greater than zero.");
        this.rawInput = rawInput;
    }

    public String getRawInput() { return rawInput; }
}
