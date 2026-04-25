package ecommerce.exception;

/**
 * Thrown when a product is not found in the catalog.
 */
public class ProductNotFoundException extends RuntimeException {
    public ProductNotFoundException(String productId) {
        super("Product not found: " + productId);
    }
}
