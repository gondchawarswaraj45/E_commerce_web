package ecommerce.exception;

/**
 * Thrown for invalid payment scenarios during order placement.
 */
public class PaymentException extends RuntimeException {
    public PaymentException(String message) {
        super(message);
    }
}
