package ecommerce.exception;

/**
 * Thrown when a requested quantity exceeds available stock.
 */
public class InsufficientStockException extends RuntimeException {
    public InsufficientStockException(String productName, int requested, int available) {
        super(String.format("Insufficient stock for '%s'. Requested: %d, Available: %d",
                productName, requested, available));
    }
}
