package ecommerce.model;

/**
 * Java 21 Record – immutable snapshot of a cart item stored in an order.
 * Records automatically provide constructor, equals, hashCode, toString.
 */
public record OrderItem(
        String productId,
        String productName,
        double unitPrice,
        int quantity
) {
    // Compact constructor with validation
    public OrderItem {
        if (quantity <= 0) throw new IllegalArgumentException("Quantity must be positive");
        if (unitPrice <= 0) throw new IllegalArgumentException("Unit price must be positive");
    }

    public double subtotal() {
        return unitPrice * quantity;
    }

    @Override
    public String toString() {
        return String.format("  %-10s | %-25s | ₹%8.2f x %2d = ₹%10.2f",
                productId, productName, unitPrice, quantity, subtotal());
    }
}
